# TV Alarm (Fire TV prototype)

Wake up with Pluto TV already playing. A minimal Android TV app for Amazon Fire TV,
built with Kotlin + Jetpack Compose.

## Current milestone

**Milestone 1 only:** a single screen with one button, "Open Pluto TV". Pressing it
(with your Fire TV remote's center/select button) launches Pluto TV via an Android
Intent. If Pluto TV isn't installed, the screen shows a plain-language message instead
of crashing.

Alarm scheduling (time picker, on/off toggle, AlarmManager, BroadcastReceiver, fallback
alarm screen) is **not built yet** — that's the next milestone, after this one is
confirmed working on a real device.

## Project layout

- `app/src/main/java/com/podlingua/tvalarm/MainActivity.kt` — Compose UI (title, button,
  error message), plus a `TvButton` composable with a visible focus border for remote
  navigation.
- `app/src/main/java/com/podlingua/tvalarm/PlutoTv.kt` — the Pluto TV package name
  constant and the `launch()`/`isInstalled()` helpers.
- `app/src/main/AndroidManifest.xml` — TV `<uses-feature>` flags, the `LEANBACK_LAUNCHER`
  intent filter, and a `<queries>` entry required for Android 11+ package visibility.

## Before you build: open this in Android Studio

This project was written by hand in a sandboxed environment with no access to the
Android SDK or Google's Maven repository, so it has **not** been compiled yet. Open it
in Android Studio on your own machine first:

1. Android Studio → **File → Open** → select the `firetv` folder (this repo's root,
   the one containing `settings.gradle.kts`).
2. Let Gradle sync. This downloads the Android Gradle Plugin, AndroidX/Compose
   libraries, etc. from Google's Maven repo and Maven Central — it needs real internet
   access.
3. Fix any dependency-resolution errors first (see "If a dependency version is stale"
   below) before doing anything else.

### If a dependency version is stale

I picked reasonably current, real version numbers (AGP 8.5.2, Kotlin 2.0.21, Compose
BOM 2024.09.00, etc.) from memory, but I could not verify them against the live Maven
repo from this sandbox. If Gradle sync reports "could not resolve" for any dependency,
that specific version number is the only thing to fix — Android Studio's error message
will usually suggest the closest available version. Update the version string in
`build.gradle.kts` / `app/build.gradle.kts` and re-sync.

## Running on a real Fire TV

### 1. Turn on developer options and ADB debugging on the Fire TV

On the Fire TV itself: **Settings → My Fire TV → About**, click on the device name
(shown near the bottom) repeatedly until it says "You are now a developer." Then go
back to **My Fire TV → Developer Options** and turn on **ADB Debugging** and
**Apps from Unknown Sources**.

### 2. Find the Fire TV's IP address

Still on the Fire TV: **Settings → My Fire TV → About → Network**. Note the IP
address shown (e.g. `192.168.1.42`). Your computer and the Fire TV must be on the
same Wi-Fi/network.

### 3. Connect to it over ADB from your computer

```bash
adb connect 192.168.1.42:5555
```

This is how you talk to a Fire TV over ADB — Fire TV devices don't connect over USB
like a phone would, they use Wi-Fi/network ADB instead. Replace the IP with your
device's actual address. `5555` is ADB's default port.

### 4. Confirm the connection

```bash
adb devices
```

You should see your Fire TV's IP listed with `device` (not `unauthorized` — if it says
`unauthorized`, check the Fire TV's screen for an "Allow USB debugging?" prompt and
accept it).

### 5. Build and install the app

Easiest: in Android Studio, pick your connected Fire TV from the device dropdown and
click **Run**.

From the command line instead (after `adb connect`, from this project's root folder):

```bash
./gradlew installDebug
```

This compiles the app and installs the resulting APK directly onto the connected Fire
TV over the ADB connection you just made.

### 6. Confirm Pluto TV's real package name

I used `tv.pluto.android`, which is Pluto TV's known package name on both Google Play
and the Amazon Appstore — but confirm it on your actual device before testing, since
the task explicitly calls for checking rather than guessing:

```bash
adb shell pm list packages | grep -i pluto
```

This lists all installed packages and filters for anything with "pluto" in the name.
If the output differs from `package:tv.pluto.android`, update:
- `PACKAGE_NAME` in `PlutoTv.kt`
- the `<package android:name="...">` entry inside `<queries>` in `AndroidManifest.xml`

### 7. Launch the app and press the button

From the Fire TV home screen, find "TV Alarm" in the apps row and open it (or launch it
directly over ADB):

```bash
adb shell monkey -p com.podlingua.tvalarm -c android.intent.category.LAUNCHER 1
```

This tells the Fire TV to start our app's launcher activity, the same way pressing its
icon on the home screen would. Then use the remote's center/select button on "Open
Pluto TV".

### 8. If something goes wrong: check the logs

```bash
adb logcat | grep -i tvalarm
```

Streams the device's log output, filtered to lines mentioning "tvalarm" (matches our
package name and any of our own log lines). Leave this running in a terminal while you
test — crashes and stack traces will show up here.

### 9. Manually testing Pluto TV's launch Intent (optional sanity check)

To confirm Pluto TV itself launches correctly outside of our app (useful if our button
seems to do nothing):

```bash
adb shell monkey -p tv.pluto.android -c android.intent.category.LAUNCHER 1
```

If this doesn't bring up Pluto TV either, the issue is with Pluto TV / the package name,
not our app's code.

### 10. Installing an APK manually (optional)

If you build an APK separately (e.g. `app/build/outputs/apk/debug/app-debug.apk`) and
want to install it without Android Studio:

```bash
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

`-r` reinstalls over an existing install (keeps you from having to uninstall first
each time).

## What to check before calling Milestone 1 done

- App appears on the Fire TV home screen under "TV Alarm" with a visible (if plain)
  banner tile.
- Remote D-pad can move focus onto the "Open Pluto TV" button, and the button shows a
  clear white border + color change while focused.
- Pressing select/center on the button opens Pluto TV.
- If you uninstall Pluto TV first and try again, the app shows the fallback message
  instead of crashing.
