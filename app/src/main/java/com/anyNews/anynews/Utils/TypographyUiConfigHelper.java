package com.anyNews.anynews.Utils;

import android.content.Context;
import android.text.TextUtils;

import androidx.annotation.Nullable;

import com.anyNews.anynews.Pojo.FullVideoShareCardConfig;
import com.anyNews.anynews.Pojo.PollSurveyColorsConfig;
import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

/**
 * Applies admin Configuration UI fields from R2 {@code typography.json}
 * (schema_version 2+). Idempotent — safe on every revision sync.
 */
public final class TypographyUiConfigHelper {

    private static final Gson GSON = new Gson();
    private static final Type INT_LIST = new TypeToken<List<Integer>>() {}.getType();

    private TypographyUiConfigHelper() {}

    /** @return true when any persisted pref changed */
    public static boolean applyFromTypography(@Nullable Context context, @Nullable JsonObject root) {
        if (context == null || root == null) {
            return false;
        }
        Context app = context.getApplicationContext();
        boolean changed = false;
        int langId =
                jsonInt(root, "language_id", 0) > 0
                        ? jsonInt(root, "language_id", 0)
                        : SharedPrefsData.getInt(app, Constants.LanguageID, Constants.PREF_NAME);

        String engagement = jsonString(root, Constants.ENGAGEMENT_BADGE_COLOR);
        if (!TextUtils.isEmpty(engagement)) {
            EngagementCountHelper.saveColor(app, engagement);
            changed = true;
        }
        JsonElement pollEl = root.get("poll_survey_colors");
        if (pollEl != null && pollEl.isJsonObject()) {
            try {
                PollSurveyColorsConfig cfg =
                        GSON.fromJson(pollEl, PollSurveyColorsConfig.class);
                if (cfg != null) {
                    PollOptionStyleHelper.save(app, cfg);
                    changed = true;
                }
            } catch (Exception ignored) {
            }
        }
        Boolean allowCapture = jsonBool(root, Constants.ALLOW_SCREEN_CAPTURE);
        if (allowCapture != null) {
            ScreenCaptureHelper.saveAllowed(app, allowCapture);
            changed = true;
        }
        JsonElement themeEl = root.get(Constants.THEME_COLOR);
        if (themeEl != null && themeEl.isJsonPrimitive()) {
            String theme = themeEl.getAsString();
            if (!TextUtils.isEmpty(theme)) {
                ThemeColorHelper.saveColor(app, theme);
                changed = true;
            }
        }

        changed |= putIntIfPresent(app, Constants.ACTION_ICON_ROW_OFFSET, jsonIntObj(root, "action_icon_row_offset"));
        changed |= putIntIfPresent(app, Constants.ACTION_ICON_SIZE_DP, jsonIntObj(root, "action_icon_size_dp"));
        Integer gap = jsonIntObj(root, "action_icon_gap_dp");
        if (gap != null) {
            SharedPrefsData.putInt(
                    app,
                    Constants.ACTION_ICON_GAP_DP,
                    FlipperAdapter.clampActionIconGapDp(gap),
                    Constants.PREF_NAME);
            changed = true;
        }
        Integer fullGap = jsonIntObj(root, "full_side_action_gap_dp");
        if (fullGap != null) {
            SharedPrefsData.putInt(
                    app,
                    Constants.FULL_SIDE_ACTION_GAP_DP,
                    FlipperAdapter.clampFullSideActionGapDp(fullGap),
                    Constants.PREF_NAME);
            changed = true;
        }
        changed |= putIntIfPresent(app, Constants.LIKE_CIRCLE_SIZE_DP, jsonIntObj(root, "like_circle_size_dp"));
        Integer magShare = jsonIntObj(root, "magazine_share_icon_size_dp");
        if (magShare != null) {
            SharedPrefsData.putInt(
                    app,
                    Constants.MAGAZINE_SHARE_ICON_SIZE_DP,
                    FooterStyleHelper.clampMagazineShareIconDp(magShare),
                    Constants.PREF_NAME);
            changed = true;
        }
        Integer footerWa = jsonIntObj(root, "footer_whatsapp_icon_size_dp");
        if (footerWa != null) {
            SharedPrefsData.putInt(
                    app,
                    Constants.FOOTER_WHATSAPP_ICON_SIZE_DP,
                    FooterStyleHelper.clampFooterWhatsappIconDp(footerWa),
                    Constants.PREF_NAME);
            changed = true;
        }
        changed |= putIntIfPresent(app, Constants.TITLE_BODY_GAP_DP, jsonIntObj(root, "title_body_gap_dp"));
        changed |= putIntIfPresent(
                app, Constants.CONTENT_BLOCK_OFFSET_DP, jsonIntObj(root, "content_block_offset_dp"));

        Boolean waLegacy = jsonBool(root, "action_row_whatsapp_enabled");
        Boolean waFull = jsonBool(root, "action_row_whatsapp_full_enabled");
        if (waLegacy != null || waFull != null) {
            ActionRowWhatsappConfig.saveFromServer(app, waLegacy, waFull);
            changed = true;
        }

        Boolean searchEng = jsonBool(root, "search_icon_on_engagement");
        Boolean searchToggle = jsonBool(root, "search_icon_on_toggle");
        Integer searchSize = jsonIntObj(root, "search_icon_size_dp");
        if (SearchIconConfig.saveFromServer(app, searchEng, searchToggle, searchSize)) {
            changed = true;
        }

        Boolean legacyAuto = jsonBool(root, Constants.VIDEO_AUTOPLAY_ENABLED);
        Boolean fullAuto = jsonBool(root, Constants.VIDEO_AUTOPLAY_FULL_ENABLED);
        Boolean halfAuto = jsonBool(root, Constants.VIDEO_AUTOPLAY_HALF_ENABLED);
        if (legacyAuto != null || fullAuto != null || halfAuto != null) {
            VideoAutoplayConfig.saveFromServer(app, legacyAuto, fullAuto, halfAuto);
            changed = true;
        }
        JsonElement feedPlayer = root.get(Constants.FEED_VIDEO_PLAYER);
        if (feedPlayer != null && feedPlayer.isJsonPrimitive()) {
            if (FeedVideoPlayerConfig.saveFromServer(app, feedPlayer.getAsString())) {
                changed = true;
            }
        }

        Boolean ttsOn = jsonBool(root, "tts_enabled");
        Boolean ttsImg = jsonBool(root, "tts_speaker_on_image");
        Boolean ttsEng = jsonBool(root, "tts_speaker_on_engagement");
        String ttsLocale = jsonString(root, "tts_locale");
        String ttsVoice = jsonString(root, "tts_voice");
        String ttsEngine = jsonString(root, "tts_engine");
        if (ttsOn != null
                || ttsImg != null
                || ttsEng != null
                || ttsLocale != null
                || ttsVoice != null
                || ttsEngine != null) {
            ArticleTtsConfigHelper.saveFromServer(
                    app, ttsOn, ttsImg, ttsEng, ttsLocale, ttsVoice, ttsEngine);
            changed = true;
        }

        changed |= putBoolIfPresent(app, Constants.ENABLE_VIDEO_POST, jsonBool(root, "enable_video_post"));
        changed |= putBoolIfPresent(app, Constants.ENABLE_ARTICLE_POST, jsonBool(root, "enable_article_post"));
        changed |= putBoolIfPresent(app, Constants.ENABLE_FULL_POST, jsonBool(root, "enable_full_post"));
        ReporterPostGateHelper.saveFromSplash(
                app,
                jsonBool(root, "require_full_profile_to_post"),
                jsonBool(root, "show_writer_photo_on_cards"));

        JsonElement footerStyle = root.get("footer_style");
        if (footerStyle != null) {
            SharedPrefsData.putString(
                    app, Constants.FOOTER_STYLE, GSON.toJson(footerStyle), Constants.PREF_NAME);
            changed = true;
        }
        JsonElement writerStrip = root.get("writer_strip_style");
        if (writerStrip != null) {
            SharedPrefsData.putString(
                    app, Constants.WRITER_STRIP_STYLE, GSON.toJson(writerStrip), Constants.PREF_NAME);
            changed = true;
        }
        JsonElement shareCard = root.get("full_video_share_card");
        if (shareCard != null && shareCard.isJsonObject()) {
            try {
                FullVideoShareCardConfig cfg =
                        GSON.fromJson(shareCard, FullVideoShareCardConfig.class);
                if (cfg != null) {
                    FullVideoShareCardHelper.save(app, cfg);
                    changed = true;
                }
            } catch (Exception ignored) {
            }
        }

        changed |= applyPushAppearance(app, root);

        Boolean showRep = jsonBool(root, "show_reporter_login");
        List<Integer> repLangs = parseIntList(root.get("reporter_login_languages"));
        if (showRep != null || repLangs != null) {
            ReporterLoginVisibility.save(app, showRep, repLangs, langId);
            changed = true;
        }

        String tapMode = jsonString(root, "news_tap_mode");
        Integer halfPct = jsonIntObj(root, "news_tap_half_upper_pct");
        Integer fullPct = jsonIntObj(root, "news_tap_full_upper_pct");
        Integer railPct = jsonIntObj(root, "news_tap_full_right_rail_pct");
        Boolean halfHideEng = jsonBool(root, "news_tap_half_hide_engagement");
        if (tapMode != null
                || halfPct != null
                || fullPct != null
                || railPct != null
                || halfHideEng != null) {
            NewsTapModeConfig.saveFromServer(
                    app, tapMode, halfPct, fullPct, railPct, halfHideEng);
            changed = true;
        }

        Boolean hideDist = jsonBool(root, "hide_district_on_main_feed");
        Boolean rewardsMaster = jsonBool(root, "rewards_master");
        Boolean rewardsSlot = jsonBool(root, "rewards_in_main_feed_slot");
        Boolean keepRewards = jsonBool(root, "keep_rewards_after_join");
        Boolean flashSlot = jsonBool(root, "flash_news_in_main_feed_slot");
        Boolean showBoth = jsonBool(root, "show_flash_and_rewards_together");
        if (hideDist != null
                || rewardsMaster != null
                || rewardsSlot != null
                || keepRewards != null
                || flashSlot != null
                || showBoth != null) {
            DistrictPinVisibilityConfig.saveFromServer(
                    app,
                    hideDist,
                    rewardsMaster,
                    rewardsSlot,
                    null,
                    flashSlot,
                    keepRewards,
                    showBoth);
            changed = true;
        }
        Boolean locPill = jsonBool(root, "location_pill_opens_local_feed");
        if (locPill != null) {
            DistrictPinVisibilityConfig.saveLocationPillOpensLocalFromServer(app, locPill);
            changed = true;
        }
        Boolean walletProf = jsonBool(root, "show_wallet_in_profile");
        if (walletProf != null) {
            DistrictPinVisibilityConfig.saveWalletVisibilityFromServer(app, walletProf);
            changed = true;
        }
        String flashLabel = jsonString(root, "flash_news_chip_label");
        if (!TextUtils.isEmpty(flashLabel)) {
            FlashNewsChipHelper.saveLabelFromServer(app, flashLabel);
            changed = true;
        }
        Integer pairSize = jsonIntObj(root, "dual_chip_size_dp");
        Integer pairLeft = jsonIntObj(root, "dual_chip_shift_left_dp");
        Integer pairUp = jsonIntObj(root, "dual_chip_shift_up_dp");
        if (pairSize != null || pairLeft != null || pairUp != null) {
            DistrictPinVisibilityConfig.savePairLayoutFromServer(app, pairSize, pairLeft, pairUp);
            changed = true;
        }

        String repFrom = jsonString(root, "reporter_articles_from_date");
        Boolean bannerActive = jsonBool(root, "reporter_payment_banner_active");
        String bannerText = jsonString(root, "reporter_payment_banner_text");
        Boolean histActive = jsonBool(root, "reporter_payment_history_notice_active");
        String histText = jsonString(root, "reporter_payment_history_notice_text");
        if (repFrom != null
                || bannerActive != null
                || bannerText != null
                || histActive != null
                || histText != null) {
            ReporterPaymentAppConfig.saveFromServer(
                    app, repFrom, bannerActive, bannerText, histActive, histText);
            changed = true;
        }

        ProfileHubConfigHelper.saveFromSplash(
                app,
                jsonBool(root, "categories_in_footer"),
                jsonBool(root, "show_header_profile_icon"),
                jsonBool(root, "enable_status_videos"),
                jsonBool(root, "profile_show_bookmarks"),
                jsonBool(root, "profile_show_referral"),
                jsonBool(root, "profile_show_settings_row"),
                jsonIntObj(root, "profile_header_icon_size_dp"),
                jsonIntObj(root, "profile_category_icon_size_dp"),
                jsonIntObj(root, "profile_menu_text_size_sp"),
                jsonIntObj(root, "footer_plus_icon_size_dp"),
                jsonBool(root, "footer_show_reload"),
                jsonBool(root, "footer_show_special"),
                jsonBool(root, "footer_show_plus"),
                jsonBool(root, "footer_show_profile"),
                jsonBool(root, "footer_show_bookmarks"),
                jsonBool(root, "settings_show_notifications"),
                jsonBool(root, "settings_show_video_autoplay"),
                jsonBool(root, "settings_show_night_mode"),
                jsonBool(root, "settings_show_local_stories"));
        String bdayTpl = jsonString(root, "birthday_template_id");
        String bdayUrl = jsonString(root, "birthday_template_image_url");
        if (bdayTpl != null || bdayUrl != null) {
            ProfileHubConfigHelper.saveBirthdayTemplate(app, bdayTpl, bdayUrl);
            changed = true;
        }
        Boolean bdayOn = jsonBool(root, "enable_birthday_special");
        if (bdayOn != null) {
            SharedPrefsData.putBool(app, Constants.ENABLE_BIRTHDAY_SPECIAL, bdayOn, Constants.PREF_NAME);
            changed = true;
        }

        return changed;
    }

