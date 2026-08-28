package com.shield.app.accessibility

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.os.CountDownTimer
import android.os.Handler
import android.os.Looper
import android.view.View
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.shield.app.R

/**
 * Full-screen black overlay shown when something is blocked.
 *
 * Launched from [ShieldAccessibilityService.showOverlay] with extras:
 *  - EXTRA_REASON: String key (e.g. "blocked_keyword", "yt_shorts")
 *  - EXTRA_HOST: the offending URL or package name (for stats display)
 *  - EXTRA_KEYWORD: the matched keyword from the blocklist (nullable)
 *  - EXTRA_CUSTOM_MESSAGE: user's custom message (shown at top of overlay)
 *  - EXTRA_COUNTDOWN: seconds to wait before allowing Close (default 3)
 *  - EXTRA_REDIRECT_URL: optional URL to open when Close tapped
 *  - EXTRA_QUOTE_*: optional daily quote to show in the "more info" panel
 */
class BlockOverlayActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.block_overlay)

        val reason = intent.getStringExtra(EXTRA_REASON) ?: "blocked_keyword"
        val host = intent.getStringExtra(EXTRA_HOST) ?: ""
        val keyword = intent.getStringExtra(EXTRA_KEYWORD)
        val customMessage = intent.getStringExtra(EXTRA_CUSTOM_MESSAGE)
            ?: getString(R.string.overlay_title)
        val countdown = intent.getIntExtra(EXTRA_COUNTDOWN, 3)
        val redirectUrl = intent.getStringExtra(EXTRA_REDIRECT_URL)
        val quoteText = intent.getStringExtra(EXTRA_QUOTE_TEXT)
        val quoteRef = intent.getStringExtra(EXTRA_QUOTE_REF)

        // Fill the title with the user's custom message
        findViewById<TextView>(R.id.overlay_title).text = customMessage

        // Reason text
        val reasonText = findViewById<TextView>(R.id.overlay_reason)
        val reasonTextStr = when (reason) {
            "blocked_keyword" -> keyword?.let { getString(R.string.overlay_reason_blocked_keyword, it) }
                ?: getString(R.string.overlay_reason_blocked_app)
            "unsupported_browser" -> getString(R.string.overlay_reason_unsupported_browser)
            "yt_shorts" -> getString(R.string.overlay_reason_yt_shorts)
            "ig_reels" -> getString(R.string.overlay_reason_ig_reels)
            "ig_search" -> getString(R.string.overlay_reason_ig_search)
            "telegram_search" -> getString(R.string.overlay_reason_telegram_search)
            "snapchat_stories" -> getString(R.string.overlay_reason_snapchat)
            "whatsapp_channels" -> getString(R.string.overlay_reason_whatsapp)
            "image_search" -> getString(R.string.overlay_reason_image_search)
            "admin_settings" -> getString(R.string.overlay_reason_admin_settings)
            else -> getString(R.string.overlay_reason_blocked_app)
        }
        reasonText.text = reasonTextStr

        // Keyword (only show if matched a keyword)
        val keywordView = findViewById<TextView>(R.id.overlay_keyword)
        keywordView.text = if (keyword != null) "🔍 $keyword" else ""
        keywordView.visibility = if (keyword != null) View.VISIBLE else View.GONE

        // Quote (only show if enabled)
        val quoteView = findViewById<TextView>(R.id.overlay_quote)
        if (quoteText != null) {
            val prefix = quoteRef?.let { "— $it" } ?: ""
            quoteView.text = "\"$quoteText\"\n$prefix"
            quoteView.visibility = View.VISIBLE
        } else {
            quoteView.visibility = View.GONE
        }

        // Why Blocked? expand
        val moreInfo = findViewById<View>(R.id.overlay_more_info)
        val whyBtn = findViewById<Button>(R.id.overlay_btn_why)
        moreInfo.visibility = View.GONE
        whyBtn.setOnClickListener {
            moreInfo.visibility = if (moreInfo.visibility == View.VISIBLE) View.GONE else View.VISIBLE
        }

        // Countdown
        val countdownView = findViewById<TextView>(R.id.overlay_countdown)
        val closeBtn = findViewById<Button>(R.id.overlay_btn_close)
        closeBtn.isEnabled = false
        closeBtn.alpha = 0.4f

        object : CountDownTimer(countdown * 1000L, 1000L) {
            override fun onTick(millisUntilFinished: Long) {
                countdownView.text = getString(R.string.overlay_countdown, (millisUntilFinished / 1000).toInt())
            }
            override fun onFinish() {
                countdownView.text = ""
                closeBtn.isEnabled = true
                closeBtn.alpha = 1f
            }
        }.start()

        // Close button — optionally redirect to the user's URL
        closeBtn.setOnClickListener {
            if (!redirectUrl.isNullOrBlank()) {
                try {
                    val i = Intent(Intent.ACTION_VIEW, Uri.parse(redirectUrl)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    startActivity(i)
                } catch (_: Exception) { finish() }
            } else {
                // Press home to leave the blocked app
                val home = Intent(Intent.ACTION_MAIN).apply {
                    addCategory(Intent.CATEGORY_HOME)
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                startActivity(home)
            }
            finish()
        }
    }

    override fun onBackPressed() {
        // Don't allow back to dismiss the overlay before countdown finishes
        if (findViewById<Button>(R.id.overlay_btn_close).isEnabled) {
            super.onBackPressed()
        }
    }

    companion object {
        const val EXTRA_REASON = "reason"
        const val EXTRA_HOST = "host"
        const val EXTRA_KEYWORD = "keyword"
        const val EXTRA_CUSTOM_MESSAGE = "custom_message"
        const val EXTRA_COUNTDOWN = "countdown"
        const val EXTRA_REDIRECT_URL = "redirect_url"
        const val EXTRA_QUOTE_TEXT = "quote_text"
        const val EXTRA_QUOTE_PREFIX = "quote_prefix"
        const val EXTRA_QUOTE_REF = "quote_ref"
    }
}
