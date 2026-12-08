package com.anyNews.anynews.Utils;

import android.os.Handler;
import android.os.Looper;

import androidx.annotation.Nullable;

import com.anyNews.anynews.flipview.FlipView;

import java.util.List;

/**
 * IST greeting slot detection for long-lived {@code HomePage} sessions.
 * Greeting freshness is owned by origin + Cloudflare; this class does not
 * trigger client-origin quiet List page-0 refreshes.
 */
public final class GreetingFeedCoordinator {

    /** Client quiet page-0 on stale seal — off (server/edge only). */
    private static final boolean CLIENT_QUIET_PAGE0_ON_STALE_GREETING = false;

    public interface Host {
        boolean isLifecycleResumed();

        boolean isActivityFinishing();

        boolean isOnline();

        /** Feeds / surfaces that never inject IST greetings. */
        boolean isGreetingRefreshBlocked();

        /** Push / share pinned page-0 — do not replace with a slot refresh. */
        boolean isStickyFeedOpen();

        @Nullable
        List<ModelClass.Datum> getFeedList();

        @Nullable
        FlipView getFlipView();

        boolean isFeedRequestInFlight();

        boolean isUserFlipping();

        void triggerQuietPage0Refresh();

        void logDebug(String msg);
    }

    private static final long GREETING_SLOT_REFRESH_MIN_INTERVAL_MS = 60_000L;
    private static final long GREETING_SLOT_POLL_MAX_MS = 10 * 60_000L;
    private static final long GREETING_SLOT_POLL_MIN_MS = 15_000L;

    private final Host host;
    private final Handler pollHandler = new Handler(Looper.getMainLooper());

    @Nullable private String appliedGreetingSlotKey;
    @Nullable private String appliedGreetingArtUrl;
    @Nullable private String appliedGreetingArtEtag;
    private long appliedGreetingPostId;
    private long lastGreetingSlotRefreshAtMs;

    private final Runnable pollRunnable =
            new Runnable() {
                @Override
                public void run() {
                    try {
                        maybeRefreshFeedForGreetingSlotChange("poll");
                    } catch (Exception ignored) {
                    }
                    try {
                        if (host.isLifecycleResumed()) {
                            pollHandler.postDelayed(this, nextGreetingSlotPollDelayMs());
                        }
                    } catch (Exception ignored) {
                    }
                }
            };

    public GreetingFeedCoordinator(Host host) {
        this.host = host;
    }

    public void onHomeResumed() {
        maybeRefreshFeedForGreetingSlotChange("onResume");
        startGreetingSlotPoll();
    }

    public void onHomePaused() {
        stopGreetingSlotPoll();
    }

    /** Call after a successful Main/Special page-0 network replace. */
    public void stampAfterSuccessfulPage0() {
        try {
            if (!feedShowsStaleGreetingSeal()) {
                appliedGreetingSlotKey = GreetingDayPartHelper.currentSlotKey();
                noteGreetingArtFromPayload(host.getFeedList());
            }
        } catch (Exception ignored) {
        }
    }

    /**
     * After CF/edge paint: page-0 may still show a prior-slot sealed twin while
     * {@link #onHomeResumed()} already ran on an empty list — recheck here.
     */
    public void onAfterPage0Paint() {
        maybeRefreshFeedForGreetingSlotChange("after_page0");
    }

    public boolean feedShowsStaleGreetingSeal() {
        return explicitGreetingSealStale(host.getFeedList());
    }

    private void maybeRefreshFeedForGreetingSlotChange(String reason) {
        if (!host.isLifecycleResumed() || host.isActivityFinishing()) {
            return;
        }
        if (!host.isOnline()) {
            return;
        }
        if (host.isGreetingRefreshBlocked()) {
            return;
        }
        if (host.isStickyFeedOpen()) {
            return;
        }
        final String nowKey = GreetingDayPartHelper.currentSlotKey();
        if (!greetingArtNeedsNetworkRefresh(nowKey, host.getFeedList())) {
            if ("onResume".equals(reason) || "poll".equals(reason)) {
                rebindGreetingCardIfVisible(reason + "_paint");
            }
            return;
        }
        final long now = System.currentTimeMillis();
        final boolean urgentAfterPaint = "after_page0".equals(reason);
        if (!urgentAfterPaint
                && now - lastGreetingSlotRefreshAtMs < GREETING_SLOT_REFRESH_MIN_INTERVAL_MS) {
            return;
        }
        if (host.isFeedRequestInFlight()) {
            return;
        }
        if (host.isUserFlipping()) {
            return;
        }
        if (!CLIENT_QUIET_PAGE0_ON_STALE_GREETING) {
            final int slot = GreetingDayPartHelper.currentSlot();
            host.logDebug(
                    "greeting slot stale (no client refresh) reason="
                            + reason
                            + " was="
                            + appliedGreetingSlotKey
                            + " now="
                            + nowKey
                            + " ("
                            + GreetingDayPartHelper.slotLabel(slot)
                            + ")");
            return;
        }
        lastGreetingSlotRefreshAtMs = now;
        final int slot = GreetingDayPartHelper.currentSlot();
        host.logDebug(
                "greeting slot refresh reason="
                        + reason
                        + " was="
                        + appliedGreetingSlotKey
                        + " now="
                        + nowKey
                        + " ("
                        + GreetingDayPartHelper.slotLabel(slot)
                        + ")");
        try {
            host.triggerQuietPage0Refresh();
        } catch (Exception e) {
            host.logDebug("greeting slot refresh failed: " + e.getMessage());
        }
    }