    private static boolean applyPushAppearance(Context app, JsonObject root) {
        boolean changed = false;
        Boolean showImg = jsonBool(root, "pn_show_article_image");
        if (showImg != null) {
            SharedPrefsData.putBool(app, Constants.PN_SHOW_ARTICLE_IMAGE, showImg, Constants.PREF_NAME);
            changed = true;
        }
        String style = jsonString(root, "pn_style_mode");
        if (!TextUtils.isEmpty(style)) {
            SharedPrefsData.putString(app, Constants.PN_STYLE_MODE, style, Constants.PREF_NAME);
            changed = true;
        }
        String largeIcon = jsonString(root, "pn_large_icon_url");
        if (largeIcon != null) {
            SharedPrefsData.putString(app, Constants.PN_LARGE_ICON_URL, largeIcon, Constants.PREF_NAME);
            changed = true;
        }
        Boolean includeLogo = jsonBool(root, "push_include_logo_default");
        if (includeLogo != null) {
            SharedPrefsData.putBool(app, Constants.PN_INCLUDE_LOGO_DEFAULT, includeLogo, Constants.PREF_NAME);
            changed = true;
        }
        changed |= putIntIfPresent(app, Constants.PN_LEFT_ICON_SIZE_DP, jsonIntObj(root, "pn_left_icon_size_dp"));
        changed |= putIntIfPresent(app, Constants.PN_THUMB_SIZE_DP, jsonIntObj(root, "pn_thumb_size_dp"));
        changed |= putIntIfPresent(app, Constants.PN_TITLE_SIZE_SP, jsonIntObj(root, "pn_title_size_sp"));
        return changed;
    }

