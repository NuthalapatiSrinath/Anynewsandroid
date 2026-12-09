package com.anyNews.anynews.Utils;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.anyNews.anynews.BuildConfig;
import com.anyNews.anynews.Pojo.PublicEdgeFeedResponse;
import com.google.gson.Gson;

import java.io.IOException;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import okhttp3.Headers;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

/**
 * Static feed JSON on feed-dev: object snapshots in Cloudflare R2, read via GET through
 * the Cloudflare CDN edge (not {@code List_All_Articles} / API origin).
 * National main, Special, profile categories, and Telugu Local ({@code category_id=-1}).
 * JSON shape matches {@link PublicEdgeFeedResponse} (v4 snapshot).
 */
public final class R2MainFeedHelper {

    private static final String TAG = "R2MainFeed";
    /** Telugu — only language with v4 Local R2 snapshots. */
    private static final int LOCAL_R2_LANGUAGE_ID = 3;
    private static final Gson GSON = new Gson();
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final ExecutorService EXEC = Executors.newSingleThreadExecutor();
    private static final OkHttpClient HTTP =
            new OkHttpClient.Builder()
                    .connectTimeout(BootstrapUrlRetryHelper.ATTEMPT_TIMEOUT_SEC, TimeUnit.SECONDS)
                    .readTimeout(BootstrapUrlRetryHelper.ATTEMPT_TIMEOUT_SEC, TimeUnit.SECONDS)
                    .writeTimeout(BootstrapUrlRetryHelper.ATTEMPT_TIMEOUT_SEC, TimeUnit.SECONDS)
                    .build();

    private static volatile int cachedPage1Lang = -1;
    private static volatile int cachedPage1Cat = Integer.MIN_VALUE;
    private static volatile boolean cachedPage1Special;
    private static volatile int cachedPage1State;
    private static volatile int cachedPage1Dist;
    @Nullable private static volatile PublicEdgeFeedResponse cachedPage1;

    private static final R2MainFeedHelper INSTANCE = new R2MainFeedHelper();

    private R2MainFeedHelper() {
    }

    @NonNull
    public static R2MainFeedHelper getInstance() {
        return INSTANCE;
    }

    public interface FetchCallback {
        void onResult(@Nullable PublicEdgeFeedResponse body, @Nullable String failureReason);
    }

    public static boolean isEnabled() {
        return BuildConfig.USE_R2_MAIN_FEED
                && BuildConfig.MAIN_FEED_PUBLIC_BASE_URL != null
                && !BuildConfig.MAIN_FEED_PUBLIC_BASE_URL.trim().isEmpty();
    }

    @NonNull
    public static String pageUrl(
            int languageId,
            int pageIndex,
            boolean special,
            int categoryId,
            int stateId,
            int distId) {
        String base = BuildConfig.MAIN_FEED_PUBLIC_BASE_URL.trim().replaceAll("/+$", "");
        final int page = Math.max(0, Math.min(pageIndex, 1));
        if (categoryId == -1
                && languageId == LOCAL_R2_LANGUAGE_ID
                && stateId > 0
                && distId > 0) {
            return String.format(
                    Locale.US,
                    "%s/main/lang/%d/local/%d_%d/page/%d.json",
                    base,
                    languageId,
                    stateId,
                    distId,
                    page);
        }
        if (special) {
            return String.format(
                    Locale.US,
                    "%s/main/lang/%d/special/page/%d.json",
                    base,
                    languageId,
                    page);
        }
        if (categoryId > 0) {
            return String.format(
                    Locale.US,
                    "%s/main/lang/%d/category/%d/page/%d.json",
                    base,
                    languageId,
                    categoryId,
                    page);
        }
        return String.format(
                Locale.US, "%s/main/lang/%d/page/%d.json", base, languageId, page);
    }

