package com.amiynclt.activitylogger;

import android.app.Activity;
import android.database.Cursor;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import java.text.DateFormat;
import java.util.Date;

public final class MainActivity extends Activity {
    private LinearLayout list;
    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        ScrollView scroll = new ScrollView(this);
        list = new LinearLayout(this);
        list.setOrientation(LinearLayout.VERTICAL);
        list.setPadding(28, 36, 28, 28);
        scroll.addView(list);
        setContentView(scroll);
        render();
    }
    @Override protected void onResume() {
        super.onResume();
        if (list != null) render();
    }
    private void render() {
        list.removeAllViews();
        addText("Instagram Activity Logger", 25, true);
        addText("Recorded navigation events", 15, false);
        addText("This build records Activity screen openings only. It does not yet identify specific Reels, Stories, likes, comments, follows or searches.", 14, false);
        Cursor cursor = null;
        int count = 0;
        try {
            cursor = getContentResolver().query(EventProvider.EVENTS_URI, null, null, null, "timestamp DESC");
            if (cursor != null) while (cursor.moveToNext()) {
                count++;
                String type = cursor.getString(cursor.getColumnIndexOrThrow("event_type"));
                String label = cursor.getString(cursor.getColumnIndexOrThrow("label"));
                long time = cursor.getLong(cursor.getColumnIndexOrThrow("timestamp"));
                addText(DateFormat.getDateTimeInstance().format(new Date(time)) + "\n" + type + "\n" + (label == null ? "" : label), 14, false);
            }
        } catch (Exception error) {
            addText("Could not read event history: " + error.getMessage(), 14, false);
        } finally { if (cursor != null) cursor.close(); }
        if (count == 0) addText("No events recorded yet. Enable the module in LSPosed, keep Instagram in scope, force-stop Instagram and reopen it.", 14, false);
    }
    private void addText(String text, float size, boolean bold) {
        TextView view = new TextView(this);
        view.setText(text);
        view.setTextSize(size);
        view.setPadding(0, 12, 0, 12);
        if (bold) view.setGravity(Gravity.START);
        list.addView(view);
    }
}
