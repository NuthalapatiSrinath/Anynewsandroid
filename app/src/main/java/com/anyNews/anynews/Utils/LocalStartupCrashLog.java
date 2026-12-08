package com.anyNews.anynews.Utils;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.widget.Toast;

import androidx.annotation.Nullable;

import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * Writes uncaught startup crashes to app-private storage so field devices without ADB
 * can surface the stack on the next launch (Toast with file path).
 */
public final class LocalStartupCrashLog {

    private static final String TAG = "LocalStartupCrashLog";
    public static final String FILE_NAME = "last_startup_crash.txt";

    @Nullable
    private static volatile Context appContext;

    private LocalStartupCrashLog() {
    }

    static {
        final Thread.UncaughtExceptionHandler previous = Thread.getDefaultUncaughtExceptionHandler();
        Thread.setDefaultUncaughtExceptionHandler((thread, throwable) -> {
            try {
                persistCrash(appContext, throwable);
            } catch (Throwable ignored) {
            }
            if (previous != null) {
                previous.uncaughtException(thread, throwable);
            }
        });
    }

    public static void attachApplicationContext(@Nullable Context context) {
        if (context != null) {
            appContext = context.getApplicationContext();
        }
    }

    @Nullable
    public static File crashFile(@Nullable Context context) {
        Context ctx = context != null ? context.getApplicationContext() : appContext;
        if (ctx == null) {
            return null;
        }
        File dir = ctx.getExternalFilesDir(null);
        if (dir == null) {
            dir = ctx.getFilesDir();
        }
        return dir != null ? new File(dir, FILE_NAME) : null;
    }

    public static void maybeToastPreviousCrash(@Nullable Context context) {
        final Context app = context != null ? context.getApplicationContext() : appContext;
        if (app == null) {
            return;
        }
        final File file = crashFile(app);
        if (file == null || !file.isFile() || file.length() == 0L) {
            return;
        }
        new Handler(Looper.getMainLooper()).post(() -> {
            try {
                String path = file.getAbsolutePath();
                Toast.makeText(
                        app,
                        "AnyNews crashed last time. Log: " + path,
                        Toast.LENGTH_LONG).show();
            } catch (Throwable ignored) {
            }
        });
    }

    private static void persistCrash(@Nullable Context context, Throwable throwable) {
        if (throwable == null) {
            return;
        }
        Context ctx = context != null ? context.getApplicationContext() : appContext;
        File file = crashFile(ctx);
        if (file == null) {
            Log.e(TAG, "No context to persist crash", throwable);
            return;
        }
        try {
            File parent = file.getParentFile();
            if (parent != null && !parent.exists()) {
                //noinspection ResultOfMethodCallIgnored
                parent.mkdirs();
            }
            String when = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss Z", Locale.US).format(new Date());
            try (FileOutputStream out = new FileOutputStream(file, false);
                 PrintWriter writer = new PrintWriter(
                         new OutputStreamWriter(out, StandardCharsets.UTF_8), true)) {
                writer.println("AnyNews startup crash @ " + when);
                writer.println("thread=" + Thread.currentThread().getName());
                throwable.printStackTrace(writer);
            }
        } catch (Throwable e) {
            Log.e(TAG, "Failed to write " + file.getAbsolutePath(), e);
            Log.e(TAG, "Original crash", throwable);
        }
    }
}