    /** @deprecated use {@link #pageUrl(int, int, boolean, int, int, int)} */
    @Deprecated
    @NonNull
    public static String pageUrl(
            int languageId, int pageIndex, boolean special, int categoryId) {
        return pageUrl(languageId, pageIndex, special, categoryId, 0, 0);
    }

    /** @deprecated use {@link #pageUrl(int, int, boolean, int, int, int)} */
    @Deprecated
    @NonNull
    public static String pageUrl(int languageId, int pageIndex) {
        return pageUrl(languageId, pageIndex, false, 0, 0, 0);
    }

    /**
     * National main ({@code 0}), Special tab, or profile category ({@code &gt; 0}).
     * Local ({@code -1}) needs {@link #canUseR2Feed(Context, int, boolean, boolean, boolean, boolean)}.
     */
    public static boolean canUseR2Feed(
            int categoryId, boolean search, boolean special, boolean video, boolean flash) {
        if (!isEnabled() || search || video || flash || categoryId < -1) {
            return false;
        }
        if (categoryId == -1) {
            return false;
        }
        return special || categoryId == 0 || categoryId > 0;
    }

    /**
     * Same as {@link #canUseR2Feed(int, boolean, boolean, boolean, boolean)} but allows
     * Telugu Local when draft geo is in prefs ({@link Constants#StateID},
     * {@link Constants#Selected_Distric_Id}).
     */
    public static boolean canUseR2Feed(
            @NonNull Context context,
            int categoryId,
            boolean search,
            boolean special,
            boolean video,
            boolean flash) {
        if (!isEnabled() || search || video || flash || categoryId < -1) {
            return false;
        }
        if (categoryId == -1) {
            return canUseR2TeluguLocal(context);
        }
        return special || categoryId == 0 || categoryId > 0;
    }

    private static boolean canUseR2TeluguLocal(@NonNull Context context) {
        int lang =
                SharedPrefsData.getInt(
                        context, Constants.LanguageID, Constants.PREF_NAME);
        if (lang != LOCAL_R2_LANGUAGE_ID) {
            return false;
        }
        int state =
                SharedPrefsData.getInt(context, Constants.StateID, Constants.PREF_NAME);
        int dist =
                SharedPrefsData.getInt(
                        context, Constants.Selected_Distric_Id, Constants.PREF_NAME);
        return state > 0 && dist > 0;
    }

    /** National main only — kept for call sites that have not migrated. */
    public static boolean canUseR2Main(
            int categoryId, boolean search, boolean special, boolean video, boolean flash) {
        return canUseR2Feed(categoryId, search, special, video, flash)
                && categoryId == 0
                && !special;
    }

    public static void clearPage1Cache() {
        cachedPage1 = null;
        cachedPage1Lang = -1;
        cachedPage1Cat = Integer.MIN_VALUE;
        cachedPage1Special = false;
        cachedPage1State = 0;
        cachedPage1Dist = 0;
    }

    private static boolean page1CacheHit(
            int lang, boolean special, int categoryId, int stateId, int distId) {
        return cachedPage1 != null
                && cachedPage1Lang == lang
                && cachedPage1Special == special
                && cachedPage1Cat == categoryId
                && cachedPage1State == stateId
                && cachedPage1Dist == distId
                && PublicEdgeFeedHelper.hasUsablePosts(cachedPage1);
    }

    public static void preloadPage1(
            @NonNull Context context, boolean special, int categoryId) {
        if (!isEnabled()) return;
        int lang =
                SharedPrefsData.getInt(
                        context, Constants.LanguageID, Constants.PREF_NAME);
        if (lang <= 0) return;
        final int state;
        final int dist;
        if (categoryId == -1) {
            if (!canUseR2TeluguLocal(context)) return;
            state = SharedPrefsData.getInt(context, Constants.StateID, Constants.PREF_NAME);
            dist =
                    SharedPrefsData.getInt(
                            context, Constants.Selected_Distric_Id, Constants.PREF_NAME);
        } else {
            state = 0;
            dist = 0;
        }
        if (page1CacheHit(lang, special, categoryId, state, dist)) return;
        final String url = pageUrl(lang, 1, special, categoryId, state, dist);
        EXEC.execute(
                () -> {
                    PublicEdgeFeedResponse body = fetchSync(url);
                    if (body != null
                            && Boolean.TRUE.equals(body.getSuccess())
                            && PublicEdgeFeedHelper.hasUsablePosts(body)) {
                        cachedPage1 = body;
                        cachedPage1Lang = lang;
                        cachedPage1Special = special;
                        cachedPage1Cat = categoryId;
                        cachedPage1State = state;
                        cachedPage1Dist = dist;
                    }
                });
    }

