<p align="center">
  <img src="cleanyourtv/launcher/app/src/main/res/mipmap-xhdpi/ic_launcher.png" width="112" height="112" alt="Fluid Launcher Flow logo">
</p>

# Fluid Launcher

Fluid Launcher is a customizable Android home screen designed for big screens and remote controls. It supports
compatible devices running **Android 8.0 or later (API 26+)**, including Android TV, Google TV, Fire TV, and other
Android-based devices. Whether it can become your default home app depends on the device's firmware.

<p>
  <a href="https://github.com/Sirulex/Fluid-Launcher/releases/latest"><img src="docs/badges/get-it-on-github.png" height="80" alt="Get it on GitHub"></a>
  <a href="https://apps.obtainium.imranr.dev/redirect?r=obtainium://app/%7B%22id%22%3A%22com.sirulex.fluidlauncher%22%2C%22url%22%3A%22https%3A%2F%2Fgithub.com%2FSirulex%2FFluid-Launcher%22%2C%22author%22%3A%22Sirulex%22%2C%22name%22%3A%22Fluid%20Launcher%22%2C%22additionalSettings%22%3A%22%7B%5C%22apkFilterRegEx%5C%22%3A%5C%22%5EFluid-Launcher-(arm64-v8a%7Carmeabi-v7a)%5B.%5Dapk%24%5C%22%2C%5C%22autoApkFilterByArch%5C%22%3Atrue%2C%5C%22versionDetection%5C%22%3Afalse%2C%5C%22verifyLatestTag%5C%22%3Atrue%7D%22%7D"><img src="docs/badges/get-it-on-obtainium.png" height="80" alt="Get it on Obtainium"></a>
</p>

![Fluid Launcher Home with three Continue Watching cards, a blurred backdrop, and the app dock](docs/screenshots/launcher-home.png)

*Home shown on an Android TV emulator with sample apps and Continue Watching entries. [Artwork credits](cleanyourtv/themes/aerial/CREDITS.md)*

## Features

- **Dock and app grid.** Reorder apps, adjust the grid, or show just the dock on the first screen and scroll down for more apps.
- **Continue Watching on Home.** Apps that publish Android Watch Next entries can show individual titles above the dock, with links back to playback.
- **Poster backdrops.** Choose between the focused app's color glow and four strengths of poster blur.
- **Themes and module cards.** Customize the launcher with CleanYourTV themes and compatible add-ons.

## Install

1. Download the APK for your device from [GitHub Releases](https://github.com/Sirulex/Fluid-Launcher/releases). Choose `armeabi-v7a` for 32-bit ARM Android or `arm64-v8a` for 64-bit ARM Android. You can also use the standard source build below, including for devices with other processor architectures.
2. Sideload the APK.
3. If your device supports choosing a Home app, select **Fluid Launcher** in Android settings. The menu and available options vary by firmware.

The Obtainium button imports Fluid Launcher and its GitHub release settings so Obtainium can check for updates.

To enable Continue Watching, hold **Select** on the settings gear, choose **„Weiterschauen“ einblenden** (Show Continue Watching), and grant TV listings access. The shelf can show only entries that apps publish and the device shares. [Watch Next details](cleanyourtv/docs/watch-next.md)

## Build Fluid Launcher

Use JDK 17 and set `ANDROID_HOME` to an Android SDK with platform 34 and build-tools 34.0.0. Run this from the repository root.

```bash
cd cleanyourtv/launcher
./gradlew -PlauncherApplicationId=com.sirulex.fluidlauncher :app:testReleaseUnitTest :app:assembleRelease
```

The build writes `cleanyourtv/launcher/app/build/outputs/apk/release/app-release.apk` with package ID
`com.sirulex.fluidlauncher`.
To sideload with ADB, run `adb -s <device> install -r --user 0 <apk>`.

## Publishing releases

Pushing a new tag builds standalone APKs for **ARMv7** (`armeabi-v7a`, 32-bit) and
**ARMv8** (`arm64-v8a`, 64-bit). GitHub Releases publishes both APKs and their SHA-256 checksums
after the release checks pass. Both APKs use the tag as their Android version name with the leading
`v` removed from numeric tags. A tag of `v1.3.0` displays as `1.3.0` in Android.

Tags such as `v1.3.0-beta` or `v1.3.0-beta.2` publish as GitHub prereleases. Their
`Fluid-Launcher-Beta-*.apk` files install as **Fluid Launcher Beta** (`com.sirulex.fluidlauncher.beta`)
alongside the stable app. Android shows the full version suffix, for example `1.3.0-beta`.

Increase the app's `versionCode` in [app/build.gradle](cleanyourtv/launcher/app/build.gradle)
for each release intended to supersede the previous one.

## Credits

Fluid Launcher is based on [CleanYourTV](https://github.com/Gathin23/cleanyourtv).
[CleanYourTV guide](cleanyourtv/GUIDE.md) · [Upstream source revision](https://github.com/Gathin23/cleanyourtv/tree/b3ba652f81ef752d45ac93a950dd9256a09b3ada) · [Upstream license](cleanyourtv/LICENSE)
