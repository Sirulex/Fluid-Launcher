# The launcher

[Back to the CleanYourTV guide](../GUIDE.md#the-launcher)

A small native home screen for Android TV: **about 575 KB**, plain Java, built for TVs with 1 GB of RAM.
No blur, no video, no network permission, no background services. This page has the details the
README leaves out: settings, languages, remote keys and building it yourself. Every key a theme can
set is in [`themes/README.md`](../themes/README.md#keys), and the opt-in switches with their
screenshots are in [`docs/switches.md`](switches.md).

## Which TVs

The **TV** needs Android 8.0 (API 26) or newer: `minSdk` is a compile-time floor in
[`launcher/app/build.gradle`](../launcher/app/build.gradle), and the install script asks the TV for
`ro.build.version.sdk` before it builds, so an older set is told both numbers instead of failing at
`pm install` (see [Troubleshooting](TROUBLESHOOTING.md) for what is left on such a set).

## Build it yourself

It needs JDK 17 and Android SDK platform 34. On macOS: `brew install openjdk@17 android-commandlinetools`
and `sdkmanager "platforms;android-34" "build-tools;34.0.0"`. On Linux the install script finds
`~/Android/Sdk` and the `java` on your PATH.

The build reads one project property, `launcherApplicationId`
([`launcher/app/build.gradle`](../launcher/app/build.gradle)), and answers `com.gathin.tvhome` when it is
not passed. It exists because some firmware only accepts a package name it allowlists as Home, so those
sets are built under another id - `com.ts.launcher` on China-market Xiaomi, `com.coocaa.cleanhome` on a
Coocaa. `launcher/build-and-install.sh` builds and installs the default id, and takes another one itself:
`LAUNCHER_APPLICATION_ID=com.ts.launcher launcher/build-and-install.sh` (the PowerShell twin's
`-LauncherApplicationId`) builds the APK under it and addresses it in the steps after - the start check,
the Home handover, the accessibility grants - instead of the default. It is opt-in with no detection: the
allowlist is a property of the installed launcher, so nothing tells a China set from a global one
beforehand. The classes do not follow the id, so the component reads
`com.ts.launcher/com.gathin.tvhome.MainActivity`, and the scripts spell the class out when the two names
differ. Building outside the script still works: `./gradlew assembleRelease -PlauncherApplicationId=<id>`
leaves the APK in `launcher/app/build/outputs/apk/release/app-release.apk`. The
[device notes](devices/) and [Troubleshooting](TROUBLESHOOTING.md) name the id each such set wants.

## Configure

[`config.xml`](../launcher/app/src/main/res/values/config.xml) sets:

- the dock order, hidden apps and the Live TV package;
- columns (tiles shrink from 5 up) and rows under the dock;
- an optional VPN app for the network pill;
- `reduced_motion`, for TVs whose GPU cannot keep up.

Themes set the same keys plus a background colour and a wallpaper.

## Launcher settings and the default home

Click **Settings** for the TV's own settings. Hold OK on it for its menu:

- **Launcher settings**. With `launcher_settings_button` a click opens those instead, and the menu
  leaves the row out.
- **Module cards**, with `module_cards`.
- **Show Continue Watching** or **Hide Continue Watching** controls the [Watch Next shelf](watch-next.md).
- **Hidden apps** restores app tiles you removed from Home.
- **Reorder apps** lets you move apps within, into or out of the dock. Press OK to pick up an app,
  use the arrows to move it, and press OK or Back to place it. Press Back again to save and finish.
- **Restart…** while `HomeKeyService` runs, which opens the system power menu (a launcher may not
  restart the TV itself).

**The tile menu.** With `tile_menu` (on by default since 3.3), holding OK on a tile or pressing the
remote's Menu key opens **App info** first when the firmware provides it, followed by **Move** and
**Remove from Home**.
**Move** starts reordering with the selected app already picked up. An empty dock place has no menu.

The launcher's own page has these rows, top to bottom:

- **Reorder apps**, only with `launcher_settings_button`, the same as the menu's.
- **Language** offers **System language**, **Deutsch**, and **English**. The choice applies to Fluid Launcher.
- **Apps per row** offers 4, 5, 6 or 7, with 5 by default.
- **Rows below dock** offers **Only dock** or **0 to 3** rows. **Only dock** keeps the next row
  offscreen until you press Down. The default **0** leaves a peek at that row.
- **Dock band opacity** offers 100%, 70%, 50% or 30%, with 50% by default, when the dock is its own row
  (`dock_row`, on by default).
- **Show mobile apps** adds apps without a TV launcher entry to Home by default. Apps without a TV banner
  get a landscape tile based on their icon. Turn the switch off to keep TV apps and shortcuts added manually.
- **Continue Watching layout** offers **Cards**, the default, and **Featured**, which shows the selected
  title's artwork and details side by side. Use Left and Right to browse titles in either layout.
- **Continue Watching background blur** ranges from **Off** to **Strong**, with **Light** by default.
- **Always show blurred background** keeps the last selected Continue Watching artwork behind the app grid
  when background blur is on. The switch is off by default. The dock restores that artwork either way.
- **Clock**: **System** follows the TV's 12- or 24-hour setting; **12-hour** or **24-hour** sets the launcher's
  clocks (Home and the clock screensaver) to that, whatever the TV uses (`clock_format` in a theme).
- **Wallpaper**: one picture from the theme's collection (or its `wallpaper.jpg`), **None**, or **Theme
  default**. A pick holds that picture and stops the rotation until you choose Theme default, press
  Follow theme, or push the theme again.
- **Inputs** shows or hides the Sources button on Home, labelled **Quellen** in German. It is on by default.
- **Animations** and **Advanced effects** are on by default. Advanced effects add tile lift, icon zoom
  and smooth ambient-colour transitions when animations are on and may use more memory.
- **Open on start**, only with `open_on_start_choice`: Off, or an app that opens instead of Home the first
  time Home comes up after the TV starts. Once per boot, so Home and Back still reach the launcher.
- **Follow theme (reset on-TV choices)** restores the current theme's settings. Pushing or resetting a theme
  also clears overrides for theme settings.
- **Choose default home** opens Android's home picker, and **TV system settings** the TV's own settings
  page.

**Change the default home:** Launcher settings and the optional Default-home tile
(`show_home_settings_shortcut`) open Android's home picker. Choose the original launcher to return to
the TV's home screen, or Fluid Launcher to use this launcher. If the install script disabled the original
launcher, run the [restore script](../GUIDE.md#restoring-your-tv) first. Some TVs provide no
home picker.

## Languages

With **System language**, Fluid Launcher follows the TV's language for English and German. Other system
languages use English. Choose **Deutsch** or **English** in Launcher Settings to set the language manually.
[Example on a TV set to Vietnamese](https://raw.githubusercontent.com/Sirulex/Fluid-Launcher/ff40401c3b0cb8d83dfc96e2a7bbd567dafe5842/cleanyourtv/docs/switches/locale.jpg)

The source also retains CleanYourTV translations for Danish, Spanish, Latin American Spanish, Catalan, French, Russian, Serbian (Latin), Polish, Czech, Italian, Portuguese,
Turkish, Arabic, Hebrew, Simplified Chinese, Traditional Chinese (Taiwan), Thai, Finnish, Vietnamese,
Bangla, Indonesian, Norwegian Bokmål, Swedish, Dutch, Uzbek (Latin), Ukrainian, Korean, Asturian and Hungarian.

The Hebrew resources mirror the layout.

- menu buttons on the left, date and clock on the right with the greeting above;
- dock and app rows starting on the right, with matching remote navigation;
- the input selector's icons and labels on the right;
- dates with the month prefix ב (for example, 19 באוקטובר).

| ![Hebrew Home: the buttons on the left, the greeting, clock and date on the right](https://raw.githubusercontent.com/Sirulex/Fluid-Launcher/ff40401c3b0cb8d83dfc96e2a7bbd567dafe5842/cleanyourtv/docs/hebrew-home.png) | ![Dock and grid: both rows start on the right](https://raw.githubusercontent.com/Sirulex/Fluid-Launcher/ff40401c3b0cb8d83dfc96e2a7bbd567dafe5842/cleanyourtv/docs/hebrew-apps.png) |
|---|---|
| ![The Inputs menu: source names and icons on the right, what is not connected on the left](https://raw.githubusercontent.com/Sirulex/Fluid-Launcher/ff40401c3b0cb8d83dfc96e2a7bbd567dafe5842/cleanyourtv/docs/hebrew-inputs.png) | ![The Clock screensaver, the date under the time, right of centre](https://raw.githubusercontent.com/Sirulex/Fluid-Launcher/ff40401c3b0cb8d83dfc96e2a7bbd567dafe5842/cleanyourtv/docs/hebrew-screensaver.png) |

The Clock screensaver right-aligns its date and time. Russian covers every screen, including race
weekends, festival greetings and the Shamsi date. Other languages keep their original layouts.

## Module cards

Any TV app can declare its own tile (label, caption, glow). The launcher asks you once per app, keeps it
hidden by default, and remembers the answer for that app's signing key and card name. Hold OK on Settings
and choose Module cards to change your mind. How to make one: [`docs/modules.md`](modules.md); the
contract: [`docs/specs/card.md`](specs/card.md). Ready-made ones are in [`addons/`](../addons/), and
[cleanyour.tv/addons](https://cleanyour.tv/addons) shows the themes, switches and add-ons together.

## Clock screensaver

Pick "Clock" in the TV's screensaver settings, or over ADB:

```bash
tools/tv.py 'settings put secure screensaver_components com.gathin.tvhome/.ClockDream; settings put secure screensaver_enabled 1'
```

## Remote keys

- An optional accessibility service keeps the remote's **Input** button working on Google TV
  (`INPUT_KEY_SERVICE=1` at install).
- It can bring back other buttons only the stock launcher answered, such as the **YouTube** button
  (`app_keys` and `input_key_keycodes`, in config.xml or a theme; `HOME_KEY_SERVICE=1` reads `app_keys` too).
- A `hold:` prefix on an `app_keys` entry gives that button a second app: a normal press opens the
  unprefixed app, holding for half a second opens the hold one (by keycode or `hold:scan:...`). An entry can
  name an activity (`package/.Activity`), such as an add-on's quick bar, instead of the app's launcher entry.
  A `front:` prefix sets what a tap opens while that button's own app is already in front. It needs
  `HomeKeyService` bound (`HOME_KEY_SERVICE=1`); `InputKeyService` follows it then.
- In place of an app, an `app_keys` entry can name an action: `back`, `home`, `recents`, `mute`, `sleep`
  (standby, Android 9 and later), `screensaver`, `settings`, `wifi`, `library` (Home with the App library
  open, for a remote's Apps button; needs `app_library`) or `ignore` (the button does nothing), so a spare
  colour button can mute the TV or, held, put it in standby. `action:<intent action>` starts that intent
  action, for a vendor screen that closes itself unless opened by it, such as TCL's picture panel
  (`action:android.settings.DISPLAY_SETTINGS`).
- `HOME_KEY_SERVICE=1` also fixes sticks whose Home key sends ALL_APPS, and opens Settings from the remote's
  **gear** button, even one Android does not map (scancodes or keycodes in config.xml).
- With `settings_key_panel` the gear opens a [small quick settings panel](quick-settings-panel.jpg)
  over Home or any app: TV settings, Display, Network, Apps and Launcher settings.

The full `app_keys` format is in the [`themes/README.md` keys table](../themes/README.md#keys).

## Navigation and artwork

Up and Down move one row. The top buttons never fall through to tiles, and Down from them returns to the
dock tile you came from. The last focused app is remembered, and installing or removing an app refreshes
the tiles while Home is open. App banners load at xhdpi or better, so low-density TV UIs do not downsample
them before the focus zoom.
