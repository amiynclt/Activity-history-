package com.amiynclt.activitylogger;

import android.content.ContentProvider;
import android.content.ContentValues;
import android.content.UriMatcher;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.net.Uri;
import android.os.Binder;
import android.os.Process;

public final class EventProvider extends ContentProvider {
    public static final String AUTHORITY = "com.amiynclt.activitylogger.events";
    public static final Uri EVENTS_URI = Uri.parse("content://" + AUTHORITY + "/events");
    private static final int EVENTS = 1;
    private static final UriMatcher MATCHER = new UriMatcher(UriMatcher.NO_MATCH);
    static { MATCHER.addURI(AUTHORITY, "events", EVENTS); }
    private Db db;

    @Override public boolean onCreate() { db = new Db(getContext()); return true; }

    private boolean callerAllowed() {
        int uid = Binder.getCallingUid();
        if (uid == Process.myUid()) return true;
        String[] packages = getContext().getPackageManager().getPackagesForUid(uid);
        if (packages == null) return false;
        for (String name : packages) if ("com.instagram.android".equals(name)) return true;
        return false;
    }
    private void enforceCaller() {
        if (!callerAllowed()) throw new SecurityException("Caller is not Instagram or Logger");
    }

    @Override public Uri insert(Uri uri, ContentValues values) {
        enforceCaller();
        if (MATCHER.match(uri) != EVENTS) throw new IllegalArgumentException("Unknown URI");
        if (values == null || values.getAsString("event_type") == null)
            throw new IllegalArgumentException("event_type is required");
        ContentValues safe = new ContentValues();
        safe.put("event_type", values.getAsString("event_type"));
        safe.put("category", values.getAsString("category"));
        safe.put("label", values.getAsString("label"));
        safe.put("source", values.getAsString("source"));
        Long time = values.getAsLong("timestamp");
        safe.put("timestamp", time == null ? System.currentTimeMillis() : time);
        long id = db.getWritableDatabase().insertOrThrow("events", null, safe);
        getContext().getContentResolver().notifyChange(EVENTS_URI, null);
        return Uri.withAppendedPath(EVENTS_URI, Long.toString(id));
    }

    @Override public Cursor query(Uri uri, String[] projection, String selection,
            String[] selectionArgs, String sortOrder) {
        enforceCaller();
        if (MATCHER.match(uri) != EVENTS) throw new IllegalArgumentException("Unknown URI");
        Cursor c = db.getReadableDatabase().query("events",
                projection == null ? new String[]{"_id","event_type","category","label","source","timestamp"} : projection,
                selection, selectionArgs, null, null,
                sortOrder == null ? "timestamp DESC" : sortOrder, "500");
        c.setNotificationUri(getContext().getContentResolver(), EVENTS_URI);
        return c;
    }
    @Override public int delete(Uri uri, String selection, String[] args) {
        enforceCaller(); throw new UnsupportedOperationException("Events are append-only");
    }
    @Override public int update(Uri uri, ContentValues values, String selection, String[] args) {
        enforceCaller(); throw new UnsupportedOperationException("Events are append-only");
    }
    @Override public String getType(Uri uri) {
        return "vnd.android.cursor.dir/vnd.com.amiynclt.activitylogger.event";
    }

    private static final class Db extends SQLiteOpenHelper {
        Db(android.content.Context context) { super(context, "activity-history.db", null, 1); }
        @Override public void onCreate(SQLiteDatabase db) {
            db.execSQL("CREATE TABLE events (_id INTEGER PRIMARY KEY AUTOINCREMENT, event_type TEXT NOT NULL, category TEXT, label TEXT, source TEXT, timestamp INTEGER NOT NULL)");
            db.execSQL("CREATE INDEX events_time_idx ON events(timestamp DESC)");
        }
        @Override public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) { }
    }
}
