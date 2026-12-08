package com.anyNews.anynews.Utils;

import android.app.Activity;
import android.app.ProgressDialog;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.drawable.Drawable;
import android.content.ClipData;
import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.provider.MediaStore;
import android.text.TextUtils;
import android.util.Log;
import android.webkit.MimeTypeMap;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;

import com.anyNews.anynews.R;

import java.io.BufferedOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import okhttp3.ConnectionPool;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

public class VideoShareHelper {

    private static final String TAG = "AnyNewsVideoShare";
    /**
     * Server-transcoded progressive MP4s are already small + watermarked; skip on-device
     * MediaCodec re-encode (half-article logo stamp) at or below this size.
     */
    private static final long SKIP_ON_DEVICE_STAMP_BYTES = 4L * 1024L * 1024L;

    public enum ShareMode {
        GENERAL,
        WHATSAPP_CHAT,
        WHATSAPP_STATUS
    }

    public interface OnShareCompleteListener {
        /** Intent launched / chooser opened — unlock UI only (not a counted share). */
        void onShareStarted();

        /**
         * User picked a target from the share sheet, or WhatsApp returned RESULT_OK
         * after Send. Opening WhatsApp does not call this. Default no-op for
         * callers that only unlock UI.
         */
        default void onShareConfirmed() {
        }
    }

    private static final int SHARE_IO_BUFFER_BYTES = 1 << 18;
    /** Reject HTML/error stubs and zero-byte saves masquerading as video. */
    private static final int MIN_VIDEO_BYTES = 16 * 1024;
    private static final String SHARE_CACHE_DIR = "share_videos";
    private static final String SHARE_POSTER_CACHE_DIR = "share_posters";
    private static final int SHARE_POSTER_MAX_PX = 1280;
    /** Per-URL network budget so the share spinner cannot hang for minutes on a dead host. */
    private static final long SHARE_DOWNLOAD_CALL_TIMEOUT_SEC = 40L;
    private static final long SHARE_CONNECT_TIMEOUT_SEC = 15L;
    private static final long SHARE_READ_TIMEOUT_SEC = 40L;
    /** Total wall time to try all progressive candidates before failing open. */
    private static final long SHARE_PREPARE_BUDGET_MS = 45_000L;
    private static final OkHttpClient CLIENT = new OkHttpClient.Builder()
            .connectionPool(new ConnectionPool(6, 5, TimeUnit.MINUTES))
            .connectTimeout(SHARE_CONNECT_TIMEOUT_SEC, TimeUnit.SECONDS)
            .readTimeout(SHARE_READ_TIMEOUT_SEC, TimeUnit.SECONDS)
            .callTimeout(SHARE_DOWNLOAD_CALL_TIMEOUT_SEC, TimeUnit.SECONDS)
            .build();
    private static final ConcurrentHashMap<String, Object> DOWNLOAD_LOCKS = new ConcurrentHashMap<>();
    private static final ConcurrentHashMap<String, Boolean> PREFETCH_IN_FLIGHT = new ConcurrentHashMap<>();
    private static final ConcurrentHashMap<String, Boolean> STAMP_RUNNING = new ConcurrentHashMap<>();
    private static final ExecutorService PREFETCH_EXECUTOR =
            Executors.newFixedThreadPool(2, r -> {
                Thread t = new Thread(r, "video-share-prefetch");
                t.setDaemon(true);
                return t;
            });
    /** How long a share will wait for a logo that is already being stamped. */
    private static final long HALF_STAMP_WAIT_MS = 700L;
    private static final String[] WHATSAPP_PACKAGES = {
            "com.whatsapp",
            "com.whatsapp.w4b"
    };
    private static ProgressDialog progressDialog;
    private static volatile Thread downloadThread;
    /** Brief wait after kicking prefetch so a warm share cache can satisfy the tap. */
    private static final long SHARE_CACHE_MICRO_WAIT_MS = 300L;
    /** Spinner only after this delay — most prefetched shares finish before UI shows. */
    private static final long SHARE_PROGRESS_DELAY_MS = 700L;
    private static final Handler progressDelayHandler = new Handler(Looper.getMainLooper());
    @Nullable
    private static Runnable pendingProgressShow;
    /** Per share-worker download time (network only), not cache hits. */
    private static final ThreadLocal<long[]> SHARE_DOWNLOAD_MS = new ThreadLocal<>();

    public static void shareVideo(Context context, Activity activity, String videoUrl, String title,
                                    String shareLink, ShareMode mode, OnShareCompleteListener listener) {
        shareVideo(context, activity, videoUrl, null, title, null, shareLink, mode,
                context.getString(R.string.video_status_sharing), listener);
    }

    public static void shareVideo(Context context, Activity activity, String videoUrl, String title,
                                    String description, String shareLink, ShareMode mode,
                                    OnShareCompleteListener listener) {
        shareVideo(context, activity, videoUrl, null, title, description, shareLink, mode,
                context.getString(R.string.video_status_sharing), listener);
    }

    public static void shareVideo(Context context, Activity activity, String videoUrl, String title,
                                    String shareLink, ShareMode mode, String statusMessage,
                                    OnShareCompleteListener listener) {
        shareVideo(context, activity, videoUrl, null, title, null, shareLink, mode, statusMessage, listener);
    }

    public static void shareVideo(Context context, Activity activity, String primaryUrl,
                                    String alternateUrl, String title, String description,
                                    String shareLink, ShareMode mode,
                                    OnShareCompleteListener listener) {
        shareVideo(context, activity, primaryUrl, alternateUrl, title, description, shareLink, mode,
                context.getString(R.string.video_status_sharing), listener);
    }

    public static void shareVideo(Context context, Activity activity, String primaryUrl,
                                    String alternateUrl, String title, String description,
                                    String shareLink, ShareMode mode, String statusMessage,
                                    OnShareCompleteListener listener) {
        sharePrepared(context, activity, primaryUrl, alternateUrl, title, description, shareLink,
                mode, statusMessage, listener, false, null);
    }

    public static void shareVideo(Context context, Activity activity, String[] progressiveUrls,
                                    String playUrl, String title, String description,
                                    String shareLink, ShareMode mode,
                                    OnShareCompleteListener listener) {
        sharePrepared(context, activity, playUrl, null, title, description, shareLink, mode,
                context.getString(R.string.video_status_sharing), listener, false, progressiveUrls);
    }

    /**
     * Half-article video share — branded MP4 when possible. {@link #saveHalfArticleVideo}
     * still downloads branded MP4 to Downloads on demand.
     */
    public static void shareHalfArticleVideo(Context context, Activity activity, String primaryUrl,
                                              String alternateUrl, String title, String description,
                                              String shareLink, ShareMode mode,
                                              OnShareCompleteListener listener) {
        sharePrepared(context, activity, primaryUrl, alternateUrl, title, description, shareLink,
                mode, context.getString(R.string.video_status_sharing), listener, true, null);
    }

    public static void shareHalfArticleVideo(Context context, Activity activity, String[] progressiveUrls,
                                              String playUrl, String title, String description,
                                              String shareLink, ShareMode mode,
                                              OnShareCompleteListener listener) {
        sharePrepared(context, activity, playUrl, null, title, description, shareLink, mode,
                context.getString(R.string.video_status_sharing), listener, true, progressiveUrls);
    }

    /**
     * Native progressive video: try warm cache (instant MP4), then download via
     * {@link #sharePrepared}. YouTube and items with no progressive URL use
     * {@link #shareVideoLinkCard} only.
     */
    public static void shareVideoCacheFirstOrLink(Context context, Activity activity,
                                                  @Nullable String posterUrl,
                                                  @Nullable String[] progressiveUrls,
                                                  @Nullable String primaryUrl,
                                                  @Nullable String alternateUrl,
                                                  String title, String description,
                                                  @Nullable String shareLink, @Nullable Long postId,
                                                  ShareMode mode, boolean halfArticleLogo,
                                                  boolean linkOnlyYoutube,
                                                  OnShareCompleteListener listener) {
        if (context == null) {
            return;
        }
        if (linkOnlyYoutube) {
            shareVideoLinkCard(context, activity, posterUrl, title, description, shareLink, postId,
                    mode, listener);
            return;
        }
        final String[] candidates = mergeShareCandidates(
                uniqueUrls(primaryUrl, alternateUrl), progressiveUrls);
        if (candidates.length == 0) {
            shareVideoLinkCard(context, activity, posterUrl, title, description, shareLink, postId,
                    mode, listener);
            return;
        }
        prefetchVideoCandidates(context, candidates);
        if (halfArticleLogo) {
            prefetchHalfArticleVideo(context, primaryUrl, alternateUrl);
        }
        final long shareStart = SystemClock.elapsedRealtime();
        final String logoKey = candidates[0];
        if (tryLaunchCachedNativeShare(context, activity, candidates, logoKey, title, description,
                shareLink, mode, listener, halfArticleLogo, shareStart)) {
            return;
        }
        new Thread(() -> {
            try {
                Thread.sleep(SHARE_CACHE_MICRO_WAIT_MS);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            }
            final Handler mainHandler = new Handler(Looper.getMainLooper());
            mainHandler.post(() -> {
                if (tryLaunchCachedNativeShare(context, activity, candidates, logoKey, title,
                        description, shareLink, mode, listener, halfArticleLogo, shareStart)) {
                    return;
                }
                sharePrepared(context, activity, primaryUrl, alternateUrl, title, description,
                        shareLink, mode, context.getString(R.string.video_status_sharing), listener,
                        halfArticleLogo, progressiveUrls);
            });
        }, "video-share-warm").start();
    }

