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
 * Flash / push_posts JSON on R2 ({@code flash/lang/{languageId}/page/0.json} full feed), CDN-first.
 */
public final class R2FlashFeedHelper {

    private static final String TAG = "R2FlashFeed";
    private static final Gson GSON = new Gson();
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final ExecutorService EXEC = Executors.newSingleThreadExecutor();
    private static final OkHttpClient HTTP = new OkHttpClient.Builder().build();

    private static final R2FlashFeedHelper INSTANCE = new R2FlashFeedHelper();

    private static volatile boolean fetchInFlight;
    private static volatile int inflightKey = Integer.MIN_VALUE;
    private static volatile int loadGeneration;

    @Nullable private static volatile String lastCfCacheStatus;
    @Nullable private static volatile String lastFetchUrl;
    @Nullable private static volatile Headers lastResponseHeaders;

    private R2FlashFeedHelper() {
    }

    @NonNull
    public static R2FlashFeedHelper getInstance() {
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
        String base = com.anyNews.anynews.BuildConfig.MAIN_FEED_PUBLIC_BASE_URL.trim().replaceAll("/+$", "");
        int page = PublicEdgeFeedHelper.clampFeedPage(pageIndex);
        return String.format(Locale.US, "%s/flash/lang/%d/page/%d.json", base, languageId, page);
    }

    public static void cancelInflightFetches() {
        loadGeneration++;
        fetchInFlight = false;
        inflightKey = Integer.MIN_VALUE;
    }

    public static boolean isFetchInFlight(@NonNull Context context, int pageIndex) {
        if (!fetchInFlight) return false;
        int lang =
                SharedPrefsData.getInt(
                        context, Constants.LanguageID, Constants.PREF_NAME);
        return inflightKey == inFlightKey(lang, pageIndex);
    }

    private static int inFlightKey(int languageId, int pageIndex) {
        return languageId * 31 + PublicEdgeFeedHelper.clampFeedPage(pageIndex) + 9001;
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

    public static boolean isAcceptable(@Nullable PublicEdgeFeedResponse body, long skip) {
        return R2MainFeedHelper.isAcceptable(body, skip);
    }

    public void fetchPage(
            @NonNull Context context, int pageIndex, @NonNull FetchCallback callback) {
        int lang =
                SharedPrefsData.getInt(
                        context, Constants.LanguageID, Constants.PREF_NAME);
        if (lang <= 0) {
            MAIN.post(() -> callback.onResult(null, "no_language"));
            return;
        }
        final int page = PublicEdgeFeedHelper.clampFeedPage(pageIndex);
        final int flightKey = inFlightKey(lang, page);
        final int loadGen = loadGeneration;
        fetchInFlight = true;
        inflightKey = flightKey;
        final String url = pageUrl(lang, page);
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
                        }
                    } finally {
                        final PublicEdgeFeedResponse out = body;
                        final String fail = reason;
                        MAIN.post(
                                () -> {
                                    if (loadGen != loadGeneration) {
                                        if (inflightKey == flightKey) {
                                            fetchInFlight = false;
                                        }
                                        return;
                                    }
                                    if (inflightKey == flightKey) {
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
                Logone.w(TAG, "R2 flash GET failed code=" + res.code());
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