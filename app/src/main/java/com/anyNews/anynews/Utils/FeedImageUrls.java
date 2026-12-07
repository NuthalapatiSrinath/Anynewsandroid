package com.anyNews.anynews.Utils;

import android.text.TextUtils;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;

/**
 * Best-effort feed hero image URLs with fallbacks when edge JSON or CDN paths break.
 */
public final class FeedImageUrls {

    private static final String BROKEN_OCI_PREFIX = "https://media.anynews.co.in/oci/";
    private static final String R2_OCI_PREFIX = "https://r2media.anynews.co.in/oci/";

    private FeedImageUrls() {
    }

    /** Primary URL for FlipperAdapter {@code images[0]} binding. */
    @Nullable
    public static String primary(@Nullable ModelClass.Datum d) {
        List<String> chain = candidates(d);
        if (chain.isEmpty()) {
            return null;
        }
        for (String candidate : chain) {
            if (!TextUtils.isEmpty(candidate) && !isBrokenMediaOciHost(candidate)) {
                return candidate;
            }
        }
        return chain.get(0);
    }

    static boolean isBrokenMediaOciHost(@Nullable String url) {
        if (TextUtils.isEmpty(url)) {
            return false;
        }
        return url.regionMatches(true, 0, BROKEN_OCI_PREFIX, 0, BROKEN_OCI_PREFIX.length());
    }

    /** Ordered fallbacks: images → wifi_images → thumbnail fields (deduped). */
    @NonNull
    public static List<String> candidates(@Nullable ModelClass.Datum d) {
        LinkedHashSet<String> out = new LinkedHashSet<>();
        if (d == null) {
            return new ArrayList<>();
        }
        addList(out, d.getImages());
        addList(out, d.getWifiImages());
        addScalar(out, d.getImage());
        addScalar(out, d.getFullImage());
        addScalar(out, d.getThumbImage());
        addScalar(out, d.getVideoThumb());
        addScalar(out, d.getThumbnail());
        if (d.getThumbnails() != null) {
            for (Object o : d.getThumbnails()) {
                if (o == null) {
                    continue;
                }
                addScalar(out, o instanceof String ? (String) o : String.valueOf(o));
            }
        }
        return new ArrayList<>(out);
    }

  /**
     * Retry index after UIL failure ({@code onLoadingFailed}).
     */
    @Nullable
    public static String fallbackAfter(@Nullable ModelClass.Datum d, @Nullable String failedUrl) {
        if (d == null) {
            return null;
        }
        List<String> chain = candidates(d);
        if (chain.isEmpty()) {
            return null;
        }
        if (TextUtils.isEmpty(failedUrl)) {
            return chain.get(0);
        }
        for (int i = 0; i < chain.size(); i++) {
            if (failedUrl.equalsIgnoreCase(chain.get(i)) && i + 1 < chain.size()) {
                return chain.get(i + 1);
            }
        }
        return null;
    }

    @Nullable
    static String normalizeUrl(@Nullable String url) {
        if (url == null) {
            return null;
        }
        String t = url.trim();
        if (t.isEmpty() || "null".equalsIgnoreCase(t) || "undefined".equalsIgnoreCase(t)) {
            return null;
        }
        if (StatusVideoMedia.isStreamOnlyUrl(t)) {
            return null;
        }
        if (t.regionMatches(true, 0, BROKEN_OCI_PREFIX, 0, BROKEN_OCI_PREFIX.length())) {
            return R2_OCI_PREFIX + t.substring(BROKEN_OCI_PREFIX.length());
        }
        return t;
    }

    private static void addList(LinkedHashSet<String> out, @Nullable List<String> urls) {
        if (urls == null) {
            return;
        }
        for (String u : urls) {
            addScalar(out, u);
        }
    }

    private static void addScalar(LinkedHashSet<String> out, @Nullable String raw) {
        String n = normalizeUrl(raw);
        if (!TextUtils.isEmpty(n)) {
            out.add(n);
        }
    }
}