    private static boolean tryLaunchCachedNativeShare(Context context, Activity activity,
                                                      String[] candidates, String logoKey,
                                                      String title, String description,
                                                      String shareLink, ShareMode mode,
                                                      OnShareCompleteListener listener,
                                                      boolean halfArticleLogo, long shareStartMs) {
        if (halfArticleLogo) {
            return launchReadyHalfShare(context, activity, candidates, logoKey, title, description,
                    shareLink, mode, listener, shareStartMs);
        }
        PreparedShare ready = tryResolveReadyShare(context, candidates);
        if (ready == null) {
            return false;
        }
        logShareMetrics("full_cache", 0L, 0L, SystemClock.elapsedRealtime() - shareStartMs,
                ready.file);
        launchShareIntent(context, activity, ready.uri,
                videoShareMime(ready.file, ready.mimeType), title, description, shareLink, mode,
                listener);
        if (listener != null) {
            listener.onShareStarted();
        }
        return true;
    }

    /**
     * Fast outbound share: opens the system sheet immediately with caption + https
     * article link. No in-app MP4 download and no blocking poster fetch — the
     * recipient app / browser loads the video from the link.
     */
    public static void shareVideoLinkCard(Context context, Activity activity,
                                          @Nullable String posterUrl, String title,
                                          String description, @Nullable String shareLink,
                                          @Nullable Long postId, ShareMode mode,
                                          OnShareCompleteListener listener) {
        if (context == null) {
            return;
        }
        final Context app = context.getApplicationContext();
        final String httpsLink = ShareOutboundHelper.resolveHttpsShareLink(
                app, shareLink, postId);
        if (TextUtils.isEmpty(httpsLink) && (postId == null || postId <= 0L)) {
            Toast.makeText(app, "Video is not available to share", Toast.LENGTH_SHORT).show();
            if (listener != null) {
                listener.onShareStarted();
            }
            return;
        }
        if (listener != null) {
            listener.onShareStarted();
        }
        final String caption = buildVideoLinkShareCaption(app, title, description, httpsLink, postId);
        final Handler mainHandler = new Handler(Looper.getMainLooper());
        mainHandler.post(() -> launchLinkShareIntent(app, activity, caption, title, httpsLink,
                mode, listener));
    }

    /**
     * Saves a half-article video into Downloads with the share logo.
     * If the logo cannot be added, the original file is still saved.
     * No logo-status dialog or toast is shown.
     */
    public static void saveHalfArticleVideo(Context context, Activity activity, String primaryUrl,
                                             String alternateUrl, String displayName) {
        saveHalfArticleVideo(context, activity, null, primaryUrl, alternateUrl, displayName);
    }

    public static void saveHalfArticleVideo(Context context, Activity activity,
                                             @Nullable String[] progressiveUrls,
                                             String primaryUrl, String alternateUrl,
                                             String displayName) {
        saveProgressiveVideoToDownloads(
                context, activity, progressiveUrls, primaryUrl, alternateUrl, displayName, true);
    }

    /** Full-screen native video — validated progressive download, no logo stamp. */
    public static void saveFullVideo(Context context, Activity activity,
                                      @Nullable String[] progressiveUrls,
                                      String primaryUrl, String alternateUrl,
                                      String displayName) {
        saveProgressiveVideoToDownloads(
                context, activity, progressiveUrls, primaryUrl, alternateUrl, displayName, false);
    }

    private static void saveProgressiveVideoToDownloads(Context context, Activity activity,
                                                         @Nullable String[] progressiveUrls,
                                                         String primaryUrl, String alternateUrl,
                                                         String displayName,
                                                         boolean halfArticleLogo) {
        if (context == null) {
            return;
        }
        final String[] candidates = mergeShareCandidates(
                uniqueUrls(primaryUrl, alternateUrl), progressiveUrls);
        if (candidates.length == 0) {
            Toast.makeText(context, "Video is not available to download", Toast.LENGTH_SHORT).show();
            return;
        }
        if (activity != null) {
            VideoDownloadConfirmHelper.ensureNotificationPermission(activity);
        }
        Toast.makeText(context, "Your video is downloading", Toast.LENGTH_LONG).show();
        final Handler mainHandler = new Handler(Looper.getMainLooper());
        final String logoKey = candidates[0];
        final String status = context.getString(R.string.video_status_downloading);
        mainHandler.post(() -> showProgress(context, status));
        final String threadName = halfArticleLogo ? "half-video-download" : "full-video-download";
        downloadThread = new Thread(() -> {
            try {
                File videoFile = null;
                boolean brandedMp4 = false;
                if (halfArticleLogo) {
                    BrandedFile branded = resolveHalfVideoFile(context, candidates, logoKey,
                            status, mainHandler, true, true);
                    if (branded != null && branded.file != null) {
                        videoFile = branded.file;
                        brandedMp4 = branded.branded;
                    }
                } else {
                    PreparedShare prepared = null;
                    for (String candidate : candidates) {
                        prepared = prepareShareableVideo(context, candidate, status, mainHandler, true);
                        if (prepared != null && prepared.file != null
                                && isLikelyVideoPayload(prepared.file, null)) {
                            break;
                        }
                        if (prepared != null && prepared.file != null) {
                            //noinspection ResultOfMethodCallIgnored
                            prepared.file.delete();
                        }
                        prepared = null;
                    }
                    if (prepared != null) {
                        videoFile = prepared.file;
                    }
                }
                if (videoFile == null) {
                    mainHandler.post(() -> {
                        dismissProgress();
                        Toast.makeText(context, "Unable to download video", Toast.LENGTH_LONG).show();
                    });
                    return;
                }
                String savedName = displayName;
                if (!brandedMp4) {
                    String ext = getExtension(videoFile.getName());
                    if (savedName != null && !savedName.toLowerCase().endsWith("." + ext)) {
                        int dot = savedName.lastIndexOf('.');
                        savedName = (dot > 0 ? savedName.substring(0, dot) : savedName) + "." + ext;
                    }
                } else if (savedName != null && !savedName.toLowerCase().endsWith(".mp4")) {
                    int dot = savedName.lastIndexOf('.');
                    savedName = (dot > 0 ? savedName.substring(0, dot) : savedName) + ".mp4";
                }
                if (!isLikelyVideoPayload(videoFile, null)) {
                    //noinspection ResultOfMethodCallIgnored
                    videoFile.delete();
                    mainHandler.post(() -> {
                        dismissProgress();
                        Toast.makeText(context, "Unable to download video", Toast.LENGTH_LONG).show();
                    });
                    return;
                }
                savedName = normalizeDownloadDisplayName(savedName, videoFile);
                Uri saved = exportToDownloads(context.getApplicationContext(), videoFile, savedName);
                final String finalName = savedName;
                mainHandler.post(() -> {
                    dismissProgress();
                    VideoDownloadConfirmHelper.showSavedVideo(context, saved, finalName);
                });
            } catch (InterruptedException e) {
                mainHandler.post(VideoShareHelper::dismissProgress);
            } catch (Exception e) {
                e.printStackTrace();
                mainHandler.post(() -> {
                    dismissProgress();
                    Toast.makeText(context, "Unable to download video", Toast.LENGTH_LONG).show();
                });
            }
        }, threadName);
        downloadThread.start();
    }

