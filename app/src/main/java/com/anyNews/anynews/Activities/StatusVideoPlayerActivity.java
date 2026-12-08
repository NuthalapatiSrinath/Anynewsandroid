package com.anyNews.anynews.Activities;

import static com.anyNews.anynews.Utils.AppHelper.showLog;
import static com.anyNews.anynews.Utils.MyUtils.decrypt;
import static com.anyNews.anynews.Utils.MyUtils.encrypt;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.Lifecycle;
import androidx.media3.common.MediaItem;
import androidx.media3.common.PlaybackException;
import androidx.media3.common.Player;
import androidx.media3.exoplayer.ExoPlayer;
import androidx.media3.ui.AspectRatioFrameLayout;
import androidx.media3.ui.PlayerView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.PagerSnapHelper;
import androidx.recyclerview.widget.RecyclerView;

import com.anyNews.anynews.Pojo.EncreptionRequest;
import com.anyNews.anynews.Pojo.EncritonRequestData;
import com.anyNews.anynews.Pojo.LikeDownloadRespouse;
import com.anyNews.anynews.Pojo.LikeSelectionRequest;
import com.anyNews.anynews.R;
import com.anyNews.anynews.Services.APIService;
import com.anyNews.anynews.Services.RestApiClient;
import com.anyNews.anynews.Utils.AutoNewsBylineHelper;
import com.anyNews.anynews.Utils.Constants;
import com.anyNews.anynews.Utils.ModelClass;
import com.anyNews.anynews.Utils.SharedPrefsData;
import com.anyNews.anynews.Utils.StatusVideoMedia;
import com.anyNews.anynews.Utils.VideoShareHelper;
import com.anyNews.anynews.Utils.YouTubeIdHelper;
import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.YouTubePlayer;
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.listeners.AbstractYouTubePlayerListener;
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.options.IFramePlayerOptions;
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.views.YouTubePlayerView;

import java.util.ArrayList;
import java.util.List;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * Full-screen vertical pager over the Status Videos list only.
 * Starts at the tapped index; swipe plays the next status item — never Home Special.
 * Right-side blue share only (Play Store / magazine style).
 */
public class StatusVideoPlayerActivity extends AppCompatActivity {

    public static final String EXTRA_START_INDEX = "start_index";

    /** Handed from StatusVideosActivity (avoid large Intent payloads). Cleared on destroy. */
    @Nullable
    static ArrayList<ModelClass.Datum> sPlaylist;

    private RecyclerView pager;
    private LinearLayoutManager layoutManager;
    private PlayerAdapter adapter;
    private int activePosition = RecyclerView.NO_POSITION;
    private boolean shareBlinkAllowed;
    private APIService api;

    public static void launch(android.app.Activity from, List<ModelClass.Datum> items, int index) {
        if (from == null || items == null || items.isEmpty()) return;
        int safe = Math.max(0, Math.min(index, items.size() - 1));
        sPlaylist = new ArrayList<>(items);
        Intent intent = new Intent(from, StatusVideoPlayerActivity.class);
        intent.putExtra(EXTRA_START_INDEX, safe);
        from.startActivity(intent);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().clearFlags(WindowManager.LayoutParams.FLAG_SECURE);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        setContentView(R.layout.activity_status_video_player);

        ArrayList<ModelClass.Datum> playlist = sPlaylist;
        if (playlist == null || playlist.isEmpty()) {
            finish();
            return;
        }

        api = RestApiClient.getClient().create(APIService.class);

        int start = getIntent().getIntExtra(EXTRA_START_INDEX, 0);
        if (start < 0 || start >= playlist.size()) {
            start = 0;
        }

        pager = findViewById(R.id.status_player_pager);
        findViewById(R.id.status_player_close).setOnClickListener(v -> finish());

        layoutManager = new LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false);
        pager.setLayoutManager(layoutManager);
        activePosition = start;
        adapter = new PlayerAdapter(playlist);
        pager.setAdapter(adapter);
        pager.setHasFixedSize(true);
        pager.setItemViewCacheSize(1);
        new PagerSnapHelper().attachToRecyclerView(pager);

