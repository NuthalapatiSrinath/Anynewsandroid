package com.anyNews.anynews.Utils;

import android.content.Context;
import android.content.Intent;
import android.text.TextUtils;
import android.util.Log;

import androidx.annotation.Nullable;

import com.anyNews.anynews.BuildConfig;
import com.anyNews.anynews.Pojo.LanguageFontConfig;
import com.anyNews.anynews.Pojo.PublicEdgeFeedResponse;
import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * After R2 main page/0, compare {@code meta.typography_revision} with local prefs;
 * on mismatch GET {@code config/lang/{lang}/typography.json} and apply fonts silently.
 */
public final class TypographyFeedSyncHelper {

    public static final String TAG = "AnyNewsTypoFeed";
    /** Local broadcast after prefs updated — HomePage may refresh the flip feed. */
    public static final String ACTION_TYPOGRAPHY_APPLIED =
            "com.anyNews.anynews.TYPOGRAPHY_CONFIG_APPLIED";
    private static final Gson GSON = new Gson();
    private static final Type MAP_TYPE =
            new TypeToken<Map<String, LanguageFontConfig>>() {}.getType();
    private static final Type URL_MAP_TYPE =
            new TypeToken<Map<String, String>>() {}.getType();
    private static final ExecutorService EXEC =
            Executors.newSingleThreadExecutor(r -> {
                Thread t = new Thread(r, "typography-feed-sync");
                t.setDaemon(true);
                return t;
            });

    private TypographyFeedSyncHelper() {
    }

    public static void maybeSyncAfterMainPage0(
            @Nullable Context context,
            @Nullable PublicEdgeFeedResponse body) {
        if (!FontSettingsHelper.APPLY_REMOTE_FONT_SETTINGS) {
            return;
        }
        if (context == null || body == null) {
            return;
        }
        int lang =
                body.getLanguage_id() != null && body.getLanguage_id() > 0
                        ? body.getLanguage_id()
                        : SharedPrefsData.getInt(
                                context, Constants.LanguageID, Constants.PREF_NAME);
        if (lang <= 0) {
            lang = 3;
        }
        final int edgeRev = readEdgeTypographyRevision(body);
        if (edgeRev < 0) {
            return;
        }
        final int localRev = FontSettingsHelper.getStoredTypographyRevision(context, lang);
        if (edgeRev == localRev) {
            return;
        }
        final int langId = lang;
        EXEC.execute(
                () -> fetchAndApply(context.getApplicationContext(), langId, edgeRev));
    }

    private static int readEdgeTypographyRevision(PublicEdgeFeedResponse body) {
        Integer direct = body.getTypography_revision();
        if (direct != null && direct >= 0) {
            return direct;
        }
        PublicEdgeFeedResponse.FeedMeta meta = body.getMeta();
        if (meta != null && meta.getTypography_revision() != null) {
            return Math.max(0, meta.getTypography_revision());
        }
        return -1;
    }

    private static void fetchAndApply(Context app, int langId, int expectedRev) {
        if (!canUseFeedBase()) {
            return;
        }
        String base = BuildConfig.MAIN_FEED_PUBLIC_BASE_URL.trim().replaceAll("/+$", "");
        String url = base + "/config/lang/" + langId + "/typography.json";
        try {
            String json = BootstrapUrlRetryHelper.fetchStringOnce(url);
            if (json == null) {
                scheduleTypographyRetry(app, langId, expectedRev, url);
            } else {
                applyTypographyJson(app, langId, expectedRev, json);
            }
        } catch (Exception e) {
            Log.w(TAG, "typography config fetch failed, scheduling retry", e);
            scheduleTypographyRetry(app, langId, expectedRev, url);
        }
    }

    private static void scheduleTypographyRetry(
            Context app, int langId, int expectedRev, String url) {
        BootstrapUrlRetryHelper.scheduleBackgroundRetry(
                "typography:" + langId,
                url,
                json -> applyTypographyJson(app, langId, expectedRev, json));
    }

