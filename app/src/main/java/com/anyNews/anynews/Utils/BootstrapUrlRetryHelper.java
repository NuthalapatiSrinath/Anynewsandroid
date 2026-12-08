package com.anyNews.anynews.Utils;

import android.os.Handler;
import android.os.Looper;

import androidx.annotation.Nullable;

import java.io.IOException;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.ResponseBody;

/**
 * Fast-fail GET ({@value #ATTEMPT_TIMEOUT_SEC}s) then capped background retries
 * for bootstrap URLs (R2 feed, typography) so cold open does not spin forever.
 */
public final class BootstrapUrlRetryHelper {

    public static final int ATTEMPT_TIMEOUT_SEC = 4;
    private static final long RETRY_INTERVAL_MS = 3500L;
    private static final int MAX_BACKGROUND_ATTEMPTS = 12;

    private static final OkHttpClient FAST_HTTP =
            new OkHttpClient.Builder()
                    .connectTimeout(ATTEMPT_TIMEOUT_SEC, TimeUnit.SECONDS)
                    .readTimeout(ATTEMPT_TIMEOUT_SEC, TimeUnit.SECONDS)
                    .writeTimeout(ATTEMPT_TIMEOUT_SEC, TimeUnit.SECONDS)
                    .build();

    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final ExecutorService RETRY_EXEC =
            Executors.newSingleThreadExecutor(r -> {
                Thread t = new Thread(r, "bootstrap-url-retry");
                t.setDaemon(true);
                return t;
            });
    private static final ConcurrentHashMap<String, RetryJob> ACTIVE = new ConcurrentHashMap<>();

    public interface SuccessListener {
        void onSuccess(String body);
    }

    private BootstrapUrlRetryHelper() {
    }

    /**
     * One attempt with {@link #ATTEMPT_TIMEOUT_SEC}s limits. Returns null on failure.
     */
    @Nullable
    public static String fetchStringOnce(String url) throws IOException {
        if (url == null || url.trim().isEmpty()) {
            return null;
        }
        Request req = new Request.Builder().url(url.trim()).get().build();
        try (Response res = FAST_HTTP.newCall(req).execute()) {
            ResponseBody body = res.body();
            if (body == null || !res.isSuccessful()) {
                return null;
            }
            return body.string();
        }
    }

    /**
     * After an initial miss, retry the same URL in the background (deduped by {@code dedupeKey}).
     */
    public static void scheduleBackgroundRetry(
            String dedupeKey, String url, @Nullable SuccessListener listener) {
        if (url == null || url.trim().isEmpty() || dedupeKey == null || dedupeKey.isEmpty()) {
            return;
        }
        final String trimmed = url.trim();
        ACTIVE.compute(
                dedupeKey,
                (key, existing) -> {
                    if (existing != null) {
                        existing.listener = listener;
                        return existing;
                    }
                    RetryJob job = new RetryJob(trimmed, listener);
                    RETRY_EXEC.execute(job);
                    return job;
                });
    }

    public static void cancel(String dedupeKey) {
        if (dedupeKey == null) {
            return;
        }
        RetryJob job = ACTIVE.remove(dedupeKey);
        if (job != null) {
            job.cancelled = true;
        }
    }

    private static final class RetryJob implements Runnable {
        final String url;
        volatile SuccessListener listener;
        volatile boolean cancelled;
        int attempts;

        RetryJob(String url, SuccessListener listener) {
            this.url = url;
            this.listener = listener;
        }

        @Override
        public void run() {
            while (!cancelled && attempts < MAX_BACKGROUND_ATTEMPTS) {
                attempts++;
                try {
                    String json = fetchStringOnce(url);
                    if (json != null && !json.trim().isEmpty()) {
                        SuccessListener done = listener;
                        MAIN.post(
                                () -> {
                                    if (done != null) {
                                        done.onSuccess(json);
                                    }
                                });
                        ACTIVE.values().removeIf(j -> j == this);
                        return;
                    }
                } catch (Exception ignored) {
                }
                try {
                    Thread.sleep(RETRY_INTERVAL_MS);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    return;
                }
            }
            ACTIVE.values().removeIf(j -> j == this);
        }
    }
}