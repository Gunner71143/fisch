# Fisch Macro (Android / Chromebook source project)

This is a basic Android Accessibility Service demo with a draggable floating panel and repeated taps at a configured screen coordinate. It does not recognize Fisch's screen, detect bites, solve the fishing minigame, or guarantee a tap lands on the correct control.

## Build with GitHub Actions

1. Open the repository's **Actions** tab.
2. Select **Build Fisch Macro APK** and choose **Run workflow**.
3. When the workflow finishes, open the run and download the **FischMacro-debug-apk** artifact.
4. Extract the artifact to get `app-debug.apk`.

## Install and use

1. Install the APK if Android app sideloading is enabled on your Chromebook.
2. Open Fisch Macro and enter tap X/Y coordinates and interval (at least 500 ms).
3. Enable the app's accessibility service in Android Accessibility settings.
4. Open Roblox, position the floating panel, and press Start. Press Stop to halt tapping.

Accessibility permissions are powerful. Only enable the service if you trust the app source, and turn it off when finished. Coordinates vary by display size and orientation. Check Roblox and game rules before using automation.
