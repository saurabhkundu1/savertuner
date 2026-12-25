# SaverTuner

Extension to the built-in Android Battery Saver.

[<img src="https://fdroid.gitlab.io/artwork/badge/get-it-on.png" alt="Get it on F-Droid" height="72" />](https://f-droid.org/packages/s1m.savertuner/)

> **Upstream credit:** This repository (`saurabhkundu1/savertuner`) is a personal maintenance fork of **[SaverTuner](https://codeberg.org/s1m/savertuner)** by **`s1m`**, built on top of **[Buoy](https://github.com/tytydraco/Buoy)** by **`tytydraco`**. If you want the official signed builds, install SaverTuner from [F-Droid](https://f-droid.org/packages/s1m.savertuner/) or [Codeberg Releases](https://codeberg.org/s1m/savertuner/releases).

## Description

Android's built-in Battery Saver has far more configuration options under the hood than the stock settings screen exposes. SaverTuner lets you adjust those parameters directly and switch between profiles, whether you want light daily savings with minimal disruption or an aggressive preset when your battery is running low.

SaverTuner is based on [Buoy](https://github.com/tytydraco/Buoy) and extends it with Android 12+ constant support, profile save and restore, and improved Quick Settings tiles. Official upstream APKs are available on [Codeberg Releases](https://codeberg.org/s1m/savertuner/releases) and [F-Droid](https://f-droid.org/packages/s1m.savertuner/).

## About This Fork (`saurabhkundu1/savertuner`)

This fork tracks upstream SaverTuner (`v1.1.6`, `s1m.savertuner`) and stays deliberately small, adding no new dependencies or permissions. It currently carries one set of stability fixes:

- **Hardened `BatterySaverConstantsConfig.import()`:** Uses strict boolean and numeric parsing (`toBooleanStrictOrNull`, safe non-negative integer parsing), clamps finite brightness factors to `0f..1f`, skips blank or malformed entries, and preserves unrecognized keys (such as newer Android 15/16 constants) across `import()` and `toString()` round-trips.
- **Fixed `PermissionActivity` user ID:** Passes `Process.myUid()` instead of `this.taskId` when building the `--user` value in the ADB grant instructions.
- **Deferred preference screen loading:** `MainActivity` waits until `WRITE_SECURE_SETTINGS` is granted before committing `MainPreferenceFragment`, then loads it automatically when returning in `onResume()`.
- **Permission and Quick Settings tile guards:** Catches `SecurityException` around system writes in `MainPreferenceFragment` and `ProfileTileService`, checks `qsTile` for null before updating, and sets the tile to `Tile.STATE_UNAVAILABLE` when permission is missing.
- **Apply-before-persist profile updates:** `ProfileManager` applies settings to `Settings.Global` before writing `CURRENT_PROFILE` to `SharedPreferences`, preventing saved state from drifting out of sync on failed writes.
- **Guarded preference refreshes:** Uses an `isRefreshing` guard in `MainPreferenceFragment` so `refreshSettings()` does not trigger redundant `applySettings()` writes.

## Features

SaverTuner writes to Android's hidden `battery_saver_constants` system setting to control what Battery Saver restricts when turned on. Configurable options include:

1. Advertising to other apps that Battery Saver is enabled
2. Enabling Android Data Saver on metered Wi-Fi or mobile data connections
3. Enabling the built-in dark theme
4. Disabling launch boost for app startups
5. Disabling vibration
6. Disabling window and activity animations
7. Disabling SoundTrigger HAL access for apps
8. Deferring full device backups
9. Deferring app key-value setting backups
10. Enabling the built-in firewall
11. Restricting app location / GPS access
12. Lowering maximum display brightness
13. Forcing all apps into app standby
14. Forcing all apps to stop background data checks
15. Disabling optional sensors
16. Disabling Always-On Display (AOD)
17. Putting the device into Quick Doze as soon as the screen turns off

## Sticky Low Power

SaverTuner also lets you configure Android's "sticky" low power mode. Normally, plugging in and unplugging your phone turns Battery Saver off. With sticky low power enabled, Battery Saver automatically turns back on after you unplug the charger (unless the automatic disable battery level has been reached).

## Disclaimers

- SaverTuner requires the `WRITE_SECURE_SETTINGS` permission, which can be granted using **either** a PC with ADB **or** root. **Root is not required.**
- Android 8.0+ is supported, with additional options available on Android 10+ and Android 12+.
- Grant the permission via ADB:

  ```sh
  adb shell pm grant s1m.savertuner android.permission.WRITE_SECURE_SETTINGS
  ```

- **Warning before uninstalling:** Uninstalling SaverTuner will not revert your custom Battery Saver settings back to stock. Before you uninstall the app, open SaverTuner and apply the Default profile so Android's system defaults are restored cleanly.

## Acknowledgements & Gratitude

All real credit for SaverTuner belongs to the people who built it and kept it working across Android releases:

- **[`s1m`](https://codeberg.org/s1m/savertuner):** Thank you for creating and maintaining SaverTuner. Bringing Android 12+ constant support, profile saving and restoring, Quick Settings tiles, and dependable F-Droid releases turned built-in Battery Saver tuning into a tool people can rely on every day.
- **[`tytydraco`](https://github.com/tytydraco/Buoy):** Thank you for building Buoy in the first place. SaverTuner would not exist without that original codebase and the work to expose Android's native Battery Saver controls without requiring root.
- **Contributors, translators, issue reporters, and F-Droid packagers:** Thank you to everyone who has tested SaverTuner and Buoy on different devices, tracked down OS regressions, translated strings, and kept reproducible F-Droid builds running.

## License

SaverTuner is licensed under the **BSD 2-Clause "Simplified" License** (`BSD-2-Clause`).

- Copyright (c) 2021-2022 `tytydraco`
- Copyright (c) 2023-2024 `s1m`

See [LICENSE](LICENSE) for the full text.
