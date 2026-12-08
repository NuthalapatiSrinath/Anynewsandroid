package com.anyNews.anynews.Utils;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Per-device engagement overlay for anonymous CF edge feeds (likes, shares, comments + like heart).
 *
 * <p>Keyed by {@link Constants#DraftID} + {@code post_id} + {@code sub_post_id}. LRU cap 200 post
 * keys in {@link android.content.SharedPreferences}.
 */
public final class LocalEngagementStore {

    private static final String TAG = "LocalEngagementStore";
    private static final String PREF_NAME = "local_engagement_overlay_v1";
    private static final String KEY_ENTRIES = "entries_v1";
    private static final String KEY_DRAFT = "draft_id";
    private static final int MAX_ENTRIES = 200;
    private static final Gson GSON = new Gson();
    private static final Type MAP_TYPE =
            new TypeToken<LinkedHashMap<String, Entry>>() {}.getType();

    private static final Object LOCK = new Object();
    @Nullable private static LinkedHashMap<String, Entry> memory;
    @Nullable private static Integer memoryDraftId;

    private static final ExecutorService IO =
            Executors.newSingleThreadExecutor(
                    r -> {
                        Thread t = new Thread(r, "LocalEngagementStore-IO");
                        t.setPriority(Thread.NORM_PRIORITY - 1);
                        return t;
                    });

    private LocalEngagementStore() {}

    static final class Entry {
        int likeStatus;
        int likes;
        int shares;
        int comments;
    }

    public static void rememberLike(
            @NonNull Context context,
            long postId,
            long subPostId,
            int likeStatus,
            @Nullable Integer likes) {
        final Context app = context.getApplicationContext();
        final int draftId =
                SharedPrefsData.getInt(app, Constants.DraftID, Constants.PREF_NAME);
        final String key = key(draftId, postId, subPostKeyPart(subPostId));
        synchronized (LOCK) {
            ensureLoaded(app, draftId);
            if (likeStatus == 0 && likes == null) {
                Entry e = memory != null ? memory.get(key) : null;
                if (e != null) {
                    e.likeStatus = 0;
                } else if (memory != null) {
                    memory.remove(key);
                }
            } else {
                Entry e = ensureEntry(key);
                e.likeStatus = likeStatus;
                if (likes != null) {
                    e.likes = Math.max(0, likes);
                } else if (likeStatus == 1) {
                    e.likes = Math.max(e.likes, 1);
                }
            }
            trimLocked();
            scheduleWrite(app, draftId);
        }
    }

    public static void rememberCounts(
            @NonNull Context context,
            long postId,
            long subPostId,
            @Nullable Integer likes,
            @Nullable Integer shares,
            @Nullable Integer comments) {
        if (likes == null && shares == null && comments == null) return;
        final Context app = context.getApplicationContext();
        final int draftId =
                SharedPrefsData.getInt(app, Constants.DraftID, Constants.PREF_NAME);
        final String k = key(draftId, postId, subPostKeyPart(subPostId));
        synchronized (LOCK) {
            ensureLoaded(app, draftId);
            Entry e = ensureEntry(k);
            if (likes != null) {
                e.likes = Math.max(0, likes);
                if (e.likeStatus == 1) {
                    e.likes = Math.max(e.likes, 1);
                }
            }
            if (shares != null) e.shares = Math.max(0, shares);
            if (comments != null) e.comments = Math.max(0, comments);
            trimLocked();
            scheduleWrite(app, draftId);
        }
    }

    public static void bumpShare(@NonNull Context context, long postId, long subPostId, int delta) {
        if (delta == 0) return;
        final Context app = context.getApplicationContext();
        final int draftId =
                SharedPrefsData.getInt(app, Constants.DraftID, Constants.PREF_NAME);
        final String k = key(draftId, postId, subPostKeyPart(subPostId));
        synchronized (LOCK) {
            ensureLoaded(app, draftId);
            Entry e = ensureEntry(k);
            e.shares = Math.max(0, e.shares + delta);
            trimLocked();
            scheduleWrite(app, draftId);
        }
    }

    public static void bumpComment(@NonNull Context context, long postId, long subPostId, int delta) {
        if (delta == 0) return;
        final Context app = context.getApplicationContext();
        final int draftId =
                SharedPrefsData.getInt(app, Constants.DraftID, Constants.PREF_NAME);
        final String k = key(draftId, postId, subPostKeyPart(subPostId));
        synchronized (LOCK) {
            ensureLoaded(app, draftId);
            Entry e = ensureEntry(k);
            e.comments = Math.max(0, e.comments + delta);
            trimLocked();
            scheduleWrite(app, draftId);
        }
    }

    public static void applyToList(@NonNull Context context, @Nullable List<ModelClass.Datum> rows) {
        if (rows == null || rows.isEmpty()) return;
        final Context app = context.getApplicationContext();
        final int draftId =
                SharedPrefsData.getInt(app, Constants.DraftID, Constants.PREF_NAME);
        synchronized (LOCK) {
            ensureLoaded(app, draftId);
            for (ModelClass.Datum d : rows) {
                applyOneLocked(d, draftId);
            }
        }
    }

    public static void applyToDatum(@NonNull Context context, @Nullable ModelClass.Datum d) {
        if (d == null) return;
        final Context app = context.getApplicationContext();
        final int draftId =
                SharedPrefsData.getInt(app, Constants.DraftID, Constants.PREF_NAME);
        synchronized (LOCK) {
            ensureLoaded(app, draftId);
            applyOneLocked(d, draftId);
        }
    }

    private static void applyOneLocked(@Nullable ModelClass.Datum d, int draftId) {
        if (d == null || d.getPostId() == null) return;
        long sub = subPostKeyPart(d.getSubPostId());
        String k = key(draftId, d.getPostId(), sub);
        int serverStatus = d.getLikeStatus() != null ? d.getLikeStatus() : 0;
        int serverLikes = d.getLikes() != null ? d.getLikes() : 0;
        int serverShares = d.getShares() != null ? d.getShares() : 0;
        int serverComments = d.getComments() != null ? d.getComments() : 0;

        Entry local = memory != null ? memory.get(k) : null;
        if (local == null && memory != null && sub == 1L) {
            local = memory.get(key(draftId, d.getPostId(), 0L));
        }
        if (local != null) {
            d.setLikeStatus(local.likeStatus);
            int likes = displayCount(serverLikes, local.likes);
            likes = coerceLikeCount(likes, local.likeStatus);
            d.setLikes(likes);
            d.setShares(displayCount(serverShares, local.shares));
            d.setComments(displayCount(serverComments, local.comments));
            return;
        }
        if (d.getLikeStatus() == null) {
            d.setLikeStatus(0);
        }
        int status = d.getLikeStatus() != null ? d.getLikeStatus() : 0;
        int likes = d.getLikes() != null ? d.getLikes() : serverLikes;
        int coerced = coerceLikeCount(likes, status);
        if (coerced != likes) {
            d.setLikes(coerced);
        }
    }

    public static int displayCount(int server, int local) {
        return Math.max(server, local);
    }

    /** Liked heart with server/edge likes still at 0 must show at least 1 in the UI. */
    public static int coerceLikeCount(int likes, int likeStatus) {
        int c = Math.max(0, likes);
        if (likeStatus == 1) {
            c = Math.max(c, 1);
        }
        return c;
    }

    private static long subPostKeyPart(@Nullable Long subPostId) {
        if (subPostId == null || subPostId <= 0) {
            return 1L;
        }
        return subPostId;
    }

    @NonNull
    private static String key(int draftId, long postId, long subPostId) {
        return draftId + ":" + postId + ":" + subPostId;
    }

    @NonNull
    private static Entry ensureEntry(@NonNull String key) {
        if (memory == null) {
            memory = new LinkedHashMap<>();
        }
        Entry e = memory.get(key);
        if (e == null) {
            e = new Entry();
            memory.put(key, e);
        }
        return e;
    }

    private static void ensureLoaded(@NonNull Context app, int draftId) {
        if (memory != null && memoryDraftId != null && memoryDraftId == draftId) {
            return;
        }
        memoryDraftId = draftId;
        memory = new LinkedHashMap<>();
        SharedPreferences sp = app.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        int diskDraft = sp.getInt(KEY_DRAFT, 0);
        if (diskDraft != draftId) {
            return;
        }
        String json = sp.getString(KEY_ENTRIES, null);
        if (json == null || json.length() < 2) return;
        try {
            LinkedHashMap<String, Entry> disk = GSON.fromJson(json, MAP_TYPE);
            if (disk == null || disk.isEmpty()) return;
            String prefix = draftId + ":";
            for (Map.Entry<String, Entry> e : disk.entrySet()) {
                if (e.getKey() != null && e.getKey().startsWith(prefix) && e.getValue() != null) {
                    memory.put(e.getKey(), e.getValue());
                }
            }
            trimLocked();
        } catch (Exception e) {
            Logone.w(e, TAG + " load failed");
        }
    }

    private static void trimLocked() {
        if (memory == null) return;
        while (memory.size() > MAX_ENTRIES) {
            Iterator<String> it = memory.keySet().iterator();
            if (!it.hasNext()) break;
            it.next();
            it.remove();
        }
    }

    private static void scheduleWrite(@NonNull Context app, int draftId) {
        final LinkedHashMap<String, Entry> snapshot;
        synchronized (LOCK) {
            snapshot = memory != null ? new LinkedHashMap<>(memory) : new LinkedHashMap<>();
        }
        IO.execute(() -> writeSync(app, draftId, snapshot));
    }

    private static void writeSync(
            @NonNull Context app, int draftId, @NonNull LinkedHashMap<String, Entry> data) {
        try {
            SharedPreferences sp = app.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
            sp.edit()
                    .putInt(KEY_DRAFT, draftId)
                    .putString(KEY_ENTRIES, GSON.toJson(data))
                    .apply();
        } catch (Exception e) {
            Logone.w(e, TAG + " write failed");
        }
    }
}