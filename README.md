# Fluid Launcher

This repository contains two Android TV launcher builds customized for Fire TV.

| Source | Customization | Upstream revision |
| --- | --- | --- |
| [CleanYourTV](cleanyourtv/) | A Continue Watching shelf reads Android Watch Next cards, including Plezy's exact-item links. Artwork keeps its published aspect ratio, and the dock and shelf share the spring-animated focus outline. | [b3ba652](https://github.com/Gathin23/cleanyourtv/tree/b3ba652f81ef752d45ac93a950dd9256a09b3ada) |
| [Veil](veil/) | Adds Plezy under **Play shows with**. Plezy locates the movie in its connected libraries or uses its own watch history to choose the next episode of a show. | [f3108f7](https://github.com/trbrnt/Veil/tree/f3108f786c5648ae7378fc9c7628ea0c7b2b1ae0) |

## Build CleanYourTV and Veil

Use JDK 17 and set `ANDROID_HOME` to an Android SDK with platform 34 and build-tools 34.0.0. Run each block from the repository root. Each project includes its own Gradle wrapper.

```bash
cd cleanyourtv/launcher
./gradlew :app:testReleaseUnitTest :app:assembleRelease
```

To build Veil, copy the example to the ignored `keys.properties` file and enter your TMDB v3 key there for artwork. Veil embeds configured keys in the APK. [Veil build guide](veil/AGENT_INSTALL.md)

```bash
cd veil/source
cp -n keys.properties.example keys.properties
# Edit keys.properties to add your TMDB v3 key.
./gradlew :app:testReleaseUnitTest :app:assembleRelease
```

Each project writes `app/build/outputs/apk/release/app-release.apk` relative to the build directory above. To update an existing installation, sign with the same local build key and run `adb -s <device> install -r --user 0 <apk>`.

On CleanYourTV Home, hold **Select** on the Settings gear, choose **Show Continue Watching**, and grant TV listings access. [Watch Next behavior](cleanyourtv/docs/watch-next.md)

## Reproduce the other builds

Use the same JDK and Android SDK. These two launchers were built from the revisions below as supplied by their projects.

| Project | Build command from checkout root | APK path |
| --- | --- | --- |
| [OddOmens TVLauncher at 1170e89](https://github.com/OddOmens/TVLauncher/tree/1170e89054930bebba808063d850245ee7666a27) | `./gradlew :app:assembleRelease` | `app/build/outputs/apk/release/app-release.apk` |
| [CleanYourTV UI at 4b03dad](https://github.com/matheus-caldeira/cleanyourtv-ui/tree/4b03dadd9ac33746d79d568877780a9cb2a64c4e) | `RELEASE=1 bash launcher-ui/build.sh` | `launcher-ui/CleanYourTV-UI.apk` |
