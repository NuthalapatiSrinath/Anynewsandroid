package com.anyNews.anynews.Activities;

import android.content.Intent;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.anyNews.anynews.Pojo.ListAllArticlesRequest;
import com.anyNews.anynews.R;
import com.anyNews.anynews.Utils.FeedEndHelper;
import com.anyNews.anynews.Utils.OpenPathCache;
import com.anyNews.anynews.Utils.ReadArticleStore;
import com.anyNews.anynews.Utils.SharedPrefsData;
import com.anyNews.anynews.Utils.Constants;
import com.anyNews.anynews.Utils.ModelClass;
import com.anyNews.anynews.flipview.FlipView;

import java.util.ArrayList;

import static com.anyNews.anynews.Utils.AppHelper.showLog;

/**
 * Keyword / story search FlipView mode (Play Store parity with production main).
 * Wired from {@link HomePage} — {@link InAppSearchActivity} extras → {@code Search_Stories}.
 */
final class HomePageSearchSession {

    private final HomePage home;

    private boolean searchFeedActive = false;
    private String activeSearchQuery = "";
    private long activeSearchPostId = 0L;
    private boolean activeSearchSingleOnly = false;
    private String activeSearchStoryLabel = "";
    private int activeSearchStoryCount = 0;
    private boolean searchContentLanded = false;
    private boolean searchOpenHandledInCreate = false;
    private boolean searchSoftRetryUsed = false;
    private boolean searchStoryLabelRetryUsed = false;

    private View searchContextBar;
    private TextView searchContextQuery;
    private TextView searchContextCount;

    HomePageSearchSession(HomePage home) {
        this.home = home;
    }

    boolean consumedColdOpen() {
        return searchOpenHandledInCreate;
    }

    boolean isActive() {
        return searchFeedActive
                && ((!activeSearchQuery.isEmpty())
                || activeSearchPostId > 0L
                || !activeSearchStoryLabel.isEmpty());
    }

    @Nullable
    String getActiveQuery() {
        return activeSearchQuery;
    }

    void bindContextBar() {
        try {
            View include = home.findViewById(R.id.include_search_context_bar);
            searchContextBar = include != null ? include : home.findViewById(R.id.search_context_bar);
            if (searchContextBar != null) {
                searchContextQuery = searchContextBar.findViewById(R.id.search_context_query);
                searchContextCount = searchContextBar.findViewById(R.id.search_context_count);
                View back = searchContextBar.findViewById(R.id.search_context_back);
                if (back != null) {
                    back.setOnClickListener(v -> exitSearchMode());
                }
                searchContextBar.setOnClickListener(v -> exitSearchMode());
            }
        } catch (Exception ignored) {
            searchContextBar = null;
        }
        updateContextBar();
    }