        pager.scrollToPosition(start);
        // Prefer onBind-driven play; also schedule a retry if VH was not ready.
        final int startIndex = start;
        pager.post(() -> settleOn(startIndex));
        pager.postDelayed(() -> settleOn(startIndex), 120);

        pager.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrollStateChanged(@NonNull RecyclerView recyclerView, int newState) {
                if (newState != RecyclerView.SCROLL_STATE_IDLE) {
                    // Keep neighbors muted while flinging; do not stop the active page yet.
                    if (activePosition >= 0) {
                        pauseAllExcept(activePosition);
                    }
                    return;
                }
                int pos = layoutManager.findFirstCompletelyVisibleItemPosition();
                if (pos == RecyclerView.NO_POSITION) {
                    pos = layoutManager.findFirstVisibleItemPosition();
                }
                if (pos != RecyclerView.NO_POSITION) {
                    settleOn(pos);
                }
            }
        });
    }

    /**
     * Single-player discipline: only {@code position} may play/sound.
     * Always pause+mute every other attached page first (VH recycle can leave
     * the previous ExoPlayer/YouTube running when pauseAt(prev) misses).
     */
    private void settleOn(int position) {
        if (isFinishing() || position < 0) return;
        activePosition = position;
        pauseAllExcept(position);
        playAt(position);
        prefetchNeighbor(position - 1);
        prefetchNeighbor(position + 1);
        if (shareBlinkAllowed) {
            startShareBlinkForActivePage();
        }
    }

    private void startShareBlinkForActivePage() {
        stopShareBlinkOnAllPages();
        if (activePosition < 0 || pager == null) return;
        RecyclerView.ViewHolder vh = pager.findViewHolderForAdapterPosition(activePosition);
        if (vh instanceof PlayerAdapter.VH) {
            ((PlayerAdapter.VH) vh).startShareBlink();
        }
    }

    private void stopShareBlinkOnAllPages() {
        if (pager == null) return;
        for (int i = 0; i < pager.getChildCount(); i++) {
            View child = pager.getChildAt(i);
            if (child == null) continue;
            RecyclerView.ViewHolder vh = pager.getChildViewHolder(child);
            if (vh instanceof PlayerAdapter.VH) {
                ((PlayerAdapter.VH) vh).stopShareBlink();
            }
        }
    }

    private void playAt(int position) {
        if (position < 0 || position != activePosition) return;
        RecyclerView.ViewHolder vh = pager.findViewHolderForAdapterPosition(position);
        if (vh instanceof PlayerAdapter.VH) {
            ((PlayerAdapter.VH) vh).play();
        }
    }

    private void pauseAt(int position) {
        if (position < 0) return;
        RecyclerView.ViewHolder vh = pager.findViewHolderForAdapterPosition(position);
        if (vh instanceof PlayerAdapter.VH) {
            ((PlayerAdapter.VH) vh).pauseAndMute();
        }
    }

    /** Pause+mute every attached child except {@code keep} (NO_POSITION = all). */
    private void pauseAllExcept(int keep) {
        if (pager == null) return;
        for (int i = 0; i < pager.getChildCount(); i++) {
            View child = pager.getChildAt(i);
            if (child == null) continue;
            RecyclerView.ViewHolder vh = pager.getChildViewHolder(child);
            if (!(vh instanceof PlayerAdapter.VH)) continue;
            int pos = vh.getBindingAdapterPosition();
            if (pos == RecyclerView.NO_POSITION || pos != keep) {
                ((PlayerAdapter.VH) vh).pauseAndMute();
            }
        }
        // Adapter walk covers off-screen holdovers still bound with a player.
        if (adapter != null) {
            for (int i = 0; i < adapter.getItemCount(); i++) {
                if (i == keep) continue;
                RecyclerView.ViewHolder vh = pager.findViewHolderForAdapterPosition(i);
                if (vh instanceof PlayerAdapter.VH) {
                    ((PlayerAdapter.VH) vh).pauseAndMute();
                }
            }
        }
    }

    /** Quiet-prepare adjacent page for snappy settle (never playWhenReady). */
    private void prefetchNeighbor(int position) {
        if (position < 0 || adapter == null || position >= adapter.getItemCount()) return;
        if (position == activePosition) return;
        RecyclerView.ViewHolder vh = pager.findViewHolderForAdapterPosition(position);
        if (vh instanceof PlayerAdapter.VH) {
            ((PlayerAdapter.VH) vh).prepareQuiet();
        }
    }

    @Override
    protected void onPause() {
        shareBlinkAllowed = false;
        stopShareBlinkOnAllPages();
        super.onPause();
        pauseAllExcept(RecyclerView.NO_POSITION);
    }

    @Override
    protected void onStop() {
        pauseAllExcept(RecyclerView.NO_POSITION);
        super.onStop();
    }

    @Override
    protected void onResume() {
        super.onResume();
        shareBlinkAllowed = true;
        if (activePosition >= 0) {
            settleOn(activePosition);
        } else {
            startShareBlinkForActivePage();
        }
    }

    @Override
    protected void onDestroy() {
        shareBlinkAllowed = false;
        stopShareBlinkOnAllPages();
        pauseAllExcept(RecyclerView.NO_POSITION);
        if (adapter != null) {
            adapter.releaseAll();
        }
        sPlaylist = null;
        super.onDestroy();
    }

    private class PlayerAdapter extends RecyclerView.Adapter<PlayerAdapter.VH> {
        private final List<ModelClass.Datum> data;

        PlayerAdapter(List<ModelClass.Datum> data) {
            this.data = data;
        }

        @NonNull
        @Override
        public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View v = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_status_video_page, parent, false);
            v.setLayoutParams(new RecyclerView.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT));
            return new VH(v);
        }

        @Override
        public void onBindViewHolder(@NonNull VH holder, int position) {
            holder.bind(data.get(position), position, data.size());
            // Auto-start only the settled page; neighbors stay muted/paused.
            if (position == activePosition) {
                holder.itemView.post(() -> {
                    if (holder.getBindingAdapterPosition() == activePosition) {
                        pauseAllExcept(activePosition);
                        holder.play();
                    } else {
                        holder.pauseAndMute();
                    }
                });
            } else {
                holder.pauseAndMute();
            }
        }

        @Override
        public void onViewAttachedToWindow(@NonNull VH holder) {
            super.onViewAttachedToWindow(holder);
            int pos = holder.getBindingAdapterPosition();
            if (pos != activePosition) {
                holder.pauseAndMute();
            }
        }

        @Override
        public void onViewDetachedFromWindow(@NonNull VH holder) {
            holder.pauseAndMute();
            super.onViewDetachedFromWindow(holder);
        }

        @Override
        public void onViewRecycled(@NonNull VH holder) {
            holder.release();
            super.onViewRecycled(holder);
        }

        @Override
        public int getItemCount() {
            return data.size();
        }

        void releaseAll() {
            for (int i = 0; i < getItemCount(); i++) {
                RecyclerView.ViewHolder vh = pager.findViewHolderForAdapterPosition(i);
                if (vh instanceof VH) {
                    ((VH) vh).release();
                }
            }
        }

        class VH extends RecyclerView.ViewHolder {
            final ImageView poster;
            final PlayerView exoView;
            final YouTubePlayerView ytView;
            final ProgressBar progress;
            final TextView title;
            final TextView writerName;
            final TextView hint;
            final ImageView shareBtn;

            @Nullable ExoPlayer exo;
            @Nullable YouTubePlayer ytPlayer;
            @Nullable String ytIdPending;
            boolean ytInitialized;
            @Nullable ModelClass.Datum item;
            boolean wantPlay;
            @Nullable String lastStreamUrl;
            private static final long BUFFER_SPINNER_DELAY_MS = 450L;
            private final Runnable showBufferingRunnable = () -> {
                if (!wantPlay || !isSettledActive() || exo == null) {
                    return;
                }
                if (exo.getPlaybackState() == Player.STATE_BUFFERING) {
                    itemView.findViewById(R.id.status_page_progress).setVisibility(View.VISIBLE);
                }
            };

            VH(View itemView) {
                super(itemView);
                poster = itemView.findViewById(R.id.status_page_poster);
                exoView = itemView.findViewById(R.id.status_page_exo);
                ytView = itemView.findViewById(R.id.status_page_youtube);
                progress = itemView.findViewById(R.id.status_page_progress);
                title = itemView.findViewById(R.id.status_page_title);
                writerName = itemView.findViewById(R.id.status_page_writer);
                hint = itemView.findViewById(R.id.status_page_hint);
                shareBtn = itemView.findViewById(R.id.status_page_share);
            }

            void bind(ModelClass.Datum datum, int position, int total) {
                stopShareBlink();
                // Soft release players only when switching different posts.
                boolean sameItem = item != null && datum != null
                        && item.getPostId() != null
                        && item.getPostId().equals(datum.getPostId());
                if (!sameItem) {
                    releasePlayersOnly();
                }
                item = datum;
                wantPlay = false;
                lastStreamUrl = null;
                title.setText(datum.getTitle() != null ? datum.getTitle() : "");
                writerName.setText(
                        AutoNewsBylineHelper.displayWriterName(
                                datum.getWriterName() != null ? datum.getWriterName() : ""));
                hint.setText((position + 1) + " / " + total + "  ·  swipe for next");
                shareBtn.setOnClickListener(v -> sharePost(datum));
                VideoShareHelper.prefetchVideoCandidates(itemView.getContext(),
                        StatusVideoMedia.resolveProgressiveShareUrls(datum));

                String thumb = StatusVideoMedia.resolveThumbnailUrl(datum);
                poster.setVisibility(View.VISIBLE);
                poster.setScaleType(ImageView.ScaleType.CENTER_CROP);
                if (!TextUtils.isEmpty(thumb)) {
                    Glide.with(poster.getContext())
                            .load(thumb)
                            .centerCrop()
                            .diskCacheStrategy(DiskCacheStrategy.AUTOMATIC)
                            .placeholder(R.color.image_placeholder)
                            .error(R.color.image_placeholder)
                            .into(poster);
                } else {
                    Glide.with(poster.getContext()).clear(poster);
                    poster.setImageDrawable(null);
                    poster.setBackgroundResource(R.color.image_placeholder);
                }

                if (!sameItem) {
                    exoView.setVisibility(View.GONE);
                    ytView.setVisibility(View.GONE);
                }
                progress.setVisibility(View.GONE);
            }

            private boolean isSettledActive() {
                int pos = getBindingAdapterPosition();
                return pos != RecyclerView.NO_POSITION && pos == activePosition;
            }

            void play() {
                if (item == null || isFinishing()) return;
                // Guard: never start audio unless we are the settled/current page.
                if (!isSettledActive()) {
                    pauseAndMute();
                    return;
                }
                wantPlay = true;

                // Prefer YouTube only when media_type says so or URL is youtu-ish.
                String ytId = StatusVideoMedia.resolveYoutubeId(item);
                String stream = StatusVideoMedia.resolveStreamUrl(item);
                // Flipper fallback: raw video_url if helpers return empty and not youtube-ish.
                if (TextUtils.isEmpty(stream) && TextUtils.isEmpty(ytId)
                        && !TextUtils.isEmpty(item.getVideoUrl())) {
                    String raw = item.getVideoUrl().trim();
                    if (raw.startsWith("http") || raw.startsWith("//")) {
                        stream = StatusVideoMedia.ensureHttps(raw);
                    } else if (raw.length() == 11 && raw.matches("[\\w-]{11}")) {
                        ytId = raw;
                    }
                }

                String media = item.getMediaType() != null ? item.getMediaType().trim() : "";
                showLog("StatusPlayer play id=" + item.getPostId()
                        + " pos=" + getBindingAdapterPosition()
                        + " media_type=" + media
                        + " post_type=" + item.getPostType()
                        + " yt=" + ytId
                        + " stream=" + StatusVideoMedia.summarize(stream)
                        + " video_url=" + StatusVideoMedia.summarize(item.getVideoUrl())
                        + " download=" + StatusVideoMedia.summarize(item.getDownloadUrl()));

                // media_type 5/3 → Exo path first (even if a spurious YT id was guessed),
                // unless the "stream" is actually a YouTube URL (then prefer YT).
                boolean preferExo = "3".equals(media) || "5".equals(media);
                boolean preferYt = "4".equals(media) || "6".equals(media);
                if (preferExo && !TextUtils.isEmpty(ytId)
                        && (TextUtils.isEmpty(stream) || YouTubeIdHelper.isYouTubeish(stream))) {
                    // Uploaded as full_video file type but URL is YouTube — play in-app YT.
                    preferExo = false;
                    preferYt = true;
                }

                if (preferExo && !TextUtils.isEmpty(stream)) {
                    VideoShareHelper.prefetchVideoCandidates(itemView.getContext(),
                            StatusVideoMedia.resolveProgressiveShareUrls(item));
                    startExo(stream, /*play*/ true);
                } else if (preferYt && !TextUtils.isEmpty(ytId)) {
                    startYoutube(ytId, /*play*/ true);
                } else if (!TextUtils.isEmpty(ytId) && !preferExo) {
                    startYoutube(ytId, /*play*/ true);
                } else if (!TextUtils.isEmpty(stream) && !YouTubeIdHelper.isYouTubeish(stream)) {
                    startExo(stream, /*play*/ true);
                } else if (!TextUtils.isEmpty(ytId)) {
                    startYoutube(ytId, /*play*/ true);
                } else {
                    progress.setVisibility(View.GONE);
                    poster.setVisibility(View.VISIBLE);
                    showLog("StatusPlayer NO media for id=" + item.getPostId());
                    Toast.makeText(StatusVideoPlayerActivity.this,
                            "Video unavailable", Toast.LENGTH_SHORT).show();
                }
            }

            /** Mute+pause; used for neighbors and offscreen pages. */
            void pauseAndMute() {
                wantPlay = false;
                cancelBufferingSpinner();
                if (exo != null) {
                    try {
                        exo.setPlayWhenReady(false);
                        exo.setVolume(0f);
                        exo.pause();
                    } catch (Exception ignored) {
                    }
                }
                if (ytPlayer != null) {
                    try {
                        ytPlayer.pause();
                        ytPlayer.mute();
                    } catch (Exception ignored) {
                    }
                }
            }

            /** Prepare stream without sound for adjacent pages. */
            void prepareQuiet() {
                if (item == null || isSettledActive()) return;
                wantPlay = false;
                String stream = StatusVideoMedia.resolveStreamUrl(item);
                if (TextUtils.isEmpty(stream) && !TextUtils.isEmpty(item.getVideoUrl())) {
                    String raw = item.getVideoUrl().trim();
                    String ytCheck = StatusVideoMedia.resolveYoutubeId(item);
                    if ((raw.startsWith("http") || raw.startsWith("//")) && ytCheck == null) {
                        stream = StatusVideoMedia.ensureHttps(raw);
                    }
                }
                String media = item.getMediaType() != null ? item.getMediaType().trim() : "";
                boolean preferExo = "3".equals(media) || "5".equals(media);
                String ytId = StatusVideoMedia.resolveYoutubeId(item);
                if ((preferExo || TextUtils.isEmpty(ytId)) && !TextUtils.isEmpty(stream)) {
                    startExo(stream, /*play*/ false);
                }
                // YouTube iframe init is heavy — skip quiet prepare for YT neighbors.
            }

            void startShareBlink() {
                shareBtn.clearAnimation();
                shareBtn.setAlpha(1f);
                Animation blink = AnimationUtils.loadAnimation(
                        itemView.getContext(), R.anim.slow_blink);
                shareBtn.startAnimation(blink);
            }

            void stopShareBlink() {
                shareBtn.clearAnimation();
                shareBtn.setAlpha(1f);
            }

            void release() {
                wantPlay = false;
                stopShareBlink();
                releasePlayersOnly();
                try {
                    // YouTube view must be re-inited after full release; clear init flags.
                    if (ytInitialized) {
                        ytView.release();
                    }
                } catch (Exception ignored) {
                }
                ytInitialized = false;
                ytPlayer = null;
                ytIdPending = null;
                exoView.setVisibility(View.GONE);
                ytView.setVisibility(View.GONE);
                progress.setVisibility(View.GONE);
            }

            private void releasePlayersOnly() {
                if (exo != null) {
                    try {
                        exo.setPlayWhenReady(false);
                        exo.setVolume(0f);
                        exoView.setPlayer(null);
                        exo.release();
                    } catch (Exception ignored) {
                    }
                    exo = null;
                }
                lastStreamUrl = null;
                if (ytPlayer != null) {
                    try {
                        ytPlayer.pause();
                        ytPlayer.mute();
                    } catch (Exception ignored) {
                    }
                }
            }

            private void startExo(String url, boolean play) {
                if (play && !isSettledActive()) {
                    pauseAndMute();
                    return;
                }
                String safeUrl = StatusVideoMedia.ensureHttps(url);
                // Stop YouTube surface if we were on a YT page.
                if (ytPlayer != null) {
                    try {
                        ytPlayer.pause();
                        ytPlayer.mute();
                    } catch (Exception ignored) {
                    }
                }
                ytView.setVisibility(View.GONE);

                exoView.setVisibility(View.VISIBLE);

                if (exo == null) {
                    exo = new ExoPlayer.Builder(itemView.getContext())
                            .setSeekBackIncrementMs(5000)
                            .setSeekForwardIncrementMs(5000)
                            .build();
                    exoView.setPlayer(exo);
                    // Match Flipper full_video resize.
                    exoView.setResizeMode(AspectRatioFrameLayout.RESIZE_MODE_FIT);
                    exo.addListener(new Player.Listener() {
                        @Override
                        public void onPlaybackStateChanged(int state) {
                            if (!wantPlay || !isSettledActive()) {
                                if (exo != null) {
                                    exo.setPlayWhenReady(false);
                                    exo.setVolume(0f);
                                }
                                return;
                            }
                            if (state == Player.STATE_READY) {
                                cancelBufferingSpinner();
                                poster.setVisibility(View.GONE);
                                showLog("StatusPlayer exo READY");
                            } else if (state == Player.STATE_BUFFERING) {
                                scheduleBufferingSpinner();
                            } else if (state == Player.STATE_ENDED) {
                                cancelBufferingSpinner();
                            } else if (state == Player.STATE_IDLE) {
                                cancelBufferingSpinner();
                            }
                        }

                        @Override
                        public void onIsPlayingChanged(boolean isPlaying) {
                            // Second safeguard: if we are no longer the active page, stop.
                            if (isPlaying && (!wantPlay || !isSettledActive()) && exo != null) {
                                exo.setPlayWhenReady(false);
                                exo.setVolume(0f);
                                exo.pause();
                            }
                        }

                        @Override
                        public void onPlayerError(@NonNull PlaybackException error) {
                            showLog("StatusPlayer exo ERROR: " + error.getErrorCodeName()
                                    + " " + error.getMessage()
                                    + " url=" + StatusVideoMedia.summarize(safeUrl));
                            cancelBufferingSpinner();
                            poster.setVisibility(View.VISIBLE);
                            if (wantPlay && isSettledActive()) {
                                Toast.makeText(StatusVideoPlayerActivity.this,
                                        "Couldn't play video", Toast.LENGTH_SHORT).show();
                            }
                        }
                    });
                }

                if (!safeUrl.equals(lastStreamUrl)) {
                    lastStreamUrl = safeUrl;
                    MediaItem mediaItem = MediaItem.fromUri(Uri.parse(safeUrl));
                    exo.setMediaItem(mediaItem);
                    exo.prepare();
                }
                if (play && wantPlay && isSettledActive()) {
                    exo.setVolume(1f);
                    exo.setPlayWhenReady(true);
                } else {
                    exo.setVolume(0f);
                    exo.setPlayWhenReady(false);
                }
                exo.setRepeatMode(Player.REPEAT_MODE_ONE);
            }

            private void scheduleBufferingSpinner() {
                itemView.removeCallbacks(showBufferingRunnable);
                itemView.postDelayed(showBufferingRunnable, BUFFER_SPINNER_DELAY_MS);
            }

            private void cancelBufferingSpinner() {
                itemView.removeCallbacks(showBufferingRunnable);
                progress.setVisibility(View.GONE);
            }

            private void startYoutube(String videoId, boolean play) {
                if (play && !isSettledActive()) {
                    pauseAndMute();
                    return;
                }
                // Stop Exo before showing YouTube (mirrors flip view type switch).
                if (exo != null) {
                    try {
                        exo.setPlayWhenReady(false);
                        exo.setVolume(0f);
                        exoView.setPlayer(null);
                        exo.release();
                    } catch (Exception ignored) {
                    }
                    exo = null;
                    lastStreamUrl = null;
                }
                exoView.setVisibility(View.GONE);
                if (play) {
                    progress.setVisibility(View.VISIBLE);
                }
                ytView.setVisibility(View.VISIBLE);
                ytIdPending = videoId;
                if (ytInitialized && ytPlayer != null) {
                    try {
                        if (play && wantPlay && isSettledActive()) {
                            ytPlayer.unMute();
                            ytPlayer.loadVideo(videoId, 0f);
                        } else {
                            ytPlayer.cueVideo(videoId, 0f);
                            ytPlayer.mute();
                            ytPlayer.pause();
                        }
                        progress.setVisibility(View.GONE);
                        if (play) {
                            poster.setVisibility(View.GONE);
                        }
                    } catch (Exception e) {
                        showLog("StatusPlayer yt reload: " + e.getMessage());
                        progress.setVisibility(View.GONE);
                    }
                    return;
                }
                if (ytInitialized) {
                    // Stuck after release without player — re-init by resetting flag.
                    ytInitialized = false;
                }
                ytInitialized = true;
                Lifecycle lifecycle = getLifecycle();
                try {
                    lifecycle.addObserver(ytView);
                } catch (Exception ignored) {
                }
                AbstractYouTubePlayerListener listener = new AbstractYouTubePlayerListener() {
                    @Override
                    public void onReady(@NonNull YouTubePlayer youTubePlayer) {
                        ytPlayer = youTubePlayer;
                        if (ytIdPending == null) return;
                        // Async ready can race past settle — only load when still active + wantPlay.
                        if (wantPlay && isSettledActive()) {
                            try {
                                youTubePlayer.unMute();
                                youTubePlayer.loadVideo(ytIdPending, 0f);
                                progress.setVisibility(View.GONE);
                                poster.setVisibility(View.GONE);
                                showLog("StatusPlayer yt READY id=" + ytIdPending);
                            } catch (Exception ignored) {
                            }
                        } else {
                            try {
                                youTubePlayer.cueVideo(ytIdPending, 0f);
                                youTubePlayer.mute();
                                youTubePlayer.pause();
                            } catch (Exception ignored) {
                            }
                        }
                    }

                    @Override
                    public void onError(@NonNull YouTubePlayer youTubePlayer,
                            @NonNull com.pierfrancescosoffritti.androidyoutubeplayer.core.player.PlayerConstants.PlayerError error) {
                        showLog("StatusPlayer yt ERROR: " + error);
                        progress.setVisibility(View.GONE);
                        poster.setVisibility(View.VISIBLE);
                    }
                };
                try {
                    IFramePlayerOptions options = new IFramePlayerOptions.Builder(itemView.getContext())
                            .controls(1)
                            .build();
                    ytView.initialize(listener, true, options);
                } catch (Exception e) {
                    showLog("StatusPlayer yt init fail: " + e.getMessage());
                    progress.setVisibility(View.GONE);
                    ytInitialized = false;
                }
            }
        }
    }

    private JsonObject buildShareCountRequest(String property, long postId) {
        LikeSelectionRequest requestModel = new LikeSelectionRequest();
        requestModel.setDraft_id((long) SharedPrefsData.getInt(
                getApplicationContext(), Constants.DraftID, Constants.PREF_NAME));
        requestModel.setPost_id(postId);
        requestModel.setProperty(property);
        String jsonString = new Gson().toJson(requestModel);
        EncritonRequestData encrypted = new EncritonRequestData();
        encrypted.setData(encrypt(jsonString));
        return new Gson().toJsonTree(encrypted).getAsJsonObject();
    }

    private void sharePost(ModelClass.Datum item) {
        if (item == null) return;
        String link = item.getShareLink();
        if (TextUtils.isEmpty(link) && item.getPostId() != null) {
            link = "https://anws.in/" + item.getPostId();
        }
        String posterUrl = StatusVideoMedia.resolveSharePosterUrl(item);
        final ModelClass.Datum shareItem = item;
        final VideoShareHelper.OnShareCompleteListener shareListener =
                new VideoShareHelper.OnShareCompleteListener() {
                    @Override
                    public void onShareStarted() {
                    }

                    @Override
                    public void onShareConfirmed() {
                        if (shareItem.getPostId() == null) return;
                        int shares = shareItem.getShares() != null ? shareItem.getShares() : 0;
                        shareItem.setShares(shares + 1);
                        JsonObject otp = buildShareCountRequest("share", shareItem.getPostId());
                        showLog("StatusPlayer share count post=" + shareItem.getPostId());
                        api.update_post_count("v3", otp).enqueue(new Callback<EncreptionRequest>() {
                            @Override
                            public void onResponse(Call<EncreptionRequest> call,
                                                    Response<EncreptionRequest> response) {
                                try {
                                    EncreptionRequest body = response.body();
                                    if (body == null || body.getData() == null) return;
                                    LikeDownloadRespouse shareResp = new Gson().fromJson(
                                            decrypt(body.getData()), LikeDownloadRespouse.class);
                                    if (shareResp != null && Boolean.TRUE.equals(shareResp.getSuccess())
                                            && shareResp.getShares() != null) {
                                        shareItem.setShares(shareResp.getShares());
                                    }
                                } catch (Exception e) {
                                    showLog("StatusPlayer share count parse: " + e.getMessage());
                                }
                            }

                            @Override
                            public void onFailure(Call<EncreptionRequest> call, Throwable t) {
                                showLog("StatusPlayer share count fail: "
                                        + (t != null ? t.getMessage() : "null"));
                            }
                        });
                    }
                };
        String[] progressive = StatusVideoMedia.resolveProgressiveShareUrls(item);
        StatusVideoMedia.ShareUrlPair urls = StatusVideoMedia.resolveShareFileUrls(item);
        boolean halfArticle = "normal_video".equalsIgnoreCase(item.getPostType());
        VideoShareHelper.shareVideoCacheFirstOrLink(this, this, posterUrl, progressive,
                urls.primary, urls.alternate, item.getTitle(), item.getDescription(), link,
                item.getPostId(), VideoShareHelper.ShareMode.GENERAL, halfArticle,
                StatusVideoMedia.isYoutubeFeedDatum(item), shareListener);
    }
}
