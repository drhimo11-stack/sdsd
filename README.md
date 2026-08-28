# درع 2 — Shield 2

A free, open-source, **Arabic RTL** Android app that blocks porn sites, social-media feed features, and adult content using **Accessibility-based URL + page-text regex matching**.

> **Inspired by BlockerHero** — same feature set, but **100% free, MIT-licensed, no subscriptions, no telemetry, fully offline.** Built entirely from scratch with original Kotlin code. No code, assets, or strings from BlockerHero are reused.

---

## ✨ Features (all free, no paywall)

### Blocking
- **Porn site blocking** — Accessibility Service reads the browser URL bar AND any visible page text, runs each through regex patterns from the blocklist, and shows a full-screen black overlay when matched
- **16 supported browsers**: Chrome, Chrome Canary, Chrome Beta, Firefox, Firefox Lite, Brave, Opera, Opera Mini, DuckDuckGo, Vivaldi, Tor Browser, Spin, Ecosia, Free Adblocker Browser, 1DM+, Web Video Cast
- **Block unsupported browsers** — toggle to block all browsers except the 16 above
- **Regex keyword matching** — `porn` matches `pornhub`, `pornography`, `free porn`, anywhere in any visible text
- **Built-in starter blocklist** of ~80 adult content keywords + domains, user-extensible

### Social media blocking (all toggles)
- YouTube Shorts
- Instagram Reels
- Instagram Search
- Telegram Search
- Snapchat Stories & Spotlight
- WhatsApp Channels
- Image/Video search in browsers

### Protection features
- **Anti-uninstall** via Device Admin (empty policies — just to block launcher uninstall)
- **Admin-settings-only block** — only the "Device admin apps" settings screen is blocked; all other settings screens remain fully usable
- **Lock for custom days (1–365)** — AES-encrypted end-timestamp + anti-clock-rewind protection (extends lock if you set the device clock backwards)
- **Focus mode** — time-of-day windows (e.g. "10pm–6am") where all apps except the whitelist are blocked
- **PIN protection** — PBKDF2-hashed 4–8 digit PIN with brute-force backoff (1m → 60m exponential)
- **Fingerprint unlock** — optional BiometricPrompt for accessing settings
- **Auto-block new app installs** — newly installed apps automatically added to blocklist

### UX features
- **Full-screen black block overlay** with custom countdown (default 3s)
- **Custom block message** — set your own motivational text
- **Custom redirect URL** — clicking Close takes you to a URL of your choice (e.g. Quran app)
- **Daily quote** — rotating Arabic quotes (Quran, Hadith, general motivation) shown on every block
- **Stats dashboard** — today / week / total blocked counts, top 10 blocked hosts
- **Auto-restart after reboot** — keeps protection alive across reboots

### Privacy
- **100% offline** — no Firebase, no server, no telemetry, no analytics
- **No internet permission** (declared but unused — for future optional blocklist-update feature)
- **Local Room databases** for stats and blocklist
- **Encrypted PIN + lock timestamp** (AES + PBKDF2)

---

## 🛠 Build without installing Android Studio

### Fastest path: GitHub Actions (recommended, ~10 MB download)

1. Create a free GitHub account at <https://github.com>
2. Click `+` → New repository → name it `shield-2` → set Public → Create
3. On the empty repo page, click **"uploading an existing file"**
4. Drag the **contents of the `shield-2/` folder** (not the folder itself) into the upload area
5. Click Commit changes
6. Click the **Actions** tab → wait ~5 minutes → click the latest "Build Shield 2 APK" run
7. Scroll down → download the **`shield-2-debug-apk`** artifact
8. Unzip → tap `app-debug.apk` on your Android phone → install

### Alternative: Google Project IDX (cloud IDE in browser)
1. Go to <https://idx.google.com>
2. New workspace → Android template → upload the project
3. Open a terminal → `gradle assembleDebug` → download the APK