    void applyFromIntent(@Nullable Intent intent) {
        if (intent == null) {
            return;
        }
        long postIdExtra = 0L;
        if (intent.hasExtra(HomePage.EXTRA_SEARCH_POST_ID)) {
            try {
                postIdExtra = intent.getLongExtra(HomePage.EXTRA_SEARCH_POST_ID, 0L);
            } catch (Exception ignored) {
                postIdExtra = 0L;
            }
            intent.removeExtra(HomePage.EXTRA_SEARCH_POST_ID);
        }
        boolean singleOnly = intent.getBooleanExtra(HomePage.EXTRA_SEARCH_SINGLE_ONLY, false);
        intent.removeExtra(HomePage.EXTRA_SEARCH_SINGLE_ONLY);
        String storyLabel = "";
        int storyCount = 0;
        if (intent.hasExtra(HomePage.EXTRA_SEARCH_STORY)) {
            storyLabel = intent.getStringExtra(HomePage.EXTRA_SEARCH_STORY);
            intent.removeExtra(HomePage.EXTRA_SEARCH_STORY);
        }
        if (intent.hasExtra(HomePage.EXTRA_SEARCH_STORY_COUNT)) {
            storyCount = intent.getIntExtra(HomePage.EXTRA_SEARCH_STORY_COUNT, 0);
            intent.removeExtra(HomePage.EXTRA_SEARCH_STORY_COUNT);
        }
        if (storyLabel == null) {
            storyLabel = "";
        }
        storyLabel = storyLabel.trim();
        boolean hasQuery = intent.hasExtra(HomePage.EXTRA_SEARCH_QUERY);
        String q = hasQuery ? intent.getStringExtra(HomePage.EXTRA_SEARCH_QUERY) : null;
        if (hasQuery) {
            intent.removeExtra(HomePage.EXTRA_SEARCH_QUERY);
        }
        if (q == null) {
            q = "";
        }
        q = softenSearchQuery(q);
        if (q.isEmpty() && postIdExtra <= 0L) {
            return;
        }
        if (q.isEmpty() && postIdExtra > 0L) {
            q = String.valueOf(postIdExtra);
        }
        showLog("ANYNEWS_SEARCH open query=\"" + q + "\" postId=" + postIdExtra
                + " singleOnly=" + (singleOnly || postIdExtra > 0L));
        activeSearchQuery = q;
        activeSearchPostId = postIdExtra > 0L ? postIdExtra : 0L;
        activeSearchStoryLabel = storyLabel;
        activeSearchStoryCount = storyLabel.isEmpty() ? 0 : Math.max(0, storyCount);
        if (!storyLabel.isEmpty()) {
            singleOnly = false;
            activeSearchPostId = 0L;
        }
        activeSearchSingleOnly = singleOnly || activeSearchPostId > 0L;
        searchContentLanded = false;
        searchFeedActive = true;
        searchOpenHandledInCreate = true;
        searchSoftRetryUsed = false;
        searchStoryLabelRetryUsed = false;
        home.searchResetCursorsForKeywordOpen();
        try {
            SharedPrefsData.putBool(
                    home, Constants.isUnreadPostsSelected, false, Constants.PREF_NAME);
            SharedPrefsData.putBool(
                    home, Constants.isVideoPostsSelected, false, Constants.PREF_NAME);
        } catch (Exception ignored) {
        }
        try {
            OpenPathCache.forceNextFeedNetwork(home);
        } catch (Exception ignored) {
        }
        updateContextBar();
        home.searchPrepareEmptyFlipForFetch();
        try {
            home.inlist(0);
        } catch (Exception e) {
            home.ShowNews_Data_Values(0, -1);
        }
    }

    /** Call before page-2+ or pagination while search deck is finite. */
    boolean shouldBlockFeedRequest(int reqPos, long skip) {
        if (!searchFeedActive) {
            return false;
        }
        return (skip > 0 || reqPos == 3 || searchContentLanded)
                && ((!activeSearchQuery.isEmpty())
                || activeSearchPostId > 0L
                || activeSearchSingleOnly
                || !activeSearchStoryLabel.isEmpty());
    }

    /** When blocked, re-seat hub if needed. */
    void onBlockedFeedRequest() {
        try {
            ArrayList<ModelClass.Datum> list = home.searchFeedList();
            if (list != null
                    && ReadArticleStore.countPaintableArticles(list) > 0
                    && (!searchContentLanded || !FeedEndHelper.hasAtEnd(list))) {
                finalizeSeating(!searchContentLanded);
            }
        } catch (Exception ignored) {
        }
    }

    boolean useSearchStoriesEndpoint() {
        return searchFeedActive
                && ((!activeSearchQuery.isEmpty())
                || activeSearchPostId > 0L
                || activeSearchSingleOnly
                || !activeSearchStoryLabel.isEmpty());
    }