    private boolean greetingArtNeedsNetworkRefresh(
            String nowKey, @Nullable List<ModelClass.Datum> rows) {
        if (explicitGreetingSealStale(rows)) {
            return true;
        }
        if (appliedGreetingSlotKey == null) {
            return rows != null && !rows.isEmpty();
        }
        if (!nowKey.equals(appliedGreetingSlotKey)) {
            return true;
        }
        ModelClass.Datum onScreen = findGreetingInList(rows);
        if (onScreen == null) {
            return false;
        }
        final int slot = GreetingDayPartHelper.currentSlot();
        final String wantSlot = GreetingDayPartHelper.slotLabel(slot);
        try {
            String seal = onScreen.getGreetingSealSlot();
            if (seal != null
                    && !seal.trim().isEmpty()
                    && slot != GreetingDayPartHelper.SLOT_NONE
                    && !wantSlot.equalsIgnoreCase(seal.trim())) {
                return true;
            }
            if (slot == GreetingDayPartHelper.SLOT_NONE
                    && seal != null
                    && !seal.trim().isEmpty()) {
                return true;
            }
        } catch (Exception ignored) {
        }
        String onUrl = primaryGreetingArtUrl(onScreen);
        if (appliedGreetingArtUrl != null
                && onUrl != null
                && !appliedGreetingArtUrl.equals(onUrl)) {
            return true;
        }
        try {
            String etag = onScreen.getGreetingArtEtag();
            if (appliedGreetingArtEtag != null
                    && etag != null
                    && !etag.isEmpty()
                    && !appliedGreetingArtEtag.equals(etag)) {
                return true;
            }
        } catch (Exception ignored) {
        }
        return false;
    }

    /** True when {@code greeting_seal_slot} is present and not the active IST window. */
    private static boolean explicitGreetingSealStale(@Nullable List<ModelClass.Datum> rows) {
        ModelClass.Datum onScreen = findGreetingDatumInRows(rows);
        if (onScreen == null) {
            return false;
        }
        final int slot = GreetingDayPartHelper.currentSlot();
        final String wantSlot = GreetingDayPartHelper.slotLabel(slot);
        try {
            String seal = onScreen.getGreetingSealSlot();
            if (seal == null || seal.trim().isEmpty()) {
                return false;
            }
            if (slot == GreetingDayPartHelper.SLOT_NONE) {
                return true;
            }
            return !wantSlot.equalsIgnoreCase(seal.trim());
        } catch (Exception ignored) {
            return false;
        }
    }

    @Nullable
    private static ModelClass.Datum findGreetingDatumInRows(@Nullable List<ModelClass.Datum> rows) {
        if (rows == null || rows.isEmpty()) {
            return null;
        }
        for (int i = 0; i < rows.size(); i++) {
            ModelClass.Datum d = rows.get(i);
            if (d == null) {
                continue;
            }
            try {
                String seal = d.getGreetingSealSlot();
                if (seal != null && !seal.trim().isEmpty()) {
                    return d;
                }
            } catch (Exception ignored) {
            }
            try {
                String pt = d.getPostType();
                if (pt != null
                        && (pt.equalsIgnoreCase("greetings")
                                || pt.equalsIgnoreCase("greeting")
                                || pt.equalsIgnoreCase("full_image"))) {
                    Long end = d.getGreetingSlotEnd();
                    if (end != null && end > 0L) {
                        return d;
                    }
                }
            } catch (Exception ignored) {
            }
        }
        return null;
    }

    private void noteGreetingArtFromPayload(@Nullable List<ModelClass.Datum> rows) {
        ModelClass.Datum g = findGreetingInList(rows);
        if (g == null) {
            appliedGreetingPostId = 0L;
            appliedGreetingArtUrl = null;
            appliedGreetingArtEtag = null;
            return;
        }
        appliedGreetingPostId = g.getPostId() != null ? g.getPostId() : 0L;
        appliedGreetingArtUrl = primaryGreetingArtUrl(g);
        try {
            appliedGreetingArtEtag = g.getGreetingArtEtag();
        } catch (Exception ignored) {
            appliedGreetingArtEtag = null;
        }
    }

