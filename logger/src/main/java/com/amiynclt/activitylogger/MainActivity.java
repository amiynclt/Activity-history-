package com.amiynclt.activitylogger;

import android.app.Activity;
import android.content.Intent;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.text.DateFormat;
import java.util.Date;

public final class MainActivity extends Activity {
    private static final int CREATE_EXPORT = 41;
    private LinearLayout list;
    private Spinner filter;
    private String pendingCsv;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        ScrollView scroll = new ScrollView(this);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(24, 28, 24, 24);
        scroll.addView(root);
        setContentView(scroll);

        TextView heading = new TextView(this);
        heading.setText("Instagram Activity Logger");
        heading.setTextSize(25);
        heading.setPadding(0, 0, 0, 12);
        root.addView(heading);

        TextView note = new TextView(this);
        note.setText("Local-only activity history. Current module milestone records Android Activity resume diagnostics; it does not yet identify individual Instagram actions.");
        note.setTextSize(14);
        root.addView(note);

        filter = new Spinner(this);
        String[] choices = {"All event types", "screen_opened"};
        filter.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, choices));
        root.addView(filter);

        Button refresh = new Button(this);
        refresh.setText("Refresh history");
        refresh.setOnClickListener(v -> render());
        root.addView(refresh);

        Button export = new Button(this);
        export.setText("Export CSV");
        export.setOnClickListener(v -> beginExport());
        root.addView(export);

        list = new LinearLayout(this);
        list.setOrientation(LinearLayout.VERTICAL);
        root.addView(list);
        render();
    }

    @Override protected void onResume() {
        super.onResume();
        if (list != null) render();
    }

    private String selectedType() {
        return filter != null && filter.getSelectedItemPosition() == 1 ? "screen_opened" : null;
    }

    private Cursor queryEvents() {
        String type = selectedType();
        return getContentResolver().query(EventProvider.EVENTS_URI, null,
                type == null ? null : "event_type=?",
                type == null ? null : new String[]{type}, "timestamp DESC");
    }

    private void render() {
        if (list == null) return;
        list.removeAllViews();
        int count = 0;
        Cursor cursor = null;
        try {
            cursor = queryEvents();
            if (cursor != null) while (cursor.moveToNext()) {
                count++;
                String type = cursor.getString(cursor.getColumnIndexOrThrow("event_type"));
                String category = cursor.getString(cursor.getColumnIndexOrThrow("category"));
                String label = cursor.getString(cursor.getColumnIndexOrThrow("label"));
                String source = cursor.getString(cursor.getColumnIndexOrThrow("source"));
                long time = cursor.getLong(cursor.getColumnIndexOrThrow("timestamp"));
                TextView item = new TextView(this);
                item.setText(DateFormat.getDateTimeInstance().format(new Date(time))
                        + "\\n" + type + (category == null ? "" : " · " + category)
                        + "\\n" + (label == null ? "" : label)
                        + (source == null ? "" : "\\nSource: " + source));
                item.setTextSize(14);
                item.setPadding(0, 14, 0, 14);
                list.addView(item);
                View divider = new View(this);
                divider.setBackgroundColor(0x22000000);
                divider.setLayoutParams(new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT, 1));
                list.addView(divider);
            }
        } catch (Exception error) {
            addMessage("Could not read event history: " + error.getMessage());
        } finally {
            if (cursor != null) cursor.close();
        }
        if (count == 0) addMessage("No matching events. Enable the module in LSPosed, include Instagram in its scope, force-stop Instagram and reopen it.");
        else addMessage(count + " event(s) shown. The database query is limited to the newest 500 records.");
    }

    private void addMessage(String message) {
        TextView view = new TextView(this);
        view.setText(message);
        view.setTextSize(14);
        view.setPadding(0, 16, 0, 16);
        list.addView(view);
    }

    private void beginExport() {
        StringBuilder csv = new StringBuilder("id,event_type,category,label,source,timestamp_iso,timestamp_ms\\n");
        Cursor cursor = null;
        try {
            cursor = queryEvents();
            if (cursor != null) while (cursor.moveToNext()) {
                long id = cursor.getLong(cursor.getColumnIndexOrThrow("_id"));
                String type = cursor.getString(cursor.getColumnIndexOrThrow("event_type"));
                String category = cursor.getString(cursor.getColumnIndexOrThrow("category"));
                String label = cursor.getString(cursor.getColumnIndexOrThrow("label"));
                String source = cursor.getString(cursor.getColumnIndexOrThrow("source"));
                long time = cursor.getLong(cursor.getColumnIndexOrThrow("timestamp"));
                csv.append(id).append(',').append(quote(type)).append(',').append(quote(category))
                        .append(',').append(quote(label)).append(',').append(quote(source)).append(',')
                        .append(quote(DateFormat.getDateTimeInstance().format(new Date(time))))
                        .append(',').append(time).append('\\n');
            }
        } catch (Exception error) {
            Toast.makeText(this, "Export preparation failed: " + error.getMessage(), Toast.LENGTH_LONG).show();
            return;
        } finally {
            if (cursor != null) cursor.close();
        }
        pendingCsv = csv.toString();
        Intent intent = new Intent(Intent.ACTION_CREATE_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("text/csv");
        intent.putExtra(Intent.EXTRA_TITLE, "instagram-activity-history.csv");
        startActivityForResult(intent, CREATE_EXPORT);
    }

    private static String quote(String value) {
        if (value == null) return "";
        return "\\"" + value.replace("\\"", "\\"\\"") + "\\"";
    }

    @Override protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode != CREATE_EXPORT || resultCode != RESULT_OK || data == null || data.getData() == null) return;
        try (OutputStream out = getContentResolver().openOutputStream(data.getData())) {
            if (out == null) throw new IllegalStateException("Could not open destination");
            out.write(pendingCsv.getBytes(StandardCharsets.UTF_8));
            Toast.makeText(this, "CSV export saved", Toast.LENGTH_LONG).show();
        } catch (Exception error) {
            Toast.makeText(this, "Export failed: " + error.getMessage(), Toast.LENGTH_LONG).show();
        }
    }
}