    /**
     * Search_Stories returned success with zero rows — retry once without story_label
     * (label rollup can diverge from FlipView recall), then soften keyword once.
     */
    boolean onEmptyFeedResponse(int reqPos) {
        if (!searchFeedActive || reqPos == 3) {
            return false;
        }
        showLog("ANYNEWS_SEARCH empty page paintables="
                + ReadArticleStore.countPaintableArticles(home.searchFeedList()));
        if (!activeSearchStoryLabel.isEmpty() && !searchStoryLabelRetryUsed) {
            searchStoryLabelRetryUsed = true;
            showLog("ANYNEWS_SEARCH story_label miss → keyword retry q=\""
                    + activeSearchQuery + "\" wasLabel=\"" + activeSearchStoryLabel + "\"");
            activeSearchStoryLabel = "";
            activeSearchStoryCount = 0;
            home.searchRewindCursorsAndRefetch();
            updateContextBar();
            return true;
        }
        if (activeSearchPostId > 0L && !searchSoftRetryUsed) {
            searchSoftRetryUsed = true;
            showLog("ANYNEWS_SEARCH post_id miss → keyword retry q=\"" + activeSearchQuery
                    + "\" wasPostId=" + activeSearchPostId);
            activeSearchPostId = 0L;
            home.searchRewindCursorsAndRefetch();
            return true;
        }
        String soft = softenSearchQueryFurther(activeSearchQuery);
        if (activeSearchPostId <= 0L
                && !activeSearchSingleOnly
                && (activeSearchStoryLabel == null || activeSearchStoryLabel.isEmpty())
                && !searchSoftRetryUsed
                && soft != null
                && !soft.isEmpty()
                && !soft.equalsIgnoreCase(activeSearchQuery.trim())) {
            searchSoftRetryUsed = true;
            activeSearchQuery = soft;
            showLog("ANYNEWS_SEARCH soft-retry q=\"" + soft + "\"");
            home.searchRewindCursorsAndRefetch();
            updateContextBar();
            return true;
        }
        abortNoHits();
        return true;
    }

    boolean onFailedFeedResponse(int reqPos) {
        if (!searchFeedActive || reqPos == 3) {
            return false;
        }
        showLog("ANYNEWS_SEARCH success=false — treat as empty");
        return onEmptyFeedResponse(reqPos);
    }

    void augmentListAllArticlesRequest(@NonNull ListAllArticlesRequest requestModel) {
        if (!useSearchStoriesEndpoint()) {
            return;
        }
        if (!activeSearchQuery.isEmpty()) {
            requestModel.setSearch_text(activeSearchQuery.trim());
        }
        if (!activeSearchStoryLabel.isEmpty()) {
            requestModel.setStory_label(activeSearchStoryLabel.trim());
            requestModel.setSearch_post_id(null);
            requestModel.setLimit(60);
        } else if (activeSearchPostId > 0L || activeSearchSingleOnly) {
            requestModel.setSearch_post_id(activeSearchPostId > 0L ? activeSearchPostId : null);
            requestModel.setLimit(12);
        } else {
            requestModel.setLimit(12);
        }
        requestModel.setSpecial_posts(false);
        requestModel.setVideo_posts(false);
        requestModel.setPush_posts(false);
        requestModel.setPushPostId(0L);
        requestModel.setSharePostId(0L);
        requestModel.setExclude_post_ids(null);
    }

    void onFeedResponse(int reqPos) {
        if (!searchFeedActive) {
            return;
        }
        finalizeSeating(reqPos != 3);
    }

    void exitSearchMode() {
        if (!searchFeedActive && activeSearchQuery.isEmpty()) {
            return;
        }
        clearMode();
        try {
            home.searchReturnToMainNews();
        } catch (Exception e) {
            try {
                home.searchReloadMainNews();
            } catch (Exception ignored) {
            }
        }
    }

    private void clearMode() {
        searchFeedActive = false;
        activeSearchQuery = "";
        activeSearchPostId = 0L;
        activeSearchSingleOnly = false;
        activeSearchStoryLabel = "";
        activeSearchStoryCount = 0;
        searchContentLanded = false;
        searchSoftRetryUsed = false;
        searchStoryLabelRetryUsed = false;
        FlipView flip = home.searchFlipView();
        try {
            if (flip != null) {
                flip.releaseForcedPage0Seat();
            }
        } catch (Exception ignored) {
        }
        updateContextBar();
    }