    public static void preloadPage1(@NonNull Context context) {
        preloadPage1(context, false, 0);
    }

    public void fetchPage(
            @NonNull Context context,
            int pageIndex,
            boolean special,
            int categoryId,
            @NonNull FetchCallback callback) {
        int lang =
                SharedPrefsData.getInt(
                        context, Constants.LanguageID, Constants.PREF_NAME);
        if (lang <= 0) {
            MAIN.post(() -> callback.onResult(null, "no_language"));
            return;
        }
        final int state;
        final int dist;
        if (categoryId == -1) {
            final int st =
                    SharedPrefsData.getInt(context, Constants.StateID, Constants.PREF_NAME);
            final int di =
                    SharedPrefsData.getInt(
                            context, Constants.Selected_Distric_Id, Constants.PREF_NAME);
            if (lang != LOCAL_R2_LANGUAGE_ID || st <= 0 || di <= 0) {
                MAIN.post(() -> callback.onResult(null, "local_geo"));
                return;
            }
            state = st;
            dist = di;
        } else {
            state = 0;
            dist = 0;
        }
        if (pageIndex == 1 && page1CacheHit(lang, special, categoryId, state, dist)) {
            MAIN.post(() -> callback.onResult(cachedPage1, null));
            return;
        }
        final int flightKey = inFlightKey(lang, pageIndex, special, categoryId, state, dist);
        final int loadGen = r2LoadGeneration;
        r2FetchInFlight = true;
        r2InflightKey = flightKey;
        final String url = pageUrl(lang, pageIndex, special, categoryId, state, dist);
        EXEC.execute(
                () -> {
                    PublicEdgeFeedResponse body = null;
                    String reason = null;
                    try {
                        if (loadGen != r2LoadGeneration) {
                            return;
                        }
                        body = fetchSync(url);
                        if (loadGen != r2LoadGeneration) {
                            body = null;
                            return;
                        }
                        if (body == null) {
                            reason = "network_or_parse";
                            scheduleBackgroundFeedRetry(url, lang, pageIndex, special, categoryId,
                                    state, dist, loadGen, callback);
                        } else if (!Boolean.TRUE.equals(body.getSuccess())) {
                            reason = "success_false";
                        } else if (!PublicEdgeFeedHelper.hasUsablePosts(body)) {
                            reason = "empty_data";
                        }
                        if (pageIndex == 1 && body != null && reason == null) {
                            cachedPage1 = body;
                            cachedPage1Lang = lang;
                            cachedPage1Special = special;
                            cachedPage1Cat = categoryId;
                            cachedPage1State = state;
                            cachedPage1Dist = dist;
                        }
                    } finally {
                        final PublicEdgeFeedResponse out = body;
                        final String fail = reason;
                        MAIN.post(
                                () -> {
                                    if (loadGen != r2LoadGeneration) {
                                        if (r2InflightKey == flightKey) {
                                            r2FetchInFlight = false;
                                        }
                                        return;
                                    }
                                    if (r2InflightKey == flightKey) {
                                        r2FetchInFlight = false;
                                    }
                                    callback.onResult(out, fail);
                                });
                    }
                });
    }

    public void fetchPage(
            @NonNull Context context, int pageIndex, @NonNull FetchCallback callback) {
        fetchPage(context, pageIndex, false, 0, callback);
    }

