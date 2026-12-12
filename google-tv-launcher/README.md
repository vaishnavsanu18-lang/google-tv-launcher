# Lumina TV — Google TV / Android TV Launcher

A clean, ad-free custom launcher for **Google TV** and **Android TV** built with **Kotlin** and **Jetpack Compose for TV** (`androidx.tv:tv-material`).

## Features
- **D-Pad First TV UI**: Focus scale, glowing borders, and 10-foot overscan padding (`48dp` horizontal / `32dp` vertical).
- **Favorites Row**: Pin your most-used apps to the top row and reorder them left/right from the TV remote.
- **TV + Sideloaded Apps**: Discovers both native TV apps (`CATEGORY_LEANBACK_LAUNCHER`) and optional sideloaded mobile apps (`CATEGORY_LAUNCHER`), with quick filter pills and live search.
- **Remote Long-Press Actions**: Hold **Select** on any app tile to Open, Pin/Unpin, Reorder, Hide, open App Info, or Uninstall.
- **Customization & Persistence**: 4 curated backdrop themes (*Midnight Aurora*, *Deep Ocean*, *Ember Horizon*, *AMOLED Obsidian*), 12h/24h clock toggle, hidden apps management, and quick shortcuts to Android TV Wi-Fi and System Settings, all persisted with Jetpack DataStore.
- **Live Package Updates**: Automatically refreshes the app list when apps are installed or uninstalled.

## How to Build & Install

### Option A: Cloud Build with GitHub Actions (No Local Android Studio Required)
1. Push this `google-tv-launcher` folder to a GitHub repository (public or private).
2. Open the **Actions** tab on GitHub and click the **Build Lumina TV APK** workflow run (or trigger it manually via **Run workflow**).
3. Download the **`LuminaTV-debug-apk`** artifact (`app-debug.apk`).
4. Install `app-debug.apk` on your TV via USB drive, *Send Files to TV*, or `adb install -r app-debug.apk`.

### Option B: Open in Android Studio
1. Install **Android Studio** (includes JDK 17+, Android SDK, and `adb`).
2. Open the `google-tv-launcher` folder in Android Studio and let Gradle sync (it uses `gradle-8.10.2` via `gradle-wrapper.properties`).
3. Create an **Android TV / Google TV** emulator in **Device Manager** (or connect a physical TV over ADB), then click **Run**.

### 2. Sideload onto a Physical Google TV Device
1. On your Google TV: go to **Settings → System → About** and click **Android TV OS build** 7 times to unlock **Developer options**.
2. In **Developer options**, enable **USB debugging** (and **Wireless debugging** if connecting over Wi-Fi).
3. Connect from your PC and install the debug APK:
   ```powershell
   adb connect <TV_IP_ADDRESS>:5555
   adb install -r app\build\outputs\apk\debug\app-debug.apk
   ```

### 3. Set as Default Home Launcher (Optional)
Google TV locks its stock home screen (`com.google.android.apps.tv.launcherx`). To make pressing **Home** open Lumina TV directly:
```powershell
adb shell pm disable-user --user 0 com.google.android.apps.tv.launcherx
```
To restore the stock Google TV launcher at any time:
```powershell
adb shell pm enable com.google.android.apps.tv.launcherx
```
