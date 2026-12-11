package com.anyNews.anynews.Utils;

import static com.anyNews.anynews.Utils.AppHelper.showLog;
import static com.anyNews.anynews.Utils.MyUtils.encrypt;

import android.content.Context;
import android.content.SharedPreferences;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.anyNews.anynews.BuildConfig;
import com.anyNews.anynews.Pojo.AddLikeResponse;
import com.anyNews.anynews.Pojo.EncritonRequestData;
import com.anyNews.anynews.Pojo.StartingAppRequest;
import com.anyNews.anynews.Services.APIService;
import com.anyNews.anynews.Services.RestApiClient;
import com.google.firebase.messaging.FirebaseMessaging;
import com.google.gson.Gson;
import com.google.gson.JsonObject;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * Event-driven FCM token sync: local signature vs {@link Constants#LAST_CONFIRMED_FCM_SYNC}
 * before any {@code Update_Device_FCM_Token} call. Topics are applied server-side on that endpoint.
 */
public final class FcmSyncHelper {

    private static final Gson GSON = new Gson();
    private static final long HOME_COLD_START_DELAY_MS = 400L;

    private static final AtomicBoolean SYNC_IN_FLIGHT = new AtomicBoolean(false);
    private static final Object COMPLETE_LOCK = new Object();
    private static final List<Runnable> PENDING_COMPLETES = new ArrayList<>();

    private static volatile boolean homeColdStartSyncScheduled;

    private FcmSyncHelper() {
    }

    public static void syncFcmIfNeeded(@NonNull Context context) {
        syncFcmIfNeeded(context, null);
    }

    public static void syncFcmIfNeeded(@NonNull Context context, @Nullable Runnable onComplete) {
        final Context app = context.getApplicationContext();
        synchronized (COMPLETE_LOCK) {
            if (onComplete != null) {
                PENDING_COMPLETES.add(onComplete);
            }
            if (!SYNC_IN_FLIGHT.compareAndSet(false, true)) {
                return;
            }
        }
        try {
            FirebaseMessaging.getInstance()
                    .getToken()
                    .addOnCompleteListener(task -> handleTokenTask(app, task));
        } catch (Exception e) {
            Logone.e("FcmSync", "getToken failed to start", e);
            finishSyncRun();
        }
    }

    /** Called when splash (or other flow) persists a non-zero {@link Constants#DraftID}. */
    public static void onDraftIdAvailable(@NonNull Context context) {
        syncFcmIfNeeded(context);
    }

    /** Once per process: delayed sync so lean Home cold opens still register FCM. */
    public static void scheduleHomeColdStartSync(@NonNull Context context, @Nullable View postTarget) {
        if (homeColdStartSyncScheduled) {
            return;
        }
        homeColdStartSyncScheduled = true;
        Runnable run = () -> syncFcmIfNeeded(context.getApplicationContext());
        if (postTarget != null) {
            postTarget.postDelayed(run, HOME_COLD_START_DELAY_MS);
        } else {
            run.run();
        }
    }

    private static void handleTokenTask(
            @NonNull Context app,
            @NonNull com.google.android.gms.tasks.Task<String> task) {
        try {
            String token = null;
            if (task.isSuccessful() && task.getResult() != null) {
                token = task.getResult();
            }
            if (isValidFcmToken(token)) {
                SharedPrefsData.putString(
                        app, Constants.FCM_TOKEN, token, Constants.PREF_NAME);
            } else {
                String cached =
                        SharedPrefsData.getString(app, Constants.FCM_TOKEN, Constants.PREF_NAME);
                if (isValidFcmToken(cached)) {
                    token = cached;
                } else {
                    showLog("FcmSync: skip — no real FCM token yet");
                    finishSyncRun();
                    return;
                }
            }

            FcmSyncSignature signature = buildSignature(app, token);
            String signatureJson = GSON.toJson(signature);
            String lastConfirmed =
                    SharedPrefsData.getString(
                            app, Constants.LAST_CONFIRMED_FCM_SYNC, Constants.PREF_NAME);
            if (signatureJson.equals(lastConfirmed)) {
                showLog("FcmSync: signature unchanged — no server call");
                finishSyncRun();
                return;
            }

            int draftId = signature.draftId;
            int languageId = signature.languageId;
            if (draftId <= 0 || languageId <= 0) {
                showLog("FcmSync: skip POST — draft/lang not ready");
                finishSyncRun();
                return;
            }

            postTokenToServer(app, token, signatureJson);
        } catch (Exception e) {
            Logone.e("FcmSync", "handleTokenTask failed", e);
            finishSyncRun();
        }
    }

    private static void postTokenToServer(
            @NonNull Context app, @NonNull String token, @NonNull String signatureJson) {
        try {
            StartingAppRequest requestModel = new StartingAppRequest();
            requestModel.setDraftId(
                    SharedPrefsData.getInt(app, Constants.DraftID, Constants.PREF_NAME));
            requestModel.setFcmToken(token);
            String jsonString = GSON.toJson(requestModel);
            String encrpt_data = encrypt(jsonString);
            EncritonRequestData encritonRequestData = new EncritonRequestData();
            encritonRequestData.setData(encrpt_data);
            JsonObject body = GSON.toJsonTree(encritonRequestData).getAsJsonObject();
            String versionId =
                    SharedPrefsData.getString(app, Constants.Version_ID, Constants.PREF_NAME);
            if (versionId == null || versionId.isEmpty()) {
                versionId = "v3";
            }
            APIService apiService = RestApiClient.getClient().create(APIService.class);
            apiService
                    .tokens(versionId, body)
                    .enqueue(
                            new Callback<AddLikeResponse>() {
                                @Override
                                public void onResponse(
                                        Call<AddLikeResponse> call,
                                        Response<AddLikeResponse> response) {
                                    if (response.isSuccessful()) {
                                        SharedPrefsData.putString(
                                                app,
                                                Constants.LAST_CONFIRMED_FCM_SYNC,
                                                signatureJson,
                                                Constants.PREF_NAME);
                                        showLog("FcmSync: token synced to server");
                                    } else {
                                        Logone.w(
                                                "FcmSync: server rejected token sync HTTP "
                                                        + response.code());
                                    }
                                    finishSyncRun();
                                }

                                @Override
                                public void onFailure(Call<AddLikeResponse> call, Throwable t) {
                                    Logone.e("FcmSync", "token sync network failure", t);
                                    finishSyncRun();
                                }
                            });
        } catch (Exception e) {
            Logone.e("FcmSync", "postTokenToServer failed", e);
            finishSyncRun();
        }
    }

    @NonNull
    private static FcmSyncSignature buildSignature(@NonNull Context app, @NonNull String token) {
        FcmSyncSignature sig = new FcmSyncSignature();
        sig.token = token;
        sig.draftId = SharedPrefsData.getInt(app, Constants.DraftID, Constants.PREF_NAME);
        sig.languageId = SharedPrefsData.getInt(app, Constants.LanguageID, Constants.PREF_NAME);
        sig.distId =
                SharedPrefsData.getInt(app, Constants.Selected_Distric_Id, Constants.PREF_NAME);
        sig.appVersionCode = BuildConfig.VERSION_CODE;
        SharedPreferences sp = app.getSharedPreferences(Constants.PREF_NAME, Context.MODE_PRIVATE);
        if (sp.contains(Constants.StateID)) {
            sig.stateId = sp.getInt(Constants.StateID, 0);
        }
        return sig;
    }

    public static boolean isValidFcmToken(@Nullable String token) {
        if (token == null || token.isEmpty() || "null".equalsIgnoreCase(token.trim())) {
            return false;
        }
        String t = token.trim();
        return !t.startsWith("pending-") && !t.startsWith("debug-");
    }

    private static void finishSyncRun() {
        List<Runnable> toRun;
        synchronized (COMPLETE_LOCK) {
            SYNC_IN_FLIGHT.set(false);
            toRun = new ArrayList<>(PENDING_COMPLETES);
            PENDING_COMPLETES.clear();
        }
        for (Runnable r : toRun) {
            if (r == null) {
                continue;
            }
            try {
                r.run();
            } catch (Exception e) {
                Logone.w(e, "FcmSync: onComplete failed");
            }
        }
    }

    /** Gson-stable local sync fingerprint (order of fields fixed for string compare). */
    private static final class FcmSyncSignature {
        String token;
        int draftId;
        int languageId;
        @Nullable Integer stateId;
        int distId;
        int appVersionCode;
    }
}