    private void finalizeSeating(boolean landOnHits) {
        if (!searchFeedActive) {
            return;
        }
        ArrayList<ModelClass.Datum> list = home.searchFeedList();
        if (list == null) {
            list = new ArrayList<>();
            home.searchReplaceFeedList(list);
        }
        try {
            ReadArticleStore.stripAdFeedSlots(list);
        } catch (Exception ignored) {
        }
        for (int i = list.size() - 1; i >= 0; i--) {
            ModelClass.Datum d = list.get(i);
            if (FeedEndHelper.isFeedEnd(d)) {
                continue;
            }
            if (d == null || d.getPostId() == null || d.getPostId() <= 0) {
                list.remove(i);
                continue;
            }
            try {
                sanitizeSearchDatumCopy(d);
            } catch (Exception ignored) {
            }
            if (isJunkNullSearchCard(d, activeSearchPostId)) {
                list.remove(i);
                continue;
            }
            try {
                ensureSearchHitPostType(d);
            } catch (Exception ignored) {
            }
        }
        if (ReadArticleStore.countPaintableArticles(list) <= 0) {
            abortNoHits();
            return;
        }
        FeedEndHelper.ensureAtEnd(list, home);
        home.searchParkCursorsFiniteDeck();
        int paintables = ReadArticleStore.countPaintableArticles(list);
        if (paintables <= 0) {
            abortNoHits();
            return;
        }
        FlipView flip = home.searchFlipView();
        boolean forceHits = landOnHits || !searchContentLanded;
        if (flip != null && forceHits) {
            try {
                flip.resetSeatForNewFeed();
                flip.beginForcedPage0Seat();
                home.searchNotifyFlipImmediate(list);
                if (flip.getPageCount() > 0) {
                    flip.flipTo(0);
                }
                searchContentLanded = true;
            } catch (Exception ignored) {
            }
        } else if (home.searchFlipAdapter() != null) {
            home.searchNotifyFlipImmediate(list);
        }
        home.searchShowFeedChrome();
        updateContextBar();
    }

    private void abortNoHits() {
        final String q = activeSearchQuery.trim();
        showLog("ANYNEWS_SEARCH zero hits — return to search UI q=\"" + q + "\"");
        clearMode();
        try {
            home.searchReloadMainNews();
        } catch (Exception ignored) {
        }
        try {
            Intent intent = new Intent(home, InAppSearchActivity.class);
            if (!q.isEmpty()) {
                intent.putExtra(InAppSearchActivity.EXTRA_QUERY, q);
            }
            intent.putExtra(InAppSearchActivity.EXTRA_SHOW_NO_RESULTS, true);
            home.startActivity(intent);
            home.overridePendingTransition(0, 0);
        } catch (Exception e) {
            showLog("ANYNEWS_SEARCH abort reopen failed: " + e.getMessage());
        }
    }

    private void updateContextBar() {
        try {
            if (searchContextBar == null) {
                return;
            }
            if (isActive()) {
                searchContextBar.setVisibility(View.VISIBLE);
                if (!activeSearchStoryLabel.isEmpty()) {
                    if (searchContextQuery != null) {
                        searchContextQuery.setText(activeSearchStoryLabel);
                    }
                    if (searchContextCount != null) {
                        if (activeSearchStoryCount > 0) {
                            searchContextCount.setText("(" + activeSearchStoryCount + ")");
                            searchContextCount.setVisibility(View.VISIBLE);
                        } else {
                            searchContextCount.setVisibility(View.GONE);
                        }
                    }
                } else if (searchContextQuery != null) {
                    searchContextQuery.setText(activeSearchQuery);
                    if (searchContextCount != null) {
                        searchContextCount.setVisibility(View.GONE);
                    }
                }
            } else {
                searchContextBar.setVisibility(View.GONE);
            }
        } catch (Exception ignored) {
        }
    }