    @Nullable
    private static List<Integer> parseIntList(@Nullable JsonElement el) {
        if (el == null || !el.isJsonArray()) {
            return null;
        }
        try {
            return GSON.fromJson(el, INT_LIST);
        } catch (Exception e) {
            JsonArray arr = el.getAsJsonArray();
            List<Integer> out = new ArrayList<>();
            for (JsonElement item : arr) {
                if (item != null && item.isJsonPrimitive()) {
                    try {
                        out.add(item.getAsInt());
                    } catch (Exception ignored) {
                    }
                }
            }
            return out;
        }
    }

    private static boolean putIntIfPresent(Context app, String key, @Nullable Integer value) {
        if (value == null) {
            return false;
        }
        SharedPrefsData.putInt(app, key, value, Constants.PREF_NAME);
        return true;
    }

    private static boolean putBoolIfPresent(Context app, String key, @Nullable Boolean value) {
        if (value == null) {
            return false;
        }
        SharedPrefsData.putBool(app, key, value, Constants.PREF_NAME);
        return true;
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

    @Nullable
    private static Integer jsonIntObj(JsonObject o, String key) {
        JsonElement el = o.get(key);
        if (el == null || el.isJsonNull() || !el.isJsonPrimitive()) {
            return null;
        }
        try {
            return el.getAsInt();
        } catch (Exception ignored) {
            return null;
        }
    }

    private static int jsonInt(JsonObject o, String key, int fallback) {
        Integer n = jsonIntObj(o, key);
        return n != null ? n : fallback;
    }

    @Nullable
    private static String jsonString(JsonObject o, String key) {
        JsonElement el = o.get(key);
        if (el == null || el.isJsonNull() || !el.isJsonPrimitive()) {
            return null;
        }
        try {
            return el.getAsString();
        } catch (Exception ignored) {
            return null;
        }
    }
}