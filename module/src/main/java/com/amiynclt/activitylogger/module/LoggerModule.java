package com.amiynclt.activitylogger.module;

import android.app.Activity;
import android.app.Instrumentation;
import android.content.ContentValues;
import android.net.Uri;
import android.util.Log;

import java.lang.reflect.Method;

import io.github.libxposed.api.XposedModule;
import io.github.libxposed.api.XposedModuleInterface.PackageReadyParam;

/**
 * Version-independent lifecycle baseline.
 *
 * This deliberately records only that an Instagram Activity reached RESUMED.
 * It does not pretend to identify Reel/story/profile actions from obfuscated
 * Instagram internals. Those event-specific hooks need verified fingerprints
 * for the installed Instagram build.
 */
public final class LoggerModule extends XposedModule {
    private static final String TAG = "ActivityLogger";
    private static final String INSTAGRAM = "com.instagram.android";
    private static final Uri EVENTS = Uri.parse(
            "content://com.amiynclt.activitylogger.events/events");

    public LoggerModule() {
        super();
    }

    @Override
    public void onPackageReady(PackageReadyParam param) {
        if (!INSTAGRAM.equals(param.getPackageName())) {
            return;
        }

        try {
            Method resume = Instrumentation.class.getDeclaredMethod(
                    "callActivityOnResume", Activity.class);

            hook(resume).intercept(chain -> {
                Object result = chain.proceed();
                Object target = chain.getArgs().get(0);
                if (target instanceof Activity) {
                    recordActivity((Activity) target);
                }
                return result;
            });

            log(Log.INFO, TAG, "Installed Activity resume observer for Instagram");
        } catch (Throwable error) {
            log(Log.ERROR, TAG, "Could not install Activity resume observer", error);
        }
    }

    private void recordActivity(Activity activity) {
        try {
            ContentValues values = new ContentValues();
            values.put("event_type", "screen_opened");
            values.put("category", "navigation");
            values.put("label", activity.getClass().getName());
            values.put("source", "android_activity_lifecycle");
            values.put("timestamp", System.currentTimeMillis());
            activity.getContentResolver().insert(EVENTS, values);
        } catch (Throwable error) {
            Log.w(TAG, "Could not transfer activity event to Logger app", error);
        }
    }
}
