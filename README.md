<p align="center">
  <img src="cleanyourtv/launcher/app/src/main/res/mipmap-xhdpi/ic_launcher.png" width="112" height="112" alt="Fluid Launcher Flow logo">
</p>

# Fluid Launcher

Fluid Launcher is a customizable Android home screen designed for big screens and remote controls. It supports
compatible devices running **Android 8.0 or later (API 26+)**, including Android TV, Google TV, Fire TV, and other
Android-based devices. Whether it can become your default home app depends on the device's firmware.

[GitHub Releases](https://github.com/Sirulex/Fluid-Launcher/releases) · [CleanYourTV guide](cleanyourtv/GUIDE.md)

![Fluid Launcher Home with three Continue Watching cards, a blurred backdrop, and the app dock](docs/screenshots/launcher-home.png)

*Home shown on an Android TV emulator with sample apps and Continue Watching entries. [Artwork credits](cleanyourtv/themes/aerial/CREDITS.md)*

## Features

- **Dock and app grid.** Reorder apps, adjust the grid, or show just the dock on the first screen and scroll down for more apps.
- **Continue Watching on Home.** Apps that publish Android Watch Next entries can show individual titles above the dock, with links back to playback.
- **Poster backdrops.** Choose between the focused app's color glow and four strengths of poster blur.
- **Themes and module cards.** Customize the launcher with CleanYourTV themes and compatible add-ons.

## Install

1. Download the APK for your device from [GitHub Releases](https://github.com/Sirulex/Fluid-Launcher/releases). Choose `armeabi-v7a` for 32-bit ARM Android or `arm64-v8a` for 64-bit ARM Android. You can also use the standard source build below, including for devices with other processor architectures.
2. Sideload the APK. For an existing installation, use a build signed with the same key.
3. If your device supports choosing a Home app, select **Fluid Launcher** in Android settings. The menu and available options vary by firmware.

To enable Continue Watching, hold **Select** on the settings gear, choose **„Weiterschauen“ einblenden** (Show Continue Watching), and grant TV listings access. The shelf can show only entries that apps publish and the device shares. [Watch Next details](cleanyourtv/docs/watch-next.md)

## Build Fluid Launcher

Use JDK 17 and set `ANDROID_HOME` to an Android SDK with platform 34 and build-tools 34.0.0. Run this from the repository root.

```bash
cd cleanyourtv/launcher
ANDROID_USER_HOME="$HOME/.local/share/fluid-launcher/android" \
  ./gradlew -PlauncherApplicationId=com.sirulex.fluidlauncher :app:testReleaseUnitTest :app:assembleRelease
```

The build writes `cleanyourtv/launcher/app/build/outputs/apk/release/app-release.apk` with package ID
`com.sirulex.fluidlauncher`. Keep the signing key in the same Android user directory for updates.
To sideload with ADB, run `adb -s <device> install -r --user 0 <apk>`.

## Publishing releases

Pushing a new tag builds and signs standalone APKs for **ARMv7** (`armeabi-v7a`, 32-bit) and
**ARMv8** (`arm64-v8a`, 64-bit). Both APKs and their SHA-256 checksums are published in GitHub Releases
after the unit tests, lint, and APK signature checks pass.

Add these repository secrets under **Settings → Secrets and variables → Actions** before pushing a tag.

| Secret | Value |
| --- | --- |
| `ANDROID_KEYSTORE_BASE64` | Base64-encoded release keystore file |
| `ANDROID_KEYSTORE_PASSWORD` | Keystore password |
| `ANDROID_KEY_ALIAS` | Alias of the release key in the keystore |
| `ANDROID_KEY_PASSWORD` | Release key password. Use the keystore password again if both passwords are the same. |

Keep the same release key for future updates. Android requires the signing key to match for an in-place update
of an installed build. Increase the app's `versionCode` in [app/build.gradle](cleanyourtv/launcher/app/build.gradle)
for each release intended to supersede the previous one.

## Credits

Fluid Launcher is based on [CleanYourTV](https://github.com/Gathin23/cleanyourtv).
[Upstream source revision](https://github.com/Gathin23/cleanyourtv/tree/b3ba652f81ef752d45ac93a950dd9256a09b3ada) · [Upstream license](cleanyourtv/LICENSE)