    private static void sharePrepared(Context context, Activity activity, String primaryUrl,
                                      String alternateUrl, String title, String description,
                                      String shareLink, ShareMode mode, String statusMessage,
                                      OnShareCompleteListener listener, boolean halfArticleLogo,
                                      @Nullable String[] progressiveCandidates) {
        final String[] candidates = mergeShareCandidates(
                uniqueUrls(primaryUrl, alternateUrl), progressiveCandidates);
        if (candidates.length == 0) {
            Toast.makeText(context, "Video is not available to share", Toast.LENGTH_SHORT).show();
            if (listener != null) {
                listener.onShareStarted();
            }
            return;
        }

        final Handler mainHandler = new Handler(Looper.getMainLooper());
        final String logoKey = candidates[0];

        if (halfArticleLogo) {
            // Branded file if the stamp already finished; otherwise the local
            // video right now. Do not wait on a stamp that is still running.
            final long halfInstantStart = SystemClock.elapsedRealtime();
            if (launchReadyHalfShare(context, activity, candidates, logoKey, title, description,
                    shareLink, mode, listener, halfInstantStart)) {
                return;
            }
        } else {
            // Instant path: any local/cache hit — skip worker thread + dialog.
            final long shareStart = SystemClock.elapsedRealtime();
            PreparedShare ready = tryResolveReadyShare(context, candidates);
            if (ready != null) {
                logShareMetrics(halfArticleLogo ? "half_cache" : "full_cache",
                        0L, 0L, SystemClock.elapsedRealtime() - shareStart, ready.file);
                launchShareIntent(context, activity, ready.uri,
                        videoShareMime(ready.file, ready.mimeType), title, description,
                        shareLink, mode, listener);
                if (listener != null) {
                    listener.onShareStarted();
                }
                return;
            }
        }

        final long prepareDeadline = SystemClock.elapsedRealtime() + SHARE_PREPARE_BUDGET_MS;
        final long shareWorkerStart = SystemClock.elapsedRealtime();
        mainHandler.post(() -> Toast.makeText(context,
                context.getString(R.string.video_status_sharing), Toast.LENGTH_SHORT).show());
        final Thread priorShareWorker = downloadThread;
        if (priorShareWorker != null && priorShareWorker.isAlive()) {
            priorShareWorker.interrupt();
        }
        downloadThread = new Thread(() -> {
            long downloadMs = 0L;
            long processMs = 0L;
            File metricsFile = null;
            try {
                SHARE_DOWNLOAD_MS.set(new long[]{0L});
                Uri shareUri;
                String mime;
                if (halfArticleLogo) {
                    long processStart = SystemClock.elapsedRealtime();
                    BrandedFile branded = resolveHalfVideoFile(context, candidates, logoKey,
                            statusMessage, mainHandler, true, false);
                    processMs = SystemClock.elapsedRealtime() - processStart;
                    downloadMs = takeShareDownloadMs();
                    if (branded == null || branded.file == null || branded.file.length() <= 0) {
                        if (Thread.currentThread().isInterrupted()) {
                            throw new InterruptedException();
                        }
                        mainHandler.post(() -> {
                            dismissProgress();
                            Toast.makeText(context, "Unable to prepare video for sharing", Toast.LENGTH_SHORT).show();
                            if (listener != null) {
                                listener.onShareStarted();
                            }
                        });
                        return;
                    }
                    metricsFile = branded.file;
                    shareUri = uriForShareFile(context, branded.file);
                    mime = branded.branded ? "video/mp4"
                            : videoShareMime(branded.file, resolveMimeType(branded.file, branded.file.getName()));
                } else {
                    PreparedShare prepared = null;
                    for (String candidate : candidates) {
                        if (SystemClock.elapsedRealtime() > prepareDeadline) {
                            break;
                        }
                        PreparedShare attempt = prepareShareableVideo(context, candidate,
                                statusMessage, mainHandler, true);
                        downloadMs = takeShareDownloadMs();
                        if (attempt == null || attempt.uri == null) {
                            continue;
                        }
                        if (attempt.file != null && !isLikelyVideoPayload(attempt.file, null)) {
                            //noinspection ResultOfMethodCallIgnored
                            attempt.file.delete();
                            continue;
                        }
                        prepared = attempt;
                        break;
                    }
            if (prepared == null || prepared.uri == null) {
                if (Thread.currentThread().isInterrupted()) {
                    throw new InterruptedException();
                }
                final boolean timedOut = SystemClock.elapsedRealtime() > prepareDeadline;
                mainHandler.post(() -> {
                    dismissProgress();
                    Toast.makeText(context, timedOut
                                    ? "Video is taking too long — check connection and try again"
                                    : "Unable to prepare video for sharing",
                            Toast.LENGTH_SHORT).show();
                    if (listener != null) {
                        listener.onShareStarted();
                    }
                });
                return;
            }
                    metricsFile = prepared.file;
                    shareUri = prepared.uri;
                    mime = videoShareMime(prepared.file, prepared.mimeType);
                }
                final Uri doneUri = shareUri;
                final String doneMime = mime;
                final long doneDownloadMs = downloadMs;
                final long doneProcessMs = processMs;
                final File doneMetricsFile = metricsFile;
                final long doneTotalMs = SystemClock.elapsedRealtime() - shareWorkerStart;
                logShareMetrics(halfArticleLogo ? "half_worker" : "full_worker",
                        doneDownloadMs, doneProcessMs, doneTotalMs, doneMetricsFile);
                mainHandler.post(() -> {
                    dismissProgress();
                    launchShareIntent(context, activity, doneUri, doneMime, title, description,
                            shareLink, mode, listener);
                    if (listener != null) {
                        listener.onShareStarted();
                    }
                });
            } catch (InterruptedException e) {
                SHARE_DOWNLOAD_MS.remove();
                mainHandler.post(() -> {
                    dismissProgress();
                    Toast.makeText(context, "Sharing was interrupted — try again",
                            Toast.LENGTH_SHORT).show();
                    if (listener != null) {
                        listener.onShareStarted();
                    }
                });
            } catch (Exception e) {
                SHARE_DOWNLOAD_MS.remove();
                e.printStackTrace();
                mainHandler.post(() -> {
                    dismissProgress();
                    Toast.makeText(context, "Unable to prepare video for sharing", Toast.LENGTH_SHORT).show();
                    if (listener != null) {
                        listener.onShareStarted();
                    }
                });
            } finally {
                SHARE_DOWNLOAD_MS.remove();
            }
        }, "video-share");
        downloadThread.start();
    }

    private static void logShareMetrics(String kind, long downloadMs, long processMs, long totalMs,
                                        @Nullable File file) {
        float sizeMb = -1f;
        if (file != null && file.exists()) {
            sizeMb = file.length() / (1024f * 1024f);
        }
        Log.i(TAG, String.format(Locale.US,
                "kind=%s downloadMs=%d processMs=%d totalMs=%d fileSizeMB=%.2f",
                kind, downloadMs, processMs, totalMs, sizeMb));
    }

    private static long takeShareDownloadMs() {
        long[] holder = SHARE_DOWNLOAD_MS.get();
        if (holder == null) {
            SHARE_DOWNLOAD_MS.set(new long[]{0L});
            return 0L;
        }
        return holder[0];
    }

    private static void addShareDownloadMs(long deltaMs) {
        if (deltaMs <= 0L) {
            return;
        }
        long[] holder = SHARE_DOWNLOAD_MS.get();
        if (holder == null) {
            holder = new long[]{0L};
            SHARE_DOWNLOAD_MS.set(holder);
        }
        holder[0] += deltaMs;
    }

    private static boolean skipOnDeviceHalfStamp(@Nullable File source) {
        return source != null && source.exists() && source.length() > 0
                && source.length() <= SKIP_ON_DEVICE_STAMP_BYTES;
    }

    /** Non-blocking resolve for content/file/cache hits only (no network). */
    private static PreparedShare tryResolveReadyShare(Context context, String sourceUrl) {
        return tryResolveReadyShare(context, new String[]{sourceUrl});
    }

    private static PreparedShare tryResolveReadyShare(Context context, String[] candidates) {
        if (candidates == null) {
            return null;
        }
        for (String sourceUrl : candidates) {
            if (sourceUrl == null || sourceUrl.trim().isEmpty()) {
                continue;
            }
            PreparedShare hit = tryResolveReadyShareOne(context, sourceUrl.trim());
            if (hit != null) {
                return hit;
            }
        }
        return null;
    }

    private static PreparedShare tryResolveReadyShareOne(Context context, String sourceUrl) {
        try {
            Uri parsed = Uri.parse(sourceUrl);
            String scheme = parsed.getScheme();
            if (scheme != null && scheme.equalsIgnoreCase("content")) {
                return new PreparedShare(parsed, resolveMimeType(null, sourceUrl));
            }
            File localFile = resolveLocalFile(sourceUrl, parsed, scheme);
            if (localFile != null && localFile.exists() && localFile.length() > 0) {
                localFile.setReadable(true, false);
                Uri uri = uriForShareFile(context, localFile);
                return new PreparedShare(uri, resolveMimeType(localFile, sourceUrl), localFile);
            }
            PreparedShare cached = preparedFromCacheFile(context, sourceUrl);
            if (cached != null) {
                return cached;
            }
        } catch (Exception ignored) {
        }
        return null;
    }

