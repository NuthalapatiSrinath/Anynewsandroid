package com.anyNews.anynews.Utils;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.anyNews.anynews.Pojo.PublicEdgeFeedResponse;
import com.google.gson.Gson;

import java.io.IOException;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import okhttp3.Headers;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

/**
 * Profile Status Videos hub on R2 ({@code status-videos/lang/{languageId}/page/0.json}), CDN-first.
 * Gated by {@link R2MainFeedHelper#isEnabled()} — same as Flash / main feed dev builds.
 */
public final class R2StatusVideosHelper {

    private static final String TAG = "R2StatusVideos";
    private static final Gson GSON = new Gson();
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final ExecutorService EXEC = Executors.newSingleThreadExecutor();
    private static final OkHttpClient HTTP = new OkHttpClient.Builder().build();

    private static final R2StatusVideosHelper INSTANCE = new R2StatusVideosHelper();

    private static volatile boolean fetchInFlight;

    @Nullable private static volatile String lastCfCacheStatus;
    @Nullable private static volatile String lastFetchUrl;
    @Nullable private static volatile Headers lastResponseHeaders;

    private R2StatusVideosHelper() {
    }

    @NonNull
    public static R2StatusVideosHelper getInstance() {
        return INSTANCE;
    }

    public interface FetchCallback {
        void onResult(@Nullable PublicEdgeFeedResponse body, @Nullable String failureReason);
    }

    public static boolean canUse() {
        return R2MainFeedHelper.isEnabled();
    }

    @NonNull
    public static String pageUrl(int languageId, int pageIndex) {
        String base =
                com.anyNews.anynews.BuildConfig.MAIN_FEED_PUBLIC_BASE_URL
                        .trim()
                        .replaceAll("/+$", "");
        int page = PublicEdgeFeedHelper.clampFeedPage(pageIndex);
        return String.format(
                Locale.US, "%s/status-videos/lang/%d/page/%d.json", base, languageId, page);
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

    public static boolean isAcceptable(@Nullable PublicEdgeFeedResponse body) {
        return body != null
                && Boolean.TRUE.equals(body.getSuccess())
                && PublicEdgeFeedHelper.hasUsablePosts(body);
    }

    public void fetchPage(@NonNull Context context, @NonNull FetchCallback callback) {
        int lang =
                SharedPrefsData.getInt(
                        context, Constants.LanguageID, Constants.PREF_NAME);
        if (lang <= 0) {
            MAIN.post(() -> callback.onResult(null, "no_language"));
            return;
        }
        if (fetchInFlight) {
            MAIN.post(() -> callback.onResult(null, "in_flight"));
            return;
        }
        fetchInFlight = true;
        final String url = pageUrl(lang, 0);
        EXEC.execute(
                () -> {
                    PublicEdgeFeedResponse body = null;
                    String reason = null;
                    try {
                        body = fetchSync(url);
                        if (body == null) {
                            reason = "network_or_parse";
                        } else if (!Boolean.TRUE.equals(body.getSuccess())) {
                            reason = "success_false";
                        } else if (!PublicEdgeFeedHelper.hasUsablePosts(body)) {
                            reason = "empty_data";
                        }
                    } finally {
                        final PublicEdgeFeedResponse out = body;
                        final String fail = reason;
                        MAIN.post(
                                () -> {
                                    fetchInFlight = false;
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
                Logone.w(TAG, "R2 status-videos GET failed code=" + res.code());
                return null;
            }
            String json = res.body().string();
            return GSON.fromJson(json, PublicEdgeFeedResponse.class);
        } catch (IOException e) {
            Logone.w(e, TAG + " fetchSync");
            return null;
        }
    }
}