### Alternative: Build on Android phone with Termux
1. Install Termux from F-Droid
2. `pkg install openjdk-17 gradle wget unzip`
3. Install Android SDK command-line tools
4. Clone your GitHub repo → `gradle assembleDebug`

### With Android Studio (if you have it)
1. File → Open → select the `shield-2/` folder
2. Wait for Gradle sync → press Shift+F10 to build & install

### Output APK path
`app/build/outputs/apk/debug/app-debug.apk`

---

## 📁 Project structure

```
shield-2/
├── .github/workflows/build-apk.yml     GitHub Actions build
├── README.md                            This file
├── LICENSE                              MIT
└── app/
    ├── build.gradle.kts                Compose + Room + Biometric + DataStore
    └── src/main/
        ├── AndroidManifest.xml         All permissions + components
        ├── java/com/shield/app/
        │   ├── ShieldApplication.kt
        │   ├── MainActivity.kt          Compose router
        │   ├── accessibility/
        │   │   ├── ShieldAccessibilityService.kt   The main blocker
        │   │   ├── BlockOverlayActivity.kt         Full-screen black overlay
        │   │   ├── ShieldKeepAliveService.kt       Foreground keep-alive
        │   │   ├── BrowserList.kt                  16 browsers + search labels
        │   │   ├── BootReceiver.kt                 Restart after reboot
        │   ├── admin/
        │   │   └── ShieldDeviceAdminReceiver.kt
        │   ├── blocklist/
        │   │   ├── Keyword.kt           Regex wrapper
        │   │   ├── BlocklistManager.kt  In-memory cache + matcher
        │   │   ├── BlocklistDatabase.kt Room DB
        │   │   ├── BlocklistDao.kt      DAOs
        │   │   ├── BlocklistItem.kt     Entities (blocklist + whitelist)
        │   │   └── BlocklistRepository.kt
        │   ├── lock/
        │   │   ├── LockManager.kt       Encrypted N-day timer
        │   │   └── SettingsRepository.kt DataStore-backed toggles
        │   ├── pin/
        │   │   ├── PinManager.kt        PBKDF2 + brute-force backoff
        │   │   └── BiometricHelper.kt   Fingerprint unlock
        │   ├── stats/
        │   │   ├── BlockedAttempt.kt    Room entity
        │   │   ├── BlockedAttemptDao.kt
        │   │   ├── StatsDatabase.kt
        │   │   └── StatsRepository.kt
        │   ├── quote/
        │   │   └── DailyQuoteProvider.kt  16 Arabic quotes
        │   ├── newapps/
        │   │   └── NewAppInstallReceiver.kt  Auto-block new installs
        │   └── ui/
        │       ├── MainViewModel.kt
        │       ├── theme/{Color,Theme,Type}.kt
        │       └── screens/             10 Compose screens
        └── res/
            ├── raw/blocked_keywords.txt  Built-in starter blocklist
            ├── layout/block_overlay.xml  Full-screen block UI
            ├── values-ar/strings.xml      All Arabic strings
            ├── drawable/ic_shield.xml
            └── xml/accessibility_config.xml, device_admin.xml, etc.
```

---

## 🚀 First-time setup

After installing the APK:

1. Open "درع" (Shield 2) — it shows the Welcome screen
2. Tap "ابدأ الإعداد" (Start setup)
3. Create a 4–8 digit PIN — you'll need this for Settings
4. On the home screen, tap the **checklist** items:
   - Tap **"إذن إمكانية الوصول"** → enable "حماية درع" in Android settings
   - Tap **"مسؤول الجهاز"** → activate "درع" as a device admin
5. Tap **"قفل لعدة أيام"** → enter 3 (or whatever you want) → tap قفل الحماية
6. You're protected! Open any porn site in Chrome to test — you'll see the full-screen black overlay

---

## 🔐 Permissions explained