    private void rebindGreetingCardIfVisible(String reason) {
        FlipView flip = host.getFlipView();
        List<ModelClass.Datum> rows = host.getFeedList();
        if (flip == null || rows == null || rows.isEmpty()) {
            return;
        }
        int target = findGreetingIndexInList(rows);
        if (target < 0) {
            return;
        }
        int current = -1;
        try {
            current = flip.getCurrentPage();
        } catch (Exception ignored) {
        }
        if (current != target) {
            return;
        }
        try {
            host.logDebug("greeting art rebind reason=" + reason + " at=" + target);
            flip.rebindSettledPage(target);
        } catch (Exception ignored) {
        }
    }

    private long nextGreetingSlotPollDelayMs() {
        try {
            long until = GreetingDayPartHelper.msUntilNextBoundary() + 1_500L;
            if (until < GREETING_SLOT_POLL_MIN_MS) {
                return GREETING_SLOT_POLL_MIN_MS;
            }
            if (until > GREETING_SLOT_POLL_MAX_MS) {
                return GREETING_SLOT_POLL_MAX_MS;
            }
            return until;
        } catch (Exception ignored) {
            return GREETING_SLOT_POLL_MAX_MS;
        }
    }

    private void startGreetingSlotPoll() {
        try {
            pollHandler.removeCallbacks(pollRunnable);
            pollHandler.postDelayed(pollRunnable, nextGreetingSlotPollDelayMs());
        } catch (Exception ignored) {
        }
    }

    private void stopGreetingSlotPoll() {
        try {
            pollHandler.removeCallbacks(pollRunnable);
        } catch (Exception ignored) {
        }
    }

    private static boolean isGreetingFeedDatum(
            @Nullable ModelClass.Datum d, long appliedGreetingPostId) {
        if (d == null) {
            return false;
        }
        try {
            String seal = d.getGreetingSealSlot();
            if (seal != null && !seal.trim().isEmpty()) {
                return true;
            }
        } catch (Exception ignored) {
        }
        try {
            Long end = d.getGreetingSlotEnd();
            if (end != null && end > 0L) {
                String pt = d.getPostType();
                if (pt != null
                        && (pt.equalsIgnoreCase("full_image")
                                || pt.equalsIgnoreCase("greetings")
                                || pt.equalsIgnoreCase("greeting"))) {
                    return true;
                }
            }
        } catch (Exception ignored) {
        }
        try {
            String pt = d.getPostType();
            if (pt != null
                    && (pt.equalsIgnoreCase("greetings") || pt.equalsIgnoreCase("greeting"))) {
                return true;
            }
        } catch (Exception ignored) {
        }
        return appliedGreetingPostId > 0L
                && d.getPostId() != null
                && d.getPostId() == appliedGreetingPostId;
    }

    @Nullable
    private ModelClass.Datum findGreetingInList(@Nullable List<ModelClass.Datum> rows) {
        int idx = findGreetingIndexInList(rows);
        if (idx < 0 || rows == null) {
            return null;
        }
        return rows.get(idx);
    }

    private int findGreetingIndexInList(@Nullable List<ModelClass.Datum> rows) {
        if (rows == null || rows.isEmpty()) {
            return -1;
        }
        if (appliedGreetingPostId > 0L) {
            for (int i = 0; i < rows.size(); i++) {
                ModelClass.Datum d = rows.get(i);
                if (d != null
                        && d.getPostId() != null
                        && d.getPostId() == appliedGreetingPostId) {
                    return i;
                }
            }
        }
        for (int i = 0; i < rows.size(); i++) {
            if (isGreetingFeedDatum(rows.get(i), appliedGreetingPostId)) {
                return i;
            }
        }
        return -1;
    }

    @Nullable
    private static String primaryGreetingArtUrl(@Nullable ModelClass.Datum d) {
        if (d == null) {
            return null;
        }
        try {
            if (d.getImages() != null && !d.getImages().isEmpty()) {
                String u = d.getImages().get(0);
                if (u != null && !u.trim().isEmpty()) {
                    return u.trim();
                }
            }
        } catch (Exception ignored) {
        }
        try {
            String full = d.getFullImage();
            if (full != null && !full.trim().isEmpty()) {
                return full.trim();
            }
        } catch (Exception ignored) {
        }
        try {
            String thumb = d.getThumbnail();
            if (thumb != null && !thumb.trim().isEmpty()) {
                return thumb.trim();
            }
        } catch (Exception ignored) {
        }
        return null;
    }
}