    @Nullable
    private static PreparedShare preparedFromCacheFile(Context context, String sourceUrl) throws Exception {
        for (File cachedFile : cacheFileCandidates(context, sourceUrl)) {
            if (cachedFile.exists() && cachedFile.length() > 0) {
                cachedFile.setReadable(true, false);
                Uri uri = uriForShareFile(context, cachedFile);
                return new PreparedShare(uri, resolveMimeType(cachedFile, sourceUrl), cachedFile);
            }
        }
        return null;
    }

    /**
     * Warm the share cache while the bottom sheet is open / video is playing so Contact is instant.
     */
    public static void prefetchVideo(Context context, String videoUrl) {
        prefetchVideoCandidates(context, videoUrl, null);
    }

    public static void prefetchVideoCandidates(Context context, String primaryUrl, String alternateUrl) {
        if (context == null) {
            return;
        }
        prefetchVideoCandidates(context, uniqueUrls(primaryUrl, alternateUrl));
    }

    /** Bumps the epoch so in-flight feed prefetches can be treated as stale (best-effort). */
    public static void cancelFeedSharePrefetch() {
        PREFETCH_IN_FLIGHT.clear();
    }

    /** Warm cache for every progressive candidate (bind / play / chooser). */
    public static void prefetchVideoCandidates(Context context, String[] candidates) {
        if (context == null || candidates == null || candidates.length == 0) {
            return;
        }
        final Context appContext = context.getApplicationContext();
        for (String sourceUrl : candidates) {
            if (sourceUrl == null || sourceUrl.trim().isEmpty() || isHlsPlaylistUrl(sourceUrl)) {
                continue;
            }
            Uri parsed = Uri.parse(sourceUrl);
            String scheme = parsed.getScheme();
            if (scheme != null && (scheme.equalsIgnoreCase("content") || scheme.equalsIgnoreCase("file"))) {
                continue;
            }
            if (scheme == null && sourceUrl.startsWith("/")) {
                continue;
            }
            File cachedFile = getCacheFile(appContext, sourceUrl);
            if (cachedFile.exists() && cachedFile.length() > 0) {
                continue;
            }
            final String url = sourceUrl.trim();
            final String key = cacheKey(url);
            if (PREFETCH_IN_FLIGHT.putIfAbsent(key, Boolean.TRUE) != null) {
                continue;
            }
            PREFETCH_EXECUTOR.execute(() -> {
                try {
                    prepareShareableVideo(appContext, url, null, new Handler(Looper.getMainLooper()), false);
                } catch (Exception ignored) {
                    // Prefetch is best-effort; share path will retry with UI if needed.
                } finally {
                    PREFETCH_IN_FLIGHT.remove(key);
                }
            });
        }
    }

    /**
     * Download and stamp a half-article video ahead of Share / Download so the
     * second tap reuses the cached file.
     */
    public static void prefetchHalfArticleVideo(Context context, String primaryUrl, String alternateUrl) {
        if (context == null) {
            return;
        }
        final String[] candidates = uniqueUrls(primaryUrl, alternateUrl);
        if (candidates.length == 0) {
            return;
        }
        final Context appContext = context.getApplicationContext();
        final String logoKey = candidates[0];
        if (HalfVideoLogoWatermark.peek(appContext, logoKey) != null) {
            return;
        }
        new Thread(() -> {
            try {
                PreparedShare warm = tryResolveReadyShare(appContext, candidates);
                if (warm != null && warm.file != null && skipOnDeviceHalfStamp(warm.file)) {
                    return;
                }
                resolveHalfVideoFile(appContext, candidates, logoKey, null,
                        new Handler(Looper.getMainLooper()), false, true);
            } catch (Exception ignored) {
                // Share and download retry without a logo-status message.
            }
        }, "half-video-prefetch").start();
    }

    private static final class BrandedFile {
        final File file;
        final boolean branded;
        final String fallback;

        BrandedFile(File file, boolean branded, String fallback) {
            this.file = file;
            this.branded = branded;
            this.fallback = fallback;
        }
    }

    /**
     * Local raw file, then the cached logo composite. Watermarking does not
     * show a progress dialog or any “adding logo” status.
     *
     * @param blockForLogo download/prefetch wait for the stamp. Share does not:
     *                     a slow or stuck stamp must not hold the send.
     */
    private static BrandedFile resolveHalfVideoFile(Context context, String[] candidates, String logoKey,
                                                     String downloadMessage,
                                                     Handler mainHandler, boolean allowProgress,
                                                     boolean blockForLogo) throws Exception {
        PreparedShare prepared = null;
        for (String candidate : candidates) {
            prepared = prepareShareableVideo(context, candidate, downloadMessage, mainHandler, allowProgress);
            if (prepared != null) {
                break;
            }
        }
        if (prepared == null) {
            return null;
        }
        File source = prepared.file;
        if (source == null) {
            source = copyUriToCache(context, prepared.uri, logoKey);
        }
        if (source == null || !source.exists() || source.length() <= 0) {
            return new BrandedFile(null, false,
                    "Original video kept because the file could not be read.");
        }
        if (skipOnDeviceHalfStamp(source)) {
            return new BrandedFile(source, false, null);
        }
        if (!blockForLogo) {
            ensureHalfStamp(context, source, logoKey);
            File quick = awaitBranded(context, logoKey, HALF_STAMP_WAIT_MS);
            if (quick != null) {
                return new BrandedFile(quick, true, null);
            }
            return new BrandedFile(source, false,
                    "Original video kept because the ANYNEWS logo could not be added.");
        }
        HalfVideoLogoWatermark.Outcome outcome = HalfVideoLogoWatermark.apply(context, source, logoKey);
        if (outcome.branded && outcome.file != null) {
            return new BrandedFile(outcome.file, true, null);
        }
        return new BrandedFile(source, false, outcome.fallback);
    }

    private static File copyUriToCache(Context context, Uri uri, String logoKey) {
        if (uri == null) {
            return null;
        }
        File dest = new File(cacheParent(context), "half_src_" + Integer.toHexString(logoKey.hashCode()) + ".mp4");
        try (java.io.InputStream in = context.getContentResolver().openInputStream(uri);
             java.io.OutputStream out = new java.io.BufferedOutputStream(new java.io.FileOutputStream(dest))) {
            if (in == null) {
                return null;
            }
            byte[] buffer = new byte[1 << 16];
            int read;
            while ((read = in.read(buffer)) != -1) {
                out.write(buffer, 0, read);
            }
            out.flush();
            return dest.length() > 0 ? dest : null;
        } catch (Exception e) {
            //noinspection ResultOfMethodCallIgnored
            dest.delete();
            return null;
        }
    }

    private static File cacheParent(Context context) {
        File dir = context.getExternalCacheDir();
        if (dir == null) {
            dir = context.getCacheDir();
        }
        return dir;
    }

    private static String normalizeDownloadDisplayName(@Nullable String displayName, File videoFile) {
        String name = (displayName == null || displayName.trim().isEmpty())
                ? "anyNews_" + System.currentTimeMillis() + ".mp4"
                : displayName.trim();
        String containerMime = sniffContainerMime(videoFile);
        if ("video/mp4".equals(containerMime) && !name.toLowerCase(Locale.US).endsWith(".mp4")) {
            int dot = name.lastIndexOf('.');
            name = (dot > 0 ? name.substring(0, dot) : name) + ".mp4";
        } else if ("video/webm".equals(containerMime) && !name.toLowerCase(Locale.US).endsWith(".webm")) {
            int dot = name.lastIndexOf('.');
            name = (dot > 0 ? name.substring(0, dot) : name) + ".webm";
        }
        return name;
    }