    boolean hasSearchExtra(@Nullable Intent intent) {
        if (intent == null) {
            return false;
        }
        return intent.hasExtra(HomePage.EXTRA_SEARCH_QUERY)
                || intent.hasExtra(HomePage.EXTRA_SEARCH_POST_ID)
                || intent.getBooleanExtra(HomePage.EXTRA_SEARCH_SINGLE_ONLY, false);
    }

    @NonNull
    private static String softenSearchQuery(@Nullable String raw) {
        if (raw == null) {
            return "";
        }
        String q = raw.trim();
        q = q.replace("\u2026", " ").replace("...", " ").replace('\u00A0', ' ');
        q = q.replaceAll("^[\\?\\[\\](){}:;!.,\\s\\-\\u2026]+|[\\?\\[\\](){}:;!.,\\s\\-\\u2026]+$", "");
        q = q.replaceAll("\\s+", " ").trim();
        return q;
    }

    @Nullable
    private static String softenSearchQueryFurther(@Nullable String raw) {
        String q = softenSearchQuery(raw);
        if (q.length() < 4) {
            return null;
        }
        String[] parts = q.split("\\s+");
        if (parts.length > 1) {
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < parts.length - 1; i++) {
                if (i > 0) {
                    sb.append(' ');
                }
                sb.append(parts[i]);
            }
            String out = sb.toString().trim();
            return out.isEmpty() ? null : out;
        }
        String out = q.substring(0, q.length() - 1).trim();
        return out.isEmpty() ? null : out;
    }

    private static boolean isNullishCopy(@Nullable String raw) {
        if (raw == null) {
            return true;
        }
        String t = raw.trim();
        return t.isEmpty()
                || "null".equalsIgnoreCase(t)
                || "undefined".equalsIgnoreCase(t);
    }

    @NonNull
    private static String blankNullishCopy(@Nullable String raw) {
        return isNullishCopy(raw) ? "" : raw.trim();
    }

    private static void sanitizeSearchDatumCopy(@Nullable ModelClass.Datum d) {
        if (d == null) {
            return;
        }
        d.setTitle(blankNullishCopy(d.getTitle()));
        d.setDescription(blankNullishCopy(d.getDescription()));
        d.setWriterName(blankNullishCopy(d.getWriterName()));
        d.setRole(blankNullishCopy(d.getRole()));
        d.setStrip_content(blankNullishCopy(d.getStrip_content()));
        try {
            d.setPost_date_time(blankNullishCopy(d.getPost_date_time()));
        } catch (Exception ignored) {
        }
    }

    private static boolean isJunkNullSearchCard(
            @Nullable ModelClass.Datum d, long pinnedPostId) {
        if (d == null) {
            return true;
        }
        if (FeedEndHelper.isFeedEnd(d)) {
            return false;
        }
        if (!isNullishCopy(d.getTitle())) {
            return false;
        }
        return !(pinnedPostId > 0L
                && d.getPostId() != null
                && d.getPostId() == pinnedPostId);
    }

    private static void ensureSearchHitPostType(@Nullable ModelClass.Datum d) {
        if (d == null || FeedEndHelper.isFeedEnd(d)) {
            return;
        }
        String existing = d.getPostType();
        if (existing != null && !existing.trim().isEmpty()) {
            String t = existing.trim();
            if ("greetings".equalsIgnoreCase(t) || "greeting".equalsIgnoreCase(t)) {
                d.setPostType("full_image");
            }
            return;
        }
        String media = d.getMediaType();
        if (media != null) {
            media = media.trim();
            if ("5".equals(media) || "6".equals(media)) {
                d.setPostType("full_video");
                return;
            }
            if ("3".equals(media) || "4".equals(media)) {
                d.setPostType("normal_video");
                return;
            }
        }
        if (d.getVideoUrl() != null && !d.getVideoUrl().trim().isEmpty()) {
            d.setPostType("normal_video");
            return;
        }
        d.setPostType("normal_image");
    }
}