package com.anyNews.anynews.Utils;

import android.text.TextUtils;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Patches public edge / lean Mongo rows into the shape {@link FlipperAdapter}
 * expects (same aliases as {@code List_All_Articles} on the server).
 */
public final class EdgeFeedPostNormalizer {

    private EdgeFeedPostNormalizer() {
    }

    public static void normalizeAll(@Nullable List<ModelClass.Datum> items) {
        if (items == null) return;
        for (ModelClass.Datum d : items) {
            normalize(d);
        }
    }

    public static void normalize(@Nullable ModelClass.Datum d) {
        if (d == null) return;

        // Public edge projection omits sub_post_id; comment/like APIs expect 1 (server default).
        if (d.getSubPostId() == null || d.getSubPostId() <= 0) {
            d.setSubPostId(1L);
        }

        if (TextUtils.isEmpty(clean(d.getVideoUrl())) && !TextUtils.isEmpty(clean(d.getVideo()))) {
            d.setVideoUrl(clean(d.getVideo()));
        }
        if (TextUtils.isEmpty(clean(d.getVideoUrl())) && d.getVideos() != null && !d.getVideos().isEmpty()) {
            for (Object o : d.getVideos()) {
                if (o == null) {
                    continue;
                }
                String fromList = clean(o instanceof String ? (String) o : String.valueOf(o));
                if (!TextUtils.isEmpty(fromList)) {
                    d.setVideoUrl(fromList);
                    break;
                }
            }
        }
        String inferred = inferMediaType(d);
        String currentMt = clean(d.getMediaType());
        if (TextUtils.isEmpty(currentMt)) {
            if (!TextUtils.isEmpty(inferred)) {
                d.setMediaType(inferred);
            }
        }
        if (TextUtils.isEmpty(clean(d.getPostType()))) {
            d.setPostType(inferPostTypeAlias(d));
        }
        // Do not overwrite server media_type — Play Store Flipper routes on 3/4/5/6 only.
        if (d.getThumbnails() == null || d.getThumbnails().isEmpty()) {
            String thumbOnly = clean(d.getThumbnail());
            if (TextUtils.isEmpty(thumbOnly)) {
                thumbOnly = clean(d.getVideoThumb());
            }
            if (TextUtils.isEmpty(thumbOnly)) {
                thumbOnly = clean(d.getThumbImage());
            }
            if (!TextUtils.isEmpty(thumbOnly) && !StatusVideoMedia.isStreamOnlyUrl(thumbOnly)) {
                ArrayList<Object> thumbs = new ArrayList<>(1);
                thumbs.add(thumbOnly);
                d.setThumbnails(thumbs);
            }
        }
        if (d.getImages() == null || d.getImages().isEmpty()) {
            String hero = clean(d.getImage());
            if (TextUtils.isEmpty(hero)) {
                hero = clean(d.getFullImage());
            }
            if (TextUtils.isEmpty(hero)) {
                hero = clean(d.getThumbImage());
            }
            if (TextUtils.isEmpty(hero)) {
                hero = clean(d.getVideoThumb());
            }
            if (TextUtils.isEmpty(hero)) {
                hero = clean(d.getThumbnail());
            }
            if (TextUtils.isEmpty(hero) && d.getThumbnails() != null && !d.getThumbnails().isEmpty()) {
                Object t0 = d.getThumbnails().get(0);
                hero = clean(t0 instanceof String ? (String) t0 : String.valueOf(t0));
            }
            if (!TextUtils.isEmpty(hero) && !StatusVideoMedia.isStreamOnlyUrl(hero)) {
                ArrayList<String> imgs = new ArrayList<>(1);
                imgs.add(hero);
                d.setImages(imgs);
            }
        }
        if (TextUtils.isEmpty(clean(d.getBackgroundImage()))) {
            String bg = null;
            if (d.getImages() != null && !d.getImages().isEmpty()) {
                bg = clean(d.getImages().get(0));
            }
            if (TextUtils.isEmpty(bg)) {
                bg = clean(d.getThumbnail());
            }
            if (!TextUtils.isEmpty(bg) && !StatusVideoMedia.isStreamOnlyUrl(bg)) {
                d.setBackgroundImage(bg);
            }
        }
        final String videoUrl = clean(d.getVideoUrl());
        String thumb = clean(d.getThumbnail());
        if (!TextUtils.isEmpty(thumb)) {
            if (StatusVideoMedia.isStreamOnlyUrl(thumb)
                    || (!TextUtils.isEmpty(videoUrl) && thumb.equalsIgnoreCase(videoUrl))) {
                d.setThumbnail(null);
            }
        }
        if (TextUtils.isEmpty(clean(d.getThumbnail()))) {
            String resolved = StatusVideoMedia.resolveThumbnailUrl(d);
            if (TextUtils.isEmpty(resolved)) {
                resolved = StatusVideoMedia.resolveFeedVideoPosterUrl(d);
            }
            if (!TextUtils.isEmpty(resolved) && !StatusVideoMedia.isStreamOnlyUrl(resolved)) {
                d.setThumbnail(resolved);
                if (TextUtils.isEmpty(clean(d.getVideoThumb()))) {
                    d.setVideoThumb(resolved);
                }
            }
        }
        // Lean public-edge rows often omit is_source; FlipperAdapter must not unbox null.
        if (d.getIs_source() == null) {
            d.setIs_source(Boolean.FALSE);
        }
        if (TextUtils.isEmpty(clean(d.getWriterName()))) {
            d.setWriterName("Journalist");
        } else {
            d.setWriterName(AutoNewsBylineHelper.displayWriterName(d.getWriterName()));
        }
        if (TextUtils.isEmpty(clean(d.getRole()))) {
            d.setRole("Reporter");
        }
        // Keep server writer_profile when present; only fill generic avatar when still empty.
        if (TextUtils.isEmpty(clean(d.getWriterProfile()))) {
            d.setWriterProfile(MediaUrl.DEFAULT_PROFILE);
        }
        if (TextUtils.isEmpty(clean(d.getDownloadUrl())) && d.getVideos() != null) {
            for (Object o : d.getVideos()) {
                String c = clean(o instanceof String ? (String) o : String.valueOf(o));
                if (!TextUtils.isEmpty(c) && c.toLowerCase(Locale.US).contains(".mp4")) {
                    d.setDownloadUrl(c);
                    break;
                }
            }
        }
        rewriteBrokenMediaOciHosts(d);
        ensurePrimaryFeedImage(d);
    }

