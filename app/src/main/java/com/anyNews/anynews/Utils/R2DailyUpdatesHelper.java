package com.anyNews.anynews.Utils;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.anyNews.anynews.BuildConfig;
import com.google.gson.Gson;
import com.google.gson.JsonObject;

import java.io.IOException;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

/**
 * Static Daily Updates bundle on feed-dev R2 ({@code daily/lang/.../page/0.json}).
 * Same JSON shape as {@code GET /app/v3/public/daily_updates}.
 */
public final class R2DailyUpdatesHelper {

    private static final Gson GSON = new Gson();
    private static final OkHttpClient HTTP = new OkHttpClient.Builder().build();
    private static final ExecutorService EXEC = Executors.newSingleThreadExecutor();

    public interface FetchCallback {
        void onResult(@Nullable JsonObject body, @Nullable String failureReason);
    }

    private R2DailyUpdatesHelper() {
    }

    public static boolean isEnabled() {
        return BuildConfig.USE_R2_MAIN_FEED
                && BuildConfig.MAIN_FEED_PUBLIC_BASE_URL != null
                && !BuildConfig.MAIN_FEED_PUBLIC_BASE_URL.trim().isEmpty();
    }

    @NonNull
    public static String bundleUrl(int languageId, int stateId, int distId) {
        String base = BuildConfig.MAIN_FEED_PUBLIC_BASE_URL.trim().replaceAll("/+$", "");
        final int lang = Math.max(0, languageId);
        if (stateId > 0 || distId > 0) {
            return String.format(
                    Locale.US,
                    "%s/daily/lang/%d/geo/%d_%d/page/0.json",
                    base,
                    lang,
                    Math.max(0, stateId),
                    Math.max(0, distId));
        }
        return String.format(Locale.US, "%s/daily/lang/%d/page/0.json", base, lang);
    }

    /**
     * Telugu hub chrome: one national CDN object for cricket/fuel/stock/etc.
     * District geo bundles are only for {@code local_headlines} (Mana Zilla).
     */
    @NonNull
    public static String primaryBundleUrl(int languageId, int stateId, int distId) {
        final int lang = Math.max(0, languageId);
        if (lang == DailyUpdatesConfigHelper.TELUGU_LANGUAGE_ID) {
            return bundleUrl(lang, 0, 0);
        }
        return bundleUrl(lang, stateId, distId);
    }

    @NonNull
    private static String geoHeadlinesUrl(int languageId, int stateId, int distId) {
        if (stateId <= 0 && distId <= 0) return "";
        return bundleUrl(languageId, stateId, distId);
    }

    public static void fetchAsync(
            int languageId,
            int stateId,
            int distId,
            @NonNull FetchCallback callback) {
        if (!isEnabled()) {
            callback.onResult(null, "r2_disabled");
            return;
        }
        final String url = primaryBundleUrl(languageId, stateId, distId);
        final String geoHeadlines = geoHeadlinesUrl(languageId, stateId, distId);
        EXEC.execute(
                () -> {
                    JsonObject body = fetchSync(url);
                    if (body != null
                            && body.has("success")
                            && body.get("success").isJsonPrimitive()
                            && body.get("success").getAsBoolean()) {
                        if (!geoHeadlines.isEmpty()) {
                            body = mergeGeoLocalHeadlines(body, fetchSync(geoHeadlines));
                        }
                        callback.onResult(body, null);
                        return;
                    }
                    if (stateId > 0 || distId > 0) {
                        JsonObject national = fetchSync(bundleUrl(languageId, 0, 0));
                        if (national != null
                                && national.has("success")
                                && national.get("success").isJsonPrimitive()
                                && national.get("success").getAsBoolean()) {
                            if (!geoHeadlines.isEmpty()) {
                                national = mergeGeoLocalHeadlines(national, fetchSync(geoHeadlines));
                            }
                            callback.onResult(national, null);
                            return;
                        }
                    }
                    callback.onResult(null, "r2_miss");
                });
    }

    @NonNull
    private static JsonObject mergeGeoLocalHeadlines(
            @NonNull JsonObject national, @Nullable JsonObject geo) {
        if (geo == null
                || !geo.has("local_headlines")
                || geo.get("local_headlines").isJsonNull()) {
            return national;
        }
        JsonObject merged = national.deepCopy();
        merged.add("local_headlines", geo.get("local_headlines"));
        return merged;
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
            if (text == null || text.trim().isEmpty()) {
                return null;
            }
            return GSON.fromJson(text, JsonObject.class);
        } catch (IOException e) {
            return null;
        }
    }
}