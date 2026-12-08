package com.anyNews.anynews.Utils;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.anyNews.anynews.Pojo.PublicEdgeFeedResponse;
import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import java.io.IOException;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import okhttp3.Headers;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

/**
 * Push-open sticky feed on R2 ({@code pushopen/lang/{lang}/push/{postId}/page/0.json}).
 * Play Store / non-R2 builds never call this (gated on {@link R2MainFeedHelper#isEnabled()}).
 */
public final class R2PushOpenHelper {

    private static final String TAG = "R2PushOpen";
    private static final Gson GSON = new Gson();
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final ExecutorService EXEC = Executors.newSingleThreadExecutor();
    private static final OkHttpClient HTTP = new OkHttpClient.Builder().build();

    private static final R2PushOpenHelper INSTANCE = new R2PushOpenHelper();

    private static volatile boolean fetchInFlight;
    private static volatile long inflightPostId = -1L;
    private static volatile int loadGeneration;

    @Nullable private static volatile String lastCfCacheStatus;
    @Nullable private static volatile String lastFetchUrl;
    @Nullable private static volatile Headers lastResponseHeaders;

    private R2PushOpenHelper() {
    }

    @NonNull
    public static R2PushOpenHelper getInstance() {
        return INSTANCE;
    }

    public interface FetchCallback {
        void onResult(@Nullable PublicEdgeFeedResponse body, @Nullable String failureReason);
    }

    public static boolean canUse() {
        return R2MainFeedHelper.isEnabled();
    }

  /** Push sticky open only — main national feed, push pin (not share-only). */
    public static boolean canUseStickyPushOpen(int categoryId, boolean special, boolean video, boolean flash, long pushPostId) {
        return canUse()
                && pushPostId > 0L
                && categoryId == 0
                && !special
                && !video
                && !flash;
    }

    /** District-local desk ({@code category_id=-1}) with FCM geo — not {@code pushopen/}. */
    public static boolean canUseStickyLocalPushOpen(
            int categoryId,
            boolean special,
            boolean video,
            boolean flash,
            long pushPostId,
            int stateId,
            int distId) {
        return canUse()
                && pushPostId > 0L
                && categoryId == -1
                && stateId > 0
                && distId > 0
                && !special
                && !video
                && !flash;
    }

    @NonNull
    public static String pageUrl(int languageId, long pushPostId) {
        String base =
                com.anyNews.anynews.BuildConfig.MAIN_FEED_PUBLIC_BASE_URL.trim().replaceAll("/+$", "");
        return String.format(
                Locale.US,
                "%s/pushopen/lang/%d/push/%d/page/0.json",
                base,
                languageId,
                pushPostId);
    }

    public static void cancelInflightFetches() {
        loadGeneration++;
        fetchInFlight = false;
        inflightPostId = -1L;
    }

    public static boolean isFetchInFlight(long pushPostId) {
        return fetchInFlight && inflightPostId == pushPostId;
    }

    @Nullable
    public static String getLastR2CfCacheStatus() {
        return lastCfCacheStatus;
    }

    @Nullable
    public static String getLastR2FetchUrl() {
        return lastFetchUrl;
    }

    @Nullable
    public static Headers getLastR2ResponseHeaders() {
        return lastResponseHeaders;
    }

    public static boolean containsPostId(@Nullable PublicEdgeFeedResponse body, long postId) {
        if (body == null || postId <= 0L) return false;
        JsonArray data = body.getData();
        if (data == null) return false;
        for (JsonElement el : data) {
            if (el == null || !el.isJsonObject()) continue;
            JsonObject obj = el.getAsJsonObject();
            try {
                if (obj.has("post_id") && !obj.get("post_id").isJsonNull()) {
                    if (obj.get("post_id").getAsLong() == postId) return true;
                }
            } catch (Exception ignored) {
            }
        }
        return false;
    }

    public static boolean isAcceptableForPin(
            @Nullable PublicEdgeFeedResponse body, long skip, long pinPostId) {
        if (skip > 0L || pinPostId <= 0L) {
            return R2MainFeedHelper.isAcceptable(body, skip);
        }
        return R2MainFeedHelper.isAcceptable(body, skip)
                && containsPostId(body, pinPostId);
    }

    public void fetchPushOpenPage(
            @NonNull Context context,
            long pushPostId,
            @NonNull FetchCallback callback) {
        if (pushPostId <= 0L) {
            MAIN.post(() -> callback.onResult(null, "no_push_post"));
            return;
        }
        int lang =
                SharedPrefsData.getInt(
                        context, Constants.LanguageID, Constants.PREF_NAME);
        if (lang <= 0) {
            MAIN.post(() -> callback.onResult(null, "no_language"));
            return;
        }
        final long pin = pushPostId;
        final int loadGen = loadGeneration;
        fetchInFlight = true;
        inflightPostId = pin;
        final String url = pageUrl(lang, pin);
        EXEC.execute(
                () -> {
                    PublicEdgeFeedResponse body = null;
                    String reason = null;
                    try {
                        if (loadGen != loadGeneration) {
                            return;
                        }
                        body = fetchSync(url);
                        if (loadGen != loadGeneration) {
                            body = null;
                            return;
                        }
                        if (body == null) {
                            reason = "network_or_parse";
                        } else if (!Boolean.TRUE.equals(body.getSuccess())) {
                            reason = "success_false";
                        } else if (!PublicEdgeFeedHelper.hasUsablePosts(body)) {
                            reason = "empty_data";
                        } else if (!containsPostId(body, pin)) {
                            reason = "pin_missing";
                        }
                    } finally {
                        final PublicEdgeFeedResponse out = body;
                        final String fail = reason;
                        MAIN.post(
                                () -> {
                                    if (loadGen != loadGeneration) {
                                        if (inflightPostId == pin) {
                                            fetchInFlight = false;
                                        }
                                        return;
                                    }
                                    if (inflightPostId == pin) {
                                        fetchInFlight = false;
                                    }
                                    callback.onResult(out, fail);
                                });
                    }
                });
    }

    @Nullable
    private static PublicEdgeFeedResponse fetchSync(@NonNull String url) {
        Request req = new Request.Builder().url(url).get().build();
        lastCfCacheStatus = null;
        lastFetchUrl = url;
        lastResponseHeaders = null;
        try (Response res = HTTP.newCall(req).execute()) {
            lastCfCacheStatus = res.header("CF-Cache-Status");
            if (lastCfCacheStatus == null) {
                lastCfCacheStatus = res.header("cf-cache-status");
            }
            lastResponseHeaders = res.headers();
            if (res.body() == null || !res.isSuccessful()) {
                Logone.w(TAG, "R2 GET failed code=" + res.code());
                return null;
            }
            String json = res.body().string();
            return GSON.fromJson(json, PublicEdgeFeedResponse.class);
        } catch (IOException e) {
            Logone.w(e, TAG + " fetch");
            return null;
        }
    }
}