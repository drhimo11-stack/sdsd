package com.shield.app.accessibility

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.AccessibilityServiceInfo
import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import com.shield.app.ShieldApplication
import com.shield.app.blocklist.BlocklistManager
import com.shield.app.blocklist.BlocklistRepository
import com.shield.app.lock.LockManager
import com.shield.app.lock.SettingsRepository
import com.shield.app.quote.DailyQuoteProvider
import com.shield.app.stats.BlockedAttemptDao
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/**
 * The heart of the app — an Accessibility Service that watches every visible
 * text node on the user's screen and matches it against the regex blocklist.
 *
 * When a match is found, it launches [BlockOverlayActivity] as a full-screen
 * black screen with the reason + a countdown Close button.
 *
 * Special handling for:
 *  - YouTube Shorts (block by activity class name)
 *  - Instagram Reels (block by activity class name)
 *  - Instagram / Telegram / WhatsApp / Snapchat search buttons (block by label)
 *  - Browser URL bars (block by URL content matching blocklist)
 *  - Admin settings screen (block to prevent user disabling admin and uninstalling us)
 */
class ShieldAccessibilityService : AccessibilityService() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val handler = Handler(Looper.getMainLooper())

    // Last-seen state for debouncing — if we just blocked the same host in the
    // last 2 seconds, don't show another overlay (the user might be rapid-typing).
    private var lastBlockedHost: String? = null
    private var lastBlockedAt: Long = 0

    @Volatile private var settings: SettingsRepository.SettingsState? = null
    @Volatile private var blocklist: BlocklistManager? = null

    override fun onServiceConnected() {
        super.onServiceConnected()
        Log.i(TAG, "Accessibility service connected")
        loadSettings()
        loadBlocklist()

        // Re-load on every "package changed" event so user changes to the
        // blocklist (via the UI) take effect immediately.
        configureService()
    }

    private fun configureService() {
        val info = AccessibilityServiceInfo().apply {
            eventTypes = AccessibilityEvent.TYPE_VIEW_CLICKED or
                         AccessibilityEvent.TYPE_VIEW_FOCUSED or
                         AccessibilityEvent.TYPE_VIEW_LONG_CLICKED or
                         AccessibilityEvent.TYPE_VIEW_TEXT_CHANGED or
                         AccessibilityEvent.TYPE_VIEW_TEXT_SELECTION_CHANGED or
                         AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED or
                         AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED
            feedbackType = AccessibilityServiceInfo.FEEDBACK_GENERIC
            flags = AccessibilityServiceInfo.FLAG_INCLUDE_NOT_IMPORTANT_VIEWS or
                    AccessibilityServiceInfo.FLAG_REPORT_VIEW_IDS or
                    AccessibilityServiceInfo.FLAG_RETRIEVE_INTERACTIVE_WINDOWS
            notificationTimeout = 100
        }
        serviceInfo = info
    }

    private fun loadSettings() {
        scope.launch {
            SettingsRepository.get(this@ShieldAccessibilityService).state.collect { st ->
                settings = st
            }
        }
    }

    private fun loadBlocklist() {
        scope.launch {
            val repo = BlocklistRepository(this@ShieldAccessibilityService)
            repo.initialLoad()
            blocklist = BlocklistManager.get(this@ShieldAccessibilityService)
        }
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        event ?: return
        val settings = this.settings ?: return
        val blocklist = this.blocklist ?: return
        val pkg = event.packageName?.toString() ?: return
        val cls = event.className?.toString() ?: ""

        // 1. Block admin settings screen while locked
        if (pkg == "com.android.settings" && settings.blockAdminSettings &&
            LockManager.get(this).isLocked() && BlockedActivities.isAdminSettings(cls)) {
            showOverlay(reason = "admin_settings", host = "admin_settings", keyword = null)
            return
        }

        // 2. Block YouTube Shorts
        if (pkg == "com.google.android.youtube" && settings.blockYtShorts &&
            cls in BlockedActivities.youtubeShorts) {
            showOverlay(reason = "yt_shorts", host = "youtube", keyword = null)
            return
        }

        // 3. Block Instagram Reels
        if (pkg == "com.instagram.android" && settings.blockIgReels &&
            cls in BlockedActivities.instagramReels) {
            showOverlay(reason = "ig_reels", host = "instagram", keyword = null)
            return
        }

        // 4. Block unsupported browsers
        if (settings.blockUnsupportedBrowsers && BrowserList.looksLikeBrowser(pkg) &&
            !BrowserList.isSupported(pkg)) {
            showOverlay(reason = "unsupported_browser", host = pkg, keyword = null)
            return
        }

        // 5. For supported browsers — read URL bar and check blocklist
        if (pkg in BrowserList.supportedPackages) {
            val url = extractUrlFromBrowser(pkg) ?: extractUrlFromTree()
            if (url != null && url.isNotBlank()) {
                val matched = blocklist.checkBlock(url)
                if (matched != null) {
                    showOverlay(reason = "blocked_keyword", host = url, keyword = matched)
                    return
                }
                // Also check image/video search page detection
                if (settings.blockImageSearch && looksLikeImageSearch(event)) {
                    showOverlay(reason = "image_search", host = url, keyword = null)
                    return
                }
            }
            return
        }

        // 6. For social apps — look for the "Search" button and check the
        //    text the user is typing into search boxes against the blocklist.
        if (isSocialApp(pkg)) {
            // Block if user is on a search page that should be blocked
            val searchActive = searchButtonVisible()
            if (searchActive) {
                when (pkg) {
                    "com.instagram.android" -> if (settings.blockIgSearch) {
                        showOverlay(reason = "ig_search", host = "instagram_search", keyword = null)
                        return
                    }
                    "org.telegram.messenger" -> if (settings.blockTelegramSearch) {
                        showOverlay(reason = "telegram_search", host = "telegram_search", keyword = null)
                        return
                    }
                    "com.snapchat.android" -> if (settings.blockSnapchatStories) {
                        showOverlay(reason = "snapchat_stories", host = "snapchat", keyword = null)
                        return
                    }
                    "com.whatsapp" -> if (settings.blockWhatsappChannels) {
                        showOverlay(reason = "whatsapp_channels", host = "whatsapp", keyword = null)
                        return
                    }
                }
            }
            // Also check visible text against blocklist (catches "porn" in a post, etc.)
            val visibleText = collectVisibleText(rootInActiveWindow)
            if (visibleText.isNotBlank()) {
                val matched = blocklist.checkBlock(visibleText)
                if (matched != null) {
                    showOverlay(reason = "blocked_keyword", host = pkg, keyword = matched)
                    return
                }
            }
        }
    }

    /** Try to extract the URL from the browser's known URL bar resource ID. */
    private fun extractUrlFromBrowser(pkg: String): String? {
        val root = rootInActiveWindow ?: return null
        val browser = BrowserList.supported.firstOrNull { it.packageName == pkg } ?: return null
        val urlBarId = browser.urlBarId ?: return null
        val node = findNodeById(root, urlBarId)
        return node?.text?.toString()
    }

    /** Walk the tree looking for any text node that looks like a URL. */
    private fun extractUrlFromTree(): String? {
        val root = rootInActiveWindow ?: return null
        val stack = ArrayDeque<AccessibilityNodeInfo>()
        stack.addLast(root)
        while (stack.isNotEmpty()) {
            val n = stack.removeLast()
            val text = n.text?.toString() ?: ""
            if (text.length > 5 && (text.startsWith("http", ignoreCase = true) ||
                text.startsWith("www.") || looksLikeDomain(text))) {
                return text
            }
            for (i in 0 until n.childCount) {
                val c = n.getChild(i) ?: continue
                stack.addLast(c)
            }
        }
        return null
    }

    /** Walk the tree looking for any clickable node labelled "Search" or "Explore". */
    private fun searchButtonVisible(): Boolean {
        val root = rootInActiveWindow ?: return false
        val stack = ArrayDeque<AccessibilityNodeInfo>()
        stack.addLast(root)
        while (stack.isNotEmpty()) {
            val n = stack.removeLast()
            val text = n.text?.toString() ?: ""
            if (n.isClickable && SearchButtonLabels.isSearchLabel(text)) return true
            for (i in 0 until n.childCount) {
                val c = n.getChild(i) ?: continue
                stack.addLast(c)
            }
        }
        return false
    }

    /** Concatenate all visible text — used as a fallback for keyword matching. */
    private fun collectVisibleText(root: AccessibilityNodeInfo?, maxChars: Int = 2000): String {
        root ?: return ""
        val sb = StringBuilder()
        val stack = ArrayDeque<AccessibilityNodeInfo>()
        stack.addLast(root)
        while (stack.isNotEmpty() && sb.length < maxChars) {
            val n = stack.removeLast()
            n.text?.toString()?.let { if (it.isNotBlank()) sb.append(it).append(' ') }
            for (i in 0 until n.childCount) {
                val c = n.getChild(i) ?: continue
                stack.addLast(c)
            }
        }
        return sb.toString().take(maxChars)
    }

    private fun findNodeById(root: AccessibilityNodeInfo, id: String): AccessibilityNodeInfo? {
        val stack = ArrayDeque<AccessibilityNodeInfo>()
        stack.addLast(root)
        while (stack.isNotEmpty()) {
            val n = stack.removeLast()
            if (n.viewIdResourceName == id) return n
            for (i in 0 until n.childCount) {
                val c = n.getChild(i) ?: continue
                stack.addLast(c)
            }
        }
        return null
    }

    private fun looksLikeDomain(text: String): Boolean {
        // bare "foo.com" without http:// — typical of a URL bar mid-typing
        if (text.contains(' ')) return false
        val dot = text.indexOf('.')
        if (dot <= 0) return false
        val tld = text.substring(dot + 1).lowercase()
        return tld.length in 2..6 && tld.all { it.isLetter() }
    }

    private fun looksLikeImageSearch(event: AccessibilityEvent): Boolean {
        // Heuristic: if the URL contains "tbm=isch" (Google Images) or
        // "images/search" (Bing Images), block it.
        val url = extractUrlFromTree() ?: return false
        return url.contains("tbm=isch") || url.contains("/images/search") ||
               url.contains("imghp") || url.contains("gws_rd=cr,im")
    }

    private fun isSocialApp(pkg: String): Boolean = when (pkg) {
        "com.google.android.youtube", "com.instagram.android",
        "org.telegram.messenger", "com.snapchat.android",
        "com.whatsapp", "com.tencent.mm" -> true
        else -> false
    }

    /** Show the full-screen block overlay + record the block. */
    private fun showOverlay(reason: String, host: String, keyword: String?) {
        // Debounce: don't fire twice for the same host within 2 seconds
        val now = System.currentTimeMillis()
        if (host == lastBlockedHost && now - lastBlockedAt < 2000) return
        lastBlockedHost = host
        lastBlockedAt = now

        // Record block in stats DB
        ShieldApplication.statsRepository.recordBlock(host, reason)

        // Launch the overlay activity
        val settings = settings ?: return
        val quote = if (settings.showDailyQuote) DailyQuoteProvider.next() else null
        val intent = Intent(this, BlockOverlayActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
            putExtra(BlockOverlayActivity.EXTRA_REASON, reason)
            putExtra(BlockOverlayActivity.EXTRA_HOST, host)
            putExtra(BlockOverlayActivity.EXTRA_KEYWORD, keyword)
            putExtra(BlockOverlayActivity.EXTRA_CUSTOM_MESSAGE, settings.customMessage)
            putExtra(BlockOverlayActivity.EXTRA_COUNTDOWN, settings.countdownSeconds)
            putExtra(BlockOverlayActivity.EXTRA_REDIRECT_URL, settings.redirectUrl)
            if (quote != null) {
                putExtra(BlockOverlayActivity.EXTRA_QUOTE_TEXT, quote.text)
                putExtra(BlockOverlayActivity.EXTRA_QUOTE_PREFIX, quote.prefixRes)
                putExtra(BlockOverlayActivity.EXTRA_QUOTE_REF, quote.reference)
            }
        }
        startActivity(intent)
    }

    override fun onInterrupt() {}

    companion object {
        private const val TAG = "ShieldAccessibility"

        fun isEnabled(context: Context): Boolean {
            val am = context.getSystemService(Context.ACCESSIBILITY_SERVICE)
                as android.view.accessibility.AccessibilityManager
            am.getEnabledAccessibilityServiceList(AccessibilityServiceInfo.FEEDBACK_GENERIC).forEach {
                if (it.resolveInfo.serviceInfo.packageName == context.packageName) return true
            }
            return false
        }
    }
}