    /**
     * Local page-0 for an explicit district (FCM {@code state_id}/{@code dist_id}),
     * not draft prefs alone.
     */
    public void fetchLocalPageAtGeo(
            @NonNull Context context,
            int pageIndex,
            int stateId,
            int distId,
            @NonNull FetchCallback callback) {
        int lang =
                SharedPrefsData.getInt(
                        context, Constants.LanguageID, Constants.PREF_NAME);
        if (lang <= 0) {
            MAIN.post(() -> callback.onResult(null, "no_language"));
            return;
        }
        if (lang != LOCAL_R2_LANGUAGE_ID || stateId <= 0 || distId <= 0) {
            MAIN.post(() -> callback.onResult(null, "local_geo"));
            return;
        }
        final int categoryId = -1;
        final boolean special = false;
        final int page = Math.max(0, Math.min(pageIndex, 1));
        if (page == 1 && page1CacheHit(lang, special, categoryId, stateId, distId)) {
            MAIN.post(() -> callback.onResult(cachedPage1, null));
            return;
        }
        final int flightKey = inFlightKey(lang, page, special, categoryId, stateId, distId);
        final int loadGen = r2LoadGeneration;
        r2FetchInFlight = true;
        r2InflightKey = flightKey;
        final String url = pageUrl(lang, page, special, categoryId, stateId, distId);
        EXEC.execute(
                () -> {
                    PublicEdgeFeedResponse body = null;
                    String reason = null;
                    try {
                        if (loadGen != r2LoadGeneration) {
                            return;
                        }
                        body = fetchSync(url);
                        if (loadGen != r2LoadGeneration) {
                            body = null;
                            return;
                        }
                        if (body == null) {
                            reason = "network_or_parse";
                            scheduleBackgroundFeedRetry(url, lang, page, special, categoryId,
                                    stateId, distId, loadGen, callback);
                        } else if (!Boolean.TRUE.equals(body.getSuccess())) {
                            reason = "success_false";
                        } else if (!PublicEdgeFeedHelper.hasUsablePosts(body)) {
                            reason = "empty_data";
                        }
                        if (page == 1 && body != null && reason == null) {
                            cachedPage1 = body;
                            cachedPage1Lang = lang;
                            cachedPage1Special = special;
                            cachedPage1Cat = categoryId;
                            cachedPage1State = stateId;
                            cachedPage1Dist = distId;
                        }
                    } finally {
                        final PublicEdgeFeedResponse out = body;
                        final String fail = reason;
                        MAIN.post(
                                () -> {
                                    if (loadGen != r2LoadGeneration) {
                                        if (r2InflightKey == flightKey) {
                                            r2FetchInFlight = false;
                                        }
                                        return;
                                    }
                                    if (r2InflightKey == flightKey) {
                                        r2FetchInFlight = false;
                                    }
                                    callback.onResult(out, fail);
                                });
                    }
                });
    }

    @Nullable private static volatile String lastR2CfCacheStatus;
    @Nullable private static volatile String lastR2FetchUrl;
    @Nullable private static volatile Headers lastR2ResponseHeaders;

    private static volatile boolean r2FetchInFlight;
    private static volatile int r2InflightKey = Integer.MIN_VALUE;
    /** Bumped on tab switch — stale EXEC callbacks must not paint HUD or feed. */
    private static volatile int r2LoadGeneration;

    /** Invalidate in-flight R2 reads (e.g. main → Special) without waiting on the worker. */
    public static void cancelInflightFetches() {
        r2LoadGeneration++;
        r2FetchInFlight = false;
        r2InflightKey = Integer.MIN_VALUE;
    }

    @Nullable
    public static String getLastR2CfCacheStatus() {
        return lastR2CfCacheStatus;
    }

    @Nullable
    public static String getLastR2FetchUrl() {
        return lastR2FetchUrl;
    }

    @Nullable
    public static Headers getLastR2ResponseHeaders() {
        return lastR2ResponseHeaders;
    }

