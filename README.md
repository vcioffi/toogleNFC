# NFC Toggle

A quick NFC switch for Google Pixel phones, which don't offer one in Quick Settings.

The app has no screens and no launcher icon: you use it only from Quick Settings and the home screen widget. It doesn't need root, just a permission you grant once from a PC.

## Feature status

| Feature | Status |
| --- | --- |
| Quick Settings tile that turns NFC on and off | Works on a Pixel 7 with Android 17 |
| Widget that turns NFC on and off with one tap | Implemented, not yet tested on a phone |
| Single notification when NFC is left on, with a "Turn off NFC" button | Implemented, not yet tested on a phone |

### Quick Settings tile

- The tile is active when NFC is on. It rereads the state every time you open Quick Settings.
- Tap it to turn NFC on or off.
- Without the ADB permission, tapping it opens NFC settings.

### Widget

- The icon is green when NFC is on and red when it's off.
- The background uses Material You colors, which follow your wallpaper and the light or dark theme.
- Tap the icon to turn NFC on or off.
- If the ADB permission is missing or gets revoked, tapping the icon opens NFC settings instead. After you grant it again, tap the refresh button to restore the switch.
- The button below the icon refreshes the state. An automatic check also refreshes it about every 15 minutes, so the color can lag behind if you change NFC elsewhere.

### Notification

If the automatic check finds NFC on, it notifies you once. The notification goes away when the app sees that NFC is off, and it doesn't come back if you dismiss it while NFC stays on.

Its "Turn off NFC" button works without opening the app or settings. Without the ADB permission, the button opens NFC settings. Notifications need their own permission, described below.

The interface is in English and Italian.

## Requirements

- Android 13 or later and a phone with NFC
- A PC with `adb` and a USB cable, for installation only
- To build: JDK 17 or later (build verified with JDK 21) and Android SDK 36

## Installation

### 1. Turn on USB debugging

1. Open Settings > About phone and tap "Build number" 7 times.
2. Open Settings > System > Developer options and turn on "USB debugging".
3. Connect the phone to the PC and accept the prompt on the screen.

`adb devices` should list the phone with the status `device`.

### 2. Build and install

Set the path to your Android SDK in `local.properties` (`sdk.dir=...`), then run:

```sh
./gradlew assembleDebug
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

### 3. Grant the permissions

To turn NFC on and off:

```sh
adb shell pm grant com.cioffi.nfctoggle android.permission.WRITE_SECURE_SETTINGS
```

To receive notifications (optional):

```sh
adb shell pm grant com.cioffi.nfctoggle android.permission.POST_NOTIFICATIONS
```

### 4. Add the switch

- **Tile:** fully expand Quick Settings, tap the pencil and drag "NFC" into the active tiles.
- **Widget:** touch and hold an empty spot on the home screen, choose "Widgets" and look for "NFC toggle".

You can now turn off USB debugging and unplug the phone.

## The ADB permission

Android doesn't let regular apps change the NFC state. Doing so requires `WRITE_SECURE_SETTINGS`, which can't be granted on the phone through an "Allow" prompt.

- **Persistence:** it should survive reboots and app updates. You need to grant it again if you uninstall the app.
- **Security:** the permission also allows changes to other system settings. This app uses it only for NFC.
- **Revoking it:**

  ```sh
  adb shell pm revoke com.cioffi.nfctoggle android.permission.WRITE_SECURE_SETTINGS
  ```

## Known limitations

- Since Android 16, the documentation reserves `NfcAdapter.enable()` and `disable()` for system apps and apps that manage the device. This app calls them anyway using the ADB permission, so whether it works may depend on the phone and Android version.
- In airplane mode, the system may refuse to turn NFC on.

## Troubleshooting

**Tapping the tile or widget opens settings.** The permission is missing or the system rejected the command. Check whether it's granted:

```sh
adb shell dumpsys package com.cioffi.nfctoggle | grep WRITE_SECURE_SETTINGS
```

If you see `granted=true`, check the logs for the reason right after a tap:

```sh
adb logcat -d -s NfcController
```

**Play Protect shows "Unsafe app blocked".** Play Protect warns about apps whose `targetSdk` is more than 2 versions behind the phone's Android version. Raise `targetSdk` in `app/build.gradle.kts` and rebuild, rather than turning Play Protect off.

**`INSTALL_FAILED_UPDATE_INCOMPATIBLE` during installation.** The phone has a version signed with a different key. Remove it with `adb uninstall com.cioffi.nfctoggle`, then repeat the installation and permission steps.

**`adb devices` doesn't list the phone.** Check that USB debugging is on, that you accepted the prompt on the screen and that the cable carries data.

## Code structure

Paths are relative to `app/src/main/java/com/cioffi/nfctoggle/`.

| File | Role |
| --- | --- |
| `nfc/NfcController.kt` | Reads and changes the NFC state |
| `nfc/NfcSync.kt` | Updates the widgets and clears the notification |
| `nfc/NfcOffReceiver.kt` | Notification's "Turn off NFC" button |
| `tile/NfcTileService.kt` | Quick Settings tile |
| `ToogleNFCWidget.kt`, `layout/NFCWidget.kt` | Widget (Jetpack Glance) |
| `glance/NfcWidgetActions.kt` | Widget taps: switch and refresh |
| `glance/ToogleWidgetReciver.kt` | Registers the widget and starts the periodic check |
| `CheckNFCWorker.kt` | Periodic check (WorkManager) |
| `utils/WorkeUtils.kt` | Notification |
