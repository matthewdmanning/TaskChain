# Updating an Android App via USB Debugging Without Erasing Data

Reference guide for installing updates over USB debugging (`adb`, Android Studio, or Gradle) while preserving app-private data on the target device.

## 1. Install in-place (never uninstall first)

- **Use `adb install -r`:** Reinstalls the APK over the existing package while preserving app-private storage (`files/`, databases, DataStore/SharedPreferences, and cache):

  ```bash
  adb install -r path/to/app-debug.apk
  ```

- **Common flags:**
  - `-t`: Allows installing APKs marked `testOnly="true"` (common for builds deployed via Android Studio's Run flow).
  - `-d`: Allows installing a lower `versionCode` on debuggable builds without wiping data (`adb install -r -d path/to/app-debug.apk`). Avoid downgrading across incompatible persisted storage schemas.
- **Via Android Studio or Gradle:** Clicking **Run** in Android Studio or running `./scripts/gradle.ps1 :app:installDebug` performs an in-place update automatically.
- **Avoid uninstalling or clearing:** `adb uninstall <package>` and **Clear storage** wipe all app-private data. Even `adb uninstall -k <package>` (or `pm uninstall -k`) keeps the data directory bound to the original signing certificate, so it still blocks installing an APK signed with a different key.

## 2. Keep package identity and signing key identical

- **Same `applicationId`:** Changing `applicationId` (or `applicationIdSuffix`) creates a separate app sandbox on the device with empty storage.
- **Same signing certificate:** The incoming APK must be signed with the exact same keystore and key alias as the currently installed version.
  - Switching between debug and release keys, or building from a different host machine with a different `~/.android/debug.keystore`, triggers `INSTALL_FAILED_UPDATE_INCOMPATIBLE` or `INSTALL_PARSE_FAILED_INCONSISTENT_CERTIFICATES`.
  - If you build and deploy updates from multiple machines to the same device, reuse the same `debug.keystore` across those machines.

## 3. Keep `versionCode` and persisted data forward-compatible

- **Monotonic `versionCode`:** Keep the new build's `versionCode` greater than or equal to the installed `versionCode` for normal updates.
- **Safe schema migrations:** Version persisted files/databases explicitly, use atomic writes (`AtomicFile` or DataStore), and avoid silently resetting or deleting records on parse or version errors.
- **Re-sync scheduled work after replacement:** Listen for `android.intent.action.MY_PACKAGE_REPLACED` to reconcile alarms, reminders, or background work after an in-place update (configured in `app/src/main/AndroidManifest.xml` via `ReminderRescheduleReceiver`).

## 4. Isolate instrumentation tests from valued data

- Never point instrumentation tests, `clearPackageData`, or `adb shell pm clear` at the package holding real user data (`com.taskchain`).
- Use a separate `applicationIdSuffix` for test builds. TaskChain isolates device tests in `app/build.gradle.kts` via the `deviceTest` build type (`com.taskchain.testapp`).

## 5. Snapshot app data off-device before risky updates

- **Do not rely on `adb backup`:** On Android 12+ (`targetSdk >= 31`), `adb backup` is restricted to debuggable builds and disabled when `android:allowBackup="false"` is set (as in `app/src/main/AndroidManifest.xml`).
- **Use `run-as` on debuggable builds:**
  1. Force-stop the app (`adb shell am force-stop <package>`) so files are not mid-write.
  2. Stream `files/` out over `adb exec-out` using binary-safe I/O:

     ```bash
     adb exec-out run-as <package> tar -cf - files > backup.tar
     ```

- **TaskChain snapshot script:** Follow `docs/on-device-data.md` and take a verified local snapshot with `scripts/backup-device-data.ps1` before operations on valued device data:

  ```powershell
  ./scripts/backup-device-data.ps1 -AdbPath '<SDK>/platform-tools/adb.exe' -DeviceSerial '<serial>'
  ```

## References

- [ADB documentation](https://developer.android.com/tools/adb)
- [Android 12 `adb backup` behavior changes (`RESTRICT_ADB_BACKUP`)](https://developer.android.com/about/versions/12/behavior-changes-12#adb-backup-restrictions)
- [On-device data lifecycle](on-device-data.md)
- [Physical-device testing](testing/device-testing.md)
- [Android SDK access](agents/android-sdk-access.md)
