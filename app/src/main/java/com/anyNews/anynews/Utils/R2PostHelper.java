package com.anyNews.anynews.Utils;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.anyNews.anynews.Pojo.PublicEdgeFeedResponse;
import com.anyNews.anynews.Services.CommonUtilities;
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
 * Share-open sticky: parallel {@code GET /public/post/{id}} (one article, any
 * language) + R2 {@code main/lang/{lang}/page/0}, merge pin + dedupe.
 * Play builds with {@link R2MainFeedHelper#isEnabled()} false never call this.
 */
public final class R2PostHelper {

    private static final String TAG = "R2Post";
    private static final Gson GSON = new Gson();
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final ExecutorService EXEC = Executors.newSingleThreadExecutor();
    private static final OkHttpClient HTTP = new OkHttpClient.Builder().build();

    private static final R2PostHelper INSTANCE = new R2PostHelper();

    private static volatile boolean fetchInFlight;
    private static volatile long inflightPostId = -1L;
    private static volatile int loadGeneration;

    @Nullable private static volatile String lastCfCacheStatus;
    @Nullable private static volatile String lastFetchUrl;
    @Nullable private static volatile Headers lastResponseHeaders;

    private R2PostHelper() {
    }

    @NonNull
    public static R2PostHelper getInstance() {
        return INSTANCE;
    }

    public interface FetchCallback {
        void onResult(@Nullable PublicEdgeFeedResponse body, @Nullable String failureReason);
    }

    public static boolean canUse() {
        return R2MainFeedHelper.isEnabled();
    }

    public static boolean canUseStickyShareOpen(
            int categoryId, boolean special, boolean video, boolean flash, long sharePostId) {
        return canUse()
                && sharePostId > 0L
                && categoryId == 0
                && !special
                && !video
                && !flash;
    }

    @NonNull
    public static String sharePostApiUrl(long postId) {
        String base = CommonUtilities.URL;
        if (!base.endsWith("/")) {
            base = base + "/";
        }
        return String.format(Locale.US, "%sapp/v3/public/post/%d", base, postId);
    }

    /** Legacy R2 per-post snapshot — optional backfill only, not used on share open. */
    @NonNull
    public static String postR2Url(long postId) {
        String base =
                com.anyNews.anynews.BuildConfig.MAIN_FEED_PUBLIC_BASE_URL.trim().replaceAll("/+$", "");
        return String.format(Locale.US, "%s/post/%d.json", base, postId);
    }

    public static void cancelInflightFetches() {
        loadGeneration++;
        fetchInFlight = false;
        inflightPostId = -1L;
    }

    public static boolean isFetchInFlight(long postId) {
        return fetchInFlight && inflightPostId == postId;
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

    /**
     * GET share_post API + main page/0 in parallel; merged body has shared article at index 0.
     */
    public void fetchShareStickyPage(
            @NonNull Context context,
            long sharePostId,
            @NonNull FetchCallback callback) {
        if (sharePostId <= 0L) {
            MAIN.post(() -> callback.onResult(null, "no_share_post"));
            return;
        }
        int lang =
                SharedPrefsData.getInt(
                        context, Constants.LanguageID, Constants.PREF_NAME);
        if (lang <= 0) {
            MAIN.post(() -> callback.onResult(null, "no_language"));
            return;
        }
        final long pin = sharePostId;
        final int loadGen = loadGeneration;
        fetchInFlight = true;
        inflightPostId = pin;
        final String shareUrl = sharePostApiUrl(pin);
        final String mainUrl =
                R2MainFeedHelper.pageUrl(lang, 0, false, 0, 0, 0);
        EXEC.execute(
                () -> {
                    PublicEdgeFeedResponse body = null;
                    String reason = null;
                    try {
                        if (loadGen != loadGeneration) {
                            return;
                        }
                        FetchPair pair = fetchSharePair(shareUrl, mainUrl);
                        if (loadGen != loadGeneration) {
                            return;
                        }
                        if (pair.postHttpCode == 404 || pair.postMissing) {
                            reason = "post_not_found";
                        } else if (pair.postBody == null
                                || !Boolean.TRUE.equals(pair.postBody.getSuccess())
                                || !PublicEdgeFeedHelper.hasUsablePosts(pair.postBody)) {
                            reason = "post_invalid";
                        } else if (pair.mainBody == null
                                || !Boolean.TRUE.equals(pair.mainBody.getSuccess())
                                || !PublicEdgeFeedHelper.hasUsablePosts(pair.mainBody)) {
                            reason = "main_miss";
                        } else {
                            body = mergeShareOpen(pair.postBody, pair.mainBody, pin);
                            if (body == null || !containsPostId(body, pin)) {
                                body = null;
                                reason = "merge_failed";
                            }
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
    public static PublicEdgeFeedResponse mergeShareOpen(
            @NonNull PublicEdgeFeedResponse postSnap,
            @NonNull PublicEdgeFeedResponse mainFeed,
            long pinPostId) {
        JsonArray pinRows = postSnap.getData();
        if (pinRows == null || pinRows.size() == 0) return null;
        JsonElement pinEl = pinRows.get(0);
        if (pinEl == null || !pinEl.isJsonObject()) return null;

        JsonArray merged = new JsonArray();
        merged.add(pinEl.deepCopy());

        JsonArray mainRows = mainFeed.getData();
        if (mainRows != null) {
            for (JsonElement el : mainRows) {
                if (el == null || !el.isJsonObject()) continue;
                try {
                    JsonObject obj = el.getAsJsonObject();
                    if (obj.has("post_id") && !obj.get("post_id").isJsonNull()) {
                        if (obj.get("post_id").getAsLong() == pinPostId) continue;
                    }
                } catch (Exception ignored) {
                }
                merged.add(el);
            }
        }

        JsonObject root = GSON.toJsonTree(mainFeed).getAsJsonObject();
        root.add("data", merged);
        root.addProperty("data_count", merged.size());
        return GSON.fromJson(root, PublicEdgeFeedResponse.class);
    }

    private static final class FetchPair {
        @Nullable PublicEdgeFeedResponse postBody;
        @Nullable PublicEdgeFeedResponse mainBody;
        int postHttpCode;
        boolean postMissing;
    }

    @NonNull
    private static FetchPair fetchSharePair(@NonNull String shareApiUrl, @NonNull String mainUrl) {
        FetchPair pair = new FetchPair();
        Thread postThread =
                new Thread(
                        () -> {
                            SyncResult r = fetchSync(shareApiUrl);
                            pair.postBody = r.body;
                            pair.postHttpCode = r.code;
                            pair.postMissing = r.code == 404;
                        },
                        "share-post-api");
        Thread mainThread =
                new Thread(
                        () -> {
                            SyncResult r = fetchSync(mainUrl);
                            pair.mainBody = r.body;
                        },
                        "r2-share-main");
        postThread.start();
        mainThread.start();
        try {
            postThread.join();
            mainThread.join();
        } catch (InterruptedException ignored) {
            Thread.currentThread().interrupt();
        }
        lastFetchUrl = shareApiUrl + " + " + mainUrl;
        return pair;
    }

    private static final class SyncResult {
        @Nullable PublicEdgeFeedResponse body;
        int code;
    }

    @NonNull
    private static SyncResult fetchSync(@NonNull String url) {
        SyncResult result = new SyncResult();
        Request req = new Request.Builder().url(url).get().build();
        try (Response res = HTTP.newCall(req).execute()) {
            result.code = res.code();
            if (res.header("CF-Cache-Status") != null) {
                lastCfCacheStatus = res.header("CF-Cache-Status");
            } else if (res.header("cf-cache-status") != null) {
                lastCfCacheStatus = res.header("cf-cache-status");
            }
            lastResponseHeaders = res.headers();
            if (res.body() == null || !res.isSuccessful()) {
                if (!res.isSuccessful()) {
                    Logone.w(TAG, "share GET failed code=" + res.code() + " url=" + url);
                }
                return result;
            }
            String json = res.body().string();
            result.body = GSON.fromJson(json, PublicEdgeFeedResponse.class);
        } catch (IOException e) {
            Logone.w(e, TAG + " fetch " + url);
        }
        return result;
    }
}