# Fluid Launcher

This is a custom CleanYourTV build for Fire TV. Its Continue Watching shelf reads Android Watch Next cards, including Plezy's exact-item links. Artwork keeps its published aspect ratio, and the dock and shelf share the spring-animated focus outline. [CleanYourTV source](cleanyourtv/), [upstream revision](https://github.com/Gathin23/cleanyourtv/tree/b3ba652f81ef752d45ac93a950dd9256a09b3ada)

## Build CleanYourTV

Use JDK 17 and set `ANDROID_HOME` to an Android SDK with platform 34 and build-tools 34.0.0. Run this from the repository root.

```bash
cd cleanyourtv/launcher
./gradlew :app:testReleaseUnitTest :app:assembleRelease
```

The build writes `cleanyourtv/launcher/app/build/outputs/apk/release/app-release.apk`. To update an existing installation, sign with the same local build key and run `adb -s <device> install -r --user 0 <apk>`.

On CleanYourTV Home, hold **Select** on the Settings gear, choose **Show Continue Watching**, and grant TV listings access. [Watch Next behavior](cleanyourtv/docs/watch-next.md)
