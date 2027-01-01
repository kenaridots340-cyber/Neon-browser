# Neon Browser 1.2.3

TV-focused Android browser shell with neon globe/cursor branding and a neon-city home screen.

## Included assets
- `app/src/main/assets/neon-browser-home.webp` — home-screen city background.
- `app/src/main/assets/neon-browser-logo.webp` — dedicated browser identity artwork.
- `app/src/main/assets/neon-browser-icon.webp` — standalone in-app icon artwork.
- `app/src/main/res/drawable/neon_browser_icon.xml` — Android launcher icon.

## Features
- Search/address bar routes non-URL queries to Google Search.
- Android System WebView is the rendering engine. It is Chromium-based on devices whose installed WebView provider is Chromium; this app does not bundle Chrome.
- Large D-pad-friendly shortcuts for Google, YouTube, Kia, Samsung, T-Mobile and onn.
- Android TV / Fire OS compatible launcher metadata.
- Bookmarks, history view, multi-tab management and download manager controls are visible placeholders and are not implemented in this version.

## Build
GitHub Actions runs `gradle assembleDebug` and uploads a debug APK artifact named `Neon-Browser-1.2.3-debug-APK`. The APK is not a signed production release.