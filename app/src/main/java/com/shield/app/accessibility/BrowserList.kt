package com.shield.app.accessibility

/**
 * Hardcoded list of supported browsers — exactly mirrors BlockerHero's list.
 *
 * When the user opens a browser NOT in this list, the block overlay is shown
 * with the "unsupported browser" reason (if user enabled that toggle).
 *
 * URL bar resource IDs help us find the URL text node in the accessibility tree.
 */
data class BrowserInfo(val packageName: String, val urlBarId: String? = null)

object BrowserList {
    val supported: List<BrowserInfo> = listOf(
        BrowserInfo("com.android.chrome", "com.android.chrome:id/url_bar"),
        BrowserInfo("com.chrome.canary", "com.chrome.canary:id/url_bar"),
        BrowserInfo("com.chrome.beta", "com.chrome.beta:id/url_bar"),
        BrowserInfo("org.mozilla.firefox", "org.mozilla.gecko:id/url_bar"),
        BrowserInfo("org.mozilla.rocket"),
        BrowserInfo("com.brave.browser", "com.brave.browser:id/url_bar"),
        BrowserInfo("com.opera.browser", "com.opera.browser:id/url_field"),
        BrowserInfo("com.opera.mini.native", "com.opera.mini.native:id/url_field"),
        BrowserInfo("com.duckduckgo.mobile.android", "com.duckduckgo.mobile.android:id/omnibarTextInput"),
        BrowserInfo("com.vivaldi.browser"),
        BrowserInfo("org.torproject.torbrowser"),
        BrowserInfo("com.nationaledtech.spinbrowser"),
        BrowserInfo("com.ecosia.android"),
        BrowserInfo("com.hsv.freeadblockerbrowser"),
        BrowserInfo("idm.internet.download.manager.plus"),
        BrowserInfo("com.instantbits.cast.webvideo")
    )

    val supportedPackages: Set<String> = supported.map { it.packageName }.toHashSet()

    /** Returns true if [pkg] is in our supported list. */
    fun isSupported(pkg: String): Boolean = pkg in supportedPackages

    /** Returns true if [pkg] looks like a browser (any package containing browser-like terms). */
    fun looksLikeBrowser(pkg: String): Boolean {
        if (pkg in supportedPackages) return true
        val lower = pkg.lowercase()
        return lower.contains("browser") || lower.contains("chrome") || lower.contains("firefox") ||
               lower.contains("opera") || lower.contains("brave") || lower.contains("vivaldi") ||
               lower.contains("duckduckgo") || lower.contains("tor") || lower.contains("webview")
    }
}

/**
 * "Search" button label translated into 30+ languages.
 * Used to detect the search button inside social apps (Instagram, Telegram, etc.)
 * so we can block it before the user can search for inappropriate content.
 */
object SearchButtonLabels {
    val translations: Set<String> = setOf(
        "Search", "بحث", "Пошук", "Cerca", "Hledat", "Pretraga", "Zoeken", "Hae",
        "Rechercher", "Suche", "חיפוש", "Keresés", "Cari", "Іздеу", "검색", "Søk",
        "جستجو", "Szukaj", "Buscar", "Поиск", "Претрага", "Vyhľadať", "Sök",
        "Bul", "Qidiruv", "Ara", "Keşfet", "استكشاف", "Tìm kiếm"
    )

    /** "Explore" button label — used by Instagram for the explore tab. */
    val exploreTranslations: Set<String> = setOf(
        "Explore", "Explorar", "Explorer", "Entdecken", "एक्सप्लोर करें",
        "探索", "探る", "탐색", "Исследовать", "Esplora", "استكشاف", "Keşfet",
        "Khám phá", "Jelajahi", "Terokai", "ค้นหา", "Odkryj", "Utforska"
    )

    fun isSearchLabel(label: String): Boolean {
        val trimmed = label.trim()
        if (trimmed.length > 30) return false
        return translations.any { it.equals(trimmed, ignoreCase = true) } ||
               exploreTranslations.any { it.equals(trimmed, ignoreCase = true) }
    }
}

/**
 * Activity class names used by social apps that we want to block.
 */
object BlockedActivities {
    // YouTube Shorts
    val youtubeShorts = setOf(
        "com.google.android.youtube.app.ShortsActivity",
        "com.google.android.youtube.ReelsActivity",
        "com.google.android.youtube.ShortsActivity"
    )

    // Instagram Reels + Search (ReelActivity covers both)
    val instagramReels = setOf(
        "com.instagram.android.activity.ReelActivity",
        "com.instagram.android.reels.ui.ReelActivity",
        "com.instagram.android.activity.MainTabActivity"
    )

    // Telegram search — main activity contains the search tab
    val telegramMain = setOf("org.telegram.ui.LaunchActivity")

    // Snapchat stories / spotlight
    val snapchatMain = setOf(
        "com.snap.mushroom.MainActivity",
        "com.snapchat.android.LandingPageActivity"
    )

    // WhatsApp channels — landing page contains the channels tab
    val whatsappMain = setOf("com.whatsapp.HomeActivity")

    // Admin settings screen
    val adminSettingsPatterns = listOf(
        "DeviceAdminAdd", "DeviceAdminSettings",
        "device_admin", "deviceadmin", "AdminSettings"
    )

    fun isAdminSettings(className: String): Boolean {
        return adminSettingsPatterns.any { className.contains(it, ignoreCase = true) }
    }
}