    /**
     * Bind {@code images[0]} from the full fallback chain so FlipperAdapter can keep using
     * {@code getImages().get(0)} without missing wifi / thumbnail mirrors.
     */
    private static void ensurePrimaryFeedImage(@NonNull ModelClass.Datum d) {
        List<String> chain = FeedImageUrls.candidates(d);
        if (chain.isEmpty()) {
            return;
        }
        ArrayList<String> imgs = new ArrayList<>(chain.size());
        imgs.addAll(chain);
        d.setImages(imgs);
        if (TextUtils.isEmpty(clean(d.getImage()))) {
            d.setImage(imgs.get(0));
        }
    }

    /**
     * R2 snapshots paint {@code images} as media.anynews.co.in/oci/… but cache misses hit the
     * API oci proxy (503). The same object key is served on r2media.anynews.co.in.
     */
    private static void rewriteBrokenMediaOciHosts(@NonNull ModelClass.Datum d) {
        if (d.getWifiImages() != null && !d.getWifiImages().isEmpty()) {
            ArrayList<String> wifi = new ArrayList<>(d.getWifiImages().size());
            for (String u : d.getWifiImages()) {
                String fixed = FeedImageUrls.normalizeUrl(clean(u));
                if (!TextUtils.isEmpty(fixed)) {
                    wifi.add(fixed);
                }
            }
            if (!wifi.isEmpty()) {
                d.setWifiImages(wifi);
            }
        }
        if (d.getImages() != null && !d.getImages().isEmpty()) {
            ArrayList<String> rewritten = new ArrayList<>(d.getImages().size());
            for (String u : d.getImages()) {
                String fixed = FeedImageUrls.normalizeUrl(clean(u));
                if (!TextUtils.isEmpty(fixed)) {
                    rewritten.add(fixed);
                }
            }
            if (!rewritten.isEmpty()) {
                d.setImages(rewritten);
            }
        }
        String bg = FeedImageUrls.normalizeUrl(clean(d.getBackgroundImage()));
        if (!TextUtils.isEmpty(bg)) {
            d.setBackgroundImage(bg);
        }
        String thumb = FeedImageUrls.normalizeUrl(clean(d.getThumbnail()));
        if (!TextUtils.isEmpty(thumb)) {
            d.setThumbnail(thumb);
        }
        String hero = FeedImageUrls.normalizeUrl(clean(d.getImage()));
        if (!TextUtils.isEmpty(hero)) {
            d.setImage(hero);
        }
        String full = FeedImageUrls.normalizeUrl(clean(d.getFullImage()));
        if (!TextUtils.isEmpty(full)) {
            d.setFullImage(full);
        }
    }

    private static String inferMediaType(ModelClass.Datum d) {
        String pt = clean(d.getPostType());
        if (TextUtils.isEmpty(pt)) {
            return "";
        }
        boolean youtube = StatusVideoMedia.resolveYoutubeId(d) != null;
        if ("full_video".equalsIgnoreCase(pt)) {
            return youtube ? "6" : "5";
        }
        if ("normal_video".equalsIgnoreCase(pt)) {
            return youtube ? "4" : "3";
        }
        return "";
    }

  /** R2 / lean edge rows may omit post_type — flip settle must not NPE. */
    @NonNull
    private static String inferPostTypeAlias(@NonNull ModelClass.Datum d) {
        String mt = clean(d.getMediaType());
        if (!TextUtils.isEmpty(mt)) {
            switch (mt) {
                case "6":
                case "5":
                    return "full_video";
                case "4":
                case "3":
                    return "normal_video";
                case "2":
                    return "full_image";
                case "1":
                default:
                    return "normal_image";
            }
        }
        if (!TextUtils.isEmpty(clean(d.getVideoUrl()))
                || StatusVideoMedia.resolveYoutubeId(d) != null) {
            return "normal_video";
        }
        if (!TextUtils.isEmpty(clean(d.getFullImage()))) {
            return "full_image";
        }
        return "normal_image";
    }

    @Nullable
    private static String clean(@Nullable String raw) {
        if (raw == null) return null;
        String t = raw.trim();
        if (t.isEmpty() || "null".equalsIgnoreCase(t) || "undefined".equalsIgnoreCase(t)) {
            return null;
        }
        return t;
    }
}