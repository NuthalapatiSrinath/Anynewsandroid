package com.anyNews.anynews.Utils;

import android.content.Context;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.List;

/**
 * Thin wrapper — per-user like overlay lives in {@link LocalEngagementStore}.
 *
 * @see android/docs/EDGE_FEED_USER_LIKES.md
 */
public final class UserLikeStore {

    private UserLikeStore() {}

    public static void remember(
            @NonNull Context context, long postId, long subPostId, int likeStatus) {
        LocalEngagementStore.rememberLike(context, postId, subPostId, likeStatus, null);
    }

    public static void applyToList(@NonNull Context context, @Nullable List<ModelClass.Datum> rows) {
        LocalEngagementStore.applyToList(context, rows);
    }

    public static void applyToDatum(@NonNull Context context, @Nullable ModelClass.Datum d) {
        LocalEngagementStore.applyToDatum(context, d);
    }
}