    private static Uri exportToDownloads(Context context, File source, String displayName) throws Exception {
        String name = normalizeDownloadDisplayName(displayName, source);
        String mimeType = videoShareMime(source, "video/mp4");
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            ContentResolver resolver = context.getContentResolver();
            ContentValues values = new ContentValues();
            values.put(MediaStore.MediaColumns.DISPLAY_NAME, name);
            values.put(MediaStore.MediaColumns.MIME_TYPE, mimeType);
            values.put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS);
            values.put(MediaStore.MediaColumns.IS_PENDING, 1);
            Uri uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values);
            if (uri == null) {
                throw new java.io.IOException("Downloads insert failed");
            }
            try (java.io.InputStream in = new java.io.FileInputStream(source);
                 java.io.OutputStream out = resolver.openOutputStream(uri)) {
                if (out == null) {
                    throw new java.io.IOException("Downloads stream failed");
                }
                byte[] buffer = new byte[1 << 16];
                int read;
                while ((read = in.read(buffer)) != -1) {
                    out.write(buffer, 0, read);
                }
                out.flush();
            } catch (Exception e) {
                resolver.delete(uri, null, null);
                throw e;
            }
            values.clear();
            values.put(MediaStore.MediaColumns.IS_PENDING, 0);
            resolver.update(uri, values, null, null);
            return uri;
        }
        File destDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
        //noinspection ResultOfMethodCallIgnored
        destDir.mkdirs();
        File dest = new File(destDir, name);
        try (java.io.InputStream in = new java.io.FileInputStream(source);
             java.io.OutputStream out = new java.io.BufferedOutputStream(new java.io.FileOutputStream(dest))) {
            byte[] buffer = new byte[1 << 16];
            int read;
            while ((read = in.read(buffer)) != -1) {
                out.write(buffer, 0, read);
            }
            out.flush();
        }
        return FileProvider.getUriForFile(context, context.getPackageName() + ".provider", dest);
    }

    private static String[] mergeShareCandidates(String[] fromPrimaryAlternate,
                                                 @Nullable String[] progressive) {
        java.util.LinkedHashSet<String> set = new java.util.LinkedHashSet<>();
        if (progressive != null) {
            for (String url : progressive) {
                if (url == null) {
                    continue;
                }
                String trimmed = url.trim();
                if (!trimmed.isEmpty() && !isHlsPlaylistUrl(trimmed)) {
                    set.add(trimmed);
                }
            }
        }
        if (fromPrimaryAlternate != null) {
            for (String url : fromPrimaryAlternate) {
                if (url != null && !url.trim().isEmpty() && !isHlsPlaylistUrl(url.trim())) {
                    set.add(url.trim());
                }
            }
        }
        return set.toArray(new String[0]);
    }

    private static String[] uniqueUrls(String primary, String alternate) {
        java.util.LinkedHashSet<String> set = new java.util.LinkedHashSet<>();
        if (primary != null) {
            String p = primary.trim();
            if (!p.isEmpty()) {
                set.add(p);
            }
        }
        if (alternate != null) {
            String a = alternate.trim();
            if (!a.isEmpty()) {
                set.add(a);
            }
        }
        return set.toArray(new String[0]);
    }

    /**
     * Resolve a shareable video without re-downloading when a local/cached file already exists.
     * Shows a progress dialog only while a network download is in progress (when allowProgress is true).
     */
    private static PreparedShare prepareShareableVideo(Context context, String sourceUrl,
                                                         String statusMessage, Handler mainHandler,
                                                         boolean allowProgress)
            throws Exception {
        // content:// — share directly (no copy/download)
        Uri parsed = Uri.parse(sourceUrl);
        String scheme = parsed.getScheme();
        if (scheme != null && scheme.equalsIgnoreCase("content")) {
            return new PreparedShare(parsed, resolveMimeType(null, sourceUrl));
        }

        // file:// or absolute filesystem path
        File localFile = resolveLocalFile(sourceUrl, parsed, scheme);
        if (localFile != null && localFile.exists() && localFile.length() > 0) {
            localFile.setReadable(true, false);
            Uri uri = uriForShareFile(context, localFile);
            return new PreparedShare(uri, resolveMimeType(localFile, sourceUrl), localFile);
        }

        if (isHlsPlaylistUrl(sourceUrl)) {
            return null;
        }

        File cachedFile = getCacheFile(context, sourceUrl);

        // Cache hit — share immediately, no progress UI
        PreparedShare cachedHit = preparedFromCacheFile(context, sourceUrl);
        if (cachedHit != null) {
            return cachedHit;
        }

        if (allowProgress && statusMessage != null && mainHandler != null) {
            mainHandler.post(() -> showProgressDelayed(context, statusMessage));
        }

        Object lock = DOWNLOAD_LOCKS.computeIfAbsent(cacheKey(sourceUrl), key -> new Object());
        synchronized (lock) {
            // Another thread may have finished while we waited
            cachedHit = preparedFromCacheFile(context, sourceUrl);
            if (cachedHit != null) {
                return cachedHit;
            }

            long dlStart = SystemClock.elapsedRealtime();
            String contentType = downloadToCache(sourceUrl, cachedFile);
            addShareDownloadMs(SystemClock.elapsedRealtime() - dlStart);

            if (Thread.currentThread().isInterrupted()) {
                if (allowProgress) {
                    mainHandler.post(VideoShareHelper::dismissProgress);
                }
                return null;
            }
            if (!isLikelyVideoPayload(cachedFile, contentType)) {
                //noinspection ResultOfMethodCallIgnored
                cachedFile.delete();
                return null;
            }
        }

        if (!cachedFile.exists() || cachedFile.length() <= 0) {
            return null;
        }
        cachedFile.setReadable(true, false);
        Uri uri = uriForShareFile(context, cachedFile);
        return new PreparedShare(uri, resolveMimeType(cachedFile, sourceUrl), cachedFile);
    }

    private static boolean isHlsPlaylistUrl(String sourceUrl) {
        if (sourceUrl == null) {
            return false;
        }
        String u = sourceUrl.trim().toLowerCase(Locale.US);
        return u.contains(".m3u8") || u.contains(".m3u") || u.contains("manifest.mpd");
    }

    @Nullable
    private static String downloadToCache(String sourceUrl, File cachedFile) throws Exception {
        if (isHlsPlaylistUrl(sourceUrl)) {
            throw new Exception("HLS stream is not downloadable for share");
        }
        File partFile = new File(cachedFile.getParentFile(), cachedFile.getName() + ".part");
        String contentType = null;
        try {
            Request request = new Request.Builder()
                    .url(sourceUrl)
                    .header("User-Agent", "AnyNews-Android VideoShare")
                    .header("Accept", "video/*,application/octet-stream,*/*;q=0.8")
                    .build();
            try (Response response = CLIENT.newCall(request).execute()) {
                if (!response.isSuccessful() || response.body() == null) {
                    throw new Exception("Download failed");
                }
                okhttp3.MediaType mediaType = response.body().contentType();
                if (mediaType != null) {
                    contentType = mediaType.toString();
                }
                if (response.header("Content-Type") != null) {
                    contentType = response.header("Content-Type");
                }
                try (InputStream input = response.body().byteStream();
                     OutputStream output = new BufferedOutputStream(
                             new FileOutputStream(partFile), SHARE_IO_BUFFER_BYTES)) {
                    byte[] buffer = new byte[SHARE_IO_BUFFER_BYTES];
                    int read;
                    while ((read = input.read(buffer)) != -1) {
                        if (Thread.currentThread().isInterrupted()) {
                            //noinspection ResultOfMethodCallIgnored
                            partFile.delete();
                            return null;
                        }
                        output.write(buffer, 0, read);
                    }
                    output.flush();
                }
            }
            if (cachedFile.exists()) {
                //noinspection ResultOfMethodCallIgnored
                cachedFile.delete();
            }
            if (!partFile.renameTo(cachedFile)) {
                try (InputStream in = new FileInputStream(partFile);
                     OutputStream out = new BufferedOutputStream(
                             new FileOutputStream(cachedFile), SHARE_IO_BUFFER_BYTES)) {
                    byte[] buffer = new byte[SHARE_IO_BUFFER_BYTES];
                    int read;
                    while ((read = in.read(buffer)) != -1) {
                        out.write(buffer, 0, read);
                    }
                    out.flush();
                }
                //noinspection ResultOfMethodCallIgnored
                partFile.delete();
            }
        } catch (Exception e) {
            if (partFile.exists()) {
                //noinspection ResultOfMethodCallIgnored
                partFile.delete();
            }
            throw e;
        }
        return contentType;
    }

    private static boolean isLikelyVideoPayload(@Nullable File file, @Nullable String contentType) {
        if (file == null || !file.exists() || file.length() < MIN_VIDEO_BYTES) {
            return false;
        }
        if (!TextUtils.isEmpty(contentType)) {
            String ct = contentType.toLowerCase(Locale.US);
            if (ct.contains("text/html") || ct.contains("application/json")
                    || ct.contains("text/plain") || ct.contains("application/xml")) {
                return false;
            }
        }
        if (sniffContainerMime(file) != null) {
            return true;
        }
        return !TextUtils.isEmpty(contentType)
                && contentType.toLowerCase(Locale.US).startsWith("video/");
    }

    private static File shareCacheRoot(Context context) {
        File base = context.getExternalCacheDir();
        if (base == null) {
            base = context.getCacheDir();
        }
        File dir = new File(base, SHARE_CACHE_DIR);
        if (!dir.exists()) {
            //noinspection ResultOfMethodCallIgnored
            dir.mkdirs();
        }
        return dir;
    }

    private static File getCacheFile(Context context, String sourceUrl) {
        return new File(shareCacheRoot(context),
                "share_" + cacheKey(sourceUrl) + "." + getExtension(sourceUrl));
    }

    /** Legacy flat cache dir before share_videos/ subfolder. */
    private static File[] cacheFileCandidates(Context context, String sourceUrl) {
        String name = "share_" + cacheKey(sourceUrl) + "." + getExtension(sourceUrl);
        File primary = new File(shareCacheRoot(context), name);
        File legacyParent = context.getExternalCacheDir();
        if (legacyParent == null) {
            legacyParent = context.getCacheDir();
        }
        File legacy = new File(legacyParent, name);
        if (primary.getAbsolutePath().equals(legacy.getAbsolutePath())) {
            return new File[]{primary};
        }
        return new File[]{primary, legacy};
    }

    private static File resolveLocalFile(String sourceUrl, Uri parsed, String scheme) {
        if (scheme != null && scheme.equalsIgnoreCase("file")) {
            String path = parsed.getPath();
            if (path != null && !path.isEmpty()) {
                return new File(path);
            }
        }
        if (scheme == null && sourceUrl.startsWith("/")) {
            return new File(sourceUrl);
        }
        return null;
    }

    private static void showProgressDelayed(Context context, String statusMessage) {
        cancelPendingProgressShow();
        pendingProgressShow = () -> showProgress(context, statusMessage);
        progressDelayHandler.postDelayed(pendingProgressShow, SHARE_PROGRESS_DELAY_MS);
    }

    private static void cancelPendingProgressShow() {
        if (pendingProgressShow != null) {
            progressDelayHandler.removeCallbacks(pendingProgressShow);
            pendingProgressShow = null;
        }
    }

    private static void showProgress(Context context, String statusMessage) {
        cancelPendingProgressShow();
        dismissProgress();
        progressDialog = new ProgressDialog(context);
        progressDialog.setMessage(statusMessage);
        progressDialog.setProgressStyle(ProgressDialog.STYLE_SPINNER);
        progressDialog.setIndeterminate(true);
        progressDialog.setCancelable(true);
        progressDialog.setOnCancelListener(dialog -> {
            if (downloadThread != null) {
                downloadThread.interrupt();
            }
        });
        progressDialog.show();
    }

    private static String cacheKey(String url) {
        return Integer.toHexString(url.hashCode());
    }

    private static void dismissProgress() {
        cancelPendingProgressShow();
        if (progressDialog != null && progressDialog.isShowing()) {
            progressDialog.dismiss();
        }
        progressDialog = null;
    }

    /**
     * Title + optional article body + https share link (no {@code anynews://} in caption).
     * Prefer {@link #buildShareMessage(Context, String, String, String, Long)} when post id is known.
     */
    public static String buildShareMessage(Context context, String title, String description,
                                           String shareLink) {
        return buildShareMessage(context, title, description, shareLink, null);
    }

    public static String buildShareMessage(Context context, String title, String description,
                                           String shareLink, Long postId) {
        return ShareOutboundHelper.formatOutboundCaption(
                context, title, description, shareLink, postId);
    }

    private static String buildShareMessage(Context context, String title, String shareLink) {
        return buildShareMessage(context, title, null, shareLink, null);
    }

    public static String buildVideoLinkShareCaption(Context context, String title,
                                                    String description, String httpsShareLink,
                                                    @Nullable Long postId) {
        return ShareOutboundHelper.formatOutboundCaption(
                context, title, description, httpsShareLink, postId);
    }

    /** Watch/shorts/embed URLs are not bitmaps — use YouTube still when id is known. */
    private static String coerceYoutubePosterForShare(@Nullable String posterUrl) {
        if (TextUtils.isEmpty(posterUrl)) {
            return "";
        }
        String t = posterUrl.trim();
        String id = YouTubeIdHelper.extract(t);
        if (TextUtils.isEmpty(id)) {
            return t;
        }
        String lower = t.toLowerCase(Locale.US);
        if (lower.contains("img.youtube.com/vi/")) {
            return t;
        }
        if (lower.contains("youtube.com/watch") || lower.contains("youtu.be/")
                || lower.contains("youtube.com/embed") || lower.contains("youtube.com/shorts")
                || lower.contains("youtube.com/live/")
                || (t.length() == 11 && !t.contains("/") && !t.contains("."))) {
            return "https://img.youtube.com/vi/" + id + "/hqdefault.jpg";
        }
        return t;
    }

    @Nullable
    private static Bitmap loadPosterBitmap(String url) {
        if (TextUtils.isEmpty(url)) {
            return null;
        }
        Request request = new Request.Builder().url(url.trim()).build();
        try (Response response = CLIENT.newCall(request).execute()) {
            if (!response.isSuccessful() || response.body() == null) {
                return null;
            }
            byte[] bytes = response.body().bytes();
            if (bytes.length < 64) {
                return null;
            }
            BitmapFactory.Options opts = new BitmapFactory.Options();
            opts.inJustDecodeBounds = true;
            BitmapFactory.decodeByteArray(bytes, 0, bytes.length, opts);
            opts.inSampleSize = posterInSampleSize(opts.outWidth, opts.outHeight, SHARE_POSTER_MAX_PX);
            opts.inJustDecodeBounds = false;
            return BitmapFactory.decodeByteArray(bytes, 0, bytes.length, opts);
        } catch (Exception e) {
            Log.w(TAG, "loadPosterBitmap", e);
            return null;
        }
    }

    private static int posterInSampleSize(int width, int height, int maxPx) {
        int maxDim = Math.max(width, height);
        int sample = 1;
        while (maxDim / sample > maxPx) {
            sample *= 2;
        }
        return Math.max(1, sample);
    }

    private static Bitmap composePosterWithPlayOverlay(Context context, Bitmap poster) {
        int maxDim = Math.max(poster.getWidth(), poster.getHeight());
        float scale = maxDim > SHARE_POSTER_MAX_PX
                ? SHARE_POSTER_MAX_PX / (float) maxDim : 1f;
        int w = Math.max(1, Math.round(poster.getWidth() * scale));
        int h = Math.max(1, Math.round(poster.getHeight() * scale));
        Bitmap scaled = poster.getWidth() == w && poster.getHeight() == h
                ? poster : Bitmap.createScaledBitmap(poster, w, h, true);
        Bitmap out = scaled.copy(Bitmap.Config.ARGB_8888, true);
        if (scaled != poster && scaled != out) {
            scaled.recycle();
        }
        Canvas canvas = new Canvas(out);
        Drawable play = ContextCompat.getDrawable(context, R.drawable.ic_way2_play_circle);
        if (play != null) {
            int size = Math.min(w, h) / 4;
            int left = (w - size) / 2;
            int top = (h - size) / 2;
            play.setBounds(left, top, left + size, top + size);
            play.draw(canvas);
        }
        return out;
    }

    @Nullable
    private static File writeSharePosterJpeg(Context context, Bitmap bitmap) {
        if (bitmap == null) {
            return null;
        }
        try {
            File dir = new File(context.getCacheDir(), SHARE_POSTER_CACHE_DIR);
            //noinspection ResultOfMethodCallIgnored
            dir.mkdirs();
            File dest = new File(dir, "poster_" + Integer.toHexString(bitmap.hashCode()) + ".jpg");
            try (FileOutputStream out = new FileOutputStream(dest)) {
                if (!bitmap.compress(Bitmap.CompressFormat.JPEG, 92, out)) {
                    //noinspection ResultOfMethodCallIgnored
                    dest.delete();
                    return null;
                }
                out.flush();
            }
            dest.setReadable(true, false);
            return dest;
        } catch (Exception e) {
            Log.w(TAG, "writeSharePosterJpeg", e);
            return null;
        }
    }

    private static void launchLinkShareIntent(Context context, Activity activity, String caption,
                                              String title, String httpsLink, ShareMode mode,
                                              OnShareCompleteListener listener) {
        try {
            Intent intent = new Intent(Intent.ACTION_SEND);
            intent.setType("text/plain");
            intent.putExtra(Intent.EXTRA_TEXT, caption);
            String subject = !TextUtils.isEmpty(title) ? title.trim()
                    : (!TextUtils.isEmpty(httpsLink) ? httpsLink : "ANYNEWS");
            intent.putExtra(Intent.EXTRA_SUBJECT, subject);
            launchPackagedShare(context, activity, intent, mode, listener, "Share Video");
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(context, "Unable to share video", Toast.LENGTH_SHORT).show();
        }
    }

    private static void launchImageShareIntent(Context context, Activity activity, Uri uri,
                                               String caption, String title, ShareMode mode,
                                               OnShareCompleteListener listener) {
        if (uri == null) {
            Toast.makeText(context, "Unable to share video", Toast.LENGTH_SHORT).show();
            return;
        }
        try {
            Intent intent = new Intent(Intent.ACTION_SEND);
            // WhatsApp routes image/jpeg direct launches to Status; text/plain + stream opens chats.
            intent.setType(mode == ShareMode.WHATSAPP_CHAT ? "text/plain" : "image/jpeg");
            intent.putExtra(Intent.EXTRA_STREAM, uri);
            intent.putExtra(Intent.EXTRA_TEXT, caption);
            if (!TextUtils.isEmpty(title)) {
                intent.putExtra(Intent.EXTRA_SUBJECT, title.trim());
            }
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            intent.setClipData(ClipData.newUri(context.getContentResolver(), "shared_poster", uri));
            launchPackagedShare(context, activity, intent, mode, listener, "Share Video");
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(context, "Unable to share video", Toast.LENGTH_SHORT).show();
        }
    }

    private static void launchPackagedShare(Context context, Activity activity, Intent intent,
                                            ShareMode mode, OnShareCompleteListener listener,
                                            String chooserTitle) {
        Runnable onConfirmed = () -> {
            if (listener != null) {
                listener.onShareConfirmed();
            }
        };
        Activity launchActivity = activity;
        if (launchActivity != null
                && (launchActivity.isFinishing()
                || (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN_MR1
                && launchActivity.isDestroyed()))) {
            launchActivity = null;
        }
        Context launchCtx = launchActivity != null ? launchActivity : context;
        Uri stream = intent.getParcelableExtra(Intent.EXTRA_STREAM);
        if (mode == ShareMode.WHATSAPP_CHAT && stream != null
                && !"text/plain".equals(intent.getType())) {
            intent.setType("text/plain");
        }

        if (mode == ShareMode.WHATSAPP_CHAT || mode == ShareMode.WHATSAPP_STATUS) {
            boolean consumerOnly = mode == ShareMode.WHATSAPP_CHAT;
            String mime = intent.getType() != null ? intent.getType() : "text/plain";
            String pkg = resolveWhatsAppPackage(context, mime, consumerOnly);
            if (pkg == null && stream != null && consumerOnly) {
                intent.setType("text/plain");
                pkg = resolveWhatsAppPackage(context, "text/plain", true);
            }
            if (pkg == null && stream != null && !consumerOnly) {
                pkg = resolveWhatsAppPackage(context, "image/*", false);
                if (pkg != null) {
                    intent.setType("image/*");
                }
            }
            if (pkg != null) {
                intent.setPackage(pkg);
                if (mode == ShareMode.WHATSAPP_STATUS) {
                    intent.putExtra("jid", "status@broadcast");
                }
                if (stream != null) {
                    grantRead(context, activity, stream, pkg);
                }
                ShareOutboundHelper.launchWhatsappHandoffCounted(
                        launchCtx, intent, chooserTitle, onConfirmed);
                return;
            }
            intent.setPackage(null);
            if (stream != null) {
                intent.setType("image/*");
            }
        }

        if (stream != null) {
            grantReadToResolvedTargets(context, intent, stream);
        }
        ShareOutboundHelper.launchChooserOnTargetChosen(
                launchCtx, intent, chooserTitle, onConfirmed);
    }

    private static String resolveMimeType(File videoFile, String videoUrl) {
        String extension = getExtension(videoUrl != null ? videoUrl
                : (videoFile != null ? videoFile.getName() : "mp4"));
        String mimeType = MimeTypeMap.getSingleton().getMimeTypeFromExtension(extension);
        return mimeType != null ? mimeType : "video/*";
    }

    private static void launchShareIntent(Context context, Activity activity, Uri uri,
                                            String mimeType, String title, String shareLink, ShareMode mode) {
        launchShareIntent(context, activity, uri, mimeType, title, null, shareLink, mode, null);
    }

    /**
     * Opens a half-video that is already on disk. A finished stamp is preferred.
     * A stamp that is still running does not delay the send; the original file
     * goes out and the stamp keeps going for the next tap.
     *
     * @return true when a share intent was started
     */
    private static boolean launchReadyHalfShare(Context context, Activity activity, String[] candidates,
                                                String logoKey, String title, String description,
                                                String shareLink, ShareMode mode,
                                                OnShareCompleteListener listener,
                                                long shareStartMs) {
        try {
            File branded = HalfVideoLogoWatermark.peek(context, logoKey);
            if (branded != null && branded.length() > 0) {
                logShareMetrics("half_branded_cache", 0L, 0L,
                        SystemClock.elapsedRealtime() - shareStartMs, branded);
                launchShareIntent(context, activity, uriForShareFile(context, branded), "video/mp4",
                        title, description, shareLink, mode, listener);
                if (listener != null) {
                    listener.onShareStarted();
                }
                return true;
            }
            PreparedShare ready = tryResolveReadyShare(context, candidates);
            if (ready == null || ready.uri == null) {
                return false;
            }
            if (ready.file != null && ready.file.length() > 0) {
                if (!skipOnDeviceHalfStamp(ready.file)) {
                    ensureHalfStamp(context, ready.file, logoKey);
                }
                File justStamped = HalfVideoLogoWatermark.peek(context, logoKey);
                if (justStamped != null && justStamped.length() > 0) {
                    launchShareIntent(context, activity, uriForShareFile(context, justStamped),
                            "video/mp4", title, description, shareLink, mode, listener);
                } else {
                    launchShareIntent(context, activity, ready.uri,
                            videoShareMime(ready.file, ready.mimeType), title, description,
                            shareLink, mode, listener);
                }
            } else {
                launchShareIntent(context, activity, ready.uri,
                        videoShareMime(null, ready.mimeType), title, description,
                        shareLink, mode, listener);
            }
            logShareMetrics("half_instant", 0L, 0L,
                    SystemClock.elapsedRealtime() - shareStartMs,
                    ready.file != null ? ready.file : null);
            if (listener != null) {
                listener.onShareStarted();
            }
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    /** Starts a stamp if one is not already running. Never blocks the caller. */
    private static void ensureHalfStamp(Context context, File source, String logoKey) {
        if (context == null || source == null || !source.exists() || source.length() <= 0
                || logoKey == null || logoKey.isEmpty() || skipOnDeviceHalfStamp(source)) {
            return;
        }
        if (HalfVideoLogoWatermark.peek(context, logoKey) != null) {
            return;
        }
        if (STAMP_RUNNING.putIfAbsent(logoKey, Boolean.TRUE) != null) {
            return;
        }
        final Context app = context.getApplicationContext();
        new Thread(() -> {
            try {
                HalfVideoLogoWatermark.apply(app, source, logoKey);
            } catch (Exception ignored) {
                // The share already left with the original file.
            } finally {
                STAMP_RUNNING.remove(logoKey);
            }
        }, "half-video-stamp").start();
    }

    private static File awaitBranded(Context context, String logoKey, long budgetMs)
            throws InterruptedException {
        long deadline = SystemClock.elapsedRealtime() + Math.max(0L, budgetMs);
        while (true) {
            if (Thread.currentThread().isInterrupted()) {
                throw new InterruptedException();
            }
            File branded = HalfVideoLogoWatermark.peek(context, logoKey);
            if (branded != null && branded.length() > 0) {
                return branded;
            }
            long left = deadline - SystemClock.elapsedRealtime();
            if (left <= 0L) {
                return null;
            }
            Thread.sleep(Math.min(40L, left));
        }
    }

    /**
     * FileProvider URI. If this device rejects the external-cache path, copy
     * into internal cache (always in provider_paths) and share that.
     */
    private static Uri uriForShareFile(Context context, File file) throws Exception {
        String authority = context.getPackageName() + ".provider";
        try {
            return FileProvider.getUriForFile(context, authority, file);
        } catch (IllegalArgumentException first) {
            File safe = new File(context.getCacheDir(),
                    "share_safe_" + Integer.toHexString(file.getAbsolutePath().hashCode()) + ".mp4");
            copyShareFile(file, safe);
            safe.setReadable(true, false);
            return FileProvider.getUriForFile(context, authority, safe);
        }
    }

    private static void copyShareFile(File source, File dest) throws Exception {
        File parent = dest.getParentFile();
        if (parent != null) {
            //noinspection ResultOfMethodCallIgnored
            parent.mkdirs();
        }
        try (InputStream in = new FileInputStream(source);
             OutputStream out = new BufferedOutputStream(new FileOutputStream(dest))) {
            byte[] buffer = new byte[1 << 16];
            int read;
            while ((read = in.read(buffer)) != -1) {
                out.write(buffer, 0, read);
            }
            out.flush();
        }
        if (!dest.exists() || dest.length() <= 0) {
            throw new java.io.IOException("share copy empty");
        }
    }

    /** Never hand WhatsApp image/jpeg for a video file. Sniff the container. */
    private static String videoShareMime(File file, String declared) {
        String sniffed = sniffContainerMime(file);
        if (sniffed != null) {
            return sniffed;
        }
        if (declared != null && declared.startsWith("video/")) {
            return declared;
        }
        return "video/*";
    }

    private static String sniffContainerMime(File file) {
        if (file == null || !file.exists() || file.length() < 12) {
            return null;
        }
        try (InputStream in = new FileInputStream(file)) {
            byte[] header = new byte[12];
            int n = in.read(header);
            if (n >= 8 && header[4] == 'f' && header[5] == 't' && header[6] == 'y' && header[7] == 'p') {
                return "video/mp4";
            }
            if (n >= 4 && (header[0] & 0xFF) == 0x1A && (header[1] & 0xFF) == 0x45
                    && (header[2] & 0xFF) == 0xDF && (header[3] & 0xFF) == 0xA3) {
                return "video/webm";
            }
        } catch (Exception ignored) {
        }
        return null;
    }

    private static void launchShareIntent(Context context, Activity activity, Uri uri,
                                            String mimeType, String title, String description,
                                            String shareLink, ShareMode mode,
                                            OnShareCompleteListener listener) {
        if (uri == null) {
            Toast.makeText(context, "Unable to share video", Toast.LENGTH_SHORT).show();
            return;
        }
        try {
            String shareMessage = buildShareMessage(context, title, description, shareLink);
            String shareMime = videoShareMime(null, mimeType);

            Intent intent = new Intent(Intent.ACTION_SEND);
            intent.setType(shareMime);
            intent.putExtra(Intent.EXTRA_STREAM, uri);
            if (!shareMessage.isEmpty()) {
                intent.putExtra(Intent.EXTRA_TEXT, shareMessage);
                intent.putExtra(Intent.EXTRA_SUBJECT,
                        title != null && !title.trim().isEmpty() ? title.trim() : shareMessage);
            }
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            intent.setClipData(ClipData.newUri(context.getContentResolver(), "shared_video", uri));

            Runnable onConfirmed = () -> {
                if (listener != null) {
                    listener.onShareConfirmed();
                }
            };
            Activity launchActivity = activity;
            if (launchActivity != null
                    && (launchActivity.isFinishing()
                    || (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN_MR1
                    && launchActivity.isDestroyed()))) {
                launchActivity = null;
            }
            Context launchCtx = launchActivity != null ? launchActivity : context;

            if (mode == ShareMode.WHATSAPP_CHAT || mode == ShareMode.WHATSAPP_STATUS) {
                boolean consumerOnly = mode == ShareMode.WHATSAPP_CHAT;
                String pkg = resolveWhatsAppPackage(context, shareMime, consumerOnly);
                if (pkg == null && !"video/*".equals(shareMime)) {
                    pkg = resolveWhatsAppPackage(context, "video/*", consumerOnly);
                    if (pkg != null) {
                        intent.setType("video/*");
                    }
                }
                if (pkg != null) {
                    intent.setPackage(pkg);
                    if (mode == ShareMode.WHATSAPP_STATUS) {
                        intent.putExtra("jid", "status@broadcast");
                    }
                    grantRead(context, activity, uri, pkg);
                    ShareOutboundHelper.launchWhatsappHandoffCounted(
                            launchCtx, intent, "Share Video", onConfirmed);
                    return;
                }
                // No enabled WhatsApp or Business that can take the video.
                // The system sheet still lets the tap reach some other app.
                intent.setPackage(null);
                intent.setType("video/*");
            }

            grantReadToResolvedTargets(context, intent, uri);
            ShareOutboundHelper.launchChooserOnTargetChosen(
                    launchCtx, intent, "Share Video", onConfirmed);
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(context, "Unable to share video", Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * Enabled WhatsApp (and optionally Business) that exports a SEND activity for
     * this mime. A disabled stub of {@code com.whatsapp} is skipped so the tap is
     * not aimed at a dead component.
     *
     * @param consumerOnly when true, only {@code com.whatsapp} — chat handoff must
     *                     not land in WhatsApp Business Status.
     */
    private static String resolveWhatsAppPackage(Context context, String mimeType,
                                                  boolean consumerOnly) {
        if (context == null) {
            return null;
        }
        PackageManager pm = context.getPackageManager();
        String type = mimeType != null ? mimeType : "video/*";
        String[] packages = consumerOnly
                ? new String[] { "com.whatsapp" }
                : WHATSAPP_PACKAGES;
        for (String pkg : packages) {
            if (!isPackageEnabled(pm, pkg)) {
                continue;
            }
            Intent probe = new Intent(Intent.ACTION_SEND);
            probe.setType(type);
            probe.setPackage(pkg);
            try {
                if (pm.resolveActivity(probe, 0) != null) {
                    return pkg;
                }
                List<ResolveInfo> handlers = pm.queryIntentActivities(probe, 0);
                if (handlers != null && !handlers.isEmpty()) {
                    return pkg;
                }
            } catch (Exception ignored) {
            }
        }
        return null;
    }

    private static boolean isPackageEnabled(PackageManager pm, String packageName) {
        try {
            ApplicationInfo info = pm.getApplicationInfo(packageName, 0);
            if (!info.enabled) {
                return false;
            }
            return (info.flags & ApplicationInfo.FLAG_SUSPENDED) == 0;
        } catch (PackageManager.NameNotFoundException e) {
            return false;
        }
    }

    private static void grantRead(Context context, Activity activity, Uri uri, String packageName) {
        if (packageName == null || uri == null) {
            return;
        }
        try {
            context.grantUriPermission(packageName, uri, Intent.FLAG_GRANT_READ_URI_PERMISSION);
        } catch (Exception ignored) {
        }
        if (activity != null) {
            try {
                activity.grantUriPermission(packageName, uri, Intent.FLAG_GRANT_READ_URI_PERMISSION);
            } catch (Exception ignored) {
            }
        }
    }

    private static void grantReadToResolvedTargets(Context context, Intent intent, Uri uri) {
        try {
            List<ResolveInfo> resInfoList = context.getPackageManager()
                    .queryIntentActivities(intent, PackageManager.MATCH_DEFAULT_ONLY);
            if (resInfoList == null) {
                return;
            }
            for (ResolveInfo resolveInfo : resInfoList) {
                if (resolveInfo.activityInfo == null) {
                    continue;
                }
                grantRead(context, null, uri, resolveInfo.activityInfo.packageName);
            }
        } catch (Exception ignored) {
        }
    }

    private static boolean isAppInstalled(Context context, String packageName) {
        try {
            context.getPackageManager().getPackageInfo(packageName, 0);
            return true;
        } catch (PackageManager.NameNotFoundException e) {
            return false;
        }
    }

    public static String getExtension(String url) {
        String extension = MimeTypeMap.getFileExtensionFromUrl(url);
        if (extension == null || extension.isEmpty()) {
            int q = url != null ? url.lastIndexOf('?') : -1;
            String path = q > 0 ? url.substring(0, q) : url;
            int dot = path != null ? path.lastIndexOf('.') : -1;
            if (dot >= 0 && dot < path.length() - 1) {
                String ext = path.substring(dot + 1).toLowerCase();
                if (ext.length() <= 5 && ext.matches("[a-z0-9]+")) {
                    return ext;
                }
            }
            return "mp4";
        }
        return extension;
    }

    private static final class PreparedShare {
        final Uri uri;
        final String mimeType;
        final File file;

        PreparedShare(Uri uri, String mimeType) {
            this(uri, mimeType, null);
        }

        PreparedShare(Uri uri, String mimeType, File file) {
            this.uri = uri;
            this.mimeType = mimeType;
            this.file = file;
        }
    }
}
