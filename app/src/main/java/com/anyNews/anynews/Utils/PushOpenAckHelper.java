package com.anyNews.anynews.Utils;

import android.content.Context;
import android.content.Intent;
import android.text.TextUtils;

import androidx.annotation.Nullable;

import com.anyNews.anynews.BuildConfig;
import com.anyNews.anynews.Pojo.EncreptionRequest;
import com.anyNews.anynews.Pojo.EncritonRequestData;
import com.anyNews.anynews.Services.APIService;
import com.anyNews.anynews.Services.MyFirebaseMessagingService;
import com.anyNews.anynews.Services.RestApiClient;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.annotations.SerializedName;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * Records admin push Open when the feed landed via R2 (List_All is skipped).
 */
public final class PushOpenAckHelper {

    private static final Gson GSON = new Gson();
    private static final MediaType JSON = MediaType.parse("application/json; charset=utf-8");
    private static final OkHttpClient HTTP = new OkHttpClient.Builder().build();
    private static final ExecutorService METRICS_EXEC = Executors.newSingleThreadExecutor();

    private static long sessionAckedPostId = -1L;
    private static int sessionAckedDraftId = -1;

    private PushOpenAckHelper() {
    }

    /**
     * Push tray tap only — records Open when R2 served the sticky page (List_All
     * skipped). Dedupes scroll / refetch within the same tap session.
     */
    public static void enqueueAckForPushTap(
            Context context, long postId, @Nullable Intent launchIntent) {
        if (!MyFirebaseMessagingService.isPushNotificationTapIntent(launchIntent)) {
            return;
        }
        if (context == null || postId <= 0L) {
            return;
        }
        int draftId =
                SharedPrefsData.getInt(
                        context.getApplicationContext(),
                        Constants.DraftID,
                        Constants.PREF_NAME);
        if (draftId <= 0) {
            return;
        }
        if (sessionAckedDraftId == draftId && sessionAckedPostId == postId) {
            return;
        }
        // Mongo push_notifications.push_id from FCM — NOT Android tray notify id
        // (tray id is often post_id and updateOne({push_id}) matches zero rows).
        long mongoPushId =
                MyFirebaseMessagingService.mongoPushRowIdFromIntent(launchIntent);
        Long pushRowId = mongoPushId > 0L ? mongoPushId : null;
        sessionAckedDraftId = draftId;
        sessionAckedPostId = postId;
        enqueueAck(context, postId, pushRowId);
    }

    public static void clearSessionAckDedup() {
        sessionAckedPostId = -1L;
        sessionAckedDraftId = -1;
    }

  /** Non-blocking; no-op when R2 main feed is disabled (List_All still accounts). */
    public static void enqueueAck(Context context, long postId, @Nullable Long pushNotificationId) {
        if (!R2MainFeedHelper.isEnabled()) {
            return;
        }
        if (context == null || postId <= 0L) {
            return;
        }
        try {
            Context app = context.getApplicationContext();
            if (usePushOpenMetricsWorker()) {
                int langId =
                        SharedPrefsData.getInt(app, Constants.LanguageID, Constants.PREF_NAME);
                String deviceId =
                        SharedPrefsData.getString(app, Constants.DeviceID, Constants.PREF_NAME);
                if (langId > 0 && !TextUtils.isEmpty(deviceId)) {
                    enqueueMetricsWorkerPost(postId, deviceId, langId, pushNotificationId);
                }
                // R2 push-open path: opens are recorded by the CDN worker only.
                return;
            }
            // Legacy / non-worker builds: origin Push_Open_Ack when List_All was skipped.
            enqueueApiPushOpenAck(app, postId, pushNotificationId);
        } catch (Exception ignored) {
        }
    }

    private static void enqueueApiPushOpenAck(
            Context app, long postId, @Nullable Long pushNotificationId) {
        if (app == null || postId <= 0L) {
            return;
        }
        int draftId =
                SharedPrefsData.getInt(app, Constants.DraftID, Constants.PREF_NAME);
        if (draftId <= 0) {
            return;
        }
        PushOpenAckRequest req = new PushOpenAckRequest();
        req.postId = postId;
        req.draftId = draftId;
        if (pushNotificationId != null && pushNotificationId > 0L) {
            req.pushId = pushNotificationId;
        }
        String jsonString = GSON.toJson(req);
        String encrptData = MyUtils.encrypt(jsonString);
        EncritonRequestData body = new EncritonRequestData();
        body.setData(encrptData);
        JsonObject payload = GSON.toJsonTree(body).getAsJsonObject();
        if (EdgeDebugHud.isEnabled()) {
            EdgeDebugHud.logAdEvent("Push open ack → API post_id=" + postId);
        }
        APIService apiService = RestApiClient.getClient().create(APIService.class);
        apiService
                .Push_Open_Ack("v3", payload)
                .enqueue(
                        new Callback<EncreptionRequest>() {
                            @Override
                            public void onResponse(
                                    Call<EncreptionRequest> call,
                                    Response<EncreptionRequest> response) {
                            }

                            @Override
                            public void onFailure(Call<EncreptionRequest> call, Throwable t) {
                            }
                        });
    }

    static boolean usePushOpenMetricsWorker() {
        if (!R2MainFeedHelper.isEnabled()) {
            return false;
        }
        String url = BuildConfig.PUSH_OPEN_METRICS_URL;
        return url != null && !url.trim().isEmpty();
    }

    private static void enqueueMetricsWorkerPost(
            long postId,
            String deviceId,
            int langId,
            @Nullable Long pushNotificationId) {
        final String endpoint = BuildConfig.PUSH_OPEN_METRICS_URL.trim();
        METRICS_EXEC.execute(
                () -> {
                    try {
                        PushOpenMetricsBody body = new PushOpenMetricsBody();
                        body.postId = postId;
                        body.deviceId = deviceId;
                        body.lang = langId;
                        if (pushNotificationId != null && pushNotificationId > 0L) {
                            body.pushId = pushNotificationId;
                        }
                        RequestBody reqBody =
                                RequestBody.create(GSON.toJson(body), JSON);
                        Request request =
                                new Request.Builder().url(endpoint).post(reqBody).build();
                        if (EdgeDebugHud.isEnabled()) {
                            EdgeDebugHud.logAdEvent(
                                    "Push open CDN → " + endpoint + " post_id=" + postId);
                        }
                        try (okhttp3.Response ignored = HTTP.newCall(request).execute()) {
                            /* best-effort */
                        }
                    } catch (Exception ignored) {
                    }
                });
    }

    private static final class PushOpenMetricsBody {
        @SerializedName("post_id")
        long postId;

        @SerializedName("device_id")
        String deviceId;

        @SerializedName("lang")
        int lang;

        @SerializedName("push_id")
        Long pushId;
    }

    private static final class PushOpenAckRequest {
        @SerializedName("post_id")
        long postId;

        @SerializedName("draft_id")
        int draftId;

        @SerializedName("push_id")
        Long pushId;
    }
}