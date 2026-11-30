# Crown & Clan — AIDE Android WebView wrapper

A small Java/XML Android wrapper that opens the public Crown & Clan game website in Android WebView. This repository contains the wrapper project, not a copied/offline game bundle.

## Build in AIDE

1. Download/clone this repository to your Android device.
2. In AIDE, choose **Open an existing Android project** and select this repository's root folder (the folder containing `AndroidManifest.xml`).
3. Let AIDE install/prepare its Android build tools, then tap **Run** to build and install the app.
4. Allow internet access if Android asks. The game requires an internet connection to load from `https://coc.teozeng.dev`.

This is a classic AIDE/Ant-style Android project (`project.properties`, root `AndroidManifest.xml`, `src/`, and `res/`). It targets Android API 28 for compatibility with older AIDE installations; minimum Android version is 5.0 (API 21).

## Notes

- Game code and game artwork are not bundled here. The app loads the published site; it is not an offline APK.
- The upstream project says no project-wide open-source license has been granted and its artwork/trademarks belong to their respective owners. This wrapper therefore does not copy or redistribute those assets. See the [upstream README](https://github.com/Sir-Teo/web-coc#readme).
- The game stores saves in the WebView's browser storage on this device. Clearing app data may erase those saves.
