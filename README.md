# Crown & Clan — AIDE Android wrapper

This classic Java/XML AIDE project can load a complete, authorized Vite production build from `assets/www/`. If that bundle is absent, it opens the published game at `https://coc.teozeng.dev` (internet required).

## Add an offline game bundle

1. Get permission from the Crown & Clan project owner to bundle/redistribute the game code and artwork. The upstream README says no project-wide open-source license has been granted and the artwork/trademarks belong to their owners.
2. Obtain/build the **complete production `dist` folder** from an authorized source. Raw source artwork folders are not a runnable game; the app needs the built `index.html`, JavaScript/CSS bundles, and all referenced files together.
3. In this Android project, create `assets/www/` and copy the **contents** of `dist/` into it, preserving every subfolder and filename. For example, the final app assets should include `assets/www/index.html` and `assets/www/assets/...`.
4. Open this project in AIDE and build/install it. When `assets/www/index.html` is packaged, the app detects it and serves the bundled site on `127.0.0.1`; it does not use the online site for the game screen. Remove `assets/www/` to use the online fallback again.

The local server streams files from Android assets and supports SPA routes and common web asset MIME types. Do not copy the repository's raw `art/` or `public/` directories directly as a substitute for the built `dist` output. This wrapper does not contain upstream game binaries or artwork.

## Build in AIDE

Open this repository root as an existing Android project in AIDE and tap **Run**. Minimum Android version is 5.0 (API 21). A complete local bundle may be very large; ensure the device has enough storage and AIDE can package it. Saves are stored by WebView on the device and may be erased if app data is cleared.