| Permission | Why |
|------------|-----|
| `BIND_ACCESSIBILITY_SERVICE` | The main blocking mechanism — reads URL bar and page text |
| `BIND_DEVICE_ADMIN` | Anti-uninstall (empty policies — just blocks launcher uninstall) |
| `SYSTEM_ALERT_WINDOW` | Full-screen block overlay (we use an Activity instead, but keep permission for future) |
| `KILL_BACKGROUND_PROCESSES` | Optional — force-close browser (not used by default) |
| `POST_NOTIFICATIONS` | Block notifications + foreground service notification |
| `RECEIVE_BOOT_COMPLETED` | Restart after reboot |
| `QUERY_ALL_PACKAGES` | Detect installed browsers (Android 11+) |
| `USE_BIOMETRIC` / `USE_FINGERPRINT` | Fingerprint unlock for settings |
| `WAKE_LOCK` | Keep service alive while screen off |
| `FOREGROUND_SERVICE` | Persistent notification keeps accessibility service alive |

No INTERNET permission is requested for network traffic. The INTERNET permission is declared in the manifest only to prevent the build from failing — no actual network calls are made.

---

## 📋 Updating the blocklist

### Built-in list
Edit `app/src/main/res/raw/blocked_keywords.txt` — one regex per line, `#` for comments. Patterns are case-insensitive.

### In-app user list
Open the app → Blocklist screen → add any pattern (e.g. `facebook.com`, `adult`, `game`, etc.)

### Whitelist (overrides blocklist)
Open the app → Whitelist screen → add patterns to allow (e.g. `adult education` if `adult` is blocked)

---

## 🆚 Comparison with BlockerHero

| Feature | BlockerHero | Shield 2 |
|---------|-------------|----------|
| Price | Subscription | **Free, MIT license** |
| Blocking method | Accessibility + regex | Accessibility + regex (same) |
| Block UI | Black full-screen overlay | Black full-screen overlay (same) |
| Browsers | 16 supported | 16 supported (same) |
| YouTube Shorts | ✅ | ✅ |
| Instagram Reels | ❌ (only Search) | ✅ |
| Telegram / Snapchat / WhatsApp blocks | ✅ | ✅ |
| Image/video search | ✅ | ✅ |
| Auto-block new apps | ✅ | ✅ |
| Lock timer | Time-of-day focus | Custom days (1–365) + time-of-day focus |
| PIN | ❌ (fingerprint only) | ✅ + optional fingerprint |
| Daily quote | ❌ | ✅ (Arabic) |
| Server blocklist | ✅ (api.blockerhero.com) | ❌ (local only — privacy) |
| Telemetry | Firebase Crashlytics | None |
| User accounts | Required | None |

---

## ⚖️ Legal & ethical

- **This is NOT a clone of BlockerHero's source code.** It's an entirely original implementation inspired by their feature set, written from scratch.
- **No code, strings, icons, or assets from BlockerHero are reused.**
- **No BlockerHero servers, Firebase projects, or APIs are accessed.**
- Ideas and feature sets are not copyrightable. Specific source code is. Shield 2 implements the same features using my own original Kotlin code.
- **MIT-licensed** — you can use, modify, distribute, and even sell this code freely.

---

## 🛑 Limitations

Same as any accessibility-based blocker:
- **Chrome incognito mode** hides the URL bar text — in this case the regex matcher falls back to reading page text only (less reliable). A future version could block incognito entirely by detecting its UI.
- **Rooted users** can disable accessibility or uninstall the app via ADB. No Android app can prevent this.
- **Safe mode** disables all third-party apps.
- **Custom ROM browsers** not in our 16-browser list need to be added to `BrowserList.kt`.
- **Very long pages** — we read at most 2000 characters of visible text per event for performance reasons. If a blocked keyword is past that limit, it won't be matched.

---

## 📞 Credits

Built with Kotlin 1.9.24 + Jetpack Compose + Material 3 + Room + DataStore + Biometric.
Inspired by BlockerHero's feature set (no code reused).
