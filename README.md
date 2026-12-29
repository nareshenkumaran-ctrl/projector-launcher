# Projector Launcher

## Build the APK with GitHub (free)
1. Create a new **private** repository on github.com.
2. Unzip this project and upload everything inside the ProjectorLauncher folder,
   including the `.github` folder ("Add file > Upload files").
3. Open the **Actions** tab, wait for "Build APK" to finish.
4. Download `ProjectorLauncher-apk` from the run page and unzip it: `app-release.apk`.

Or open the folder in Android Studio and run `assembleRelease`.

## Install
Copy `app-release.apk` to a USB stick, open it with the projector's file manager
and allow installing unknown apps. Open it, press Home, and choose
Projector Launcher if asked. The stock launcher is not changed.

To go back: Settings > Apps > Projector Launcher > clear defaults, or uninstall it.

## Signing key
`app/launcher.jks` (password `launcher123`) signs the APK. Keep it, so future
versions install over this one. Keep the repository private.
