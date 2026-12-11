package com.anyNews.anynews.Utils;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.anyNews.anynews.BuildConfig;
import com.anyNews.anynews.Pojo.ActiveMatch;
import com.anyNews.anynews.Pojo.CricketActiveMatchResponse;
import com.anyNews.anynews.Pojo.CricketMatchDetailResponse;
import com.google.gson.Gson;
import com.google.gson.JsonObject;

import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

/**
 * Cricket live scores on feed R2 ({@code cricket/active_match.json} and per-match detail JSON).
 */
public final class R2CricketHelper {

    private static final Gson GSON = new Gson();
    private static final OkHttpClient HTTP = new OkHttpClient.Builder().build();
    private static final ExecutorService EXEC = Executors.newSingleThreadExecutor();

    public interface FetchCallback {
        void onResult(@Nullable JsonObject body, @Nullable String failureReason);
    }

    private R2CricketHelper() {
    }

    public static boolean isEnabled() {
        return BuildConfig.USE_R2_MAIN_FEED
                && BuildConfig.MAIN_FEED_PUBLIC_BASE_URL != null
                && !BuildConfig.MAIN_FEED_PUBLIC_BASE_URL.trim().isEmpty();
    }

    @NonNull
    private static String base() {
        return BuildConfig.MAIN_FEED_PUBLIC_BASE_URL.trim().replaceAll("/+$", "");
    }

    @NonNull
    public static String activeMatchUrl() {
        return base() + "/cricket/active_match.json";
    }

    @NonNull
    public static String matchDetailUrl(@NonNull String crexKey) {
        String encoded;
        try {
            encoded = URLEncoder.encode(crexKey, "UTF-8").replace("%", "_");
        } catch (UnsupportedEncodingException e) {
            encoded = crexKey.replace("/", "_");
        }
        return String.format(Locale.US, "%s/cricket/match/%s/detail.json", base(), encoded);
    }

    public static void fetchActiveMatchAsync(@NonNull FetchCallback callback) {
        fetchJsonAsync(activeMatchUrl(), callback);
    }

    public static void fetchMatchDetailAsync(@NonNull String crexKey, @NonNull FetchCallback callback) {
        if (crexKey.trim().isEmpty()) {
            callback.onResult(null, "missing_key");
            return;
        }
        fetchJsonAsync(matchDetailUrl(crexKey), callback);
    }

    /** Edge {@code cricket/active_match.json} — same {@code active_match} field as origin poll. */
    @Nullable
    public static ActiveMatch parseActiveMatch(@Nullable JsonObject body) {
        if (body == null) return null;
        try {
            CricketActiveMatchResponse envelope =
                    GSON.fromJson(body, CricketActiveMatchResponse.class);
            return envelope != null ? envelope.getActive_match() : null;
        } catch (Exception ignored) {
            return null;
        }
    }

    @Nullable
    public static CricketMatchDetailResponse.Detail parseMatchDetail(@Nullable JsonObject body) {
        if (body == null) return null;
        try {
            CricketMatchDetailResponse envelope =
                    GSON.fromJson(body, CricketMatchDetailResponse.class);
            return envelope != null ? envelope.getData() : null;
        } catch (Exception ignored) {
            return null;
        }
    }

    public static void saveCricketMatchOnFromEdge(
            @Nullable Context context, @Nullable JsonObject body) {
        if (context == null || body == null) return;
        if (!DailyUpdatesConfigHelper.isCricketEnabled(context)) return;
        try {
            if (body.has("cricket_match_on") && !body.get("cricket_match_on").isJsonNull()) {
                DailyUpdatesConfigHelper.saveCricketMatchOn(
                        context, body.get("cricket_match_on").getAsBoolean());
            }
        } catch (Exception ignored) {
        }
    }

    private static void fetchJsonAsync(@NonNull String url, @NonNull FetchCallback callback) {
        if (!isEnabled()) {
            callback.onResult(null, "r2_disabled");
            return;
        }
        EXEC.execute(() -> callback.onResult(fetchSync(url), null));
    }

    @Nullable
    private static JsonObject fetchSync(@NonNull String url) {
        Request req = new Request.Builder().url(url).get().build();
        try (Response resp = HTTP.newCall(req).execute()) {
            PublicEdgeTelemetry.reportOutboundCall(req, resp);
            if (!resp.isSuccessful() || resp.body() == null) {
                return null;
            }
            String text = resp.body().string();
            if (text == null || text.isEmpty()) {
                return null;
            }
            return GSON.fromJson(text, JsonObject.class);
        } catch (IOException ignored) {
            return null;
        }
    }
}