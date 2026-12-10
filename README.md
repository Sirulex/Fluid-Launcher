# Fluid Launcher

Fluid Launcher is a custom CleanYourTV build for Fire TV. Its Continue Watching shelf reads Android Watch Next cards, including Plezy's links to individual titles. The launcher uses German by default. [CleanYourTV guide](cleanyourtv/GUIDE.md) · [Upstream source revision](https://github.com/Gathin23/cleanyourtv/tree/b3ba652f81ef752d45ac93a950dd9256a09b3ada)

[Logo options](docs/branding/logo-options.md)

## Build Fluid Launcher

Use JDK 17 and set `ANDROID_HOME` to an Android SDK with platform 34 and build-tools 34.0.0. Run this from the repository root.

```bash
cd cleanyourtv/launcher
ANDROID_USER_HOME="$HOME/.local/share/fluid-launcher/android" \
  ./gradlew -PlauncherApplicationId=com.sirulex.fluidlauncher :app:testReleaseUnitTest :app:assembleRelease
```

The build writes `cleanyourtv/launcher/app/build/outputs/apk/release/app-release.apk`. The package
`com.sirulex.fluidlauncher` can be installed alongside CleanYourTV. Keep the signing key in the
same Android user directory for updates, then run `adb -s <device> install -r --user 0 <apk>`.

On the home screen, hold **Select** on the Settings gear, choose **„Weiterschauen“ einblenden** (Show Continue Watching), and grant TV listings access. Press **Down** from a card to focus the app closest to it in the dock. [Watch Next details](cleanyourtv/docs/watch-next.md)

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
