# Neon Browser 1.2.3

TV-oriented Android browser shell with a neon home screen and four additional visual assets.

## Assets
- `neon-browser-logo.svg` — browser identity.
- `neon-browser-icon.svg` — in-app icon artwork.
- `neon-browser-search.svg` — search-bar artwork.
- `neon-browser-badge.svg` — TV-ready badge.
- `neon-browser-home.webp` — neon city background.

## Features and limits
- Google Search address bar and shortcut tiles.
- Android System WebView rendering; Chromium-based when the installed provider is Chromium. Chrome is not bundled.
- Android DownloadManager integration for file downloads.
- Local browser history display; bookmark list is currently read-only and no in-app save-bookmark action is provided.
- Single-tab operation; multi-tab UI is not implemented.
- Android TV / Fire OS launcher metadata.

Build: GitHub Actions produces a debug APK artifact named `Neon-Browser-1.2.3-debug-APK`. This is not a signed production release.