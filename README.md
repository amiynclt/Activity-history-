# Instagram Activity Logger

Two APKs are built:
- **Logger**: local event history viewer and SQLite-backed ContentProvider.
- **Module**: libxposed API 102 module scoped to Instagram.

## Implemented in this milestone

The module hooks Android's central `Instrumentation.callActivityOnResume(Activity)` lifecycle method and sends an append-only `screen_opened` event to the Logger app. The exported provider accepts writes only from the Logger app UID or a UID that owns the Instagram package. The Logger app displays the newest 500 records.

This baseline records Activity class names as navigation diagnostics. Instagram may use a single Activity for many screens, so these records are not guaranteed to correspond to individual screens.

## Not implemented yet

No event-specific hooks are claimed for Reels watched, feed posts viewed, profile visits, Stories viewed, likes/unlikes, comments, searches, follows/unfollows, saves, or shares. These require inspecting and verifying the exact installed Instagram APK version and identifying real call sites. A player opening is not proof of a completed view.

## Install/test

1. Install both debug APKs.
2. In LSPosed, enable the module and keep Instagram in scope.
3. Force-stop Instagram, reopen it, navigate normally, then open Logger.
4. Confirm that `screen_opened` records appear.

Events are stored locally. No network transmission is implemented.
