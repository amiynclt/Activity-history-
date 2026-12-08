package com.amiynclt.activitylogger;

import android.app.Activity;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.TextView;

public final class MainActivity extends Activity {
    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(32, 48, 32, 32);
        root.setGravity(Gravity.TOP);

        TextView title = new TextView(this);
        title.setText("Instagram Activity Logger");
        title.setTextSize(24);

        TextView status = new TextView(this);
        status.setTextSize(16);
        status.setPadding(0, 24, 0, 0);
        status.setText("Project scaffold installed. Event collection is not active yet.\n\nThe next milestone is implementing and verifying Instagram-version-specific hooks before recording activity.");

        root.addView(title);
        root.addView(status);
        setContentView(root);
    }
}
