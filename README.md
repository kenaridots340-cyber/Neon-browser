# Neon Browser 1.2.2
TV-focused Android browser shell with neon globe/cursor branding and neon-city home screen.
- Search/address bar uses Google Search for non-URL queries.
- Android System WebView is the rendering engine. It is Chromium-based on devices whose installed WebView provider is Chromium; this app does not bundle Chrome.
- Large D-pad-friendly shortcuts for Google, YouTube, Kia, Samsung, T-Mobile and onn.
- Android TV / Fire OS compatible launcher metadata.
- Bookmarks, history UI, multi-tab management and download manager are placeholders in this version.
Build: GitHub Actions runs `gradle assembleDebug` and uploads a debug APK artifact. The APK is not a signed production release.