    private static int inFlightKey(
            int languageId,
            int pageIndex,
            boolean special,
            int categoryId,
            int stateId,
            int distId) {
        int cat = categoryId;
        int geo =
                (categoryId == -1 && stateId > 0 && distId > 0)
                        ? stateId * 100_003 + distId * 7919
                        : 0;
        return languageId
                * 31
                + pageIndex
                + (special ? 17 : 0)
                + cat * 997
                + geo;
    }

    public static boolean isFetchInFlight(
            @NonNull Context context,
            int pageIndex,
            boolean special,
            int categoryId) {
        if (!r2FetchInFlight) {
            return false;
        }
        int lang =
                SharedPrefsData.getInt(
                        context, Constants.LanguageID, Constants.PREF_NAME);
        int state = 0;
        int dist = 0;
        if (categoryId == -1) {
            state =
                    SharedPrefsData.getInt(context, Constants.StateID, Constants.PREF_NAME);
            dist =
                    SharedPrefsData.getInt(
                            context, Constants.Selected_Distric_Id, Constants.PREF_NAME);
        }
        return r2InflightKey
                == inFlightKey(lang, pageIndex, special, categoryId, state, dist);
    }

    public static boolean isAnyFetchInFlight() {
        return r2FetchInFlight;
    }

    private static void scheduleBackgroundFeedRetry(
            @NonNull String url,
            int lang,
            int pageIndex,
            boolean special,
            int categoryId,
            int stateId,
            int distId,
            final int loadGen,
            @NonNull FetchCallback callback) {
        final String dedupe =
                "r2feed:"
                        + inFlightKey(lang, pageIndex, special, categoryId, stateId, distId);
        BootstrapUrlRetryHelper.scheduleBackgroundRetry(
                dedupe,
                url,
                json -> {
                    if (loadGen != r2LoadGeneration) {
                        return;
                    }
                    try {
                        PublicEdgeFeedResponse body =
                                GSON.fromJson(json, PublicEdgeFeedResponse.class);
                        if (body == null
                                || !Boolean.TRUE.equals(body.getSuccess())
                                || !PublicEdgeFeedHelper.hasUsablePosts(body)) {
                            return;
                        }
                        if (pageIndex == 1) {
                            cachedPage1 = body;
                            cachedPage1Lang = lang;
                            cachedPage1Special = special;
                            cachedPage1Cat = categoryId;
                            cachedPage1State = stateId;
                            cachedPage1Dist = distId;
                        }
                        MAIN.post(() -> {
                            if (loadGen != r2LoadGeneration) {
                                return;
                            }
                            callback.onResult(body, null);
                        });
                    } catch (Exception e) {
                        Logone.w(e, TAG + " background retry parse");
                    }
                });
    }

    @Nullable
    private static PublicEdgeFeedResponse fetchSync(@NonNull String url) {
        Request req = new Request.Builder().url(url).get().build();
        lastR2CfCacheStatus = null;
        lastR2FetchUrl = url;
        lastR2ResponseHeaders = null;
        try (Response res = HTTP.newCall(req).execute()) {
            lastR2CfCacheStatus = res.header("CF-Cache-Status");
            if (lastR2CfCacheStatus == null) {
                lastR2CfCacheStatus = res.header("cf-cache-status");
            }
            lastR2ResponseHeaders = res.headers();
            if (res.body() == null || !res.isSuccessful()) {
                Logone.w(TAG, "R2 GET failed code=" + (res != null ? res.code() : -1));
                return null;
            }
            String json = res.body().string();
            return GSON.fromJson(json, PublicEdgeFeedResponse.class);
        } catch (IOException e) {
            Logone.w(e, TAG + " fetch");
            return null;
        }
    }

    public static boolean isAcceptable(
            @Nullable PublicEdgeFeedResponse body, long skip) {
        return PublicEdgeFeedHelper.isAcceptableEdgeResponse(body, skip);
    }
}