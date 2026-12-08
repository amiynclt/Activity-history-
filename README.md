# Instagram Activity Logger

Two APKs are built:
- **Logger**: local event history viewer, event-type filter, and CSV export.
- **Module**: libxposed API 102 module scoped to `com.instagram.android`.

## Target Instagram build

The user-confirmed installed version is **457.0.0.55.73**. Instagram publishes multiple ABI/build variants under the same version name. The exact installed APK/Dex must be inspected before adding event-specific hooks. Version name alone is not a sufficient fingerprint.

## Implemented and verified in source

- The module observes Android `Instrumentation.callActivityOnResume(Activity)` and attempts to write a `screen_opened` diagnostic event.
- The Logger app stores events locally in SQLite.
- The Logger app can filter the currently supported `screen_opened` type and export the newest 500 queried records to CSV.
- The provider accepts inserts only from the Logger app UID or a UID that owns the Instagram package.
- No network transmission is implemented.

A successful Gradle build proves compilation only. It does not prove that LSPosed attached the hook or that Instagram events reached the database. Those require device-side testing.

## Not implemented

No event-specific hooks are claimed for Reels watched, feed posts viewed, profile visits, Stories viewed, likes/unlikes, comments, searches, follows/unfollows, saves, or shares. These require inspection of the exact installed APK and runtime verification. Opening a player is not proof of a completed view. Instagram does not expose a reliable list of people who visited the user's profile, so this module cannot reveal profile visitors.

## Supplying the exact installed DEX for analysis

On the rooted phone, run:

```sh
su -c 'pm path com.instagram.android'
```

The output lists the installed base and split APK paths. Copy the **base.apk** locally to shared storage (replace the path with the exact base.apk path printed above):

```sh
su -c 'cp "/data/app/REPLACE_WITH_INSTALLED_PATH/base.apk" /sdcard/Download/instagram-base.apk'
```

This is a local copy; it does not download Instagram again. Inspecting the base APK and any relevant split DEX files is necessary before writing version-specific hooks.

## Install/test

1. Install both debug APKs.
2. In LSPosed, enable the module and keep Instagram in scope.
3. Force-stop Instagram, reopen it, navigate normally, then open Logger.
4. Confirm that `screen_opened` records appear.
5. Use **Export CSV** to save the currently queried history.

Events are stored locally. Keep exported files private because they may reveal app usage.