    private static void applyTypographyJson(
            Context app, int langId, int expectedRev, @Nullable String json) {
        if (json == null || json.trim().isEmpty()) {
            return;
        }
        try {
            JsonObject root = GSON.fromJson(json, JsonObject.class);
            if (root == null) {
                return;
            }
            int remoteRev = jsonInt(root, "typography_revision", -1);
            if (remoteRev >= 0 && remoteRev != expectedRev) {
                expectedRev = remoteRev;
            }
            if (remoteRev >= 0) {
                int localRev = FontSettingsHelper.getStoredTypographyRevision(app, langId);
                if (localRev == remoteRev) {
                    return;
                }
            }
            JsonElement fontsEl = root.get("language_font_settings");
            if (fontsEl != null && fontsEl.isJsonObject()) {
                Map<String, LanguageFontConfig> fontMap =
                        GSON.fromJson(fontsEl, MAP_TYPE);
                if (fontMap != null && !fontMap.isEmpty()) {
                    FontSettingsHelper.saveLanguageFontSettings(app, fontMap);
                }
            }
            JsonElement urlsEl = root.get("custom_font_urls");
            if (urlsEl != null && urlsEl.isJsonObject()) {
                Map<String, String> urls = GSON.fromJson(urlsEl, URL_MAP_TYPE);
                FontSettingsHelper.saveCustomFontUrls(app, urls);
                FontSettingsHelper.prefetchCustomFonts(app);
            }
            boolean uiChanged = TypographyUiConfigHelper.applyFromTypography(app, root);
            applyRuntimeFlagsFromTypography(app, root);
            FontSettingsHelper.saveTypographyRevision(app, langId, expectedRev);
            if (uiChanged) {
                try {
                    Intent applied = new Intent(ACTION_TYPOGRAPHY_APPLIED);
                    applied.putExtra("language_id", langId);
                    applied.putExtra("typography_revision", expectedRev);
                    androidx.localbroadcastmanager.content.LocalBroadcastManager.getInstance(app)
                            .sendBroadcast(applied);
                } catch (Exception ignored) {
                }
            }
            Log.d(
                    TAG,
                    "applied typography from R2 lang="
                            + langId
                            + " revision="
                            + expectedRev);
        } catch (Exception e) {
            Log.w(TAG, "typography apply failed", e);
        }
    }

    private static int jsonInt(JsonObject o, String key, int fallback) {
        JsonElement el = o.get(key);
        if (el == null || !el.isJsonPrimitive()) {
            return fallback;
        }
        try {
            return el.getAsInt();
        } catch (Exception ignored) {
            return fallback;
        }
    }

    /**
     * Global admin flags mirrored on R2 typography.json (all languages share the
     * same values; revision bump republishes every lang file).
     */
    static void applyRuntimeFlagsFromTypography(Context app, JsonObject root) {
        if (app == null || root == null) {
            return;
        }
        Boolean legacy = jsonBool(root, Constants.VIDEO_AUTOPLAY_ENABLED);
        Boolean full = jsonBool(root, Constants.VIDEO_AUTOPLAY_FULL_ENABLED);
        Boolean half = jsonBool(root, Constants.VIDEO_AUTOPLAY_HALF_ENABLED);
        if (legacy != null || full != null || half != null) {
            VideoAutoplayConfig.saveFromServer(app, legacy, full, half);
        }
        JsonElement feedPlayerEl = root.get(Constants.FEED_VIDEO_PLAYER);
        if (feedPlayerEl != null && feedPlayerEl.isJsonPrimitive()) {
            try {
                FeedVideoPlayerConfig.saveFromServer(app, feedPlayerEl.getAsString());
            } catch (Exception ignored) {
            }
        }
    }

    @Nullable
    private static Boolean jsonBool(JsonObject o, String key) {
        JsonElement el = o.get(key);
        if (el == null || el.isJsonNull() || !el.isJsonPrimitive()) {
            return null;
        }
        try {
            return el.getAsBoolean();
        } catch (Exception ignored) {
            return null;
        }
    }

    private static boolean canUseFeedBase() {
        return BuildConfig.MAIN_FEED_PUBLIC_BASE_URL != null
                && !BuildConfig.MAIN_FEED_PUBLIC_BASE_URL.trim().isEmpty();
    }
}