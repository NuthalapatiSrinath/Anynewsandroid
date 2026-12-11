package com.anyNews.anynews.Activities;

import static com.anyNews.anynews.Utils.AppHelper.showLog;
import static com.anyNews.anynews.Utils.Constants.button_name_category;
import static com.anyNews.anynews.Utils.Constants.button_name_home;
import static com.anyNews.anynews.Utils.Constants.button_name_local;
import static com.anyNews.anynews.Utils.Constants.button_name_myfeed;
import static com.anyNews.anynews.Utils.Constants.button_name_post;
import static com.anyNews.anynews.Utils.Constants.button_name_profile;
import static com.anyNews.anynews.Utils.Constants.type_firebase_button;
import static com.anyNews.anynews.Utils.MyUtils.decrypt;
import static com.anyNews.anynews.Utils.MyUtils.encrypt;

import android.Manifest;
import android.accounts.AccountManager;
import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.DownloadManager;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.ActivityNotFoundException;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.ActivityInfo;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.animation.Animator;
import android.animation.LayoutTransition;
import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.content.res.ColorStateList;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.PorterDuff;
import android.graphics.drawable.ColorDrawable;
import android.media.AudioManager;
import android.media.RingtoneManager;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.os.StrictMode;
import android.text.Spannable;
import android.text.TextUtils;
import android.text.SpannableString;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.TextPaint;
import android.text.style.ClickableSpan;
import android.text.style.ForegroundColorSpan;
import android.text.style.StyleSpan;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.Display;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuItem;
import android.view.MotionEvent;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.view.ViewGroup;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.view.inputmethod.InputMethodManager;
import android.webkit.MimeTypeMap;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.RelativeLayout;
import android.widget.RemoteViews;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.activity.result.ActivityResult;
import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.IntentSenderRequest;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.Keep;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.RequiresApi;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.coordinatorlayout.widget.CoordinatorLayout;
import androidx.core.app.ActivityCompat;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;
import androidx.core.widget.ImageViewCompat;
import androidx.lifecycle.Lifecycle;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;
import androidx.percentlayout.widget.PercentRelativeLayout;
import androidx.transition.Transition;
import androidx.transition.TransitionManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.anyNews.anynews.Adapters.MailAdapter;
import com.anyNews.anynews.BuildConfig;
import com.anyNews.anynews.FCMTrackingEvents;
import com.anyNews.anynews.Pojo.AdsPojo;
import com.anyNews.anynews.Pojo.CommentResponuse;
import com.anyNews.anynews.Pojo.DialogSendRequest;
import com.anyNews.anynews.Pojo.DilogeResest;
import com.anyNews.anynews.Pojo.EncreptionRequest;
import com.anyNews.anynews.Pojo.EncritonRequestData;
import com.anyNews.anynews.Pojo.FlipGoogleNativeAds;
import com.anyNews.anynews.Pojo.LanguageModelResponse;
import com.anyNews.anynews.Pojo.LanguageSelectionRequest;
import com.anyNews.anynews.Pojo.LikeDownloadRespouse;
import com.anyNews.anynews.Pojo.LikeSelectionRequest;
import com.anyNews.anynews.Pojo.ListAllArticlesRequest;
import com.anyNews.anynews.Pojo.ListOfCommentsRequest;
import com.anyNews.anynews.Pojo.ListOfCommentsResponse;
import com.anyNews.anynews.Pojo.ListOfUserArticlesRequest;
import com.anyNews.anynews.Pojo.SurveyFeedbackResponse;
import com.anyNews.anynews.Pojo.SurveyRequestFeedback;
import com.anyNews.anynews.R;
import com.anyNews.anynews.Services.APIService;
import com.anyNews.anynews.Services.MyFirebaseMessagingService;
import com.anyNews.anynews.Services.RestApiClient;
import com.anyNews.anynews.Ui.HomeFeedRevealView;
import com.anyNews.anynews.Ui.NeomorphFrameLayout;
import com.anyNews.anynews.Utils.AdPreloader;
import com.anyNews.anynews.Utils.AdScreenArticleOverlay;
import com.anyNews.anynews.Utils.Allsharedpreference;
import com.anyNews.anynews.Utils.ArticleTtsHelper;
import com.anyNews.anynews.Utils.CommonMethods;
import com.anyNews.anynews.Utils.Constants;
import com.anyNews.anynews.Utils.DailyUpdatesConfigHelper;
import com.anyNews.anynews.Utils.DistrictLabelHelper;
import com.anyNews.anynews.Utils.FcmSyncHelper;
import com.anyNews.anynews.Utils.FeedAdConfig;
import com.anyNews.anynews.Utils.LocalUpdatesConfigHelper;
import com.anyNews.anynews.Utils.TtdConfigHelper;
import com.anyNews.anynews.Utils.FeedEndHelper;
import com.anyNews.anynews.Utils.FirebaseAnalyticsJSON;
import com.anyNews.anynews.Utils.FlipAdWorkGate;
import com.anyNews.anynews.Utils.GreetingFeedCoordinator;
import com.anyNews.anynews.Utils.FlipperAdapter;
import com.anyNews.anynews.Utils.FooterStyleHelper;
import com.anyNews.anynews.Utils.FooterTabLabels;
import com.anyNews.anynews.Utils.LanguageFeedInvalidator;
import com.anyNews.anynews.Utils.Logone;
import com.anyNews.anynews.Utils.ModelClass;
import com.anyNews.anynews.Utils.OpenPathCache;
import com.anyNews.anynews.Utils.OpenPathSplashConfigRefresher;
import com.anyNews.anynews.Utils.EdgeOriginCallWatch;
import com.anyNews.anynews.Utils.PublicEdgeFeedHelper;
import com.anyNews.anynews.Utils.R2FlashFeedHelper;
import com.anyNews.anynews.Utils.R2MainFeedHelper;
import com.anyNews.anynews.Utils.R2PostHelper;
import com.anyNews.anynews.Utils.PushOpenAckHelper;
import com.anyNews.anynews.Utils.R2PushOpenHelper;
import com.anyNews.anynews.Utils.TypographyFeedSyncHelper;
import com.anyNews.anynews.Utils.PublicEdgeTelemetry;
import com.anyNews.anynews.Utils.EdgeFeedPostNormalizer;
import com.anyNews.anynews.Utils.VideoAutoplayConfig;
import com.anyNews.anynews.Utils.ReadArticleStore;
import com.anyNews.anynews.Utils.SessionAnalyticsTracker;
import com.anyNews.anynews.Utils.LocalEngagementStore;
import com.anyNews.anynews.Pojo.PublicEdgeFeedResponse;
import com.anyNews.anynews.Utils.MovementMethodTV;
import com.anyNews.anynews.Utils.NativeAdCacheCoordinator;
import com.anyNews.anynews.Utils.PlayInAppUpdateHelper;
import com.anyNews.anynews.Utils.ProfileHubConfigHelper;
import com.anyNews.anynews.Utils.SharedPrefsData;
import com.anyNews.anynews.Utils.SpecialGalleryFlipHelper;
import com.anyNews.anynews.Utils.PostDwellTracker;
import com.anyNews.anynews.Utils.ViewsBatchTracker;
import com.anyNews.anynews.flipview.FlipView;
import com.anyNews.anynews.flipview.OverFlipMode;
import com.anyNews.anynews.fragments.CommentsBottomSheetDialog;
import com.anyNews.anynews.interfaces.CallShareListener;
import com.anyNews.anynews.interfaces.SharePostToWhatsApp;
import com.facebook.ads.Ad;
import com.facebook.ads.AdError;
import com.facebook.ads.NativeAdBase;
import com.facebook.ads.NativeAdListener;
import com.facebook.appevents.AppEventsLogger;
import androidx.media3.exoplayer.ExoPlayer;
import androidx.media3.ui.PlayerView;
import com.google.android.gms.ads.AdListener;
import com.google.android.gms.ads.AdLoader;
import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.LoadAdError;
import com.google.android.gms.ads.MobileAds;
import com.google.android.gms.ads.RequestConfiguration;
import com.google.android.gms.ads.ResponseInfo;
import com.google.android.gms.ads.interstitial.InterstitialAd;
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback;
import com.google.android.gms.ads.nativead.NativeAd;
import com.google.android.gms.ads.VideoOptions;
import com.google.android.gms.ads.nativead.NativeAdOptions;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import com.google.android.gms.common.AccountPicker;
import com.google.android.material.bottomnavigation.BottomNavigationItemView;
import com.google.android.material.bottomnavigation.BottomNavigationMenuView;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.IgnoreExtraProperties;
import com.google.firebase.messaging.FirebaseMessaging;
import com.google.firebase.messaging.RemoteMessage;
import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.permissionx.guolindev.PermissionX;
import com.permissionx.guolindev.callback.ExplainReasonCallback;
import com.permissionx.guolindev.callback.ForwardToSettingsCallback;
import com.permissionx.guolindev.callback.RequestCallback;
import com.permissionx.guolindev.request.ExplainScope;
import com.permissionx.guolindev.request.ForwardScope;
import com.pierfrancescosoffritti.youtubeplayer.player.YouTubePlayerFullScreenListener;
import com.pierfrancescosoffritti.youtubeplayer.player.YouTubePlayerView;

import org.json.JSONObject;

import java.io.File;
import java.security.Permission;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import java.util.Set;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import de.hdodenhof.circleimageview.CircleImageView;
import es.dmoral.toasty.Toasty;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class HomePage extends AppCompatActivity implements FlipperAdapter.Callbacks, FlipView.OnFlipListener,FlipView.OnFlipCompleteListener ,FlipView.OnOverFlipListener, FlipperAdapter.AdapterCallback, CommentsBottomSheetDialog.ItemClickListener, FlipView.OnFlipAppeared {


    private static final String TAG = "HomePage :";
    /** Logcat filter: `adb logcat -s AnyNewsFlipAd` */
    private static final String FLIP_AD_LOG_TAG = "AnyNewsFlipAd";

    private static void flipAdLog(String msg) {
        Log.d(FLIP_AD_LOG_TAG, msg);
    }

    /** Last eight chars of AdMob unit segment for flip-ad log lines. */
    @NonNull
    private static String feedAdUnitHudTail(@Nullable String unitId) {
        if (TextUtils.isEmpty(unitId)) {
            return "????????";
        }
        String t = unitId.trim();
        int slash = t.lastIndexOf('/');
        String seg = slash >= 0 ? t.substring(slash + 1) : t;
        if (seg.length() <= 8) {
            return seg;
        }
        return seg.substring(seg.length() - 8);
    }

    /** Open this footer tab after CLEAR_TOP from Profile / login (menu item id). */
    public static final String EXTRA_FOOTER_TAB = "extra_footer_tab";
    /** Optional display name for a Profile/Search category open. */
    public static final String EXTRA_CATEGORY_NAME = "EXTRA_CATEGORY_NAME";
    /** In-app Search → FlipView keyword mode. */
    public static final String EXTRA_SEARCH_QUERY = "extra_search_query";
    public static final String EXTRA_SEARCH_POST_ID = "extra_search_post_id";
    public static final String EXTRA_SEARCH_SINGLE_ONLY = "extra_search_single_only";
    public static final String EXTRA_SEARCH_STORY = "extra_search_story";
    public static final String EXTRA_SEARCH_STORY_COUNT = "extra_search_story_count";

    private final HomePageSearchSession searchSession = new HomePageSearchSession(this);

    LinearLayout floating_action_button, search_icon;
    NeomorphFrameLayout neo_profile, neo_post_artical, neo_home, neo_inner_home, neo_inner_profile;
    long mBackPressed;
    SharePostToWhatsApp sharePostToWhatsApp;

    private float x1, x2;
    static final int MIN_DISTANCE = 0;

    // FloatingActionButton fab1,fab2,fab4;
    ImageView fab1, fab2, fab4;
    Animation fab_open, fab_close, fab_forword, fab_reverse;
    boolean isOpen = false;

    /* flipView Detailes*/
    private FlipView mFlipView;
   private  FlipView currentView;
    private FlipperAdapter adapter;
    ArrayList<ModelClass.Datum> list;
    ArrayList<ModelClass.Datum> dummylist=new ArrayList<>();
    int ppi=0;
    String post_type="";


    /* comment scrren */
    RelativeLayout comment_page;
    ImageButton send_btn_layout;
    ImageView goHomePage;

    LinearLayoutManager comment_linearlayoutmanager;
    RecyclerView comment_recycler_view;
    List<ListOfCommentsResponse.Datum> comment_chooseLanguage_models;
    /** Post keys for the open comments sheet (edge rows may omit sub_post_id until normalized). */
    private long commentSheetPostId;
    private long commentSheetSubPostId = 1L;
    /** Blocks double-tap send while Add_Comment / list refresh is in flight. */
    private volatile boolean commentPostInFlight;
    @Nullable private Call<EncreptionRequest> activeCommentListCall;
    /** Latest wins — stale list responses must not repaint the sheet. */
    private volatile int commentListFetchGen;
    private MailAdapter commentMailAdapter;
    private ImageView comment_gif_btn;
    private ImageView comment_smiley_btn;
    private TextView comment_lang_btn;
    private TextView emoji_chip_1;
    private TextView emoji_chip_2;
    private TextView emoji_chip_3;
    private TextView emoji_chip_4;
    private TextView emoji_chip_5;

    ProgressBar comment_progress;
    TextView comment_totoal_count,textViewCommentsTag;
    ImageView commet_close;
    EditText leave_comment_white;
    LinearLayout linear_no_comment_page;
    RelativeLayout layoutCommentProgressbar;
    private OnBackPressedCallback commentsPredictiveBackCallback;
    public  boolean adImpress=false;
    public  String adError="";

    RelativeLayout no_internet, yes_internet, googleAds;

    private static final String LOG_TAG = "CheckNetworkStatus";
    private NetworkChangeReceiver receiver;
    private boolean isConnected = false;
    private boolean isApiRequested = false;
    int positionx=0;
    int requestSize=0;
    /** Explicit CF public-feed page index (0..4); not derived from {@code skip}. */
    private int feedCurrentPage = 0;
    /**
     * Page-0 edge twin unusable and List painted the deck — keep List
     * {@code actual_skip} for load-more (avoid edge page/N vs List divergence).
     */
    private boolean publicFeedListContinuumAfterEdgeMiss = false;
    /**
     * R2/CDN miss page-0 — next List_All should inject seats like a plain edge snapshot.
     */
    private boolean stampAdsOnListAfterR2Miss = false;
    /**
     * Main/local page-0 already painted from public edge this activity session —
     * do not soft-fall to List_All_Articles on the same open (CF HIT must win).
     */
    private boolean mainPublicEdgePage0Satisfied = false;
    private int mainPublicEdgePage0SatisfiedCategoryId = Integer.MIN_VALUE;
    private boolean mainPublicEdgePage0SatisfiedSpecial = false;
    private boolean mainPublicEdgePage0SatisfiedFlash = false;
    @Nullable private String cachedTranslatorJson;
    @Nullable private LanguageModelResponse cachedTranslatorResponse;
    /** Trigger next public-feed GET when this many cards from the end. */
    private static final int FEED_PREFETCH_FROM_END = 20;
    /** Rapid-flip guard: coalesce prefetch triggers without cancelling an in-flight page. */
    private static final long FEED_PREFETCH_DEBOUNCE_MS = 120L;
    private final Handler feedPaginationHandler = new Handler(Looper.getMainLooper());
    @Nullable private Runnable feedPrefetchRunnable;
    private final Handler flipSettleHandler = new Handler(Looper.getMainLooper());
    @Nullable private Runnable flipSettleRunnable;
    private static final long VIDEO_AUTOPLAY_START_DELAY_MS = 320L;
    /**
     * Special tab page-0 R2 thinner than origin List — supplement once from
     * {@code List_All_Articles} (news scopes) instead of treating R2 as done.
     */
    private static final int SPECIAL_R2_SUPPLEMENT_MIN_ROWS = 8;
    /**
     * Client {@link FeedAdConfig#FIXED_AD_POSITIONS} needs two article rows before
     * the first seat (index 2) — third article minimum in the R2 pack.
     */
    private static final int MIN_ARTICLE_ROWS_FOR_CLIENT_AD_SEATS = 3;
    /**
     * Thin {@code pushopen/} JSON can paint the pin quickly but skips the full
     * national page-0 deck — client ad seats and prefetch then diverge from a
     * normal launcher open. Keep pushopen for optional prefetch only.
     */
    private static final boolean USE_R2_PUSHOPEN_PACK_FOR_PAINT = false;
    private int specialListSupplementFeedGen = -1;
    private static final long FLIP_VIDEO_TEARDOWN_MS = 48L;
    @Nullable private Runnable flipVideoTeardownRunnable;
    @Nullable private Runnable videoAutoplayStartRunnable;
    private long videoAutoplayScheduleGeneration;
    /** skip value for the active pagination network call (reqPos==3). */
    private long paginationSkipInFlight = -1L;
    /** Share-link / pagination dedupe: post_ids already painted this session. */
    private final HashSet<Long> feedSeenPostIds = new HashSet<>();
    private volatile boolean currentLocationSwitchInFlight;
    boolean isFromLocalArticles=false;
    FCMTrackingEvents trackingEvents;
    public static boolean isPlayingVideoInFullScreen=false;
    public  boolean isDataParsed=true;


    // video view detaiels list
    ProgressBar progress_bar_for_video;
    ImageView thaumbnail_for_video;
    LinearLayout video_side_menu, bottom_layout_detailes, comment_for_video, mute_for_video;
    LinearLayout like_for_video, dislike_for_video, share_for_video;
    TextView username_for_video;
    SeekBar simpleSeekBar;
    ImageView play_and_pause_button_for_video, ic_play_and_pause_button_for_video;
    TextView play_and_pause_text_video, time_for_video;
    LinearLayout linear_play_and_pause_details;
    ImageView mute_video_player_image;
    TextView mute_video_player_text;
    CountDownTimer countDownTimer;
    private PlayerView simpleExoPlayerView;
    private @Nullable
    ExoPlayer player;
    Runnable onEverySecond;
    CircleImageView full_video_user_pic;

    // server with out and with data detailes
    LinearLayout layout_with_out_data, layout_with_data;
    /** Article skeleton + L→R shimmer inside {@link #layout_with_out_data}. */
    HomeFeedRevealView homeFeedReveal;

    // server skip values list
    long last_post_id = 0;
    long skip = 0;
    long actual_skip = 0;

    // comment post id
    String SHARE_REDIRECT_ID = "", TITLE_REWARDS = "", pushUpdatedID,DATAFROM2G;
    long SHARE_ID;

    // local distic name
    TextView local_distic_name, selelcted_local_distic_name;
    LinearLayout selected_local, un_selected_local, un_selected_my_feed, selected_my_feed;

    // Title click events
    TextView half_content_title, tamil_half_content_title, english_half_content_title,
            english_half_content_description, tamil_half_content_description, half_content_description, strip_text_name;
    TextView writer_time, writer_designation, writer_name;


    int category_id = 0;
    private Activity Activity;


    /*   Video*/
    ImageView like_for_video_image, dislike_for_video_image;
    LinearLayout half_image_like_icon;
    ImageView half_image_like, full_video_varified_btn;


    TextView test_folloew, nodatascreen, half_image_my_feed;
    LinearLayout writer_follow, writer_follower, writer_profile_image, relative_half_content, half_comment, report, share_and_earn_half;

    //normal youtube video
    LinearLayout half_image_like_iconytd, layoutParentMiddle,layoutParentReportDetails,layoutParentTitle,with_strip_layoutytd, with_out_strip_layoutytd, half_image_shareytd,
            writer_followytd, writer_followerytd, writer_profile_imageytd, relative_half_contentytd, half_commentytd, reportytd;
    TextView half_content_titleytd, tamil_half_content_titleytd, english_half_content_titleytd, test_followytd;
    ImageView half_image_likeytd, imageViewItems, btnMuteHalf;
    ConstraintLayout layoutParentTop;

    //com.pierfrancescosoffritti.youtubeplayer.player.YouTubePlayerView youTubePlayerViewHalf , youTubePlayerViewFull;
    DisplayMetrics displayMetrics = new DisplayMetrics();


    /*  full image view detailes */
    LinearLayout full_image_like, full_image_comment, full_image_share, layout_strip_iconnew, side_menu, full_image_main;
    ImageView full_image_selected_like, varified_btn;
    LinearLayout full_image_view_details;
    CircleImageView user_pic;


    /* static data details */
    LanguageModelResponse languageModelResponse;
    Allsharedpreference allsharedpreference;

    TextView my_feed, my_feed_text;
    TextView fab_article, fab_video, fab_fullpost;
    LinearLayout txtNoData;

    LinearLayout top_item_layout, with_strip_layout, with_out_strip_layout;
    LinearLayout half_image_share;

    int TITLE_VALUE = 0;
    /** Set only for notification-tray tap; cleared on non-push warm intents. */
    private boolean pushNotificationTapAckEligible;
    /** FCM {@code push_feed=local} — open Local tab + district R2, not {@code pushopen/}. */
    private boolean pushOpenLocalFeed;
    private int pushOpenStateId;
    private int pushOpenDistId;
    LinearLayout data_finding_value;
    PercentRelativeLayout post_news_scrren;
    // bottom navig

    String navigation_home_text = "Home";
    BottomNavigationView bottomNavigationView;
    FloatingActionButton floatingActionButtonHome;

    /** Soft footer / Daily Updates (lean ports — no fat flip settle). */
    private boolean suppressBottomNavCallbacks = false;
    /**
     * Footer item under the finger at ACTION_DOWN. Material can rebind the same
     * view to Profile before ACTION_UP after a Reload (News) icon rebuild.
     */
    private int footerGestureDownItemId = 0;
    private boolean dailyUpdatesModeActive = false;
    @Nullable private FrameLayout homeDailyUpdatesHost;
    @Nullable private DailyUpdatesController dailyUpdatesController;

    /**
     * Special-tab blink (Play Store parity). Overlay must stay on
     * {@code navigation_catagiries} — Material LIFO pool can otherwise park it on
     * Daily Updates. Cleared only for this process after Special is opened.
     */
    private static boolean specialTabViewedThisSession = false;
    /**
     * In-memory Special latch — SharedPreferences alone races (async apply) so
     * {@link #ShowNews_Data_Values} can still request main R2 + origin List while
     * the Special tab is opening.
     */
    private boolean specialFeedModeActive = false;
    private boolean feedModeFlagsApplied = false;
    /** Cold {@code from=special} before the footer highlight catches up. */
    private boolean explicitSpecialOpen = false;
    @Nullable private ImageView specialTabBulbOverlay;
    @Nullable private Animator specialTabBulbAnimator;
    private int specialTabBulbSetupRetryCount;
    private boolean centerFooterSpacerPrepared = false;
    private float lastCenterOverlayDx = Float.NaN;
    /** Guards footer rebalance so center Share / WhatsApp updates cannot recurse. */
    private int footerRebalanceDepth;
    /**
     * Presenter updates held across a Daily Updates footer change so the tap's
     * {@code setChecked} cannot call {@code updateMenuView} and redraw every label.
     */
    private int footerMenuSuspendCount;
    /** Material BottomNavigationMenuView selection transition (TextScale), ~115ms. */
    private static final long FOOTER_SELECTION_ANIM_MS = 115L;
    private int footerLayoutTransitionSuspendDepth;
    @Nullable private LayoutTransition footerLayoutTransitionSaved;
    private static final long FOOTER_NAV_DEBOUNCE_MS = 280L;
    private long lastFooterNavHandledMs = 0L;
    private final Runnable repositionCenterFabRunnable = () -> repositionCenterFabForVisibleTabsInternal(false);
    @Nullable private View layoutMagazineShareFooter;
    @Nullable private ImageView ivMagazineShareFooter;
    @Nullable private TextView tvMagazineShareFooter;

    /** Cancel / generation guard for public edge GET or List_All_Articles (warm push N2). */
    @Nullable private Call<?> listAllArticlesCall;
    private int listAllArticlesGen = 0;
    /** One transient 5xx/network retry per {@link #listAllArticlesGen} on page-0 edge. */
    private int edgeOpenTransientRetryGen = -1;
    /** One List POST retry when edge page-0 returns empty on a pin open. */
    private int stickyEdgeEmptyListFallbackGen = -1;

    /**
     * Page-0 edge miss with cards already on screen — do not block on slow List POST.
     * Pagination, empty feed, and explicit reload still use List.
     */
    private boolean shouldDeferListFallbackAfterEdgeMiss(int reqPos, long skipForWrap) {
        if (skipForWrap > 0L || reqPos == 3) {
            return false;
        }
        if (isStickyFeedOpen()) {
            return false;
        }
        if (OpenPathCache.isForceFeedNetworkPending()) {
            return false;
        }
        if (list == null || list.isEmpty()) {
            return false;
        }
        return mFlipView != null && mFlipView.getPageCount() > 0;
    }

    private void markMainPublicEdgePage0Satisfied(int cat, boolean special) {
        mainPublicEdgePage0Satisfied = true;
        mainPublicEdgePage0SatisfiedCategoryId = cat;
        mainPublicEdgePage0SatisfiedSpecial = special;
        mainPublicEdgePage0SatisfiedFlash = flashNewsModeActive;
    }

    private void clearMainPublicEdgePage0Satisfied() {
        mainPublicEdgePage0Satisfied = false;
        mainPublicEdgePage0SatisfiedCategoryId = Integer.MIN_VALUE;
        mainPublicEdgePage0SatisfiedSpecial = false;
        mainPublicEdgePage0SatisfiedFlash = false;
    }

    private boolean isMainPublicEdgePage0SatisfiedFor(int cat, boolean special) {
        return mainPublicEdgePage0Satisfied
                && mainPublicEdgePage0SatisfiedCategoryId == cat
                && mainPublicEdgePage0SatisfiedSpecial == special
                && mainPublicEdgePage0SatisfiedFlash == flashNewsModeActive
                && list != null
                && !list.isEmpty();
    }

    /** Push / share / notification pin — page-0 must include the target post. */
    private boolean isStickyFeedOpen() {
        return resolvePushPostIdForFeed() > 0L || SHARE_ID > 0L;
    }

    /** Push pin only (not WhatsApp / share deep link). */
    private boolean isPushStickyFeedOpen() {
        return resolvePushPostIdForFeed() > 0L;
    }

    /** Share deep link without an active push pin (uses share_post_id, not push_post_id). */
    private boolean isShareOnlyStickyOpen() {
        return SHARE_ID > 0L && resolvePushPostIdForFeed() <= 0L;
    }

    /** Splash short-code resolve still running — do not paint plain R2 page-0. */
    private boolean isShareResolvePending() {
        if (SHARE_ID > 0L) {
            return false;
        }
        try {
            return SharedPrefsData.getInt(
                            getApplicationContext(),
                            Constants.PENDING_SHARE_RESOLVE,
                            Constants.PREF_NAME)
                    == 1;
        } catch (Exception ignored) {
            return false;
        }
    }

    private void inlistWhenShareResolveReady(final int categoryId, final int attempt) {
        if (attempt > 0) {
            consumePendingSharePostFromPrefs();
        }
        if (categoryId != 0 || skip > 0L || !isShareResolvePending() || attempt >= 18) {
            inlist(categoryId);
            return;
        }
        showLog("inlist defer — share short-code resolve pending attempt=" + attempt);
        showFeedPage0PendingUi();
        new Handler(Looper.getMainLooper())
                .postDelayed(() -> inlistWhenShareResolveReady(categoryId, attempt + 1), 500L);
    }

    private long resolvePushPostIdForFeed() {
        try {
            if (pushUpdatedID != null
                    && !pushUpdatedID.isEmpty()
                    && !"null".equalsIgnoreCase(pushUpdatedID)
                    && !"0".equals(pushUpdatedID.trim())) {
                long v = Long.parseLong(pushUpdatedID.trim());
                return v > 0L ? v : 0L;
            }
        } catch (Exception ignored) {
        }
        return TITLE_VALUE > 0 ? (long) TITLE_VALUE : 0L;
    }

    /**
     * Splash may persist sticky before Home binds; consume once like share.
     * Only applies on a verified push-tap intent so a stale pref cannot pin a
     * normal launcher open.
     */
    private void consumePendingPushPostFromPrefs(@Nullable Intent intent) {
        final boolean historyOpen =
                MyFirebaseMessagingService.isHistoryLauncherFallback(this, intent);
        if (!MyFirebaseMessagingService.isPushNotificationTapIntent(intent) && !historyOpen) {
            try {
                SharedPrefsData.putString(
                        getApplicationContext(),
                        Constants.PENDING_PUSH_POST,
                        "",
                        Constants.PREF_NAME);
            } catch (Exception ignored) {
            }
            return;
        }
        if (resolvePushPostIdForFeed() > 0L) {
            try {
                SharedPrefsData.putString(
                        getApplicationContext(),
                        Constants.PENDING_PUSH_POST,
                        "",
                        Constants.PREF_NAME);
            } catch (Exception ignored) {
            }
            return;
        }
        try {
            String pending =
                    SharedPrefsData.getString(
                            getApplicationContext(),
                            Constants.PENDING_PUSH_POST,
                            Constants.PREF_NAME);
            SharedPrefsData.putString(
                    getApplicationContext(),
                    Constants.PENDING_PUSH_POST,
                    "",
                    Constants.PREF_NAME);
            if (pending == null
                    || pending.trim().isEmpty()
                    || "0".equals(pending.trim())
                    || "null".equalsIgnoreCase(pending.trim())) {
                return;
            }
            long v = Long.parseLong(pending.trim());
            if (v > 0L) {
                pushUpdatedID = pending.trim();
                pushNotificationTapAckEligible = true;
            }
        } catch (Exception ignored) {
        }
    }

    /**
     * Splash routes that omit {@code SHARE_REDIRECT_ID} still pass the resolved id
     * through {@link Constants#PENDING_SHARE_POST} (one-shot).
     */
    private void consumePendingSharePostFromPrefs() {
        if (SHARE_ID > 0L) {
            return;
        }
        try {
            String pending =
                    SharedPrefsData.getString(
                            getApplicationContext(),
                            Constants.PENDING_SHARE_POST,
                            Constants.PREF_NAME);
            if (pending == null
                    || pending.isEmpty()
                    || "null".equalsIgnoreCase(pending)
                    || "0".equals(pending.trim())) {
                return;
            }
            String trimmed = pending.trim();
            SHARE_ID = Long.parseLong(trimmed);
            SHARE_REDIRECT_ID = trimmed;
            SharedPrefsData.putString(
                    getApplicationContext(), Constants.PENDING_SHARE_POST, "", Constants.PREF_NAME);
            showLog("HomePage consumed PENDING_SHARE_POST id=" + SHARE_ID);
        } catch (Exception ignored) {
        }
    }

    private boolean shouldSkipSoftListFallbackAfterEdgePage0(
            long skipForWrap, int reqPos, boolean fromEdgeFallback) {
        if (category_id > 0) {
            return false;
        }
        if (!fromEdgeFallback || skipForWrap > 0L || reqPos == 3) {
            return false;
        }
        if (isStickyFeedOpen() || OpenPathCache.isForceFeedNetworkPending()) {
            return false;
        }
        return isMainPublicEdgePage0SatisfiedFor(category_id, isSpecialFeedMode());
    }

    /** Embedded Telugu calendar / Raasi (from Daily Updates). */
    private boolean calendarModeActive = false;
    private boolean calendarFromDailyUpdates = false;
    @Nullable private FrameLayout homeCalendarHost;
    @Nullable private TeluguCalendarController calendarController;

    /** Thin Flash News (push_posts) mode — no fat video-tab settle. */
    private boolean flashNewsModeActive = false;
    private boolean localFeedFromDailyUpdates = false;

    /** Ad-screen recommend tap — temp surface; does not splice main FlipView. */
    @Nullable private FrameLayout homeAdArticleOverlayHost;
    @Nullable private AdScreenArticleOverlay adScreenArticleOverlay;
    @Nullable private View localFeedChromeRoot;
    @Nullable private TextView localFeedContextLabel;
    @Nullable private View localFeedBackBtn;

    @Nullable private PlayInAppUpdateHelper playInAppUpdateHelper;

    //Survey
    NeomorphFrameLayout neomorphFrameLayoutYes, neomorphFrameLayoutNo, neomorphFrameLayoutYesSelected, neomorphFrameLayoutNoSelected, neomorphFrameLayoutYesPercent, neomorphFrameLayoutNoPercent;
    RelativeLayout relativeLayoutSurvayMain;
    LinearLayout llPercentLayeout;

    private TextView tvSurveyQuestionEnglish, tvSurveyQuestionTamil, tvSurveyQuestionCommon, tvAnswerYes, tvAnswerNo, tvYesPercent, tvNoPercent;

    private String responseSurvey = "", surveyPercent = "";
    private long postIDSurvey;

    FirebaseMessaging firebaseMessaging;
    //Polling
    LinearLayout llPercentLayout;
       LinearLayout     layoutProgressbar;
    NeomorphFrameLayout neomorphFrameLayoutA, neomorphFrameLayoutB, neomorphFrameLayoutC,
            neomorphFrameLayoutD;
    NeomorphFrameLayout select_neomorphFrameLayoutA, select_neomorphFrameLayoutB, select_neomorphFrameLayoutC,
            select_neomorphFrameLayoutD;

    ImageView polling_half_image;
    RelativeLayout relativeLayoutSurveyMain;
    TextView polling_A, polling_B, polling_C, polling_D, tv_answer_A, tv_answer_B, tv_answer_C, tv_answer_D;
    TextView select_polling_A, select_polling_B, select_polling_C, select_polling_D, select_tv_answer_A, select_tv_answer_B, select_tv_answer_C, select_tv_answer_D;

    private TextView tv_polling_question;


    SurveyFeedbackResponse surveyFeedbackResponse;
    String percentageYes = "", percentageNo = "";
    com.pierfrancescosoffritti.youtubeplayer.player.YouTubePlayerView youTubePlayerViewHalf;
    String videoUrl="";
    int seekTO=0;
    EncreptionRequest encreptionRequest__;


    private String descriptionText = "", descriptionHash = "", descriptionDirectionLink = "";

    CommonMethods commonMethods;
    Activity activity;

    // full youtube video
    ImageView newFullImageView1, full_video_varified_btn_ytb, like_for_video_image_ytb, dislike_for_video_image_ytb, btnMuteFull;
    YouTubePlayerView youTubePlayerView1;
    ImageView imageVIewShareWhatsapp;
    YouTubePlayerFullScreenListener youTubePlayerFullScreenListener;
    CircleImageView full_video_user_pic_ytb;
    LinearLayout like_for_video_ytb, dislike_for_video_ytb, share_for_video_ytb, comment_for_video_ytb;

    // firebase storage
    FirebaseDatabase database = FirebaseDatabase.getInstance();
    DatabaseReference myRef = database.getReference();
    HashMap<String, Object> hashMapUser;
    JsonObject firbaseJSONObj;
    CoordinatorLayout home_page_navigation;

    int draft_id_firebase = 0;

    int language_id_firebase = 0;
    String device_id_firebase = "";
    int updated_post_id_firebase = 0;
    long current_time_firebase = System.currentTimeMillis();
    boolean isMutedHalf = false;
    boolean isMutedFull = false;
    String type;
    float percent = 0.5f;
    private boolean fullscreen=false;
    static  public List<FlipGoogleNativeAds> nativeGoogleAdList =new ArrayList<>();
    public static final Object nativeGoogleAdListLock = new Object();
    static  public List<FlipGoogleNativeAds> nativeFBAdList =new ArrayList<>();
    static  public List<Integer> nativeGoogleAdArray =new ArrayList<>();
    static  public List<Integer> nativeFBAdArray =new ArrayList<>();
    public List<AdsPojo> adsPojoList =new ArrayList<>();
    public List<Integer> adsReqPosList =new ArrayList<>();
    static  int adIndex=0;
    private boolean showReporterLogin=false;
    public boolean initialCall=false;
    public String no_article_message="Please wait while loading ...";

    /**
     * Way2-style: while the user stays on an ads_screen seat, request a fresh
     * native every {@link #AD_SEAT_REFRESH_MS}. Cancelled on leave/pause.
     */
    private static final long AD_SEAT_REFRESH_MS = 30_000L;
    /** Way2: one AdMob request per seat visit — no 30s stay refresh. */
    private static final boolean AD_SEAT_STAY_REFRESH_ENABLED = false;
    /** Preload the next ad seat only after the user starts flipping, not on page-0 bind. */
    private static final boolean AD_PREFETCH_ON_SCROLL_ONLY = true;

    /** Lazy age gate for pooled feed Google natives (per {@code ad_req_position}). */
    private static final long FEED_NATIVE_AD_MAX_AGE_MS = 60L * 60L * 1000L;
    private final Handler adSeatRefreshHandler = new Handler(Looper.getMainLooper());
    private final Runnable adSeatRefreshRunnable = this::onAdSeatStayRefreshTick;
    /** Coalesce prefetch load + settle + onNativeAdLoaded rebinds (ads_screen flash guard). */
    private static final long ADS_SCREEN_REBIND_DEBOUNCE_MS = 120L;
    private int adsScreenRebindPendingReqPos = -1;
    private final Runnable adsScreenRebindDebouncedRunnable =
            () -> {
                final int reqPos = adsScreenRebindPendingReqPos;
                adsScreenRebindPendingReqPos = -1;
                if (reqPos > 0) {
                    rebindAdsScreenAfterNativeLoadImmediate(reqPos);
                }
            };
    /** At most one AdLoader in flight per feed {@code ad_req_position}. */
    private final HashSet<Integer> feedNativeAdSeatsInFlight = new HashSet<>();
    /**
     * Coalesce flip-settle {@link #loadAds} deferrals — one pending retry per reqPos.
     */
    private final HashSet<Integer> feedNativeSeatLoadDeferred = new HashSet<>();
    /**
     * One 2-ahead prefetch arm per reqPos until load completes/fails or user lands on seat.
     */
    private final HashSet<Integer> feedNativePrefetchArmedReqPos = new HashSet<>();
    /**
     * One AdMob {@code loadAd()} per seat per feed session (cleared on pool reset).
     * Blocks duplicate HTTP 400s; stay-refresh uses {@code replaceExisting}.
     */
    private final HashSet<Integer> feedNativeAttemptedReqPos = new HashSet<>();
    private boolean homeLifecycleResumed = false;
    /** Process-once guard so feed cache refreshes cannot re-ask wave in the same session. */
    private boolean notificationRepromptHandledThisProcess = false;
    /** Process-once for post-install/update permission (independent of admin wave). */
    private boolean installNotificationPermHandledThisProcess = false;
    /** Arms install POST_NOTIFICATIONS until feed reveal or fallback timeout. */
    private boolean installNotifPermDelayPosted = false;
    private static final long INSTALL_NOTIF_PERM_AFTER_FEED_FALLBACK_MS = 2750L;
    private static final long NOTIF_WEEKLY_PROMPT_INTERVAL_MS = 7L * 24L * 60L * 60L * 1000L;
    @Nullable private Runnable installNotifPermFallbackRunnable;
    /**
     * Ask-on-open: once per resume so mid-session Settings disable still re-prompts on return,
     * without re-firing from feed refreshes in the same foreground period.
     */
    private boolean askOnOpenHandledThisResume = false;
    /** Skips redundant {@code update_settings} for the same flag in one process. */
    private Boolean lastSyncedNotificationFlagInProcess = null;
    /** Request code for install + re-prompt POST_NOTIFICATIONS (ActivityCompat). */
    private static final int REQ_POST_NOTIFICATIONS = 2901;
    /** Pending result of {@link #requestNotificationPermission(boolean)}. */
    private boolean pendingNotifPermViaAdminReprompt = false;
    /**
     * Campaign one-shot: only mark shown_wave / server ack after the OS permission
     * result (or Settings handoff). Never burn the wave before the sheet appears.
     */
    private boolean pendingCampaignRepromptAck = false;
    /**
     * After a campaign soft/shown-only burn, Soft-Allow may still open the OS
     * sheet — keep this so Accepted / Don't allow can be reported without a
     * live pendingCampaignRepromptAck. Cleared on OS result or soft Not now.
     */
    private boolean campaignSoftAwaitingOsOutcome = false;
    /** Avoid stacking multiple soft notification enable dialogs. */
    private boolean notificationSettingsDialogShowing = false;
    /**
     * After the user taps Allow (or Open settings) on the soft notification dialog,
     * suppress ask-on-open re-shows across the permission / Settings pause→resume
     * cycle so ALLOW cannot loop on the same open. Cleared on real Home stop
     * (not when leaving for the system permission UI / app notification Settings).
     * Not set for Not now — that may ask again on the next resume per config.
     */
    private boolean notificationSoftAllowSettledThisOpen = false;
    /** True while we expect pause/stop from POST_NOTIFICATIONS or Open settings. */
    private boolean expectNotifSettingsOrPermReturn = false;
    /**
     * Set in {@link #handlePostNotificationsPermissionResult} before {@link #onResume} so
     * pause→resume from the OS sheet does not clear ask-on-open or re-prompt.
     */
    private boolean postNotifPermissionHandledThisResume = false;
    /** One-shot feed retry after first-install grant when page-0 was stuck on shimmer. */
    private boolean feedRetryAfterNotifGrantScheduled = false;
    @Nullable private GreetingFeedCoordinator greetingFeedCoordinator;
    /** Greeting slot refresh must use List origin — CF GET can HIT a prior-slot twin. */
    private volatile boolean greetingQuietOriginPage0;
    private int edgeEngagementHydrateGen;
    private static final java.util.concurrent.ExecutorService EDGE_ENGAGEMENT_HYDRATE_EXEC =
            java.util.concurrent.Executors.newSingleThreadExecutor(
                    r -> {
                        Thread t = new Thread(r, "EdgeEngagementHydrate");
                        t.setPriority(Thread.NORM_PRIORITY - 2);
                        return t;
                    });
    private int adSeatRefreshPage = -1;
    private int adSeatRefreshReqPos = -1;


    @RequiresApi(api = Build.VERSION_CODES.O)
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Intent launchIntent = getIntent();
        if (MyFirebaseMessagingService.isPushNotificationTapIntent(launchIntent)) {
            try {
                MyFirebaseMessagingService.dismissOpenedPush(this, launchIntent);
            } catch (Exception ignored) {
            }
        }
        getWindow().clearFlags(WindowManager.LayoutParams.FLAG_SECURE);
        this.setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT);

        setContentView(R.layout.activity_home_page);
        getWindow().getDecorView().post(
                () ->
                        MobileAds.initialize(
                                HomePage.this, initializationStatus -> {}));
        if (BuildConfig.DEBUG) {
            MobileAds.setRequestConfiguration(
                    new RequestConfiguration.Builder()
                            .setTestDeviceIds(
                                    java.util.Arrays.asList(
                                            "CEB66515B6C9B2ECD92786955DF252CD"))
                            .build());
        }
        allsharedpreference = new Allsharedpreference(HomePage.this);
        Activity=this;
        activity=this;
        context=this;
        trackingEvents=new FCMTrackingEvents(this);
        fab_article = findViewById(R.id.fab_article);
        fab_video = findViewById(R.id.fab_video);
        fab_fullpost = findViewById(R.id.fab_fullpost);
        floatingActionButtonHome = findViewById(R.id.fab);

        selected_local = findViewById(R.id.selected_local);
        un_selected_local = findViewById(R.id.un_selected_local);
        un_selected_my_feed = findViewById(R.id.un_selected_my_feed);
        selected_my_feed = findViewById(R.id.selected_my_feed);
        txtNoData = findViewById(R.id.txtNoData);
        data_finding_value = findViewById(R.id.data_finding_value);

        post_news_scrren = findViewById(R.id.post_news_scrren);
        // Do not wipe RTDB root on every Home create (cold/push stampede). Events
        // still push under child("Events"); the twin call below was already disabled.
        // myRef.removeValue();
        linear_no_comment_page = findViewById(R.id.linear_no_comment_page);

        top_item_layout = findViewById(R.id.top_item_layout);

        my_feed = findViewById(R.id.my_feed);
        my_feed_text = findViewById(R.id.my_feed_text);

        mFlipView = findViewById(R.id.flip_view);
        FcmSyncHelper.scheduleHomeColdStartSync(this, mFlipView);
        local_distic_name = findViewById(R.id.local_distic_name);
        selelcted_local_distic_name = findViewById(R.id.selelcted_local_distic_name);
        /*post_artical_text = findViewById(R.id.post_artical_text);*/
        nodatascreen = findViewById(R.id.nodatascreen);
        home_page_navigation = findViewById(R.id.home_page_navigation);
        if (home_page_navigation != null) {
            home_page_navigation.setVisibility(View.GONE);
        }
        imageVIewShareWhatsapp = findViewById(R.id.imageVIewShareWhatsapp);
        layoutMagazineShareFooter = findViewById(R.id.layoutMagazineShareFooter);
        ivMagazineShareFooter = findViewById(R.id.ivMagazineShareFooter);
        tvMagazineShareFooter = findViewById(R.id.tvMagazineShareFooter);
        if (layoutMagazineShareFooter != null) {
            layoutMagazineShareFooter.setOnClickListener(v -> {
                try {
                    int visibleIdx = getVisiblePostIndex();
                    if (visibleIdx >= 0) {
                        positionx = visibleIdx;
                    }
                    CallShareListener magListener = new CallShareListener();
                    magListener.setShareInterfaceListener(adapter);
                    magListener.triggerEvent();
                    shareCurrentPostViaWhatsAppFooter();
                } catch (Exception magEx) {
                    magEx.printStackTrace();
                }
            });
        }



        commonMethods = new CommonMethods(activity);
        //player = new SimpleExoPlayer.Builder(getApplicationContext()).build();
        AudioManager audio = (AudioManager) getApplicationContext().getSystemService(Context.AUDIO_SERVICE);

        incomment();
        registerHomePredictiveBack();

        //inpostarticales();

        ininointernet();

        StrictMode.ThreadPolicy policy = new StrictMode.ThreadPolicy.Builder().permitAll().build();
        StrictMode.setThreadPolicy(policy);


        bottomNavigationView = findViewById(R.id.nav_view);

        Window window = getWindow();
        window.clearFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS);
        window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
        window.setStatusBarColor(Color.parseColor("#0D1528"));

        //
        /*search_icon = findViewById(R.id.search_icon);*/
        floating_action_button = findViewById(R.id.floating_action_button);
        //new_bottom_nav_view = findViewById(R.id.new_bottom_nav_view);

        // layout with data detailes
        layout_with_data = findViewById(R.id.layout_with_data);
        layout_with_out_data = findViewById(R.id.layout_with_out_data);
        homeFeedReveal = findViewById(R.id.home_feed_reveal);
        homeDailyUpdatesHost = findViewById(R.id.home_daily_updates_host);
        if (homeDailyUpdatesHost != null) {
            homeDailyUpdatesHost.setVisibility(View.GONE);
        }
        homeCalendarHost = findViewById(R.id.home_calendar_host);
        if (homeCalendarHost != null) {
            homeCalendarHost.setVisibility(View.GONE);
        }
        homeAdArticleOverlayHost = findViewById(R.id.home_ad_article_overlay_host);
        if (homeAdArticleOverlayHost != null) {
            homeAdArticleOverlayHost.setVisibility(View.GONE);
            adScreenArticleOverlay =
                    new AdScreenArticleOverlay(HomePage.this, homeAdArticleOverlayHost);
            wireAdScreenArticleOverlayHostCallback();
        }
        try {
            setupLocalFeedChromeThin();
        } catch (Exception ignored) {
        }
        try {
            searchSession.bindContextBar();
        } catch (Exception ignored) {
        }
        try {
            ensurePlayInAppUpdateHelper();
        } catch (Exception ignored) {
        }

        // Play-style skeleton shimmer until first inlist bind.
        showHomeFeedLoadingReveal();
        layout_with_data.setVisibility(View.GONE);

        firebaseMessaging = FirebaseMessaging.getInstance();

        //  Title click Events


        // facebook integration
//        FacebookSdk.setIsDebugEnabled(true);
//        FacebookSdk.addLoggingBehavior(LoggingBehavior.APP_EVENTS);
//        setAutoLogAppEventsEnabled(true);
//        FacebookSdk.setAutoInitEnabled(true);
//        FacebookSdk.fullyInitialize();
//        setAdvertiserIDCollectionEnabled(true);
//        logSentFriendRequestEvent();


        String sessionId = "" + getIntent().getStringExtra("EXTRA_SESSION_ID");
        pushUpdatedID = "" + getIntent().getStringExtra("TITLE");
        SHARE_REDIRECT_ID = "" + getIntent().getStringExtra("SHARE_REDIRECT_ID");
        TITLE_REWARDS = "" + getIntent().getStringExtra("TITLE_REWARDS");
        DATAFROM2G = "" + getIntent().getStringExtra("DATAFROM2G");
        showLog("SHARE_REDIRECT_ID::" + SHARE_REDIRECT_ID);
        if (SHARE_REDIRECT_ID == null || SHARE_REDIRECT_ID.equals("null") || SHARE_REDIRECT_ID.trim().isEmpty()) {
            SHARE_ID = 0;
        } else {
            try {
                SHARE_ID = Long.parseLong(SHARE_REDIRECT_ID.trim());
            } catch (NumberFormatException e) {
                SHARE_ID = 0;
            }
        }
        consumePendingSharePostFromPrefs();
        applyLaunchPushStickyState(getIntent());
        consumePendingPushPostFromPrefs(getIntent());
        absorbPushFeedRouting(getIntent());
        if (getIntent().hasExtra("from")) {
            showLog("isUnreadPostsSelected set to true #7");
            if (getIntent().getStringExtra("from").equalsIgnoreCase("special")) {
                showLog("isUnreadPostsSelected set to true #8");
                explicitSpecialOpen = true;
                setFeedModeFlags(true, false);
            } else {
                setFeedModeFlags(false, false);
            }
        } else {
            setFeedModeFlags(false, false);
        }

        // if rewards gots then redirect to profile page
        if (TITLE_REWARDS != null && TITLE_REWARDS.contains("rewards")) {

            writeButtonClick("User", type_firebase_button, current_time_firebase, draft_id_firebase, device_id_firebase, button_name_profile);

            Intent intent = new Intent(HomePage.this, newProfileDetails.class);
            if (getApplicationContext() != null && getApplicationContext().getPackageName().equals(BuildConfig.APPLICATION_ID)) {
                startActivity(intent);
            }

            finish();
        }
        showLog("ONCREATE CALLED");
        try {
            searchSession.applyFromIntent(getIntent());
        } catch (Exception ignored) {
        }
        setStaticData();
        if (searchSession.consumedColdOpen()) {
            // Search_Stories fetch already started — skip default main-feed inlist.
        } else if (shouldOpenLocalFeedForPush()) {
            showLog("inlist from oncreate local push");
            prepareLocalPushFeedOpen(false);
            inlist(-1);
        } else if (sessionId.equals("0") || sessionId.equals("null")) {
            isFromLocalArticles=false;
            showLog("inlist from oncreate 1");
            inlistWhenShareResolveReady(0, 0);

        } else {

            showHomeFeedLoadingReveal();
            layout_with_data.setVisibility(View.GONE);


            last_post_id = 0;
            skip = 0;
            actual_skip = 0;
            isFromLocalArticles = false;
            try {
                int parsedSession = Integer.parseInt(sessionId.trim());
                category_id = parsedSession;
                showLog("inlist from oncreate 2:" + parsedSession);
                inlist(parsedSession);
            } catch (NumberFormatException e) {
                showLog("EXTRA_SESSION_ID invalid: " + sessionId);
                category_id = 0;
                inlist(0);
            }

            try {

            } catch (AssertionError e) {
                e.printStackTrace();
            }


            un_selected_local.setVisibility(View.VISIBLE);
            un_selected_my_feed.setVisibility(View.GONE);
            selected_local.setVisibility(View.GONE);
            selected_my_feed.setVisibility(View.VISIBLE);


            showHomeFeedLoadingReveal();
            layout_with_data.setVisibility(View.GONE);
            comment_page.setVisibility(View.GONE);


        }

        local_distic_name.setText("" + String.valueOf(SharedPrefsData.getString(HomePage.this, Constants.Selected_Distric_Name1, Constants.PREF_NAME)));
        selelcted_local_distic_name.setText("" + String.valueOf(SharedPrefsData.getString(HomePage.this, Constants.Selected_Distric_Name1, Constants.PREF_NAME)));


        if (local_distic_name.getText().toString().equals("null")) {
            local_distic_name.setVisibility(View.VISIBLE);
            local_distic_name.setText("" + SharedPrefsData.getString(HomePage.this, Constants.Selected_Distric_Name1, Constants.PREF_NAME));
        } else {
            local_distic_name.setVisibility(View.VISIBLE);
            local_distic_name.setText("" + SharedPrefsData.getString(HomePage.this, Constants.Selected_Distric_Name1, Constants.PREF_NAME));
        }


        fab1 = findViewById(R.id.fab1);
        fab2 = findViewById(R.id.fab2);
        fab4 = findViewById(R.id.fab4);


        fab_open = AnimationUtils.loadAnimation(getApplicationContext(), R.anim.fab_open);
        fab_close = AnimationUtils.loadAnimation(getApplicationContext(), R.anim.fab_close);
        fab_forword = AnimationUtils.loadAnimation(getApplicationContext(), R.anim.rotate_forward);
        fab_reverse = AnimationUtils.loadAnimation(getApplicationContext(), R.anim.rotate_backward);


   //     myRef.removeValue();
        fab1.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                // video post
                Intent intent = new Intent(HomePage.this, PostVideo.class);
                intent.putExtra("POST_VIDEO", "1");
                if (getApplicationContext() != null && getApplicationContext().getPackageName().equals(BuildConfig.APPLICATION_ID)) {
                    startActivity(intent);
                }

            }
        });

        fab2.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {


                Intent intent = new Intent(HomePage.this, FullPost.class);
                if (getApplicationContext() != null && getApplicationContext().getPackageName().equals(BuildConfig.APPLICATION_ID)) {
                    startActivity(intent);
                }
            }
        });

        fab4.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(HomePage.this, PostArticles.class);
                intent.putExtra("POST_VIDEO", "0");
                if (getApplicationContext() != null && getApplicationContext().getPackageName().equals(BuildConfig.APPLICATION_ID)) {
                    startActivity(intent);
                }
            }
        });

        LocalBroadcastManager lbm = LocalBroadcastManager.getInstance(getApplicationContext());
        lbm.registerReceiver(COMMENT_PAGE_ACTIVE,
                new IntentFilter("COMMENT_PAGE_ACTIVE"));


        // half imagview click events
        lbm.registerReceiver(COMMENTS_PAGE,
                new IntentFilter("COMMENTS_PAGE"));


        lbm.registerReceiver(LIKE_PAGE,
                new IntentFilter("LIKE_PAGE"));


        lbm.registerReceiver(CURRENT_LOCATION,
                new IntentFilter("CURRENT_LOCATION"));


        lbm.registerReceiver(WRITER_FOLLOW,
                new IntentFilter("WRITER_FOLLOW"));

        lbm.registerReceiver(WRITER_FOLLOWER,
                new IntentFilter("WRITER_FOLLOWER"));

        lbm.registerReceiver(SURVEY_STATUS,
                new IntentFilter("SURVEY_STATUS"));

        lbm.registerReceiver(SURVEY_POLL,
                new IntentFilter("SURVEY_POLL"));

        lbm.registerReceiver(
                TYPOGRAPHY_APPLIED_RECEIVER,
                new IntentFilter(TypographyFeedSyncHelper.ACTION_TYPOGRAPHY_APPLIED));

        lbm.registerReceiver(
                CRICKET_SURFACE_RECEIVER,
                new IntentFilter(SessionAnalyticsTracker.ACTION_CRICKET_STATE_CHANGED));

        IntentFilter filter = new IntentFilter(ConnectivityManager.CONNECTIVITY_ACTION);
        receiver = new NetworkChangeReceiver();
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.registerReceiver(this, receiver, filter,
                    ContextCompat.RECEIVER_NOT_EXPORTED);
        } else {
            registerReceiver(receiver, filter);
        }


        un_selected_local.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                try {
                    OpenPathSplashConfigRefresher.maybeRefreshOnAuxiliaryOpen(HomePage.this);
                } catch (Exception ignored) {
                }

                un_selected_local.setVisibility(View.GONE);
                selected_local.setVisibility(View.VISIBLE);
                un_selected_my_feed.setVisibility(View.VISIBLE);
                selected_my_feed.setVisibility(View.GONE);
                mFlipView.setVisibility(View.VISIBLE);

                showHomeFeedLoadingReveal();
                layout_with_data.setVisibility(View.GONE);
                comment_page.setVisibility(View.GONE);

                beginLocalDistrictFeedOpen(false);
                category_id = -1;
                isFromLocalArticles = true;
                inlist(-1);

                writeButtonClick("User", type_firebase_button, current_time_firebase, draft_id_firebase, device_id_firebase, button_name_local);

            }
        });

        un_selected_my_feed.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                un_selected_local.setVisibility(View.VISIBLE);

                un_selected_my_feed.setVisibility(View.GONE);
                selected_my_feed.setVisibility(View.VISIBLE);
                selected_local.setVisibility(View.GONE);

                showHomeFeedLoadingReveal();
                layout_with_data.setVisibility(View.GONE);
                comment_page.setVisibility(View.GONE);

                setFeedModeFlags(false, false);
                flashNewsModeActive = false;
                localFeedFromDailyUpdates = false;
                listAllArticlesGen++;
                R2MainFeedHelper.cancelInflightFetches();
                R2PushOpenHelper.cancelInflightFetches();
            R2PostHelper.cancelInflightFetches();
                clearMainPublicEdgePage0Satisfied();
                cancelListAllArticlesCall();
                last_post_id = 0;
                skip = 0;
                actual_skip = 0;
                category_id = 0;
                isFromLocalArticles = false;
                inlist(0);

                writeButtonClick("User", type_firebase_button, current_time_firebase, draft_id_firebase, device_id_firebase, button_name_myfeed);

            }
        });


        setStaticData();

        // Lean open: main feed = List/edge page-0 only. Splash_Screen config refresh is
        // deferred to auxiliary tabs (Daily Updates, Special, Local) — see perform*Open hooks.

        // Event_Status seeds process blink; Special glyph stays ic_footer_special
        // (never transparent — that caused label-only Special + misplaced blink).
        specialTabViewedThisSession = !SharedPrefsData.getBool(
                HomePage.this, Constants.Event_Status, Constants.PREF_NAME);

        bottomNavigationView.setOnNavigationItemSelectedListener(mOnNavigationItemSelectedListener);
        bottomNavigationView.setOnNavigationItemReselectedListener(
                mOnNavigationItemReselectedListener);
        // Long-press Daily Updates or Profile footer tab → Origin/CF call log.
        try {
            bottomNavigationView.post(this::wireOriginCallsFooterLongPress);
        } catch (Exception ignored) {
        }
        try {
            applyFooterSlotVisibility();
            applyFooterCenterShare();
            FooterStyleHelper.apply(this, bottomNavigationView);
            FooterStyleHelper.applyFab(this, floatingActionButtonHome);
            FooterStyleHelper.applyMagazineShareChrome(
                    this,
                    home_page_navigation,
                    bottomNavigationView,
                    layoutMagazineShareFooter,
                    ivMagazineShareFooter);
            if (languageModelResponse != null) {
                FooterTabLabels.apply(this, bottomNavigationView, languageModelResponse.getData());
            }
            // Labels may touch the center slot — re-empty spacer under WhatsApp/Share.
            prepareMagazineShareCenterSlot(
                    bottomNavigationView.getMenu().findItem(R.id.navigation_stricker));
            hideShareCenterSlotChrome();
            ensureSpecialMenuIconAlwaysVisible();
            setupSpecialTabBulb();
            scheduleRepositionCenterFabForVisibleTabs(0L);
            if (bottomNavigationView != null) {
                bottomNavigationView.post(this::setupSpecialTabBulb);
            }
        } catch (Exception ignored) {
        }
        try {
            handleFooterTabExtra(getIntent());
        } catch (Exception ignored) {
        }
        // firebase store
        hashMapUser = new HashMap<>();
        draft_id_firebase = SharedPrefsData.getInt(getApplicationContext(), Constants.DraftID, Constants.PREF_NAME);
        language_id_firebase = SharedPrefsData.getInt(getApplicationContext(), Constants.LanguageID, Constants.PREF_NAME);
        device_id_firebase = SharedPrefsData.getString(getApplicationContext(), Constants.DeviceID, Constants.PREF_NAME);





    }
    private boolean isSystemNotificationsEnabledSafe() {
        try {
            return NotificationManagerCompat.from(this).areNotificationsEnabled();
        } catch (Exception e) {
            return true;
        }
    }

    private boolean hasPostNotificationsPermission() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
            return true;
        }
        return checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)
                == PackageManager.PERMISSION_GRANTED;
    }

    private boolean hasEverAskedPostNotifications() {
        if (SharedPrefsData.getBool(
                getApplicationContext(),
                Constants.NOTIFICATION_RUNTIME_EVER_ASKED,
                Constants.PREF_NAME,
                false)) {
            return true;
        }
        return SharedPrefsData.getInt(
                getApplicationContext(),
                Constants.NOTIFICATION_RUNTIME_ASK_VERSION,
                Constants.PREF_NAME) > 0;
    }

    private void markEverAskedPostNotifications() {
        SharedPrefsData.putBool(
                getApplicationContext(),
                Constants.NOTIFICATION_RUNTIME_EVER_ASKED,
                true,
                Constants.PREF_NAME);
        markNotificationRuntimeAskedVersion();
    }

    /** API 33+: runtime + tray; API 32 and below: tray only. */
    private boolean areNotificationsFullyEnabled() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            return hasPostNotificationsPermission() && isSystemNotificationsEnabledSafe();
        }
        return isSystemNotificationsEnabledSafe();
    }

    /** Missing or 0L → eligible (first install); else at least 7 days since last prompt. */
    private boolean isWeeklyNotificationPromptDue() {
        long lastMs = SharedPrefsData.getLong(
                getApplicationContext(),
                Constants.LAST_NOTIF_WEEKLY_PROMPT_MS,
                Constants.PREF_NAME);
        if (lastMs == 0L) {
            return true;
        }
        return System.currentTimeMillis() - lastMs >= NOTIF_WEEKLY_PROMPT_INTERVAL_MS;
    }

    private void markWeeklyNotificationPromptShown() {
        SharedPrefsData.putLong(
                getApplicationContext(),
                Constants.LAST_NOTIF_WEEKLY_PROMPT_MS,
                System.currentTimeMillis(),
                Constants.PREF_NAME);
    }

    private boolean isAdminNotificationRepromptDue() {
        // OS / runtime off is the product meaning of "notifications OFF" (Daily
        // Updates bell). Server notification_flag often stays true after deny —
        // do not require server due alone.
        if (isSystemNotificationsEnabledSafe() && hasPostNotificationsPermission()) {
            return false;
        }
        // Hard gate: one-time sending OFF → never treat as due (ignore sticky
        // notification_reprompt_due prefs from a prior ON window).
        boolean campaignActive = SharedPrefsData.getBool(
                getApplicationContext(),
                Constants.NOTIFICATION_REPROMPT_ENABLED,
                Constants.PREF_NAME,
                false);
        if (!campaignActive) {
            return false;
        }
        int globalWave = SharedPrefsData.getInt(
                getApplicationContext(),
                Constants.NOTIFICATION_REPROMPT_WAVE,
                Constants.PREF_NAME);
        int shownWave = SharedPrefsData.getInt(
                getApplicationContext(),
                Constants.NOTIFICATION_REPROMPT_SHOWN_WAVE,
                Constants.PREF_NAME);
        // Local one-shot: sheet already presented (or user responded) for this
        // wave — never re-ask until admin bumps wave / new ON cycle.
        if (globalWave > 0 && shownWave >= globalWave) {
            return false;
        }
        boolean serverDue = SharedPrefsData.getBool(
                getApplicationContext(),
                Constants.NOTIFICATION_REPROMPT_DUE,
                Constants.PREF_NAME,
                false);
        if (serverDue) {
            return true;
        }
        // Campaign Active (splash/feed) + OS off + not yet shown this wave.
        // Covers drafts whose notification_flag is still true while the tray is OFF.
        return globalWave > 0 && shownWave < globalWave;
    }

    /**
     * When both admin ask modes are OFF, drop sticky local due so resume/feed
     * cannot re-fire from a prior one-time window.
     */
    private void clearStaleNotificationAskPrefsIfModesOff() {
        boolean askOnOpen = isPromptNotificationsOnOpenEnabled();
        boolean campaignActive = SharedPrefsData.getBool(
                getApplicationContext(),
                Constants.NOTIFICATION_REPROMPT_ENABLED,
                Constants.PREF_NAME,
                false);
        if (askOnOpen || campaignActive) {
            return;
        }
        clearNotificationRepromptDueLocal();
    }

    /** Persist that this campaign wave was already shown (survives process death). */
    private void markNotificationRepromptShownLocally() {
        int globalWave = SharedPrefsData.getInt(
                getApplicationContext(),
                Constants.NOTIFICATION_REPROMPT_WAVE,
                Constants.PREF_NAME);
        if (globalWave > 0) {
            SharedPrefsData.putInt(
                    getApplicationContext(),
                    Constants.NOTIFICATION_REPROMPT_SHOWN_WAVE,
                    globalWave,
                    Constants.PREF_NAME);
        }
        clearNotificationRepromptDueLocal();
    }

    /**
     * Home open: (1) admin wave re-prompt when due, (2) continuous ask-on-open when
     * admin flag ON and OS notifications still off, (3) first-install
     * POST_NOTIFICATIONS system sheet once if never requested yet — even when
     * both admin modes are OFF. After that decision, both modes OFF → no
     * Settings / soft re-ask spam. Location soft-ask remains
     * {@link #maybeSoftRequestDraftGpsPermission}.
     */
    private void maybeRequestInstallAndRepromptPermissions() {
        if (isFinishing() || isDestroyed()) return;
        maybeRecoverPrematureRepromptAck();
        clearStaleNotificationAskPrefsIfModesOff();
        // Wave due wins once per process. If already handled (or feed already
        // showed it), fall through so ask-on-open is not permanently blocked
        // while notification_reprompt_due stays true in prefs.
        if (isAdminNotificationRepromptDue() && !notificationRepromptHandledThisProcess) {
            showNotificationAlert(false);
            return;
        }
        if (isPromptNotificationsOnOpenEnabled()) {
            maybePromptNotificationsOnOpen();
            return;
        }
        // Both admin flags OFF → still show the OS sheet once on first install
        // (never asked). After Don't allow / decided, no further auto-ask.
        maybeRequestInstallNotificationPermission();
    }

    /**
     * 3.41.92 burned {@code shown_wave} before the OS sheet appeared. Once per
     * install of this fix, clear local shown so an Active campaign can ask again
     * while notifications are still OFF.
     */
    private void maybeRecoverPrematureRepromptAck() {
        final String migratedKey = "notif_reprompt_ack_after_sheet_v321";
        if (SharedPrefsData.getBool(
                getApplicationContext(), migratedKey, Constants.PREF_NAME, false)) {
            return;
        }
        SharedPrefsData.putBool(
                getApplicationContext(), migratedKey, true, Constants.PREF_NAME);
        if (isSystemNotificationsEnabledSafe() && hasPostNotificationsPermission()) {
            return;
        }
        boolean campaignActive = SharedPrefsData.getBool(
                getApplicationContext(),
                Constants.NOTIFICATION_REPROMPT_ENABLED,
                Constants.PREF_NAME,
                false);
        int globalWave = SharedPrefsData.getInt(
                getApplicationContext(),
                Constants.NOTIFICATION_REPROMPT_WAVE,
                Constants.PREF_NAME);
        if (!campaignActive || globalWave <= 0) {
            return;
        }
        SharedPrefsData.putInt(
                getApplicationContext(),
                Constants.NOTIFICATION_REPROMPT_SHOWN_WAVE,
                0,
                Constants.PREF_NAME);
        SharedPrefsData.putBool(
                getApplicationContext(),
                Constants.NOTIFICATION_REPROMPT_DUE,
                true,
                Constants.PREF_NAME);
    }

    private boolean isPromptNotificationsOnOpenEnabled() {
        return SharedPrefsData.getBool(
                getApplicationContext(),
                Constants.PROMPT_NOTIFICATIONS_ON_OPEN,
                Constants.PREF_NAME,
                false);
    }

    /**
     * Admin continuous flag: once per resume, if system notifications (or
     * POST_NOTIFICATIONS) are off → OS Allow/Don't allow when Android still shows it,
     * else a soft in-app dialog over the feed (never auto-open Settings).
     * Deny/dismiss does not block reading; next open/resume asks again while flag stays ON.
     */
    private void maybePromptNotificationsOnOpen() {
        if (askOnOpenHandledThisResume) {
            return;
        }
        boolean systemOn = isSystemNotificationsEnabledSafe();
        boolean runtimeOk = hasPostNotificationsPermission();
        if (systemOn && runtimeOk) {
            // Already fully on — no prompt; do NOT set process-once so a later Settings
            // disable + resume can still ask while the admin flag stays ON.
            askOnOpenHandledThisResume = true;
            ensureNotificationPrefAlignedWithSystem(false);
            return;
        }
        askOnOpenHandledThisResume = true;
        getWindow().getDecorView().postDelayed(() -> {
            if (isFinishing() || isDestroyed()) return;
            if (!isPromptNotificationsOnOpenEnabled()) return;
            if (isSystemNotificationsEnabledSafe() && hasPostNotificationsPermission()) {
                ensureNotificationPrefAlignedWithSystem(false);
                return;
            }
            // force=true → OS dialog if allowed; else soft in-app dialog (no Settings jump).
            requestNotificationPermission(true);
            logNotificationPermissionAsk("HomePage", "ask_on_open", false);
        }, 450L);
    }

    /**
     * Client weekly prompt (first install = never prompted / 0L timestamp).
     * Waits for first feed card; independent of admin ask-on-open unless a
     * reprompt wave already ran this process.
     */
    private void maybeRequestInstallNotificationPermission() {
        if (installNotificationPermHandledThisProcess || notificationRepromptHandledThisProcess) {
            return;
        }
        if (areNotificationsFullyEnabled()) {
            ensureNotificationPrefAlignedWithSystem(false);
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                markNotificationRuntimeAskedVersion();
            }
            return;
        }
        if (!isWeeklyNotificationPromptDue()) {
            return;
        }
        scheduleInstallNotificationPermissionAfterFeedReveal();
    }

    /** Wait for first article paint (shimmer off) before install sheet; offline/empty uses fallback. */
    private void scheduleInstallNotificationPermissionAfterFeedReveal() {
        if (installNotifPermDelayPosted) {
            return;
        }
        installNotifPermDelayPosted = true;
        final View decor = getWindow().getDecorView();
        if (installNotifPermFallbackRunnable != null) {
            decor.removeCallbacks(installNotifPermFallbackRunnable);
        }
        installNotifPermFallbackRunnable = () -> {
            installNotifPermFallbackRunnable = null;
            presentInstallNotificationPermissionIfEligible();
        };
        decor.postDelayed(installNotifPermFallbackRunnable, INSTALL_NOTIF_PERM_AFTER_FEED_FALLBACK_MS);
    }

    private void cancelInstallNotificationPermissionFallback() {
        if (installNotifPermFallbackRunnable != null) {
            getWindow().getDecorView().removeCallbacks(installNotifPermFallbackRunnable);
            installNotifPermFallbackRunnable = null;
        }
    }

    private void maybeRequestInstallNotificationPermissionAfterFeedReveal() {
        if (!installNotifPermDelayPosted) {
            return;
        }
        if (list == null || list.isEmpty()) {
            return;
        }
        cancelInstallNotificationPermissionFallback();
        presentInstallNotificationPermissionIfEligible();
    }

    private void presentInstallNotificationPermissionIfEligible() {
        if (installNotificationPermHandledThisProcess || notificationRepromptHandledThisProcess) {
            installNotifPermDelayPosted = false;
            cancelInstallNotificationPermissionFallback();
            return;
        }
        if (isFinishing() || isDestroyed()) {
            installNotifPermDelayPosted = false;
            cancelInstallNotificationPermissionFallback();
            return;
        }
        if (!getLifecycle().getCurrentState().isAtLeast(Lifecycle.State.RESUMED)) {
            installNotifPermDelayPosted = false;
            cancelInstallNotificationPermissionFallback();
            return;
        }
        installNotifPermDelayPosted = false;
        cancelInstallNotificationPermissionFallback();
        if (areNotificationsFullyEnabled()) {
            ensureNotificationPrefAlignedWithSystem(false);
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                markNotificationRuntimeAskedVersion();
            }
            installNotificationPermHandledThisProcess = true;
            return;
        }
        if (!isWeeklyNotificationPromptDue()) {
            installNotificationPermHandledThisProcess = true;
            return;
        }
        installNotificationPermHandledThisProcess = true;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                && !hasPostNotificationsPermission()
                && canShowPostNotificationsSystemDialog()) {
            if (!launchPostNotificationsSystemDialog()) {
                installNotificationPermHandledThisProcess = false;
                return;
            }
            logNotificationPermissionAsk("HomePage", "install", false);
            return;
        }
        showWeeklyNotificationSoftPrompt();
        logNotificationPermissionAsk("HomePage", "install", false);
    }

    /**
     * Weekly / pre-13 soft prompt: breaking news copy, Turn on → app notification
     * settings, Not now dismisses. Timestamp is recorded when the dialog is shown.
     */
    private void showWeeklyNotificationSoftPrompt() {
        if (isFinishing() || isDestroyed()) return;
        if (notificationSettingsDialogShowing) return;
        if (areNotificationsFullyEnabled()) return;
        notificationSettingsDialogShowing = true;
        try {
            new AlertDialog.Builder(this)
                    .setTitle(R.string.app_name)
                    .setMessage(
                            "Allow notifications to get breaking news alerts? You can keep reading either way.")
                    .setPositiveButton(
                            "Turn on",
                            (dialog, which) -> {
                                notificationSoftAllowSettledThisOpen = true;
                                askOnOpenHandledThisResume = true;
                                expectNotifSettingsOrPermReturn = true;
                                openAppNotificationSettingsForReprompt();
                            })
                    .setNegativeButton(
                            "Not now",
                            (dialog, which) -> askOnOpenHandledThisResume = true)
                    .setOnDismissListener(d -> notificationSettingsDialogShowing = false)
                    .show();
            markWeeklyNotificationPromptShown();
        } catch (Exception e) {
            notificationSettingsDialogShowing = false;
            showLog("weekly notification dialog failed: " + e.getMessage());
        }
    }

    private void markNotificationRuntimeAskedVersion() {
        SharedPrefsData.putInt(
                getApplicationContext(),
                Constants.NOTIFICATION_RUNTIME_ASK_VERSION,
                BuildConfig.VERSION_CODE,
                Constants.PREF_NAME);
    }

    /**
     * After OS grant: keep pref ON and sync server. Do not force OFF before user is asked.
     */
    private void ensureNotificationPrefAlignedWithSystem(boolean viaAdminReprompt) {
        boolean systemOn = isSystemNotificationsEnabledSafe() && hasPostNotificationsPermission();
        if (!systemOn) {
            return;
        }
        boolean prefOn = SharedPrefsData.getBool(
                getApplicationContext(),
                Constants.NOTIFICATION_ENABLED,
                Constants.PREF_NAME,
                true);
        boolean switchOn = SharedPrefsData.getBool(
                getApplicationContext(),
                Constants.switchNotification,
                Constants.PREF_NAME,
                true);
        boolean repromptDue = SharedPrefsData.getBool(
                getApplicationContext(),
                Constants.NOTIFICATION_REPROMPT_DUE,
                Constants.PREF_NAME,
                false);
        if (prefOn && switchOn && !viaAdminReprompt && !repromptDue) {
            return;
        }
        syncNotificationFlagAfterReprompt(true, viaAdminReprompt);
        SharedPrefsData.putBool(
                getApplicationContext(),
                Constants.NOTIFICATION_ENABLED,
                true,
                Constants.PREF_NAME);
        SharedPrefsData.putBool(
                getApplicationContext(),
                Constants.switchNotification,
                true,
                Constants.PREF_NAME);
    }

    /**
     * Shared install + admin ask path. Always use the first-install Play Store style
     * POST_NOTIFICATIONS system sheet (Allow / Don't allow). Never the custom
     * OPEN SETTINGS / NOT NOW / ALLOW AlertDialog.
     */
    private void requestNotificationPermission(boolean force) {
        requestPostNotificationsPermission(force);
    }

    /** True when Android may still show the POST_NOTIFICATIONS system dialog. */
    private boolean canShowPostNotificationsSystemDialog() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
            return false;
        }
        if (hasPostNotificationsPermission()) {
            return false;
        }
        if (!hasEverAskedPostNotifications()) {
            return true;
        }
        return ActivityCompat.shouldShowRequestPermissionRationale(
                this, Manifest.permission.POST_NOTIFICATIONS);
    }

    private void requestPostNotificationsPermission(final boolean viaAdminReprompt) {
        pendingNotifPermViaAdminReprompt = viaAdminReprompt;

        // First-ever POST_NOTIFICATIONS (fresh install) always allowed — same
        // as location. Admin ask-on-open / one-time are separate re-prompt paths.
        // When both admin modes are OFF and we already asked once, do not
        // requestPermissions or drop into soft/Settings.
        final boolean firstInstallNeverAsked =
                Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                        && !hasPostNotificationsPermission()
                        && !hasEverAskedPostNotifications();
        if (!viaAdminReprompt
                && !isPromptNotificationsOnOpenEnabled()
                && !isAdminNotificationRepromptDue()
                && !pendingCampaignRepromptAck
                && !firstInstallNeverAsked) {
            return;
        }

        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
            // Pre-13: no POST_NOTIFICATIONS system sheet. Never dump to Settings
            // as the "ask" — soft in-app dialog; Settings only on explicit tap.
            if (isSystemNotificationsEnabledSafe()) {
                finishPendingCampaignAckAccepted();
                onNotificationPermissionGrantedFromReprompt(viaAdminReprompt);
            } else {
                // Soft ask presented → burn wave as shown-only (not Don't allow).
                finishPendingCampaignAckShownOnly();
                showSoftNotificationEnableDialog();
            }
            return;
        }

        if (hasPostNotificationsPermission()) {
            if (isSystemNotificationsEnabledSafe()) {
                finishPendingCampaignAckAccepted();
                onNotificationPermissionGrantedFromReprompt(viaAdminReprompt);
            } else {
                // Tray master off with runtime granted: soft dialog; Settings only
                // if the user taps Allow / Open settings.
                finishPendingCampaignAckShownOnly();
                showSoftNotificationEnableDialog();
            }
            return;
        }

        // Permanent deny: OS will not show Allow/Don't allow again. Soft dialog
        // over the feed — never auto-open the system Allow notifications page.
        // Burn wave as shown-only; Don't allow is only OS POST_NOTIFICATIONS deny.
        if (hasEverAskedPostNotifications()
                && !ActivityCompat.shouldShowRequestPermissionRationale(
                        this, Manifest.permission.POST_NOTIFICATIONS)) {
            markNotificationRuntimeAskedVersion();
            finishPendingCampaignAckShownOnly();
            showSoftNotificationEnableDialog();
            return;
        }

        // Play Store / first-install system sheet (Allow / Don't allow).
        if (!launchPostNotificationsSystemDialog()) {
            installNotificationPermHandledThisProcess = false;
        }
    }

    /**
     * @return true when {@link ActivityCompat#requestPermissions} was submitted.
     */
    private boolean launchPostNotificationsSystemDialog() {
        if (!getLifecycle().getCurrentState().isAtLeast(Lifecycle.State.RESUMED)) {
            return false;
        }
        expectNotifSettingsOrPermReturn = true;
        try {
            ActivityCompat.requestPermissions(
                    this,
                    new String[]{Manifest.permission.POST_NOTIFICATIONS},
                    REQ_POST_NOTIFICATIONS);
            // Only mark asked after request was submitted — avoids skipping retry
            // when the sheet never appeared (paused activity or request failure).
            markEverAskedPostNotifications();
            markWeeklyNotificationPromptShown();
            // One-time: sheet was presented → local never-again for this wave
            // even if the process dies before the user responds.
            markCampaignShownOnSheetPresented();
            return true;
        } catch (Exception e) {
            showLog("request POST_NOTIFICATIONS failed: " + e.getMessage());
            expectNotifSettingsOrPermReturn = false;
            installNotificationPermHandledThisProcess = false;
            // Do not burn campaign wave — leave pending so next open can retry.
            return false;
        }
    }

    /**
     * One-time sending: once the OS sheet (or soft ask) is presented, burn local
     * shown_wave immediately so reopen never re-asks until a new ON/wave cycle.
     * Server ack with converted / Don't allow waits for
     * {@link #finishPendingCampaignAckOutcome} or shown-only burn.
     */
    private void markCampaignShownOnSheetPresented() {
        if (!pendingCampaignRepromptAck) {
            return;
        }
        markNotificationRepromptShownLocally();
    }

    private void handlePostNotificationsPermissionResult(boolean granted) {
        final boolean viaAdmin = pendingNotifPermViaAdminReprompt;
        pendingNotifPermViaAdminReprompt = false;
        expectNotifSettingsOrPermReturn = false;
        // Permission UI always causes pause/resume — keep ask-on-open settled so
        // we cannot immediately reappear after Allow/Deny.
        postNotifPermissionHandledThisResume = true;
        askOnOpenHandledThisResume = true;
        // Source-only Don't allow / Accepted: OS POST_NOTIFICATIONS result only.
        if (granted) {
            finishPendingCampaignAckAccepted();
            notificationSoftAllowSettledThisOpen = false;
            onNotificationPermissionGrantedFromReprompt(viaAdmin);
            maybeRetryFeedLoadAfterNotificationPermission();
            return;
        }
        finishPendingCampaignAckDontAllow();
        // Sync before pref write so enabled != stored pref still reaches the server.
        syncNotificationFlagAfterReprompt(false, false);
        SharedPrefsData.putBool(
                getApplicationContext(),
                Constants.NOTIFICATION_ENABLED,
                false,
                Constants.PREF_NAME);
        // Soft-Allow → OS Don't allow: stay dismissed for this open (no soft loop).
        // Next real background→resume may ask again while admin ask-on-open is ON.
        notificationSoftAllowSettledThisOpen = true;
        maybeRetryFeedLoadAfterNotificationPermission();
    }

    /** One-time: user Allowed (or already fully ON). */
    private void finishPendingCampaignAckAccepted() {
        finishPendingCampaignAckOutcome(/*accepted*/ true, /*dontAllow*/ false);
    }

    /** One-time: user tapped Don't allow on the OS POST_NOTIFICATIONS sheet. */
    private void finishPendingCampaignAckDontAllow() {
        finishPendingCampaignAckOutcome(/*accepted*/ false, /*dontAllow*/ true);
    }

    /**
     * Soft / permanent-deny / pre-13: burn the wave so we do not re-ask, but do
     * not count as Accepted or Don't allow (no OS Allow/Don't allow answer).
     */
    private void finishPendingCampaignAckShownOnly() {
        if (!pendingCampaignRepromptAck) {
            return;
        }
        pendingCampaignRepromptAck = false;
        // Soft Allow may still present the OS sheet — keep outcome reporting armed.
        campaignSoftAwaitingOsOutcome = true;
        markNotificationRepromptShownLocally();
        ackNotificationReprompt(
                false,
                false,
                false,
                "HomePage",
                "campaign",
                /*reportOutcome*/ false,
                /*dontAllow*/ false);
    }

    /**
     * Persist campaign outcome after OS Allow / Don't allow.
     * Soft-Allow may have already burned the wave as shown-only; still report
     * Accepted / Don't allow when the OS sheet returns for that campaign.
     */
    private void finishPendingCampaignAckOutcome(boolean accepted, boolean dontAllow) {
        final boolean report =
                pendingCampaignRepromptAck || campaignSoftAwaitingOsOutcome;
        pendingCampaignRepromptAck = false;
        campaignSoftAwaitingOsOutcome = false;
        if (!report) {
            // Ask-on-open / install OS deny — do not write one-time hub outcomes.
            return;
        }
        markNotificationRepromptShownLocally();
        ackNotificationReprompt(
                accepted,
                false,
                accepted,
                "HomePage",
                "campaign",
                /*reportOutcome*/ true,
                dontAllow);
    }

    /**
     * Soft in-app prompt when Android will not show Allow / Don't allow again
     * (permanent deny, pre-13, or tray toggled off while runtime is still granted).
     * Primary Allow retries the OS dialog when possible; Open settings is optional.
     * Never auto-starts Settings — only if the user taps that button.
     */
    private void showSoftNotificationEnableDialog() {
        if (isFinishing() || isDestroyed()) return;
        if (notificationSettingsDialogShowing) return;
        if (notificationSoftAllowSettledThisOpen) return;
        if (isSystemNotificationsEnabledSafe() && hasPostNotificationsPermission()) {
            ensureNotificationPrefAlignedWithSystem(pendingNotifPermViaAdminReprompt);
            return;
        }
        notificationSettingsDialogShowing = true;
        if (pendingCampaignRepromptAck) {
            markWeeklyNotificationPromptShown();
        }
        final boolean needSettingsForTray =
                hasPostNotificationsPermission() && !isSystemNotificationsEnabledSafe();
        try {
            AlertDialog.Builder builder = new AlertDialog.Builder(this)
                    .setTitle(R.string.app_name)
                    .setMessage(
                            needSettingsForTray
                                    ? "Notifications are turned off in system settings. Enable them to get breaking news alerts — or keep reading."
                                    : "Allow notifications to get breaking news alerts? You can keep reading either way.")
                    .setPositiveButton(
                            "Allow",
                            (dialog, which) -> {
                                // Advance state for this open so pause→resume from the
                                // OS dialog / Settings cannot re-show this soft prompt.
                                notificationSoftAllowSettledThisOpen = true;
                                askOnOpenHandledThisResume = true;
                                if (needSettingsForTray) {
                                    expectNotifSettingsOrPermReturn = true;
                                    campaignSoftAwaitingOsOutcome = false;
                                    openAppNotificationSettingsForReprompt();
                                    return;
                                }
                                if (canShowPostNotificationsSystemDialog()) {
                                    expectNotifSettingsOrPermReturn = true;
                                    pendingNotifPermViaAdminReprompt = true;
                                    // Keep campaignSoftAwaitingOsOutcome if set by
                                    // shown-only burn so OS Deny/Allow is counted.
                                    launchPostNotificationsSystemDialog();
                                    return;
                                }
                                // OS will not show POST_NOTIFICATIONS again — open
                                // Settings once from this user tap (not a loop).
                                campaignSoftAwaitingOsOutcome = false;
                                expectNotifSettingsOrPermReturn = true;
                                openAppNotificationSettingsForReprompt();
                            })
                    .setNeutralButton(
                            "Open settings",
                            (dialog, which) -> {
                                notificationSoftAllowSettledThisOpen = true;
                                askOnOpenHandledThisResume = true;
                                // Leaving for Settings — not an OS Don't allow.
                                campaignSoftAwaitingOsOutcome = false;
                                expectNotifSettingsOrPermReturn = true;
                                openAppNotificationSettingsForReprompt();
                            })
                    .setNegativeButton(
                            "Not now",
                            (dialog, which) -> {
                                // Dismiss until next open/resume — do not settle Allow.
                                // Shown-only burn already sent; no Don't allow.
                                campaignSoftAwaitingOsOutcome = false;
                                askOnOpenHandledThisResume = true;
                            })
                    .setOnDismissListener(d -> notificationSettingsDialogShowing = false);
            builder.show();
        } catch (Exception e) {
            // Do NOT auto-open Settings on dialog failure — leave user on the feed.
            notificationSettingsDialogShowing = false;
            showLog("soft notification dialog failed: " + e.getMessage());
        }
    }

    /** Only called after an explicit user tap on Open settings / Allow→Settings. */
    private void openAppNotificationSettingsForReprompt() {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                Intent intent = new Intent(android.provider.Settings.ACTION_APP_NOTIFICATION_SETTINGS);
                intent.putExtra(android.provider.Settings.EXTRA_APP_PACKAGE, getPackageName());
                startActivity(intent);
            } else {
                Intent intent = new Intent(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
                intent.setData(Uri.parse("package:" + getPackageName()));
                startActivity(intent);
            }
        } catch (Exception ignored) {
        }
    }

    public void showNotificationAlert(boolean showPopup){
        boolean due = isAdminNotificationRepromptDue();
        // showPopup is campaign-only from feed (legacy daily prompt removed server-side).
        // Ignore feed showPopup when this wave was already shown locally, or when
        // one-time sending is OFF.
        boolean campaignActive = SharedPrefsData.getBool(
                getApplicationContext(),
                Constants.NOTIFICATION_REPROMPT_ENABLED,
                Constants.PREF_NAME,
                false);
        int globalWave = SharedPrefsData.getInt(
                getApplicationContext(),
                Constants.NOTIFICATION_REPROMPT_WAVE,
                Constants.PREF_NAME);
        int shownWave = SharedPrefsData.getInt(
                getApplicationContext(),
                Constants.NOTIFICATION_REPROMPT_SHOWN_WAVE,
                Constants.PREF_NAME);
        boolean alreadyShownThisWave = globalWave > 0 && shownWave >= globalWave;
        boolean shouldConsider =
                due || (campaignActive && showPopup && !alreadyShownThisWave);
        if (!shouldConsider) {
            return;
        }
        // Once per process — do not re-ask on every feed refresh.
        if (notificationRepromptHandledThisProcess) {
            return;
        }

        boolean systemOn = isSystemNotificationsEnabledSafe();
        boolean prefOn = SharedPrefsData.getBool(
                getApplicationContext(),
                Constants.NOTIFICATION_ENABLED,
                Constants.PREF_NAME,
                true);
        boolean fullyOn = systemOn && prefOn && hasPostNotificationsPermission();
        // Feed campaign alert must ack even if local due pref was already cleared.
        final boolean isAdminDue =
                due || (campaignActive && showPopup && !alreadyShownThisWave);

        // Fully enabled: clear due without dialog (only once for this wave).
        if (fullyOn) {
            notificationRepromptHandledThisProcess = true;
            installNotificationPermHandledThisProcess = true;
            markNotificationRuntimeAskedVersion();
            if (isAdminDue) {
                markNotificationRepromptShownLocally();
                ackNotificationReprompt(false, true, true, "HomePage", "campaign");
            }
            ensureNotificationPrefAlignedWithSystem(isAdminDue);
            return;
        }

        if (!isWeeklyNotificationPromptDue()) {
            return;
        }

        notificationRepromptHandledThisProcess = true;
        installNotificationPermHandledThisProcess = true;
        // pending until sheet presented / soft dialog / result — then
        // markCampaignShownOnSheetPresented or finishPendingCampaignAck*.
        pendingCampaignRepromptAck = isAdminDue;

        // Keep draft flag aligned with OS OFF so server due matches next splash.
        if (!isSystemNotificationsEnabledSafe() || !hasPostNotificationsPermission()) {
            syncNotificationFlagAfterReprompt(false, false);
            SharedPrefsData.putBool(
                    getApplicationContext(),
                    Constants.NOTIFICATION_ENABLED,
                    false,
                    Constants.PREF_NAME);
        }

        // Admin force: install-style OS dialog when Android can show it; else
        // soft in-app dialog (never auto-open Settings as the ask).
        requestNotificationPermission(true);
    }

    private void clearNotificationRepromptDueLocal() {
        SharedPrefsData.putBool(
                getApplicationContext(),
                Constants.NOTIFICATION_REPROMPT_DUE,
                false,
                Constants.PREF_NAME);
    }

    /**
     * Cold start: permission dialog can leave page-0 in flight or dropped — reload if still empty.
     * Runs after Allow and Don't allow.
     */
    private void maybeRetryFeedLoadAfterNotificationPermission() {
        if (feedRetryAfterNotifGrantScheduled) {
            return;
        }
        feedRetryAfterNotifGrantScheduled = true;
        getWindow().getDecorView().post(() -> maybeRetryFeedLoadAfterNotificationPermissionDeferred(0));
    }

    private void maybeRetryFeedLoadAfterNotificationPermissionDeferred(final int attempt) {
        if (isFinishing() || isDestroyed()) {
            return;
        }
        if (searchSession.isActive()) {
            return;
        }
        if (list != null && !list.isEmpty()) {
            hideHomeFeedLoadingReveal(true);
            if (layout_with_data != null) {
                layout_with_data.setVisibility(View.VISIBLE);
            }
            if (mFlipView != null) {
                mFlipView.setVisibility(View.VISIBLE);
            }
            return;
        }
        boolean networkInflight = false;
        try {
            networkInflight =
                    isListAllArticlesCallInflight()
                            || R2MainFeedHelper.isFetchInFlight(
                                    getApplicationContext(), 0, isSpecialFeedMode(), category_id)
                            || PublicEdgeFeedHelper.isPublicFeedGetInFlight(
                                    getApplicationContext(),
                                    category_id,
                                    0,
                                    Math.max(resolvePushPostIdForFeed(), SHARE_ID),
                                    isSpecialFeedMode(),
                                    flashNewsModeActive);
        } catch (Exception ignored) {
        }
        if (networkInflight && attempt < 4) {
            getWindow()
                    .getDecorView()
                    .postDelayed(
                            () -> maybeRetryFeedLoadAfterNotificationPermissionDeferred(attempt + 1),
                            350L);
            return;
        }
        if (networkInflight) {
            return;
        }
        try {
            showLog("feed retry after POST_NOTIFICATIONS grant cat=" + category_id);
            inlist(category_id);
        } catch (Exception e) {
            showLog("feed retry after notif grant failed: " + e.getMessage());
        }
    }

    private void onNotificationPermissionGrantedFromReprompt(boolean viaAdminReprompt) {
        // Sync before pref write so grant/deny always POST when local pref was OFF.
        syncNotificationFlagAfterReprompt(true, viaAdminReprompt);
        SharedPrefsData.putBool(
                getApplicationContext(),
                Constants.NOTIFICATION_ENABLED,
                true,
                Constants.PREF_NAME);
        SharedPrefsData.putBool(
                getApplicationContext(),
                Constants.switchNotification,
                true,
                Constants.PREF_NAME);
    }

    private void ackNotificationReprompt(
            boolean converted,
            boolean alreadyEnabled,
            boolean notificationFlagOn,
            String screen,
            String reason) {
        ackNotificationReprompt(
                converted,
                alreadyEnabled,
                notificationFlagOn,
                screen,
                reason,
                /*reportOutcome*/ false,
                /*dontAllow*/ false);
    }

    /**
     * @param reportOutcome when true, send accepted/denied for hub Accepted /
     *     Don't allow counts (OS sheet only). Shown-only burns omit outcomes.
     */
    private void ackNotificationReprompt(
            boolean converted,
            boolean alreadyEnabled,
            boolean notificationFlagOn,
            String screen,
            String reason,
            boolean reportOutcome,
            boolean dontAllow) {
        try {
            int draftId = SharedPrefsData.getInt(
                    getApplicationContext(), Constants.DraftID, Constants.PREF_NAME);
            if (draftId <= 0) return;
            LanguageSelectionRequest requestModel = new LanguageSelectionRequest();
            requestModel.setDraftId(draftId);
            requestModel.setConverted(converted);
            requestModel.setAlreadyEnabled(alreadyEnabled);
            // One-time send outcome (source-only): OS Allow → accepted; OS Don't
            // allow → denied. Soft/shown-only burns leave both unset.
            if (reportOutcome && !alreadyEnabled) {
                requestModel.setAccepted(converted && !dontAllow);
                requestModel.setDenied(dontAllow);
            }
            if (notificationFlagOn || converted) {
                requestModel.setNotificationFlag(true);
            } else if (dontAllow || (!converted && !alreadyEnabled && reportOutcome)) {
                requestModel.setNotificationFlag(false);
            }
            if (screen != null && !screen.isEmpty()) {
                requestModel.setScreen(screen);
            }
            if (reason != null && !reason.isEmpty()) {
                requestModel.setReason(reason);
            }
            int wave = SharedPrefsData.getInt(
                    getApplicationContext(),
                    Constants.NOTIFICATION_REPROMPT_WAVE,
                    Constants.PREF_NAME);
            if (wave > 0) {
                requestModel.setWave(wave);
            }
            String jsonString = new Gson().toJson(requestModel);
            String encrpt_data = encrypt(jsonString);
            EncritonRequestData body = new EncritonRequestData();
            body.setData(encrpt_data);
            JsonObject payload = new Gson().toJsonTree(body).getAsJsonObject();
            APIService apiService = RestApiClient.getClient().create(APIService.class);
            apiService.ack_notification_reprompt("v3", payload).enqueue(new Callback<EncreptionRequest>() {
                @Override
                public void onResponse(Call<EncreptionRequest> call, Response<EncreptionRequest> response) {
                }

                @Override
                public void onFailure(Call<EncreptionRequest> call, Throwable t) {
                }
            });
        } catch (Exception e) {
            showLog("ack reprompt failed: " + e.getMessage());
        }
    }

    /** Best-effort analytics for non-campaign permission prompts (hub by-screen stats). */
    private void logNotificationPermissionAsk(String screen, String reason, boolean converted) {
        try {
            int draftId = SharedPrefsData.getInt(
                    getApplicationContext(), Constants.DraftID, Constants.PREF_NAME);
            if (draftId <= 0) return;
            LanguageSelectionRequest requestModel = new LanguageSelectionRequest();
            requestModel.setDraftId(draftId);
            requestModel.setScreen(screen != null ? screen : "HomePage");
            requestModel.setReason(reason != null ? reason : "other");
            requestModel.setConverted(converted);
            int wave = SharedPrefsData.getInt(
                    getApplicationContext(),
                    Constants.NOTIFICATION_REPROMPT_WAVE,
                    Constants.PREF_NAME);
            if (wave > 0) {
                requestModel.setWave(wave);
            }
            String jsonString = new Gson().toJson(requestModel);
            String encrpt_data = encrypt(jsonString);
            EncritonRequestData body = new EncritonRequestData();
            body.setData(encrpt_data);
            JsonObject payload = new Gson().toJsonTree(body).getAsJsonObject();
            APIService apiService = RestApiClient.getClient().create(APIService.class);
            apiService.log_notification_permission_ask("v3", payload).enqueue(new Callback<EncreptionRequest>() {
                @Override
                public void onResponse(Call<EncreptionRequest> call, Response<EncreptionRequest> response) {
                }

                @Override
                public void onFailure(Call<EncreptionRequest> call, Throwable t) {
                }
            });
        } catch (Exception e) {
            showLog("log notif ask failed: " + e.getMessage());
        }
    }

    private void syncNotificationFlagAfterReprompt(boolean enabled, boolean viaReprompt) {
        try {
            boolean prefOn = SharedPrefsData.getBool(
                    getApplicationContext(),
                    Constants.NOTIFICATION_ENABLED,
                    Constants.PREF_NAME,
                    true);
            boolean repromptDue = SharedPrefsData.getBool(
                    getApplicationContext(),
                    Constants.NOTIFICATION_REPROMPT_DUE,
                    Constants.PREF_NAME,
                    false);
            if (!viaReprompt && !repromptDue) {
                if (enabled == prefOn) {
                    return;
                }
                if (lastSyncedNotificationFlagInProcess != null
                        && lastSyncedNotificationFlagInProcess == enabled) {
                    return;
                }
            }
            LanguageSelectionRequest requestModel = new LanguageSelectionRequest();
            requestModel.setDraftId(
                    SharedPrefsData.getInt(
                            getApplicationContext(), Constants.DraftID, Constants.PREF_NAME));
            requestModel.setProperty("notification_flag");
            requestModel.setValue(enabled);
            if (viaReprompt) {
                requestModel.setViaReprompt(true);
            }
            String jsonString = new Gson().toJson(requestModel);
            String encrpt_data = encrypt(jsonString);
            EncritonRequestData body = new EncritonRequestData();
            body.setData(encrpt_data);
            JsonObject payload = new Gson().toJsonTree(body).getAsJsonObject();
            APIService apiService = RestApiClient.getClient().create(APIService.class);
            lastSyncedNotificationFlagInProcess = enabled;
            apiService.update_settings("v3", payload).enqueue(new Callback<EncreptionRequest>() {
                @Override
                public void onResponse(Call<EncreptionRequest> call, Response<EncreptionRequest> response) {
                }

                @Override
                public void onFailure(Call<EncreptionRequest> call, Throwable t) {
                }
            });
        } catch (Exception e) {
            showLog("update notif after reprompt failed: " + e.getMessage());
        }
    }
    private void sendNotification(String title) {
        RemoteViews collapsedView = new RemoteViews(context.getPackageName(), R.layout.download_video_notification);
        final Uri uri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION);
        String GROUP_KEY_WORK_EMAIL = "com.anyNews.anynews.Services.WORK_EMAIL";
        try {
            Intent resultIntent = new Intent(Intent.ACTION_SEND);
            resultIntent.setAction(Intent.ACTION_SEND);
            resultIntent.setType("video/*");
            resultIntent.setPackage("com.whatsapp");;
            File file = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOCUMENTS), title);
            file.setReadable(true, true);
            Uri uriForFile = FileProvider.getUriForFile(context, context.getPackageName() + ".provider", file);
            showLog("file uri:"+uriForFile.getPath());
            resultIntent.putExtra(Intent.EXTRA_STREAM, uriForFile);
            List<ResolveInfo> resInfoList = context.getPackageManager().queryIntentActivities(Intent.createChooser(resultIntent, title), PackageManager.MATCH_DEFAULT_ONLY);
            for (ResolveInfo resolveInfo : resInfoList) {
                String packageName = resolveInfo.activityInfo.packageName;
                context.grantUriPermission(packageName, uriForFile, Intent.FLAG_GRANT_WRITE_URI_PERMISSION | Intent.FLAG_GRANT_READ_URI_PERMISSION);
            }
            resultIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            showLog("FLAG_GRANT_READ_URI_PERMISSION:");
            context.startActivity(Intent.createChooser(resultIntent, "Share Link"));
            PendingIntent pendingIntent;
            if (Build.VERSION.SDK_INT >= 31) {
                pendingIntent = PendingIntent.getActivity(
                        getApplicationContext(),
                        10,
                        resultIntent,
                        PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT // setting the mutability flag
                );
            } else {
                pendingIntent = PendingIntent.getActivity(context,
                        Integer.parseInt("10"), resultIntent, PendingIntent.FLAG_UPDATE_CURRENT);

            }
            try {

                NotificationCompat.Builder builder = new NotificationCompat.Builder(getApplicationContext(), Constants.Channel_ID)
                        // use xxxhdpi
                        .setSmallIcon(R.drawable.ic_arman_notificatio)
                        .setCustomContentView(collapsedView)
                        .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
                        .setVibrate(new long[]{1000, 1000, 1000, 1000})
                        .setSound(uri)
                        .setShowWhen(true)
                        .setGroup(GROUP_KEY_WORK_EMAIL)
                        .setGroupSummary(false)
                        .setStyle(new NotificationCompat.DecoratedCustomViewStyle())
                        .setContentIntent(pendingIntent)
                        .setAutoCancel(true);

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                    builder.setSmallIcon(R.drawable.ic_arman_notificatio);
                    builder.setColor(context.getResources().getColor(R.color.colorPrimary));
                } else {
                    builder.setSmallIcon(R.drawable.ic_arman_notificatio);
                }
                NotificationManagerCompat notificationManager = NotificationManagerCompat.from(getApplicationContext());

                int m = (int) ((new Date().getTime() / 1000L) % Integer.MAX_VALUE);
                //notificationManager.notify(random.nextInt(), builder.build());
                notificationManager.notify(m, builder.build());
            } catch (Exception e) {
                Log.v("NotificationData", String.valueOf(e.getMessage()));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /** Flip-safe: skip AdMob bind work while FlipView is mid-gesture / settle grace. */
    public boolean shouldDeferAdWork() {
        try {
            return FlipAdWorkGate.shouldDeferAdWork();
        } catch (Exception e) {
            return false;
        }
    }

    /** Stable reqPos key for native pool ↔ feed ad row matching. */
    private int resolveFeedAdSeatReqPosition(int listIndex, @Nullable ModelClass.Datum seat) {
        if (FeedAdConfig.isFixedAdPosition(listIndex)) {
            return FeedAdConfig.seatReqPositionForListIndex(listIndex);
        }
        if (seat != null) {
            Integer req = seat.getAd_req_position();
            if (req != null && req > 0) {
                return req;
            }
            int next = seat.getNext_ad_req_position();
            if (next > 0) {
                return next;
            }
        }
        return Math.max(1, listIndex + 1);
    }

    private void ensureAdSeatReqPositionOnDatum(int listIndex, @Nullable ModelClass.Datum seat) {
        if (seat == null) {
            return;
        }
        try {
            if (FeedAdConfig.isFixedAdPosition(listIndex)) {
                int expected = FeedAdConfig.seatReqPositionForListIndex(listIndex);
                Integer req = seat.getAd_req_position();
                if (req == null || req != expected) {
                    seat.setAd_req_position(expected);
                }
                int nextExpected = FeedAdConfig.nextSeatReqPositionForListIndex(listIndex);
                if (seat.getNext_ad_req_position() != nextExpected) {
                    seat.setNext_ad_req_position(nextExpected);
                }
                return;
            }
            Integer req = seat.getAd_req_position();
            if (req != null && req > 0) {
                return;
            }
            seat.setAd_req_position(resolveFeedAdSeatReqPosition(listIndex, seat));
        } catch (Exception ignored) {
        }
    }

    private void loadAds(String ad_code, Integer ad_req_position, String ad_type) {
        loadAds(ad_code, ad_req_position, ad_type, false, false);
    }

    private void loadAds(String ad_code, Integer ad_req_position, String ad_type,
                         boolean replaceExisting) {
        loadAds(ad_code, ad_req_position, ad_type, replaceExisting, false);
    }

    /**
     * @param replaceExisting when true (stay-on-seat refresh), force a new AdLoader
     *                        even if this reqPos already has a creative; on fail keep
     *                        the previous fill. Always respects the one-in-flight cap.
     * @param prefetchLookahead when true (2-ahead seat warm), never defer for flip settle.
     */
    private void loadAds(String ad_code, Integer ad_req_position, String ad_type,
                         boolean replaceExisting, boolean prefetchLookahead) {
        loadAds(ad_code, ad_req_position, ad_type, replaceExisting, prefetchLookahead, -1);
    }

    /**
     * @param prefetchSeatIndex Flip list index when {@code prefetchLookahead}; used for HUD only.
     */
    private void loadAds(String ad_code, Integer ad_req_position, String ad_type,
                         boolean replaceExisting, boolean prefetchLookahead,
                         int prefetchSeatIndex) {
        if (isSpecialFeedActive()) {
            flipAdLog("loadAds skip special feed active");
            return;
        }
        if (!prefetchLookahead && shouldDeferAdWork()) {
            if (ad_req_position != null) {
                synchronized (feedNativeSeatLoadDeferred) {
                    if (feedNativeSeatLoadDeferred.contains(ad_req_position)) {
                        flipAdLog("loadAds skip duplicate defer pos=" + ad_req_position);
                        return;
                    }
                    feedNativeSeatLoadDeferred.add(ad_req_position);
                }
            }
            long wait = Math.max(80L, FlipAdWorkGate.millisUntilAdWorkSafe() + 40L);
            flipAdLog("loadAds deferred (flip settle) reqPos=" + ad_req_position
                    + " retryInMs=" + wait);
            final String deferAdCode = ad_code;
            final Integer deferReqPos = ad_req_position;
            final String deferAdType = ad_type;
            final boolean deferReplace = replaceExisting;
            new Handler(Looper.getMainLooper()).postDelayed(
                    () -> {
                        if (deferReqPos != null) {
                            synchronized (feedNativeSeatLoadDeferred) {
                                feedNativeSeatLoadDeferred.remove(deferReqPos);
                            }
                        }
                        loadAds(deferAdCode, deferReqPos, deferAdType, deferReplace, false);
                    },
                    wait);
            return;
        }
        if (ad_req_position == null) {
            flipAdLog("loadAds skip null reqPos");
            return;
        }
        if (!tryAcquireFeedNativeSeatRequestInFlight(ad_req_position)) {
            flipAdLog("loadAds skip AdLoader in flight pos=" + ad_req_position);
            if (prefetchLookahead) {
                clearFeedNativePrefetchArm(ad_req_position);
            }
            return;
        }
        if (ad_type == null) {
            ad_type = "google";
        }
        if (ad_type.equalsIgnoreCase("google")) {
            ad_code = FeedAdConfig.resolveLoadUnitId(this, ad_code);
        }
        showLog("loadAds start type=" + ad_type + " reqPos=" + ad_req_position
                + " unit=" + ad_code + " replace=" + replaceExisting);
        if (ad_type.equalsIgnoreCase("google")) {
            if (!replaceExisting && isFeedNativeSeatLoaded(ad_req_position)) {
                flipAdLog("loadAds skip creative already loaded pos=" + ad_req_position
                        + " → rebind");
                clearFeedNativePrefetchArm(ad_req_position);
                clearFeedNativeSeatRequestInFlight(ad_req_position);
                rebindAdsScreenAfterNativeLoad(ad_req_position);
                return;
            }
            loadGoogleAds(
                    ad_code,
                    ad_req_position,
                    0,
                    replaceExisting,
                    prefetchLookahead,
                    prefetchSeatIndex);
        } else {
            if (!replaceExisting
                    && nativeFBAdArray != null
                    && nativeFBAdArray.contains(ad_req_position)) {
                flipAdLog("loadAds skip fb creative already loaded pos=" + ad_req_position
                        + " → rebind");
                clearFeedNativeSeatRequestInFlight(ad_req_position);
                rebindAdsScreenAfterNativeLoad(ad_req_position);
                return;
            }
            loadFBAds(ad_code, ad_req_position);
        }

    }

    private boolean isFeedNativeSeatRequestInFlight(int reqPos) {
        synchronized (feedNativeAdSeatsInFlight) {
            return feedNativeAdSeatsInFlight.contains(reqPos);
        }
    }

    public boolean isFeedNativeSeatRequestInFlightForAdapter(int reqPos) {
        return reqPos > 0 && isFeedNativeSeatRequestInFlight(reqPos);
    }

    private boolean feedNativePoolContains(int reqPos) {
        if (nativeGoogleAdArray == null) {
            return false;
        }
        return nativeGoogleAdArray.contains(reqPos);
    }

    private boolean isFeedNativeSeatLoaded(int reqPos) {
        if (!feedNativePoolContains(reqPos)) {
            return false;
        }
        FlipGoogleNativeAds packed = findFeedNativePoolEntry(reqPos);
        if (packed == null || packed.getAd() == null) {
            nativeGoogleAdArray.remove(Integer.valueOf(reqPos));
            return false;
        }
        if (isFeedNativePoolEntryExpired(packed)) {
            evictFeedNativePoolSeat(reqPos);
            return false;
        }
        return true;
    }

    @Nullable
    private static FlipGoogleNativeAds findFeedNativePoolEntry(int reqPos) {
        return findFeedNativePoolEntryExact(reqPos);
    }

    @Nullable
    private static FlipGoogleNativeAds findFeedNativePoolEntryExact(int reqPos) {
        synchronized (nativeGoogleAdListLock) {
            if (nativeGoogleAdList == null || nativeGoogleAdList.isEmpty()) {
                return null;
            }
            for (int i = 0; i < nativeGoogleAdList.size(); i++) {
                FlipGoogleNativeAds packed = nativeGoogleAdList.get(i);
                if (packed != null && packed.getReqPos() == reqPos) {
                    return packed;
                }
            }
            return null;
        }
    }

    public static boolean isFeedNativePoolEntryExpired(@NonNull FlipGoogleNativeAds packed) {
        long loadedAt = packed.getLoadedAtMs();
        if (loadedAt <= 0L) {
            packed.setLoadedAtMs(System.currentTimeMillis());
            return false;
        }
        return System.currentTimeMillis() - loadedAt > FEED_NATIVE_AD_MAX_AGE_MS;
    }

    /** Destroy and remove only the Google native pooled for {@code reqPos}. */
    public static void evictFeedNativePoolSeat(int reqPos) {
        try {
            synchronized (nativeGoogleAdListLock) {
                if (nativeGoogleAdList != null) {
                    for (int i = nativeGoogleAdList.size() - 1; i >= 0; i--) {
                        FlipGoogleNativeAds packed = nativeGoogleAdList.get(i);
                        if (packed == null || packed.getReqPos() != reqPos) {
                            continue;
                        }
                        NativeAd adToDestroy = packed.getAd();
                        packed.setAd(null);
                        nativeGoogleAdList.remove(i);
                        if (adToDestroy != null) {
                            try {
                                adToDestroy.destroy();
                            } catch (Exception ignored) {
                            }
                        }
                    }
                }
            }
            if (nativeGoogleAdArray != null) {
                nativeGoogleAdArray.remove(Integer.valueOf(reqPos));
            }
        } catch (Exception ignored) {
        }
    }

    /** FlipperAdapter paint path after evicting a stale pool entry. */
    public void requestFeedNativeSeatReload(@Nullable String adCode, int adReqPos) {
        if (TextUtils.isEmpty(adCode) || adReqPos <= 0 || isFinishing() || isDestroyed()) {
            return;
        }
        if (isFeedNativeSeatRequestInFlight(adReqPos)) {
            return;
        }
        synchronized (feedNativeSeatLoadDeferred) {
            if (feedNativeSeatLoadDeferred.contains(adReqPos)) {
                return;
            }
        }
        final String unit = FeedAdConfig.resolveLoadUnitId(this, adCode);
        try {
            if (NativeAdCacheCoordinator.get().isInFlight("google", unit, adReqPos)) {
                return;
            }
        } catch (Exception ignored) {
        }
        if (isFeedNativeSeatLoaded(adReqPos)) {
            rebindAdsScreenAfterNativeLoad(adReqPos);
            return;
        }
        try {
            loadAds(unit, adReqPos, "google");
        } catch (Exception ignored) {
        }
    }

    /** True when preload/on-settle already has a creative for this seat (no AdLoader). */
    private boolean isFeedAdSeatPoolReady(@Nullable String adType, int reqPos) {
        if (adType == null || adType.equalsIgnoreCase("google")) {
            return isFeedNativeSeatLoaded(reqPos);
        }
        return nativeFBAdArray != null && nativeFBAdArray.contains(reqPos);
    }

    private void markFeedNativeSeatRequestInFlight(int reqPos) {
        synchronized (feedNativeAdSeatsInFlight) {
            feedNativeAdSeatsInFlight.add(reqPos);
        }
    }

    /** Atomically claim seat load slot (preload + settle + getView kick). */
    private boolean tryAcquireFeedNativeSeatRequestInFlight(int reqPos) {
        synchronized (feedNativeAdSeatsInFlight) {
            if (feedNativeAdSeatsInFlight.contains(reqPos)) {
                return false;
            }
            feedNativeAdSeatsInFlight.add(reqPos);
            return true;
        }
    }

    private void clearFeedNativeSeatRequestInFlight(int reqPos) {
        synchronized (feedNativeAdSeatsInFlight) {
            feedNativeAdSeatsInFlight.remove(reqPos);
        }
    }

    private void clearFeedNativePrefetchArm(int reqPos) {
        synchronized (feedNativePrefetchArmedReqPos) {
            feedNativePrefetchArmedReqPos.remove(reqPos);
        }
    }

    /**
     * True once prefetch or any prior AdMob path touched this seat (in-flight, backoff,
     * or session one-shot). Flip settle must not start a new {@code AdLoader} when true —
     * only pool paint / wait for in-flight prefetch.
     */
    private boolean feedNativeSeatHadPriorLoadAttempt(
            @Nullable String coordType, @Nullable String seatCode, int seatPos) {
        synchronized (feedNativeAttemptedReqPos) {
            if (feedNativeAttemptedReqPos.contains(seatPos)) {
                return true;
            }
        }
        if (isFeedNativeSeatRequestInFlight(seatPos)) {
            return true;
        }
        if (TextUtils.isEmpty(seatCode)) {
            return false;
        }
        final String type = TextUtils.isEmpty(coordType) ? "google" : coordType;
        try {
            if (NativeAdCacheCoordinator.get().isInFlight(type, seatCode, seatPos)) {
                return true;
            }
            if (NativeAdCacheCoordinator.get().millisUntilRetryAllowed(type, seatCode, seatPos)
                    > 0L) {
                return true;
            }
        } catch (Exception ignored) {
        }
        return false;
    }

    /** Way2 ad seat keeps footer visible; only share/rating cards are full-bleed. */
    private void updateHomePageNavigationForSeat() {
        if (home_page_navigation == null || list == null || positionx < 0
                || positionx >= list.size()) {
            return;
        }
        try {
            String pt = list.get(positionx).getPostType();
            if (pt != null
                    && (pt.equalsIgnoreCase("share_app")
                            || pt.equalsIgnoreCase("ratings"))) {
                home_page_navigation.setVisibility(View.GONE);
            } else {
                home_page_navigation.setVisibility(View.VISIBLE);
            }
        } catch (Exception ignored) {
        }
    }

    private void loadGoogleAds(String adCode, Integer ad_req_position, int reqType) {
        loadGoogleAds(adCode, ad_req_position, reqType, false);
    }

    private void loadGoogleAds(String adCode, Integer ad_req_position, int reqType,
                               boolean replaceExisting) {
        loadGoogleAds(adCode, ad_req_position, reqType, replaceExisting, false, -1);
    }

    private void loadGoogleAds(String adCode, Integer ad_req_position, int reqType,
                               boolean replaceExisting, boolean prefetchWarm,
                               int prefetchSeatIndex) {
        if (reqType == 0) {
            loadAdLoader(adCode, ad_req_position, replaceExisting, prefetchWarm, prefetchSeatIndex);
        } else if (reqType == 1) {
            loadInterstitialAd(adCode, ad_req_position);
        }
        showLog("Ad2 loading");
    }

    private void loadAdLoader(String adCode, Integer ad_req_position) {
        loadAdLoader(adCode, ad_req_position, false, false, -1);
    }

    private void loadAdLoader(String adCode, Integer ad_req_position, boolean replaceExisting) {
        loadAdLoader(adCode, ad_req_position, replaceExisting, false, -1);
    }

    private void loadAdLoader(String adCode, Integer ad_req_position, boolean replaceExisting,
                              boolean prefetchWarm, int prefetchSeatIndex) {
        if (ad_req_position == null) {
            showLog("loadAdLoader skip null pos");
            return;
        }
        final String loadUnitId = FeedAdConfig.resolveLoadUnitId(HomePage.this, adCode);
        if (TextUtils.isEmpty(loadUnitId)
                || !FeedAdConfig.isValidFeedNativeUnitId(loadUnitId)) {
            showLog("loadAdLoader skip invalid unit pos=" + ad_req_position);
            clearFeedNativeSeatRequestInFlight(ad_req_position);
            return;
        }
        if (!replaceExisting) {
            synchronized (feedNativeAttemptedReqPos) {
                if (feedNativeAttemptedReqPos.contains(ad_req_position)) {
                    flipAdLog("loadAdLoader skip attempted reqPos=" + ad_req_position);
                    clearFeedNativePrefetchArm(ad_req_position);
                    clearFeedNativeSeatRequestInFlight(ad_req_position);
                    if (isFeedNativeSeatLoaded(ad_req_position)) {
                        rebindAdsScreenAfterNativeLoad(ad_req_position);
                    }
                    return;
                }
            }
        }
        if (!replaceExisting && isFeedNativeSeatLoaded(ad_req_position)) {
            showLog("loadAdLoader skip — seat already filled pos=" + ad_req_position);
            clearFeedNativePrefetchArm(ad_req_position);
            clearFeedNativeSeatRequestInFlight(ad_req_position);
            rebindAdsScreenAfterNativeLoad(ad_req_position);
            return;
        }
        if (isFinishing() || isDestroyed()) {
            clearFeedNativeSeatRequestInFlight(ad_req_position);
            return;
        }
        final String coordType = "google";
        if (replaceExisting) {
            NativeAdCacheCoordinator.get()
                    .allowSettleRetry(coordType, loadUnitId, ad_req_position);
        }
        final int maxInFlight = Math.max(1, FeedAdConfig.getMaxInFlight(HomePage.this));
        NativeAdCacheCoordinator.StartDecision cacheDecision =
                NativeAdCacheCoordinator.get().requestStart(
                        coordType, loadUnitId, ad_req_position, maxInFlight);
        if (cacheDecision != NativeAdCacheCoordinator.StartDecision.START) {
            if (cacheDecision == NativeAdCacheCoordinator.StartDecision.CACHE_FULL) {
                flipAdLog("loadAdLoader skip coordinator cache full pos=" + ad_req_position);
                clearFeedNativePrefetchArm(ad_req_position);
                clearFeedNativeSeatRequestInFlight(ad_req_position);
                return;
            }
            if (cacheDecision == NativeAdCacheCoordinator.StartDecision.IN_FLIGHT) {
                flipAdLog("loadAdLoader skip coordinator in-flight pos=" + ad_req_position);
                clearFeedNativeSeatRequestInFlight(ad_req_position);
                return;
            }
            if (cacheDecision == NativeAdCacheCoordinator.StartDecision.ALREADY_READY) {
                if (isFeedNativeSeatLoaded(ad_req_position)) {
                    flipAdLog("loadAdLoader skip coordinator ready pos=" + ad_req_position);
                    clearFeedNativePrefetchArm(ad_req_position);
                    clearFeedNativeSeatRequestInFlight(ad_req_position);
                    rebindAdsScreenAfterNativeLoad(ad_req_position);
                    return;
                }
                NativeAdCacheCoordinator.get()
                        .resetSlotFailure(coordType, loadUnitId, ad_req_position);
                NativeAdCacheCoordinator.get()
                        .allowSettleRetry(coordType, loadUnitId, ad_req_position);
            } else if (!replaceExisting) {
                flipAdLog("loadAdLoader skip coordinator " + cacheDecision
                        + " pos=" + ad_req_position);
                if (prefetchWarm) {
                    clearFeedNativePrefetchArm(ad_req_position);
                }
                clearFeedNativeSeatRequestInFlight(ad_req_position);
                return;
            } else {
                NativeAdCacheCoordinator.get()
                        .allowSettleRetry(coordType, loadUnitId, ad_req_position);
                cacheDecision =
                        NativeAdCacheCoordinator.get().requestStart(
                                coordType, loadUnitId, ad_req_position, maxInFlight);
                if (cacheDecision != NativeAdCacheCoordinator.StartDecision.START) {
                    flipAdLog("loadAdLoader skip coordinator after refresh "
                            + cacheDecision + " pos=" + ad_req_position);
                    clearFeedNativeSeatRequestInFlight(ad_req_position);
                    return;
                }
            }
        }
        showLog("loadAdLoader build pos=" + ad_req_position
                + " replace=" + replaceExisting
                + " prefetchWarm=" + prefetchWarm
                + " seatIndex=" + prefetchSeatIndex
                + " unit=" + loadUnitId);
        AdLoader adLoader = new AdLoader.Builder(context, loadUnitId)
                .withAdListener(new AdListener() {
                    @Override
                    public void onAdClicked() {
                        super.onAdClicked();
                        showLog(TAG+ "onAdClicked: ");
                    }

                    @Override
                    public void onAdClosed() {
                        super.onAdClosed();
                        showLog(TAG+  "onAdClosed: ");
                    }

                    @Override
                    public void onAdFailedToLoad(@NonNull LoadAdError error) {
                        super.onAdFailedToLoad(error);
                        clearFeedNativeSeatRequestInFlight(ad_req_position);
                        clearFeedNativePrefetchArm(ad_req_position);
                        // Allow coordinator backoff + prefetch to retry; stay-refresh is off.
                        synchronized (feedNativeAttemptedReqPos) {
                            feedNativeAttemptedReqPos.remove(ad_req_position);
                        }
                        maybePrefetchNativeAdsForFeedSlots();
                        boolean noFill =
                                error.getCode() == AdRequest.ERROR_CODE_NO_FILL;
                        try {
                            NativeAdCacheCoordinator.get().onFailed(
                                    coordType,
                                    loadUnitId,
                                    ad_req_position,
                                    noFill,
                                    error.getMessage());
                        } catch (Exception ignored) {
                        }
                        try{

                            String errorDomain = error.getDomain();
                            int errorCode = error.getCode();
                            String errorMessage = error.getMessage();
                            // All of this information is available via the error's toString() method.
                            Log.d("Ads", error.toString());
                            JSONObject object=new JSONObject();
                            object.put("errorDomain",errorDomain);
                            object.put("errorCode",errorCode);
                            object.put("errorMessage",errorMessage);
                            object.put("adCode", loadUnitId);
                            object.put("adPos", ad_req_position);
                            adError=object.toString();
                            Log.d(
                                    "AnyNewsFlipAd",
                                    "AdMob LoadAdError pos="
                                            + ad_req_position
                                            + " unit=…"
                                            + feedAdUnitHudTail(loadUnitId)
                                            + " code="
                                            + errorCode
                                            + " domain="
                                            + errorDomain
                                            + " msg="
                                            + errorMessage);
                            flipAdLog("AdMob onAdFailed pos=" + ad_req_position
                                    + " unit=…" + feedAdUnitHudTail(loadUnitId)
                                    + " code=" + errorCode + " msg=" + errorMessage);
                            showLog("loadAdLoader FAIL pos=" + ad_req_position
                                    + " keep previous/empty shell code=" + errorCode
                                    + " msg=" + errorMessage);
                            // Stay-refresh fail: keep previous creative; do not clear array.

                        }catch (Exception e){
                            e.printStackTrace();
                        }
                    }

                    @Override
                    public void onAdImpression() {
                        super.onAdImpression();
                        adImpress=true;
                        try {
                            NativeAdCacheCoordinator.get().onPaidShown(
                                    coordType, loadUnitId, ad_req_position);
                        } catch (Exception ignored) {
                        }
                    }

                    @Override
                    public void onAdLoaded() {
                        super.onAdLoaded();
                        flipAdLog("AdMob onAdLoaded banner pos=" + ad_req_position);
                        showLog(TAG+  "onAdLoaded: ");
                    }

                    @Override
                    public void onAdOpened() {
                        super.onAdOpened();
                        showLog(TAG+  "onAdOpened: ");
                    }
                })
                .withNativeAdOptions(
                        new NativeAdOptions.Builder()
                                .setAdChoicesPlacement(NativeAdOptions.ADCHOICES_TOP_RIGHT)
                                .setMediaAspectRatio(NativeAdOptions.NATIVE_MEDIA_ASPECT_RATIO_ANY)
                                .setVideoOptions(
                                        new VideoOptions.Builder().setStartMuted(true).build())
                                .build())
                .forNativeAd(new NativeAd.OnNativeAdLoadedListener() {
                    @Override
                    public void onNativeAdLoaded(@NonNull NativeAd nativeAd) {
                        flipAdLog("AdMob onNativeAdLoaded pos=" + ad_req_position);
                        showLog(TAG+  "onNativeAdLoaded: ");
                        try {
                            String adapterName = null;
                            if (nativeAd.getResponseInfo() != null
                                    && nativeAd.getResponseInfo().getLoadedAdapterResponseInfo()
                                            != null) {
                                adapterName =
                                        nativeAd.getResponseInfo()
                                                .getLoadedAdapterResponseInfo()
                                                .getAdapterClassName();
                            }
                            NativeAdCacheCoordinator.get().onLoaded(
                                    coordType,
                                    loadUnitId,
                                    ad_req_position,
                                    adapterName);
                        } catch (Exception ignored) {
                        }
                        try {
                            if (list != null && list.size() > 0) {
                                storeLoadedGoogleNative(
                                        nativeAd, loadUnitId, ad_req_position, replaceExisting);
                                rebindAdsScreenAfterNativeLoad(ad_req_position);
                            } else {
                                try {
                                    nativeAd.destroy();
                                } catch (Exception ignored) {
                                }
                            }
                        }catch (Exception e){
                            e.printStackTrace();
                        } finally {
                            clearFeedNativeSeatRequestInFlight(ad_req_position);
                            clearFeedNativePrefetchArm(ad_req_position);
                            maybePrefetchNativeAdsForFeedSlots();
                        }

                    }

                })
                .build();
        try {
            String loadHud = "AdMob load reqPos=" + ad_req_position
                    + " unit=…" + feedAdUnitHudTail(loadUnitId);
            if (prefetchWarm && prefetchSeatIndex >= 0) {
                loadHud += " seatIndex=" + prefetchSeatIndex;
            }
            flipAdLog(loadHud);
            synchronized (feedNativeAttemptedReqPos) {
                feedNativeAttemptedReqPos.add(ad_req_position);
            }
            adLoader.loadAd(new AdRequest.Builder().build());
        } catch (Exception e) {
            clearFeedNativeSeatRequestInFlight(ad_req_position);
            clearFeedNativePrefetchArm(ad_req_position);
            synchronized (feedNativeAttemptedReqPos) {
                feedNativeAttemptedReqPos.remove(ad_req_position);
            }
            maybePrefetchNativeAdsForFeedSlots();
            try {
                NativeAdCacheCoordinator.get().onFailed(
                        coordType, loadUnitId, ad_req_position, false, e.getMessage());
            } catch (Exception ignored) {
            }
            showLog("loadAdLoader exception: " + e.getMessage());
        }
    }

    private void storeLoadedGoogleNative(
            @NonNull NativeAd nativeAd,
            String adCode,
            Integer ad_req_position,
            boolean replaceExisting) {
        NativeAd oldToDestroy = null;
        synchronized (nativeGoogleAdListLock) {
            if (nativeGoogleAdList == null) {
                nativeGoogleAdList = new ArrayList<>();
            }
            if (nativeGoogleAdArray == null) {
                nativeGoogleAdArray = new ArrayList<>();
            }
            FlipGoogleNativeAds existing = null;
            for (int i = 0; i < nativeGoogleAdList.size(); i++) {
                FlipGoogleNativeAds packed = nativeGoogleAdList.get(i);
                if (packed != null && packed.getReqPos() == ad_req_position) {
                    existing = packed;
                    break;
                }
            }
            if (existing != null) {
                oldToDestroy = existing.getAd();
                existing.setAd(nativeAd);
                existing.setAdCode(adCode);
                existing.setClaimed(false);
                existing.setImpressed(false);
                existing.setLoadedAtMs(System.currentTimeMillis());
            } else {
                FlipGoogleNativeAds flipGoogleNativeAds = new FlipGoogleNativeAds();
                flipGoogleNativeAds.setAd(nativeAd);
                flipGoogleNativeAds.setAdCode(adCode);
                flipGoogleNativeAds.setReqPos(ad_req_position);
                flipGoogleNativeAds.setLoadedAtMs(System.currentTimeMillis());
                nativeGoogleAdList.add(flipGoogleNativeAds);
            }
            if (!nativeGoogleAdArray.contains(ad_req_position)) {
                nativeGoogleAdArray.add(ad_req_position);
            }
        }
        // Keep feed shell ad_code aligned so FlipperAdapter match (code+reqPos) hits.
        try {
            if (list != null) {
                for (int i = 0; i < list.size(); i++) {
                    ModelClass.Datum d = list.get(i);
                    if (d == null || d.getPostType() == null
                            || !d.getPostType().equalsIgnoreCase("ad")) {
                        continue;
                    }
                    if (d.getAd_req_position() == ad_req_position) {
                        d.setAd_code(adCode);
                        break;
                    }
                }
            }
        } catch (Exception ignored) {
        }
        try {
            if (list != null && positionx >= 0 && positionx < list.size()) {
                ModelClass.Datum cur = list.get(positionx);
                if (cur != null && cur.getPostType() != null
                        && cur.getPostType().equalsIgnoreCase("ad")) {
                    cur.setAd_code(adCode);
                    if (cur.getAd_req_position() != ad_req_position) {
                        cur.setAd_req_position(ad_req_position);
                    }
                }
            }
        } catch (Exception ignored) {
        }
        if (oldToDestroy != null && oldToDestroy != nativeAd) {
            try {
                oldToDestroy.destroy();
            } catch (Exception ignored) {
            }
        }
        try {
            if (nativeAd.getResponseInfo() != null
                    && nativeAd.getResponseInfo().getLoadedAdapterResponseInfo() != null
                    && nativeAd.getResponseInfo().getLoadedAdapterResponseInfo()
                    .getAdapterClassName() != null) {
                showLog("Data:" + nativeAd.getResponseInfo()
                        .getLoadedAdapterResponseInfo().getAdapterClassName());
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        showLog("storeLoadedGoogleNative pos=" + ad_req_position
                + " replace=" + replaceExisting);
    }

    /** Flip-safe paint of the current ads_screen after a seat fill/refresh. */
    private void rebindAdsScreenAfterNativeLoad(final int reqPos) {
        if (isFinishing() || isDestroyed()) {
            return;
        }
        adsScreenRebindPendingReqPos = reqPos;
        adSeatRefreshHandler.removeCallbacks(adsScreenRebindDebouncedRunnable);
        adSeatRefreshHandler.postDelayed(
                adsScreenRebindDebouncedRunnable, ADS_SCREEN_REBIND_DEBOUNCE_MS);
    }

    private void rebindAdsScreenAfterNativeLoadImmediate(final int reqPos) {
        if (isFinishing() || isDestroyed()) {
            return;
        }
        Runnable paint = new Runnable() {
            @Override
            public void run() {
                if (isFinishing() || isDestroyed()) {
                    return;
                }
                if (shouldDeferAdWork()) {
                    long wait = Math.max(80L, FlipAdWorkGate.millisUntilAdWorkSafe() + 40L);
                    adSeatRefreshHandler.postDelayed(this, wait);
                    return;
                }
                try {
                    if (list == null || positionx < 0 || positionx >= list.size()) {
                        return;
                    }
                    ModelClass.Datum seat = list.get(positionx);
                    if (seat == null || seat.getPostType() == null
                            || !seat.getPostType().equalsIgnoreCase("ad")) {
                        return;
                    }
                    int seatReq = resolveFeedAdSeatReqPosition(positionx, seat);
                    if (seatReq != reqPos) {
                        flipAdLog("rebind skip reqPos mismatch seat=" + seatReq
                                + " loaded=" + reqPos);
                        return;
                    }
                    if (adapter != null) {
                        View page = getCurrentFlipPageView();
                        boolean painted =
                                page != null
                                        && adapter.repaintAdNativeOnVisiblePage(
                                                page, positionx, reqPos);
                        if (!painted && page != null) {
                            painted =
                                    adapter.retryRepaintAdNativeOnVisiblePage(
                                            page, positionx, reqPos);
                        }
                        showLog(
                                painted
                                        ? "rebind in-place paint reqPos=" + reqPos
                                        : "rebind skip in-place paint reqPos=" + reqPos);
                        if (painted && seat != null) {
                            String unit =
                                    !TextUtils.isEmpty(seat.getAd_code())
                                            ? seat.getAd_code()
                                            : FeedAdConfig.getUnitId(HomePage.this);
                            String adType =
                                    !TextUtils.isEmpty(seat.getAd_type())
                                            ? seat.getAd_type()
                                            : "google";
                            try {
                                NativeAdCacheCoordinator.get()
                                        .onConsumed(adType, unit, reqPos);
                            } catch (Exception ignored) {
                            }
                        }
                    }
                } catch (Exception e) {
                    showLog("rebindAdsScreenAfterNativeLoad: " + e.getMessage());
                }
            }
        };
        runOnUiThread(paint);
    }

    private boolean isCurrentPageAdSeat() {
        try {
            if (list == null || positionx < 0 || positionx >= list.size()) {
                return false;
            }
            ModelClass.Datum d = list.get(positionx);
            return d != null && d.getPostType() != null
                    && d.getPostType().equalsIgnoreCase("ad");
        } catch (Exception e) {
            return false;
        }
    }

    private void cancelAdSeatStayRefresh() {
        try {
            adSeatRefreshHandler.removeCallbacks(adSeatRefreshRunnable);
        } catch (Exception ignored) {
        }
        adSeatRefreshPage = -1;
        adSeatRefreshReqPos = -1;
    }

    /**
     * Start / reset the ~30s stay-on-ad timer. Only while the FlipView page is an
     * ad seat and the activity is resumed.
     */
    private void scheduleAdSeatStayRefresh() {
        cancelAdSeatStayRefresh();
        if (!AD_SEAT_STAY_REFRESH_ENABLED) {
            return;
        }
        if (!homeLifecycleResumed || isFinishing() || isDestroyed()) {
            return;
        }
        if (!isCurrentPageAdSeat()) {
            return;
        }
        try {
            adSeatRefreshPage = positionx;
            adSeatRefreshReqPos = list.get(positionx).getAd_req_position();
            adSeatRefreshHandler.postDelayed(adSeatRefreshRunnable, AD_SEAT_REFRESH_MS);
            showLog("adSeatStayRefresh scheduled page=" + adSeatRefreshPage
                    + " reqPos=" + adSeatRefreshReqPos
                    + " in " + AD_SEAT_REFRESH_MS + "ms");
        } catch (Exception e) {
            showLog("scheduleAdSeatStayRefresh: " + e.getMessage());
        }
    }

    private void onAdSeatStayRefreshTick() {
        if (!homeLifecycleResumed || isFinishing() || isDestroyed()) {
            cancelAdSeatStayRefresh();
            return;
        }
        if (!isCurrentPageAdSeat() || positionx != adSeatRefreshPage) {
            cancelAdSeatStayRefresh();
            return;
        }
        try {
            ModelClass.Datum seat = list.get(positionx);
            if (seat == null || seat.getAd_req_position() != adSeatRefreshReqPos) {
                cancelAdSeatStayRefresh();
                return;
            }
            if (shouldDeferAdWork()) {
                long wait = Math.max(120L, FlipAdWorkGate.millisUntilAdWorkSafe() + 80L);
                adSeatRefreshHandler.postDelayed(adSeatRefreshRunnable, wait);
                return;
            }
            if (isFeedNativeSeatRequestInFlight(adSeatRefreshReqPos)) {
                // Do not fan-out; retry shortly after the in-flight fill settles.
                adSeatRefreshHandler.postDelayed(adSeatRefreshRunnable, 2_000L);
                return;
            }
            String code = seat.getAd_code();
            if (TextUtils.isEmpty(code)) {
                code = seat.getNext_req_ad_code();
            }
            if (TextUtils.isEmpty(code)) {
                code = FeedAdConfig.getUnitId(this);
            }
            code = FeedAdConfig.resolveLoadUnitId(this, code);
            String type = seat.getAd_type();
            if (TextUtils.isEmpty(type)) {
                type = "google";
            }
            showLog("adSeatStayRefresh tick → new AdMob request reqPos="
                    + adSeatRefreshReqPos);
            loadAds(code, seat.getAd_req_position(), type, true);
            // Arm the next 30s cycle only after a real stay-refresh attempt.
            if (homeLifecycleResumed && isCurrentPageAdSeat()
                    && positionx == adSeatRefreshPage) {
                adSeatRefreshHandler.removeCallbacks(adSeatRefreshRunnable);
                adSeatRefreshHandler.postDelayed(
                        adSeatRefreshRunnable, AD_SEAT_REFRESH_MS);
            }
        } catch (Exception e) {
            showLog("onAdSeatStayRefreshTick: " + e.getMessage());
            if (homeLifecycleResumed && isCurrentPageAdSeat()
                    && positionx == adSeatRefreshPage) {
                try {
                    adSeatRefreshHandler.removeCallbacks(adSeatRefreshRunnable);
                    adSeatRefreshHandler.postDelayed(
                            adSeatRefreshRunnable, AD_SEAT_REFRESH_MS);
                } catch (Exception ignored) {
                }
            }
        }
    }

    /** Ad shell from feed-level {@code ads_data} / {@code ad_positions} when the page had no ad row. */
    @Nullable
    private ModelClass.Datum adShellFromAdsData(@Nullable EncreptionRequest enc) {
        if (!feedAdsEnabledForEnvelope(enc)) return null;
        java.util.List<AdsPojo> positions = enc.getAd_positions();
        if (positions == null || positions.isEmpty()) return null;
        AdsPojo first = positions.get(0);
        if (first == null || TextUtils.isEmpty(first.getAd_code())) {
            return null;
        }
        try {
            ModelClass.Datum shell = new ModelClass.Datum();
            shell.setPostType("ad");
            shell.setAd_type(first.getAd_type() != null ? first.getAd_type() : "google");
            String code = FeedAdConfig.resolveLoadUnitId(this, first.getAd_code());
            shell.setAd_code(code);
            shell.setNext_req_ad_code(code);
            shell.setAds_from(code != null && code.startsWith("/") ? "admanager" : "admob");
            shell.setAd_screen_type("native");
            shell.setAd_view_type("regular");
            shell.setAd_audio_mute(true);
            shell.setAd_check(true);
            if (first.getAd_req_position() != null) {
                shell.setAd_req_position(first.getAd_req_position());
            } else {
                shell.setAd_req_position(FeedAdConfig.firstSeatReqPosition());
            }
            shell.setPostId(901012L);
            shell.setSubPostId(1L);
            return shell;
        } catch (Exception e) {
            return null;
        }
    }

    /** Client rebalance template when edge/List payload has articles only (no ad row). */
    @Nullable
    private ModelClass.Datum adShellFromFeedAdConfig() {
        try {
            String code = FeedAdConfig.getUnitId(this);
            if (TextUtils.isEmpty(code)) return null;
            ModelClass.Datum shell = new ModelClass.Datum();
            shell.setPostType("ad");
            shell.setAd_type("google");
            shell.setAd_code(code);
            shell.setNext_req_ad_code(code);
            shell.setAds_from(code.startsWith("/") ? "admanager" : "admob");
            shell.setAd_screen_type("native");
            shell.setAd_view_type("regular");
            shell.setAd_audio_mute(true);
            shell.setAd_check(true);
            shell.setAd_req_position(FeedAdConfig.firstSeatReqPosition());
            shell.setPostId(901012L);
            shell.setSubPostId(1L);
            return shell;
        } catch (Exception e) {
            return null;
        }
    }

    @Nullable
    private ModelClass.Datum resolveFeedAdTemplate(@Nullable EncreptionRequest enc) {
        ModelClass.Datum t = ReadArticleStore.firstAdTemplate(list);
        if (t != null) {
            return sanitizeFeedAdShellUnit(t);
        }
        t = adShellFromAdsData(enc);
        if (t != null) return t;
        return adShellFromFeedAdConfig();
    }

    /** Strip List_All / pool junk from seat {@code ad_code} before rebalance or load. */
    @NonNull
    private ModelClass.Datum sanitizeFeedAdShellUnit(@NonNull ModelClass.Datum shell) {
        String resolved =
                FeedAdConfig.resolveLoadUnitId(this, shell.getAd_code());
        try {
            shell.setAd_code(resolved);
            shell.setNext_req_ad_code(resolved);
        } catch (Exception ignored) {
        }
        return shell;
    }

    /**
     * Re-insert seats at {@link FeedAdConfig#FIXED_AD_POSITIONS} after article merge
     * (public edge ships no {@code post_type=ad} rows).
     */
    private void advanceFeedSkipAfterResponse(
            ModelClass body,
            int reqPos,
            int articleRowsInResponse,
            boolean plainEdgePayload) {
        if (body == null) {
            return;
        }
        final long actualBefore = actual_skip;
        Integer respSkip = body.getSkip();
        Long respActual = body.getActualSkip();
        if (reqPos == 3) {
            if (respActual != null && respActual > actual_skip) {
                actual_skip = respActual;
            } else if (respSkip != null && respSkip > skip) {
                actual_skip = Math.max(actual_skip, respSkip.longValue());
            } else {
                actual_skip = Math.max(actual_skip, list.size());
            }
            skip = (int) Math.min(Integer.MAX_VALUE, actual_skip);
            feedCurrentPage++;
        } else {
            if (respSkip != null) {
                skip = respSkip;
            }
            if (respActual != null) {
                actual_skip = respActual;
            } else if (respSkip != null) {
                actual_skip = respSkip.longValue();
            }
            feedCurrentPage = 1;
        }
        clampCategorySkipAfterSparseEdgePage(
                reqPos, articleRowsInResponse, plainEdgePayload, actualBefore);
    }

    /**
     * Profile category R2 snapshots may ship {@code actual_skip} for a full page while
     * returning only a few rows (sparse ZSET). Clamping keeps List pagination continuous.
     */
    private void clampCategorySkipAfterSparseEdgePage(
            int reqPos,
            int articleRowsInResponse,
            boolean plainEdgePayload,
            long actualBefore) {
        if (!plainEdgePayload
                || category_id <= 0
                || articleRowsInResponse <= 0
                || articleRowsInResponse >= PublicEdgeFeedHelper.EDGE_FEED_PAGE_SIZE) {
            return;
        }
        final long minActual = (reqPos == 3 ? actualBefore : 0L) + articleRowsInResponse;
        if (actual_skip > minActual) {
            showLog(
                    "category sparse edge — clamp actual_skip "
                            + actual_skip
                            + " → "
                            + minActual
                            + " cat="
                            + category_id);
            actual_skip = minActual;
            skip = (int) Math.min(Integer.MAX_VALUE, minActual);
        }
    }

    /** After list mutation + notify, re-seat FlipView on the same feed index. */
    private void syncFlipViewToFeedIndex(int index) {
        if (mFlipView == null || list == null || list.isEmpty()) {
            return;
        }
        int safe = Math.max(0, Math.min(index, list.size() - 1));
        positionx = safe;
        if (safe < 2) {
            ppi = safe;
        } else {
            ppi = 1;
        }
        try {
            mFlipView.flipTo(safe);
        } catch (Exception ignored) {
        }
    }

    private void shareAnyNewsAppPromotion() {
        try {
            Intent sendIntent = new Intent(Intent.ACTION_SEND);
            sendIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            sendIntent.putExtra(
                    Intent.EXTRA_TEXT,
                    "Hey check out my app at: https://play.google.com/store/apps/details?id="
                            + BuildConfig.APPLICATION_ID);
            sendIntent.setType("text/plain");
            startActivity(Intent.createChooser(sendIntent, null));
        } catch (Exception ignored) {
        }
    }

    /** Admin splash kill switch — not List_All per-response {@code show_ads}. */
    private boolean isFeedAdsAdminKillSwitchActive() {
        try {
            return !SharedPrefsData.getBool(
                    getApplicationContext(),
                    Constants.SHOW_FEED_ADS,
                    Constants.PREF_NAME,
                    true);
        } catch (Exception ignored) {
            return false;
        }
    }

    /**
     * National main ({@code category_id == 0}) or Telugu Local tab ({@code -1}) on the
     * home flipper — not Special / search / flash / video / hub modes.
     */
    private boolean isMainOrLocalFlipperFeedTab() {
        if (isSpecialFeedActive()
                || isSearchFeedActive()
                || flashNewsModeActive
                || isDailyUpdatesMode()
                || isCalendarMode()) {
            return false;
        }
        if (SharedPrefsData.getBool(
                HomePage.this, Constants.isVideoPostsSelected, Constants.PREF_NAME)) {
            return false;
        }
        if (category_id == -1 || category_id > 0) {
            return true;
        }
        return category_id == 0 && !localFeedFromDailyUpdates;
    }

    /** True when in-feed seats + AdMob loads should run for the current feed paint. */
    private boolean feedAdsEnabledForEnvelope(@Nullable EncreptionRequest enc) {
        if (isFeedAdsAdminKillSwitchActive()) {
            return false;
        }
        if (enc != null) {
            if (enc.isShow_ads() || enc.isPublicEdgePlainPayload()) {
                return true;
            }
        }
        return isMainOrLocalFlipperFeedTab();
    }

    /**
     * After any successful main/local page-0 feed paint (R2, List, push sticky, local R2):
     * stamp {@code show_ads} when needed, rebalance fixed seats, reset pool on reload,
     * prefetch + warm visible ad window.
     */
    private void ensureClientFeedAdsReady(
            @Nullable EncreptionRequest enc, boolean pageReplace) {
        if (isSpecialFeedActive() || isFinishing() || isDestroyed()) {
            return;
        }
        if (!feedAdsEnabledForEnvelope(enc)) {
            return;
        }
        try {
            if (stampAdsOnListAfterR2Miss) {
                stampAdsOnListAfterR2Miss = false;
                if (enc != null && !enc.isPublicEdgePlainPayload()) {
                    PublicEdgeFeedHelper.stampEdgeFeedAdEnvelope(
                            getApplicationContext(), enc);
                }
            }
            if (enc != null && !enc.isShow_ads()) {
                enc.setShow_ads(true);
                FeedAdConfig.warmFromPrefs(getApplicationContext());
            } else if (enc != null && enc.isPublicEdgePlainPayload()) {
                PublicEdgeFeedHelper.stampEdgeFeedAdEnvelope(
                        getApplicationContext(), enc);
            }
        } catch (Exception ignored) {
        }
        if (pageReplace) {
            resetFeedNativeAdPoolForFeedReload();
        }
        boolean seatsInserted = false;
        try {
            ModelClass.Datum template = resolveFeedAdTemplate(enc);
            if (template != null && list != null && !list.isEmpty()) {
                seatsInserted =
                        ReadArticleStore.rebalanceFeedSlots(
                                getApplicationContext(), list, template);
                if (seatsInserted) {
                    showLog("feed: ensureClientFeedAdsReady rebalanced listSize=" + list.size());
                }
            }
        } catch (Exception ignored) {
        }
        final boolean warmAll =
                pageReplace
                        || isPushStickyFeedOpen()
                        || shouldRunAdScrollPrefetch();
        if (!warmAll) {
            return;
        }
        Runnable warm =
                () -> {
                    if (isFinishing() || isDestroyed()) {
                        return;
                    }
                    try {
                        FlipAdWorkGate.clearInteractionGraceForForeground();
                        FlipAdWorkGate.setFlipAnimating(false);
                    } catch (Exception ignored) {
                    }
                    try {
                        preloadNativeAdsForFeedSlots(
                                pageReplace || isPushStickyFeedOpen());
                    } catch (Exception ignored) {
                    }
                    try {
                        resumeVisibleFeedAdSeatAfterWarm();
                    } catch (Exception ignored) {
                    }
                };
        try {
            if (mFlipView != null) {
                mFlipView.post(warm);
            } else {
                new Handler(Looper.getMainLooper()).post(warm);
            }
        } catch (Exception e) {
            warm.run();
        }
    }

    private void rebalanceFeedAdsIfNeeded(@Nullable EncreptionRequest enc) {
        if (isSpecialFeedActive()) {
            stripSpecialFeedAdsIfNeeded();
            return;
        }
        if (!feedAdsEnabledForEnvelope(enc) || list == null || list.isEmpty()) {
            return;
        }
        try {
            ModelClass.Datum template = resolveFeedAdTemplate(enc);
            if (template == null) return;
            boolean changed =
                    ReadArticleStore.rebalanceFeedSlots(this, list, template);
            if (changed) {
                showLog("feed: rebalanced ad slots listSize=" + list.size());
            }
        } catch (Exception ignored) {
        }
    }

    /**
     * When {@link #AD_PREFETCH_ON_SCROLL_ONLY} is true, skip prefetch on page-0 only if no ad seat
     * sits within {@link FeedAdConfig#getPrefetchLookahead} article cards (still warm 2-ahead).
     */
    private boolean shouldRunAdScrollPrefetch() {
        if (!AD_PREFETCH_ON_SCROLL_ONLY) {
            return true;
        }
        if (positionx > 0 || feedCurrentPage > 0) {
            return true;
        }
        return hasUnloadedFeedAdSeatWithinPrefetchLookahead();
    }

    private boolean hasUnloadedFeedAdSeatWithinPrefetchLookahead() {
        if (list == null || list.isEmpty() || !isDeviceOnline()) {
            return false;
        }
        try {
            int from = Math.max(0, positionx);
            int end =
                    Math.min(
                            list.size(),
                            from + FeedAdConfig.getPrefetchLookahead(this) + 1);
            for (int i = from; i < end; i++) {
                ModelClass.Datum d = list.get(i);
                if (d == null
                        || d.getPostType() == null
                        || !d.getPostType().equalsIgnoreCase("ad")) {
                    continue;
                }
                ensureAdSeatReqPositionOnDatum(i, d);
                int pos = resolveFeedAdSeatReqPosition(i, d);
                if (!isFeedNativeSeatLoaded(pos)
                        && !isFeedNativeSeatRequestInFlight(pos)) {
                    return true;
                }
            }
        } catch (Exception ignored) {
        }
        return false;
    }

    /**
     * Prefetch seats within lookahead and repaint/resume the visible ad row after
     * resume, tab return, or feed re-show (FlipView was hidden).
     */
    private void scheduleFeedAdWarmAfterVisible() {
        if (isSpecialFeedActive() || isFinishing() || isDestroyed()) {
            return;
        }
        if (!feedAdsEnabledForEnvelope(encreptionRequest__)) {
            return;
        }
        Runnable warm =
                () -> {
                    if (isFinishing() || isDestroyed()) {
                        return;
                    }
                    try {
                        FlipAdWorkGate.clearInteractionGraceForForeground();
                    } catch (Exception ignored) {
                    }
                    try {
                        maybePrefetchNativeAdsForFeedSlots();
                    } catch (Exception ignored) {
                    }
                    try {
                        resumeVisibleFeedAdSeatAfterWarm();
                    } catch (Exception ignored) {
                    }
                };
        try {
            if (mFlipView != null) {
                mFlipView.post(warm);
            } else {
                new Handler(Looper.getMainLooper()).post(warm);
            }
        } catch (Exception e) {
            warm.run();
        }
    }

    private void resumeVisibleFeedAdSeatAfterWarm() {
        if (adapter == null || list == null || positionx < 0 || positionx >= list.size()) {
            return;
        }
        if (!isCurrentPageAdSeat()) {
            return;
        }
        try {
            ModelClass.Datum seat = list.get(positionx);
            ensureAdSeatReqPositionOnDatum(positionx, seat);
            final int seatReq = resolveFeedAdSeatReqPosition(positionx, seat);
            final String seatType =
                    seat != null && !TextUtils.isEmpty(seat.getAd_type())
                            ? seat.getAd_type()
                            : "google";
            if (isFeedAdSeatPoolReady(seatType, seatReq)) {
                rebindAdsScreenAfterNativeLoad(seatReq);
            } else {
                adapter.resumeGoogleNativeOnVisibleAdSeat();
            }
        } catch (Exception ignored) {
        }
    }

    /** Gate for scroll/settle prefetch (page-0 opening card optional skip). */
    private void maybePrefetchNativeAdsForFeedSlots() {
        if (isSpecialFeedActive()) {
            return;
        }
        if (!feedAdsEnabledForEnvelope(encreptionRequest__)) {
            return;
        }
        if (!shouldRunAdScrollPrefetch()) {
            return;
        }
        preloadNativeAdsForFeedSlots();
    }

    /**
     * Preload at most one native within {@link FeedAdConfig#getPrefetchLookahead}
     * cards after {@code positionx} when the first unloaded ad seat is found.
     *
     * <p>Uses {@code prefetchLookahead} on {@link #loadAds} so 2-ahead warm is never
     * blocked by flip settle grace ({@link FlipAdWorkGate}).
     */
    private void preloadNativeAdsForFeedSlots() {
        preloadNativeAdsForFeedSlots(false);
    }

    /**
     * @param includeCurrentSeat when true (push-open page-0), warm the visible
     *     index too — not only {@code positionx + 1}.
     */
    private void preloadNativeAdsForFeedSlots(boolean includeCurrentSeat) {
        if (isSpecialFeedActive()) {
            return;
        }
        if (list == null || list.isEmpty() || !isDeviceOnline()) return;
        try {
            // Settle-on-land owns the visible seat — warm only ahead within lookahead.
            int from =
                    includeCurrentSeat
                            ? Math.max(0, positionx)
                            : Math.max(0, positionx + 1);
            int end = Math.min(
                    list.size(),
                    from + FeedAdConfig.getPrefetchLookahead(this) + 1);
            for (int i = from; i < end; i++) {
                ModelClass.Datum d = list.get(i);
                if (d == null || d.getPostType() == null
                        || !d.getPostType().equalsIgnoreCase("ad")) {
                    continue;
                }
                String code =
                        FeedAdConfig.resolveLoadUnitId(
                                this,
                                !TextUtils.isEmpty(d.getAd_code())
                                        ? d.getAd_code()
                                        : d.getNext_req_ad_code());
                ensureAdSeatReqPositionOnDatum(i, d);
                int pos = resolveFeedAdSeatReqPosition(i, d);
                if (isFeedNativeSeatLoaded(pos)
                        || isFeedNativeSeatRequestInFlight(pos)) {
                    showLog("preloadNativeAdsForFeedSlots skip loaded/in-flight reqPos=" + pos);
                    continue;
                }
                String type = d.getAd_type();
                if (TextUtils.isEmpty(type)) {
                    type = "google";
                }
                final String coordType =
                        type.equalsIgnoreCase("google") ? "google" : type.toLowerCase();
                synchronized (feedNativePrefetchArmedReqPos) {
                    if (feedNativePrefetchArmedReqPos.contains(pos)) {
                        showLog("preloadNativeAdsForFeedSlots skip armed reqPos=" + pos);
                        return;
                    }
                }
                try {
                    if (NativeAdCacheCoordinator.get().isInFlight(coordType, code, pos)) {
                        showLog("preloadNativeAdsForFeedSlots skip coordinator reqPos=" + pos);
                        return;
                    }
                } catch (Exception ignored) {
                }
                synchronized (feedNativePrefetchArmedReqPos) {
                    feedNativePrefetchArmedReqPos.add(pos);
                }
                showLog("preloadNativeAdsForFeedSlots seatIndex=" + i + " reqPos=" + pos);
                loadAds(code, pos, type, false, true, i);
                return;
            }
        } catch (Exception ignored) {
        }
    }


    private void loadInterstitialAd(String adCode, Integer ad_req_position) {
        AdRequest adRequest = new AdRequest.Builder().build();
        InterstitialAd.load(this, "ca-app-pub-3940256099942544/1033173712", adRequest, new InterstitialAdLoadCallback() {
            @Override
            public void onAdFailedToLoad(@NonNull LoadAdError loadAdError) {
                super.onAdFailedToLoad(loadAdError);
            }

            @Override
            public void onAdLoaded(@NonNull InterstitialAd interstitialAd) {
                super.onAdLoaded(interstitialAd);
                try {
                    if (list != null
                            && !list.isEmpty()
                            && positionx >= 0
                            && positionx < list.size()) {
                        FlipGoogleNativeAds flipGoogleNativeAds = new FlipGoogleNativeAds();
                        flipGoogleNativeAds.setInterstitialAd(interstitialAd);
                        flipGoogleNativeAds.setAdCode(adCode);
                        flipGoogleNativeAds.setReqPos(ad_req_position);
                        synchronized (nativeGoogleAdListLock) {
                            if (nativeGoogleAdArray != null
                                    && !nativeGoogleAdArray.contains(
                                            list.get(positionx).getAd_req_position())) {
                                nativeGoogleAdArray.add(ad_req_position);
                            }
                            nativeGoogleAdList.add(flipGoogleNativeAds);
                        }
                        try {
                            if(interstitialAd.getResponseInfo()!=null && interstitialAd.getResponseInfo().getLoadedAdapterResponseInfo()!=null &&
                                    interstitialAd.getResponseInfo().getLoadedAdapterResponseInfo().getAdapterClassName()!=null){
                                showLog("Data:"+interstitialAd.getResponseInfo().getLoadedAdapterResponseInfo().getAdapterClassName());
                            }
                        }catch (Exception e){
                            e.printStackTrace();
                        }
                    }
                }catch (Exception e){
                    e.printStackTrace();
                }


            }
        });

    }

    private void loadFBAds(String adCode, Integer ad_req_position) {
        if (ad_req_position == null || TextUtils.isEmpty(adCode)) {
            clearFeedNativeSeatRequestInFlight(ad_req_position);
            return;
        }
        if (nativeFBAdArray != null && nativeFBAdArray.contains(ad_req_position)) {
            flipAdLog("loadFBAds skip filled pos=" + ad_req_position);
            clearFeedNativeSeatRequestInFlight(ad_req_position);
            rebindAdsScreenAfterNativeLoad(ad_req_position);
            return;
        }
        final String coordType = "fb";
        final int maxInFlight = Math.max(1, FeedAdConfig.getMaxInFlight(HomePage.this));
        NativeAdCacheCoordinator.StartDecision cacheDecision =
                NativeAdCacheCoordinator.get().requestStart(
                        coordType, adCode, ad_req_position, maxInFlight);
        if (cacheDecision != NativeAdCacheCoordinator.StartDecision.START) {
            flipAdLog("loadFBAds skip coordinator " + cacheDecision
                    + " pos=" + ad_req_position);
            clearFeedNativeSeatRequestInFlight(ad_req_position);
            return;
        }
        markFeedNativeSeatRequestInFlight(ad_req_position);
        showLog("loadFBAds build pos=" + ad_req_position + " unit=" + adCode);
      //  AdSettings.addTestDevice("b14f44bb-6e6c-4e38-910a-17b1b14ccc78");
        //AdSettings.addTestDevice(" 7f8b87ee-f0f2-4e3f-8a78-e3e60e226f41");
        //AdSettings.addTestDevice("811a589f-fb7f-496b-be57-863f812ab0db");
//        AdSettings.addTestDevice("e281cb34-438f-441d-a6f4-f44f12a2cbc8");
//        AdSettings.addTestDevice("2769be7c-e83c-42f5-b10c-79c0d6ea8d8e");
        //AdSettings.addTestDevice("3a138881-78e4-4aa0-9d51-45a91f7c9539");
        // AdSettings.addTestDevice("ba679175-04d5-4eb0-a5d3-b34a272ddc58");
       // String placementID="1908969226136425_1909067626126585";
//         String adCodeN="VID_HD_16_9_46S_LINK#"+adCode;
        com.facebook.ads.NativeAd nativeAd = new com.facebook.ads.NativeAd(HomePage.this, adCode);
        NativeAdListener nativeAdListener = new NativeAdListener() {
            @Override
            public void onMediaDownloaded(Ad ad) {
                // Native ad finished downloading all assets
                showLog(TAG+  "Native ad finished downloading all assets.");
            }

            @Override
            public void onError(Ad ad, AdError adError) {
                clearFeedNativeSeatRequestInFlight(ad_req_position);
                try {
                    NativeAdCacheCoordinator.get().onFailed(
                            coordType,
                            adCode,
                            ad_req_position,
                            false,
                            adError != null ? adError.getErrorMessage() : null);
                } catch (Exception ignored) {
                }
                flipAdLog("Facebook onAdFailed pos=" + ad_req_position + " msg="
                        + adError.getErrorMessage());
                showLog(TAG+  "Native ad failed to load: " + adError.getErrorMessage());

            }

            @Override
            public void onAdLoaded(Ad ad) {
                if (nativeAd == null || nativeAd != ad) {
                    return;
                }
                flipAdLog("Facebook onAdLoaded pos=" + ad_req_position);
                showLog(TAG+  "Native ad is loaded and ready to be displayed!");
                FlipGoogleNativeAds flipGoogleNativeAds=new FlipGoogleNativeAds();
                flipGoogleNativeAds.setFbAd(nativeAd);
                flipGoogleNativeAds.setAdCode(adCode);
                flipGoogleNativeAds.setReqPos(ad_req_position);
                if (nativeFBAdArray == null) {
                    nativeFBAdArray = new ArrayList<>();
                }
                if (nativeFBAdList == null) {
                    nativeFBAdList = new ArrayList<>();
                }
                if (!nativeFBAdArray.contains(ad_req_position)) {
                    nativeFBAdArray.add(ad_req_position);
                }
                nativeFBAdList.add(flipGoogleNativeAds);
                try {
                    NativeAdCacheCoordinator.get().onLoaded(
                            coordType, adCode, ad_req_position, "facebook-audience");
                } catch (Exception ignored) {
                }
                clearFeedNativeSeatRequestInFlight(ad_req_position);
                rebindAdsScreenAfterNativeLoad(ad_req_position);

            }

            @Override
            public void onAdClicked(Ad ad) {
            }

            @Override
            public void onLoggingImpression(Ad ad) {
                // Native ad impression
                adImpress=true;
                try {
                    NativeAdCacheCoordinator.get().onPaidShown(
                            coordType, adCode, ad_req_position);
                } catch (Exception ignored) {
                }
            }
        };
        flipAdLog("Facebook load reqPos=" + ad_req_position);
        nativeAd.loadAd(
                nativeAd.buildLoadAdConfig()
                        .withMediaCacheFlag(NativeAdBase.MediaCacheFlag.ALL)
                        .withAdListener(nativeAdListener)
                        .build());
    }

    @Override
    public void onPageRequested(int page) {
        mFlipView.smoothFlipTo(page);
    }

    public void downloadRequests(int page){
        Random rand = new Random();
        int uniqID = rand.nextInt(1000);
        try {
            if(page==0){
                //PDF
                adapter.downloadPDFWithProgressBar(list.get(positionx).getDownloadUrl(), "anyNews_"+uniqID+"_"+ list.get(positionx).getPostId() + ".pdf", positionx,page);
            }else{
                showLog("getMediaType::"+list.get(positionx).getMediaType());
                String mediaType = list.get(positionx).getMediaType();
                if ("4".equals(mediaType) || "6".equals(mediaType)) {
                    Toast.makeText(this, "YouTube videos cannot be downloaded", Toast.LENGTH_LONG).show();
                    return;
                }
                adapter.downloadHalfArticleVideo(positionx);
            }
        }catch (Exception e){
            e.printStackTrace();
        }
    }

    @Override
    public void onRequestedPermission(int page) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                downloadRequests(page);

            }else{

                PermissionX.init(HomePage.this)
                        .permissions(Manifest.permission.WRITE_EXTERNAL_STORAGE)
                        .onExplainRequestReason(new ExplainReasonCallback() {
                            @Override
                            public void onExplainReason(@NonNull ExplainScope scope, @NonNull List<String> deniedList) {
                                scope.showRequestReasonDialog(deniedList, "Please allow the below necessary permissions to download videos", "OK", "Cancel");
                            }
                        })
                        .onForwardToSettings(new ForwardToSettingsCallback() {
                            @Override
                            public void onForwardToSettings(@NonNull ForwardScope scope, @NonNull List<String> deniedList) {
                                scope.showForwardToSettingsDialog(deniedList, "Please allow below permission manually from settings page to download videos", "OK", "Cancel");

                            }
                        })
                        .request(new RequestCallback() {
                            @Override
                            public void onResult(boolean allGranted, @NonNull List<String> grantedList, @NonNull List<String> deniedList) {
                                if (allGranted) {
                                    downloadRequests(page);
                                } else {

                                }
                            }
                        });

//                if (checkSelfPermission(android.Manifest.permission.WRITE_EXTERNAL_STORAGE)
//                        == PackageManager.PERMISSION_GRANTED) {
//                   downloadRequests(page);.
//                } else {
//                    Log.v(TAG, "Permission is revoked");
//                    //ActivityCompat.requestPermissions();
//                    String[] permissions = new String[]{Manifest.permission.WRITE_EXTERNAL_STORAGE};
//                    if(page==0){
//                        ActivityCompat.requestPermissions(this, permissions, 223);
//                    }else{
//                        ActivityCompat.requestPermissions(this, permissions, 234);
//                    }
//
//                }
            }
        }
        else { //permission is automatically granted on sdk<23 upon installation
            downloadRequests(page);
        }
    }

    @Override
    public void openFlashNewsFromFeedChip() {
        if (isFinishing() || isDestroyed()) {
            return;
        }
        performFlashNewsOpen();
    }

    @Override
    public void openAdScreenArticleOverlay(@Nullable ModelClass.Datum datum) {
        if (isFinishing() || isDestroyed() || datum == null) {
            return;
        }
        try {
            if (adScreenArticleOverlay == null && homeAdArticleOverlayHost != null) {
                adScreenArticleOverlay =
                        new AdScreenArticleOverlay(HomePage.this, homeAdArticleOverlayHost);
                wireAdScreenArticleOverlayHostCallback();
            }
            if (adScreenArticleOverlay != null) {
                if (adapter != null) {
                    adScreenArticleOverlay.setFeedAdapter(adapter);
                }
                // Temp surface only — does not flipTo, splice feed, or change positionx.
                adScreenArticleOverlay.show(datum);
            }
        } catch (Exception e) {
            showLog("openAdScreenArticleOverlay: " + e.getMessage());
        }
    }

    /** Recommended News reader: hide tab footer; restore on overlay dismiss/back. */
    private void wireAdScreenArticleOverlayHostCallback() {
        if (adScreenArticleOverlay == null) {
            return;
        }
        adScreenArticleOverlay.setHostCallback(
                new AdScreenArticleOverlay.HostCallback() {
                    @Override
                    public void onOverlayShown() {
                        // INVISIBLE keeps feed weight slot — GONE lets the FlipView grow full-screen.
                        if (home_page_navigation != null) {
                            home_page_navigation.setVisibility(View.INVISIBLE);
                        }
                    }

                    @Override
                    public void onOverlayHidden() {
                        if (home_page_navigation != null) {
                            home_page_navigation.setVisibility(View.VISIBLE);
                        }
                        updateHomePageNavigationForSeat();
                    }
                });
    }

    @Nullable
    private ModelClass.Datum resolveAdsScreenOverlayForFlip(int adFeedIndex) {
        try {
            if (adapter != null) {
                return adapter.getAdsScreenOverlayDatum(adFeedIndex);
            }
        } catch (Exception ignored) {
        }
        return null;
    }

    public boolean isSearchFeedActive() {
        return searchSession.isActive();
    }

    @Nullable
    public String getActiveSearchQuery() {
        return searchSession.getActiveQuery();
    }

    public void exitSearchFeedMode() {
        searchSession.exitSearchMode();
    }

    /** Special (స్పెషల్) tab — articles only, no feed ad seats. */
    public boolean isSpecialFeedActive() {
        return isSpecialFeedMode();
    }

    /** Atomically set Special + Video prefs and in-memory feed mode (no apply() race). */
    private void setFeedModeFlags(boolean special, boolean video) {
        if (video) {
            special = false;
        }
        feedModeFlagsApplied = true;
        explicitSpecialOpen = false;
        specialFeedModeActive = special;
        SharedPrefsData.putBoolImmediate(
                HomePage.this, Constants.isUnreadPostsSelected, special, Constants.PREF_NAME);
        SharedPrefsData.putBoolImmediate(
                HomePage.this, Constants.isVideoPostsSelected, video, Constants.PREF_NAME);
    }

    private boolean isSpecialFeedMode() {
        if (category_id == -1 || isFromLocalArticles || localFeedFromDailyUpdates) {
            return false;
        }
        if (SharedPrefsData.getBool(
                HomePage.this, Constants.isVideoPostsSelected, Constants.PREF_NAME)) {
            return false;
        }
        if (explicitSpecialOpen) {
            return true;
        }
        if (specialFeedModeActive) {
            return true;
        }
        if (feedModeFlagsApplied) {
            return false;
        }
        return SharedPrefsData.getBool(
                HomePage.this, Constants.isUnreadPostsSelected, Constants.PREF_NAME);
    }

    private void stripSpecialFeedAdsIfNeeded() {
        if (!isSpecialFeedActive() || list == null || list.isEmpty()) {
            return;
        }
        try {
            if (ReadArticleStore.stripAdFeedSlots(list)) {
                showLog("feed: special stripped ad slots listSize=" + list.size());
            }
        } catch (Exception ignored) {
        }
    }

    public void openMainNewsFromSearchHub() {
        if (isFinishing() || isDestroyed()) {
            return;
        }
        beginInstantNewsFooterReturn(true);
    }

    public void openLocalNewsFromSearchHub() {
        if (isFinishing() || isDestroyed()) {
            return;
        }
        try {
            performLocalFeedOpenFromDailyUpdates();
        } catch (Exception e) {
            beginInstantNewsFooterReturn(true);
        }
    }

    public void openFlashNewsFromSearchHub() {
        if (isFinishing() || isDestroyed()) {
            return;
        }
        performFlashNewsOpen();
    }

    public void openDailyUpdatesFromSearchHub() {
        if (isFinishing() || isDestroyed()) {
            return;
        }
        performDailyUpdatesOpen();
    }

    public boolean isSearchHubLocalAvailable() {
        try {
            return isDeviceOnline();
        } catch (Exception e) {
            return true;
        }
    }

    public boolean isSearchHubFlashAvailable() {
        try {
            return isDeviceOnline();
        } catch (Exception e) {
            return true;
        }
    }

    public boolean isSearchHubDailyUpdatesAvailable() {
        try {
            if (bottomNavigationView == null) {
                return true;
            }
            MenuItem item = bottomNavigationView.getMenu().findItem(R.id.navigation_status);
            return item != null && item.isVisible();
        } catch (Exception e) {
            return true;
        }
    }

    @Override
    public void callLocationRequest(int from) {
        initialCall=false;

        try {
            showLog("CURRENT_LOCATION category_ID:"+category_id);
            final int timer = 0;

            if (category_id == 0) {
                mFlipView.setVisibility(View.VISIBLE);
                showHomeFeedLoadingReveal();
                layout_with_data.setVisibility(View.GONE);
                comment_page.setVisibility(View.GONE);
                new Handler().postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        beginLocalDistrictFeedOpen(false);
                        category_id = -1;
                        requestSize = 0;
                        isFromLocalArticles = true;
                        positionx = 0;
                        list = new ArrayList<>();
                        inlist(-1);
                    }
                },timer);



            } else {
                  /*  un_selected_local.setVisibility(View.VISIBLE);

                    un_selected_my_feed.setVisibility(View.GONE);
                    selected_my_feed.setVisibility(View.VISIBLE);
                    selected_local.setVisibility(View.GONE);*/




                new Handler().postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        showHomeFeedLoadingReveal();
                        layout_with_data.setVisibility(View.GONE);
                        comment_page.setVisibility(View.GONE);

                        /*linear_home_image.setImageResource(R.drawable.ic_new_home);*/
                        /*linear_home_text.setText("" + languageModelResponse.getData().getHome());*/
                        list=new ArrayList<>();
                        last_post_id = 0;
                        skip = 0;
                        actual_skip = 0;
                        category_id = 0;

                        requestSize=0;
                        isFromLocalArticles=true;
                        positionx=0;
                        inlist(0);
                    }
                },timer);
            }

            writeButtonClick("User", type_firebase_button, current_time_firebase, draft_id_firebase, device_id_firebase, button_name_local);

        } catch (Exception e) {
            e.printStackTrace();
        }

    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        if(requestCode==289){
            return;
        }
        if (requestCode == REQ_POST_NOTIFICATIONS) {
            boolean granted = grantResults.length > 0
                    && grantResults[0] == PackageManager.PERMISSION_GRANTED;
            handlePostNotificationsPermissionResult(granted);
            return;
        }
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if(requestCode==234){
            if(grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED){
                showLog(""+TAG+"Permission: "+permissions[0]+ "was "+grantResults[0]);
                downloadRequests(1);
              //  adapter.downloadPDFWithProgressBar(list.get(positionx).getVideoUrl(),"anyNews_+"+list.get(positionx).getPostId()+"."+getMimeType(list.get(positionx).getVideoUrl()),positionx,1);
                //resume tasks needing this permission
            }
        }else if(requestCode==223){
            if(grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED){
                showLog(""+TAG+"Permission: "+permissions[0]+ "was "+grantResults[0]);
                downloadRequests(0);
//                adapter.downloadPDFWithProgressBar(list.get(positionx).getDownloadUrl(),"anyNews_+"+list.get(positionx).getPostId()+".pdf",positionx,0);
                //resume tasks needing this permission
            }
        }

    }
    public static String getMimeType(String url) {
        String type = null;
        String[] array=url.split("/");
        String data=url.substring(url.lastIndexOf("/") + 1);
        data=data.substring(data.lastIndexOf(".") + 1);
        String extension = MimeTypeMap.getFileExtensionFromUrl(url);
        if (extension != null) {
            type = MimeTypeMap.getSingleton().getMimeTypeFromExtension(extension);
        }
        showLog("type:::::::"+type);
        showLog("data:::::::"+data);
        return data;
    }
    boolean loadingOnOverFlip =true;
    @Override
    public void onOverFlip(FlipView v, OverFlipMode mode, boolean overFlippingPrevious, float overFlipDistance, float flipDistancePerPage) {
        Logone.i("onoverflip", "overFlipDistance = " + overFlipDistance);
        showLog("onOverFlip::overFlipDistance:"+ overFlipDistance);
        showLog("onOverFlip::flipDistancePerPage:"+ flipDistancePerPage);
        if (list == null) {
            return;
        }
        showLog("onOverFlip::getPageCount:"+ v.getPageCount());
        showLog("onOverFlip::size:"+ list.size());
        showLog("onOverFlip::positionx:"+ positionx);
        showLog("onOverFlip::positionx:"+((list.size()-1)==positionx));

        if(v.getPageCount()==list.size() && (list.size()-1)==positionx && loadingOnOverFlip && overFlipDistance>0){
            if (!isApiRequested && feedHasMorePages()) {
                no_article_message = "Please wait while loading ...";
                ShowNews_Data_Values(category_id, 3);
                Toasty.info(getApplicationContext(), no_article_message, Toast.LENGTH_SHORT, true).show();
            } else if (isDataParsed && "No articles to read further".equals(no_article_message)) {
                Toasty.info(getApplicationContext(), no_article_message, Toast.LENGTH_SHORT, true).show();
            } else if (isApiRequested) {
                Toasty.info(getApplicationContext(), no_article_message, Toast.LENGTH_SHORT, true).show();
            }
            loadingOnOverFlip = false;
        }
        new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                loadingOnOverFlip =true;
            }
        },1500);



    }

    @Override
    public void flipfinsh() {
        // Pull-to-reload at page 0 — refresh the active feed only (main/local/special/flash/category).
        if (isFinishing() || isDestroyed()) {
            return;
        }
        if (closeCommentsOverlay()) {
            return;
        }
        if (isDailyUpdatesMode() || isCalendarMode() || isSearchFeedActive()) {
            return;
        }
        if (positionx != 0) {
            return;
        }
        reloadCurrentFeedFromPullToRefresh();
    }

    @Override
    protected void onRestart() {
        super.onRestart();
        //navigation_stricker.setCheckable(true);
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        try {
            setIntent(intent);
            handleFooterTabExtra(intent);
            if (MyFirebaseMessagingService.isPushNotificationTapIntent(intent)) {
                pushNotificationTapAckEligible = true;
                PushOpenAckHelper.clearSessionAckDedup();
            } else {
                pushNotificationTapAckEligible = false;
            }
            handleWarmPushOpen(intent);
            if (!searchSession.hasSearchExtra(intent)) {
                handleWarmCategoryOpen(intent);
            }
            searchSession.applyFromIntent(intent);
        } catch (Exception e) {
            Logone.w("HomePage", "onNewIntent failed", e);
        }
    }

    /**
     * Profile / search category chip while Home is warm ({@code singleTop} +
     * {@code CLEAR_TOP}). Without this, {@link #onCreate} does not run and the feed
     * stays on Main.
     */
    private void handleWarmCategoryOpen(@Nullable Intent intent) {
        if (intent == null || isHomeWarmPushTap(intent)) {
            return;
        }
        String sessionId = intent.getStringExtra("EXTRA_SESSION_ID");
        if (sessionId == null
                || sessionId.trim().isEmpty()
                || "null".equalsIgnoreCase(sessionId.trim())) {
            return;
        }
        int cat;
        try {
            cat = Integer.parseInt(sessionId.trim());
        } catch (NumberFormatException e) {
            showLog("handleWarmCategoryOpen invalid session: " + sessionId);
            return;
        }
        if (cat <= 0) {
            return;
        }
        try {
            String catName = intent.getStringExtra(EXTRA_CATEGORY_NAME);
            if (catName != null && !catName.trim().isEmpty()) {
                SharedPrefsData.putString(
                        HomePage.this, Constants.CategoryName, catName.trim(), Constants.PREF_NAME);
            }
            SharedPrefsData.putInt(
                    HomePage.this, Constants.CategoryID, cat, Constants.PREF_NAME);
        } catch (Exception ignored) {
        }
        intent.removeExtra("EXTRA_SESSION_ID");
        intent.removeExtra(EXTRA_CATEGORY_NAME);
        if (cat == category_id
                && adapter != null
                && flipperAdapterCategoryId == cat
                && list != null
                && !list.isEmpty()) {
            return;
        }
        performProfileCategoryFeedOpen(cat);
    }

    /** Profile/search category: reset flip state and load the category feed. */
    private void performProfileCategoryFeedOpen(int cat) {
        if (isFinishing() || isDestroyed()) {
            return;
        }
        category_id = cat;
        isFromLocalArticles = false;
        flashNewsModeActive = false;
        localFeedFromDailyUpdates = false;
        showLog("isUnreadPostsSelected set to false #profile_category");
        setFeedModeFlags(false, false);
        try {
            hideHomeDailyUpdatesMode();
            hideHomeCalendarMode();
            hideLocalFeedChromeThin();
            selectFooterTabWithoutMotion(R.id.navigation_home);
        } catch (Exception ignored) {
        }
        showHomeFeedLoadingReveal();
        if (layout_with_data != null) {
            layout_with_data.setVisibility(View.GONE);
        }
        resetFeedCursorsPreservingCategory(cat);
        adapter = null;
        flipperAdapterCategoryId = Integer.MIN_VALUE;
        final Runnable load = () -> {
            if (isFinishing() || isDestroyed()) {
                return;
            }
            try {
                inlist(cat);
            } catch (Exception e) {
                Logone.w("HomePage", "performProfileCategoryFeedOpen", e);
            }
        };
        try {
            if (bottomNavigationView != null) {
                bottomNavigationView.post(load);
            } else {
                load.run();
            }
        } catch (Exception e) {
            load.run();
        }
    }

    private int flipperAdapterCategoryId = Integer.MIN_VALUE;

    private void resetFeedCursorsPreservingCategory(int cat) {
        try {
            destroyLoadedNativeAds();
            if (nativeGoogleAdArray != null) {
                nativeGoogleAdArray.clear();
            }
            if (nativeFBAdArray != null) {
                nativeFBAdArray.clear();
            }
            synchronized (feedNativeAdSeatsInFlight) {
                feedNativeAdSeatsInFlight.clear();
            }
            synchronized (feedNativeAttemptedReqPos) {
                feedNativeAttemptedReqPos.clear();
            }
            feedSeenPostIds.clear();
            listAllArticlesGen++;
            if (list != null) {
                list.clear();
            } else {
                list = new ArrayList<>();
            }
            R2MainFeedHelper.cancelInflightFetches();
            R2PushOpenHelper.cancelInflightFetches();
            R2PostHelper.cancelInflightFetches();
            clearMainPublicEdgePage0Satisfied();
            cancelListAllArticlesCall();
            SHARE_ID = 0;
            SHARE_REDIRECT_ID = "0";
            DATAFROM2G = "0";
            last_post_id = 0;
            skip = 0;
            actual_skip = 0;
            positionx = 0;
            ppi = 0;
            requestSize = 0;
            feedCurrentPage = 0;
            isApiRequested = false;
            isDataParsed = true;
            no_article_message = "Please wait while loading ...";
            isFromLocalArticles = false;
            category_id = cat;
            nativeFBAdList = new ArrayList<>();
            try {
                if (mFlipView != null) {
                    mFlipView.resetSeatForNewFeed();
                }
            } catch (Exception ignored) {
            }
        } catch (Exception ignored) {
        }
    }

    @NonNull
    private String resolveCategoryFeedTitle() {
        try {
            String fromIntent = getIntent() != null
                    ? getIntent().getStringExtra(EXTRA_CATEGORY_NAME) : null;
            if (fromIntent != null && !fromIntent.trim().isEmpty()) {
                return fromIntent.trim();
            }
            String saved = SharedPrefsData.getString(
                    HomePage.this, Constants.CategoryName, Constants.PREF_NAME);
            if (saved != null && !saved.trim().isEmpty() && !"null".equalsIgnoreCase(saved)) {
                return saved.trim();
            }
        } catch (Exception ignored) {
        }
        try {
            if (languageModelResponse != null && languageModelResponse.getData() != null) {
                return languageModelResponse.getData().getMyFeed().toString();
            }
        } catch (Exception ignored) {
        }
        return "";
    }

    /**
     * FCM tray tap while Home is already alive ({@code singleTop} +
     * {@code CLEAR_TOP}). Pins sticky {@code push_post_id} and reloads page-0
     * so {@code List_All_Articles} records the admin push Open.
     */
    private void handleWarmPushOpen(@Nullable Intent intent) {
        if (intent == null) {
            return;
        }
        // Share deep-link while Home is alive: pin SHARE_ID and page-0 seat.
        if (!isHomeWarmPushTap(intent) && applyWarmShareRedirect(intent)) {
            reloadFeedForWarmPushOpen();
            return;
        }
        if (!isHomeWarmPushTap(intent)) {
            return;
        }
        String pushId = MyFirebaseMessagingService.resolvePushPostId(this, intent);
        if (!isNumericPushId(pushId)) {
            if (MyFirebaseMessagingService.isHistoryLauncherFallback(this, intent)) {
                pushId = MyFirebaseMessagingService.resolveHistoryDisplayedTitle(this, intent);
            }
        }
        if (!isNumericPushId(pushId)) {
            return;
        }
        pushId = pushId.trim();
        try {
            MyFirebaseMessagingService.dismissOpenedPush(this, intent);
        } catch (Exception ignored) {
        }
        pushUpdatedID = pushId;
        pushNotificationTapAckEligible = true;
        PushOpenAckHelper.clearSessionAckDedup();
        absorbPushFeedRouting(intent);
        try {
            String rewards = intent.getStringExtra("TITLE_REWARDS");
            if (rewards != null && !rewards.isEmpty() && !"null".equalsIgnoreCase(rewards)) {
                TITLE_REWARDS = rewards;
            }
            String data2g = intent.getStringExtra("DATAFROM2G");
            if (data2g != null && !"null".equalsIgnoreCase(data2g)) {
                DATAFROM2G = data2g;
            }
        } catch (Exception ignored) {
        }
        // Push owns seating — clear share pin so the push card is page 0.
        SHARE_REDIRECT_ID = "";
        SHARE_ID = 0;
        try {
            SharedPrefsData.putString(
                    getApplicationContext(),
                    Constants.PENDING_PUSH_POST,
                    pushId,
                    Constants.PREF_NAME);
        } catch (Exception ignored) {
        }
        if (TITLE_REWARDS != null && TITLE_REWARDS.contains("rewards")) {
            try {
                Intent profile = new Intent(HomePage.this, newProfileDetails.class);
                if (getApplicationContext() != null
                        && getApplicationContext().getPackageName().equals(BuildConfig.APPLICATION_ID)) {
                    startActivity(profile);
                }
            } catch (Exception ignored) {
            }
            return;
        }
        reloadFeedForWarmPushOpen();
    }

    /**
     * Thin share seating: read SHARE_REDIRECT_ID from a warm intent and pin
     * {@link #SHARE_ID} so List_All_Articles returns that card first.
     *
     * @return true when a numeric share id was applied
     */
    private boolean applyWarmShareRedirect(@Nullable Intent intent) {
        if (intent == null || isFinishing() || isDestroyed()) {
            return false;
        }
        String shareRaw = null;
        try {
            shareRaw = intent.getStringExtra("SHARE_REDIRECT_ID");
        } catch (Exception ignored) {
        }
        if (shareRaw == null || shareRaw.isEmpty() || "null".equalsIgnoreCase(shareRaw)) {
            return false;
        }
        long shareId;
        try {
            shareId = Long.parseLong(shareRaw.trim());
        } catch (Exception e) {
            return false;
        }
        if (shareId <= 0L) {
            return false;
        }
        SHARE_REDIRECT_ID = shareRaw.trim();
        SHARE_ID = shareId;
        pushNotificationTapAckEligible = false;
        // Avoid fighting push pin with the same id as TITLE.
        pushUpdatedID = "0";
        TITLE_VALUE = 0;
        try {
            SharedPrefsData.putString(
                    getApplicationContext(),
                    Constants.PENDING_PUSH_POST,
                    "",
                    Constants.PREF_NAME);
        } catch (Exception ignored) {
        }
        showLog("HomePage warm share seat SHARE_ID=" + SHARE_ID);
        return true;
    }

    private void reloadFeedForWarmPushOpen() {
        try {
            if (isFinishing() || isDestroyed()) {
                return;
            }
            resetFeedNativeAdPoolForFeedReload();
            if (shouldOpenLocalFeedForPush()) {
                reloadFeedForLocalPushOpen();
                return;
            }
            explicitSpecialOpen = false;
            specialFeedModeActive = false;
            setFeedModeFlags(false, false);
            flashNewsModeActive = false;
            localFeedFromDailyUpdates = false;
            try {
                hideHomeDailyUpdatesMode();
                hideHomeCalendarMode();
                hideLocalFeedChromeThin();
                LanguageFeedInvalidator.clearDailyUpdatesHubRestore(this);
            } catch (Exception ignored) {
            }
            listAllArticlesGen++;
            R2MainFeedHelper.cancelInflightFetches();
            R2PushOpenHelper.cancelInflightFetches();
            R2PostHelper.cancelInflightFetches();
            cancelListAllArticlesCall();
            clearMainPublicEdgePage0Satisfied();
            try {
                selectFooterTabWithoutMotion(R.id.navigation_home);
                syncFooterTabToFeedMode();
            } catch (Exception ignored) {
            }
            try {
                if (mFlipView != null) {
                    mFlipView.setVisibility(View.VISIBLE);
                }
                if (comment_page != null) {
                    comment_page.setVisibility(View.GONE);
                }
                if (post_news_scrren != null) {
                    post_news_scrren.setVisibility(View.GONE);
                }
            } catch (Exception ignored) {
            }
            last_post_id = 0;
            skip = 0;
            actual_skip = 0;
            category_id = 0;
            isFromLocalArticles = false;
            positionx = 0;
            ppi = 0;
            TITLE_VALUE = 0;
            try {
                if (pushUpdatedID != null
                        && !pushUpdatedID.isEmpty()
                        && !"0".equals(pushUpdatedID)
                        && !"null".equalsIgnoreCase(pushUpdatedID)) {
                    TITLE_VALUE = Integer.parseInt(pushUpdatedID.trim());
                }
            } catch (Exception ignored) {
            }
            try {
                if (mFlipView != null) {
                    mFlipView.resetSeatForNewFeed();
                }
            } catch (Exception ignored) {
            }
            showLog("HomePage warm open reload push=" + pushUpdatedID
                    + " share=" + SHARE_ID);
            feedSeenPostIds.clear();
            showFeedPage0PendingUi();
            inlist(0);
        } catch (Exception e) {
            Logone.w("HomePage", "reloadFeedForWarmPushOpen failed", e);
        }
    }

    /** Tray tap — not a generic launcher relaunch; TITLE alone is too broad. */
    private static boolean isHomeWarmPushTap(@Nullable Intent intent) {
        return MyFirebaseMessagingService.isPushNotificationTapIntent(intent);
    }

    private void absorbPushFeedRouting(@Nullable Intent intent) {
        if (!MyFirebaseMessagingService.isPushNotificationTapIntent(intent)) {
            clearPushFeedRouting();
            return;
        }
        MyFirebaseMessagingService.PushOpenFeedTarget target =
                MyFirebaseMessagingService.resolvePushFeedTarget(intent);
        pushOpenLocalFeed = target.local;
        pushOpenStateId = target.stateId;
        pushOpenDistId = target.distId;
    }

    private void clearPushFeedRouting() {
        pushOpenLocalFeed = false;
        pushOpenStateId = 0;
        pushOpenDistId = 0;
    }

    private boolean shouldOpenLocalFeedForPush() {
        return pushOpenLocalFeed
                && pushOpenStateId > 0
                && pushOpenDistId > 0
                && resolvePushPostIdForFeed() > 0L;
    }

    private void applyLocalTabChromeForPush() {
        try {
            un_selected_local.setVisibility(View.GONE);
            selected_local.setVisibility(View.VISIBLE);
            un_selected_my_feed.setVisibility(View.VISIBLE);
            selected_my_feed.setVisibility(View.GONE);
            showLocalFeedChromeThin();
        } catch (Exception ignored) {
        }
    }

    /** Local desk + sticky pin after {@link #beginLocalDistrictFeedOpen}. */
    private void prepareLocalPushFeedOpen(boolean warmReload) {
        applyLocalTabChromeForPush();
        if (warmReload) {
            beginLocalDistrictFeedOpen(false);
        }
        category_id = -1;
        isFromLocalArticles = true;
        try {
            if (pushUpdatedID != null
                    && !pushUpdatedID.isEmpty()
                    && !"0".equals(pushUpdatedID)
                    && !"null".equalsIgnoreCase(pushUpdatedID)) {
                TITLE_VALUE = Integer.parseInt(pushUpdatedID.trim());
            }
        } catch (Exception ignored) {
        }
    }

    private void reloadFeedForLocalPushOpen() {
        try {
            if (isFinishing() || isDestroyed()) {
                return;
            }
            resetFeedNativeAdPoolForFeedReload();
            explicitSpecialOpen = false;
            specialFeedModeActive = false;
            setFeedModeFlags(false, false);
            flashNewsModeActive = false;
            localFeedFromDailyUpdates = false;
            try {
                hideHomeDailyUpdatesMode();
                hideHomeCalendarMode();
                LanguageFeedInvalidator.clearDailyUpdatesHubRestore(this);
            } catch (Exception ignored) {
            }
            listAllArticlesGen++;
            R2MainFeedHelper.cancelInflightFetches();
            R2PushOpenHelper.cancelInflightFetches();
            R2PostHelper.cancelInflightFetches();
            cancelListAllArticlesCall();
            clearMainPublicEdgePage0Satisfied();
            try {
                selectFooterTabWithoutMotion(R.id.navigation_home);
                syncFooterTabToFeedMode();
            } catch (Exception ignored) {
            }
            try {
                if (mFlipView != null) {
                    mFlipView.setVisibility(View.VISIBLE);
                }
                if (comment_page != null) {
                    comment_page.setVisibility(View.GONE);
                }
                if (post_news_scrren != null) {
                    post_news_scrren.setVisibility(View.GONE);
                }
            } catch (Exception ignored) {
            }
            last_post_id = 0;
            skip = 0;
            actual_skip = 0;
            positionx = 0;
            ppi = 0;
            SHARE_REDIRECT_ID = "";
            SHARE_ID = 0;
            prepareLocalPushFeedOpen(true);
            try {
                if (mFlipView != null) {
                    mFlipView.resetSeatForNewFeed();
                }
            } catch (Exception ignored) {
            }
            showLog(
                    "HomePage warm local push reload push="
                            + pushUpdatedID
                            + " geo="
                            + pushOpenStateId
                            + "_"
                            + pushOpenDistId);
            feedSeenPostIds.clear();
            showFeedPage0PendingUi();
            inlist(-1);
        } catch (Exception e) {
            Logone.w("HomePage", "reloadFeedForLocalPushOpen failed", e);
        }
    }

    /**
     * Drop stale {@code TITLE} on cold start unless this launch is a verified
     * push tap (notification / OPEN_PUSH / push URI).
     */
    private void applyLaunchPushStickyState(@Nullable Intent intent) {
        if (MyFirebaseMessagingService.isPushNotificationTapIntent(intent)) {
            String pushId = MyFirebaseMessagingService.resolvePushPostId(this, intent);
            if (isNumericPushId(pushId)) {
                pushUpdatedID = pushId.trim();
                pushNotificationTapAckEligible = true;
                absorbPushFeedRouting(intent);
                return;
            }
        }
        if (MyFirebaseMessagingService.isHistoryLauncherFallback(this, intent)) {
            String pushId = MyFirebaseMessagingService.resolveHistoryDisplayedTitle(this, intent);
            if (!isNumericPushId(pushId)) {
                pushId = MyFirebaseMessagingService.resolvePushPostId(this, intent);
            }
            if (isNumericPushId(pushId)) {
                pushUpdatedID = pushId.trim();
                pushNotificationTapAckEligible = true;
                absorbPushFeedRouting(intent);
                return;
            }
        }
        pushNotificationTapAckEligible = false;
        pushUpdatedID = "0";
        TITLE_VALUE = 0;
        clearPushFeedRouting();
    }

    private boolean shouldRecordPushOpenAck(long postId) {
        if (!pushNotificationTapAckEligible || postId <= 0L) {
            return false;
        }
        if (isShareOnlyStickyOpen()) {
            return false;
        }
        if (!isPushStickyFeedOpen() || resolvePushPostIdForFeed() != postId) {
            return false;
        }
        return MyFirebaseMessagingService.isPushNotificationTapIntent(getIntent());
    }

    private static boolean isFcmPushIntentUri(@Nullable Uri uri) {
        if (uri == null) {
            return false;
        }
        return "anynews".equalsIgnoreCase(uri.getScheme())
                && "push".equalsIgnoreCase(uri.getHost());
    }

    private static boolean isNumericPushId(@Nullable String raw) {
        if (raw == null) {
            return false;
        }
        try {
            return Long.parseLong(raw.trim()) > 0L;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    public void setStaticData() {

        try {
            allsharedpreference = new Allsharedpreference(HomePage.this);
            String Translation = allsharedpreference.getShared_String(Allsharedpreference.Translator);
            if (Translation != null
                    && !Translation.isEmpty()
                    && !Translation.equals(cachedTranslatorJson)) {
                cachedTranslatorJson = Translation;
                cachedTranslatorResponse =
                        new Gson().fromJson(Translation, LanguageModelResponse.class);
            } else if (Translation == null || Translation.isEmpty()) {
                cachedTranslatorJson = null;
                cachedTranslatorResponse = null;
            }
            languageModelResponse = cachedTranslatorResponse;

            if (languageModelResponse != null && languageModelResponse.getData() != null) {
                my_feed.setText("" + languageModelResponse.getData().getMyFeed());
                my_feed_text.setText("" + languageModelResponse.getData().getMyFeed());

                try {
                    FooterTabLabels.apply(this, bottomNavigationView, languageModelResponse.getData());
                } catch (Exception ignored) {
                }
                fab_fullpost.setText("" + languageModelResponse.getData().getFullPost());
                fab_video.setText("" + languageModelResponse.getData().getVideoPost());
                fab_article.setText("" + languageModelResponse.getData().getArticle());
                nodatascreen.setText("" + languageModelResponse.getData().getNoData());
                leave_comment_white.setHint("" + languageModelResponse.getData().getWriteComments());
            }

        } catch (NullPointerException e) {
            e.printStackTrace();
        }


    }

    public BroadcastReceiver WRITER_FOLLOWER = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {

            writer_follow = findViewById(R.id.writer_follow);
            writer_follower = findViewById(R.id.writer_follower);
            test_folloew = findViewById(R.id.test_folloew);

            showLog("WRITER_FOLLOWER 1 :positionx:"+positionx);

            if (list!=null && list.size()>0 && list.get(positionx).getIsFollow() == 0) {


                for (int i = 0; i < list.size(); i++) {

                    showLog(list.get(i).getTitle() + ": Title " + list.get(i).getIsFollow());


                    if (list.get(positionx).getWriterName().equals(list.get(i).getWriterName())) {
                        ModelClass.Datum datum_1 =list.get(i);
//
//                        datum_1.setLikeStatus(list.get(i).getLikeStatus());
//                        datum_1.setTitle(list.get(i).getTitle());
//                        datum_1.setDescription(list.get(i).getDescription());
//                        datum_1.setCategoryId(list.get(i).getCategoryId());
//                        datum_1.setPostType(list.get(i).getPostType());
//                        datum_1.setMediaType(list.get(i).getMediaType());
//                        datum_1.setImages(list.get(i).getImages());
//                        datum_1.setVideos(list.get(i).getVideos());
//                        datum_1.setVideoUrl(list.get(i).getVideoUrl());
//                        datum_1.setThumbnail(list.get(i).getThumbnail());
//                        datum_1.setPublishedTime(list.get(i).getPublishedTime());
//                        datum_1.setShares(list.get(i).getShares());
//                        datum_1.setDownloads(list.get(i).getDownloads());
//                        datum_1.setStickyPosition(list.get(i).getStickyPosition());
//                        datum_1.setDownloads(list.get(i).getDownloads());
//                        datum_1.setCommentsFlag(list.get(i).getCommentsFlag());
//                        datum_1.setWriterType(list.get(i).getWriterType());
//                        datum_1.setShareLink(list.get(i).getShareLink());
//                        datum_1.setBackgroundImage(list.get(i).getBackgroundImage());
//                        datum_1.setPostId(list.get(i).getPostId());
//                        datum_1.setWriterId(list.get(i).getWriterId());
//                        datum_1.setSubPostId(list.get(i).getSubPostId());
//                        datum_1.setWriterName(list.get(i).getWriterName());
//                        datum_1.setWriterType(list.get(i).getWriterType());
//                        datum_1.setRole(list.get(i).getRole());
//
//                        datum_1.setIs_source(list.get(i).getIs_source());
//                        datum_1.setSource_link(list.get(i).getSource_link());
//                        datum_1.setStrip_content(list.get(i).getStrip_content());
//                        datum_1.setWriterProfile(list.get(i).getWriterProfile());
//                        datum_1.setWeb_url(list.get(i).getWeb_url());
//                        datum_1.setThumbnail(list.get(i).getThumbnail());

                        datum_1.setIsFollow(1);
                        list.set(i, datum_1);
                        showLog(list.get(i).getTitle() + ": Title " + list.get(i).getIsFollow());
                        try{
                            test_folloew.setText("Following");
                            writer_follow.setVisibility(View.GONE);
                            writer_follower.setVisibility(View.VISIBLE);
                        }catch (Exception e){
                            e.printStackTrace();
                        }



                    }


                }


            } else {


                for (int j = 0; j < list.size(); j++) {


                    if (list.get(positionx).getWriterName().equals(list.get(j).getWriterName())) {
                        ModelClass.Datum datum_1 = list.get(j);
//
//                        datum_1.setLikeStatus(list.get(j).getLikeStatus());
//                        datum_1.setTitle(list.get(j).getTitle());
//                        datum_1.setDescription(list.get(j).getDescription());
//                        datum_1.setCategoryId(list.get(j).getCategoryId());
//                        datum_1.setPostType(list.get(j).getPostType());
//                        datum_1.setMediaType(list.get(j).getMediaType());
//                        datum_1.setImages(list.get(j).getImages());
//                        datum_1.setVideos(list.get(j).getVideos());
//                        datum_1.setVideoUrl(list.get(j).getVideoUrl());
//                        datum_1.setThumbnail(list.get(j).getThumbnail());
//                        datum_1.setPublishedTime(list.get(j).getPublishedTime());
//                        datum_1.setShares(list.get(j).getShares());
//                        datum_1.setDownloads(list.get(j).getDownloads());
//                        datum_1.setStickyPosition(list.get(j).getStickyPosition());
//                        datum_1.setDownloads(list.get(j).getDownloads());
//                        datum_1.setCommentsFlag(list.get(j).getCommentsFlag());
//                        datum_1.setWriterType(list.get(j).getWriterType());
//                        datum_1.setShareLink(list.get(j).getShareLink());
//                        datum_1.setBackgroundImage(list.get(j).getBackgroundImage());
//                        datum_1.setPostId(list.get(j).getPostId());
//                        datum_1.setWriterId(list.get(j).getWriterId());
//                        datum_1.setSubPostId(list.get(j).getSubPostId());
//                        datum_1.setWriterName(list.get(j).getWriterName());
//                        datum_1.setWriterType(list.get(j).getWriterType());
//                        datum_1.setRole(list.get(j).getRole());
//
//                        datum_1.setIs_source(list.get(j).getIs_source());
//                        datum_1.setSource_link(list.get(j).getSource_link());
//                        datum_1.setStrip_content(list.get(j).getStrip_content());
//                        datum_1.setWriterProfile(list.get(j).getWriterProfile());
//                        datum_1.setWeb_url(list.get(j).getWeb_url());
//                        datum_1.setThumbnail(list.get(j).getThumbnail());
                        datum_1.setIsFollow(0);

                        list.set(j, datum_1);

                        try{
                            if(test_folloew!=null){
                                test_folloew.setText("Follow");
                            }
                            writer_follow.setVisibility(View.VISIBLE);
                            writer_follower.setVisibility(View.GONE);
                        }catch (Exception e){
                            e.printStackTrace();
                        }



                    }

                }

            }

        }

    };



    public BroadcastReceiver WRITER_FOLLOW = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            try {


                writer_follow = findViewById(R.id.writer_follow);
                writer_follower = findViewById(R.id.writer_follower);
                test_folloew = mFlipView.getChildAt(ppi).findViewById(R.id.test_folloew);
                showLog("WRITER_FOLLOW positionx:"+positionx);

                if (list!=null && list.size()>0 && list.get(positionx).getIsFollow() == 0) {

                    for (int i = 0; i < list.size(); i++) {


                        if (list.get(positionx).getWriterName().equals(list.get(i).getWriterName())) {
                            ModelClass.Datum datum_1 = list.get(i);

//                        datum_1.setLikeStatus(list.get(i).getLikeStatus());
//                        datum_1.setTitle(list.get(i).getTitle());
//                        datum_1.setDescription(list.get(i).getDescription());
//                        datum_1.setCategoryId(list.get(i).getCategoryId());
//                        datum_1.setPostType(list.get(i).getPostType());
//                        datum_1.setMediaType(list.get(i).getMediaType());
//                        datum_1.setImages(list.get(i).getImages());
//                        datum_1.setVideos(list.get(i).getVideos());
//                        datum_1.setVideoUrl(list.get(i).getVideoUrl());
//                        datum_1.setThumbnail(list.get(i).getThumbnail());
//                        datum_1.setPublishedTime(list.get(i).getPublishedTime());
//                        datum_1.setShares(list.get(i).getShares());
//                        datum_1.setDownloads(list.get(i).getDownloads());
//                        datum_1.setStickyPosition(list.get(i).getStickyPosition());
//                        datum_1.setDownloads(list.get(i).getDownloads());
//                        datum_1.setCommentsFlag(list.get(i).getCommentsFlag());
//                        datum_1.setWriterType(list.get(i).getWriterType());
//                        datum_1.setShareLink(list.get(i).getShareLink());
//                        datum_1.setBackgroundImage(list.get(i).getBackgroundImage());
//                        datum_1.setPostId(list.get(i).getPostId());
//                        datum_1.setWriterId(list.get(i).getWriterId());
//                        datum_1.setSubPostId(list.get(i).getSubPostId());
//                        datum_1.setWriterName(list.get(i).getWriterName());
//                        datum_1.setWriterType(list.get(i).getWriterType());
//                        datum_1.setRole(list.get(i).getRole());
//
//                        datum_1.setIs_source(list.get(i).getIs_source());
//                        datum_1.setSource_link(list.get(i).getSource_link());
//                        datum_1.setStrip_content(list.get(i).getStrip_content());
//                        datum_1.setWriterProfile(list.get(i).getWriterProfile());

                            datum_1.setIsFollow(1);
                            list.set(i, datum_1);
                            showLog(list.get(i).getTitle() + ": Title " + list.get(i).getIsFollow());
                            try{
                                writer_follow.setVisibility(View.GONE);
                                writer_follower.setVisibility(View.VISIBLE);
                                test_folloew.setText("Following");
                            }catch (Exception e){
                                e.printStackTrace();
                            }


                        }


                    }


                } else {

                    for (int j = 0; j < list.size(); j++) {


                        if (list.get(positionx).getWriterName().equals(list.get(j).getWriterName())) {
                            ModelClass.Datum datum_1 = list.get(j);

//                        datum_1.setLikeStatus(list.get(j).getLikeStatus());
//                        datum_1.setTitle(list.get(j).getTitle());
//                        datum_1.setDescription(list.get(j).getDescription());
//                        datum_1.setCategoryId(list.get(j).getCategoryId());
//                        datum_1.setPostType(list.get(j).getPostType());
//                        datum_1.setMediaType(list.get(j).getMediaType());
//                        datum_1.setImages(list.get(j).getImages());
//                        datum_1.setVideos(list.get(j).getVideos());
//                        datum_1.setVideoUrl(list.get(j).getVideoUrl());
//                        datum_1.setThumbnail(list.get(j).getThumbnail());
//                        datum_1.setPublishedTime(list.get(j).getPublishedTime());
//                        datum_1.setShares(list.get(j).getShares());
//                        datum_1.setDownloads(list.get(j).getDownloads());
//                        datum_1.setStickyPosition(list.get(j).getStickyPosition());
//                        datum_1.setDownloads(list.get(j).getDownloads());
//                        datum_1.setCommentsFlag(list.get(j).getCommentsFlag());
//                        datum_1.setWriterType(list.get(j).getWriterType());
//                        datum_1.setShareLink(list.get(j).getShareLink());
//                        datum_1.setBackgroundImage(list.get(j).getBackgroundImage());
//                        datum_1.setPostId(list.get(j).getPostId());
//                        datum_1.setWriterId(list.get(j).getWriterId());
//                        datum_1.setSubPostId(list.get(j).getSubPostId());
//                        datum_1.setWriterName(list.get(j).getWriterName());
//                        datum_1.setWriterType(list.get(j).getWriterType());
//                        datum_1.setRole(list.get(j).getRole());
//
//                        datum_1.setIs_source(list.get(j).getIs_source());
//                        datum_1.setSource_link(list.get(j).getSource_link());
//                        datum_1.setStrip_content(list.get(j).getStrip_content());
//                        datum_1.setWriterProfile(list.get(j).getWriterProfile());

                            datum_1.setIsFollow(0);

                            list.set(j, datum_1);
                            try{
                                test_folloew.setText("Follow");
                                writer_follow.setVisibility(View.VISIBLE);
                                writer_follower.setVisibility(View.GONE);
                            }catch (Exception e){
                                e.printStackTrace();
                            }


                        }

                    }
                }

            }catch (Exception e){
                e.printStackTrace();
            }
        }

    };
    public BroadcastReceiver SURVEY_STATUS = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {

            if (list.get(positionx).getSurveyStatus() == 0) {


                for (int i = 0; i < list.size(); i++) {

                    if (list.get(positionx).getSurveyStatus().equals(list.get(i).getSurveyStatus())) {
                        ModelClass.Datum datum_1 =list.get(i);

//                        datum_1.setLikeStatus(list.get(i).getLikeStatus());
//                        datum_1.setTitle(list.get(i).getTitle());
//                        datum_1.setDescription(list.get(i).getDescription());
//                        datum_1.setCategoryId(list.get(i).getCategoryId());
//                        datum_1.setPostType(list.get(i).getPostType());
//                        datum_1.setMediaType(list.get(i).getMediaType());
//                        datum_1.setImages(list.get(i).getImages());
//                        datum_1.setVideos(list.get(i).getVideos());
//                        datum_1.setVideoUrl(list.get(i).getVideoUrl());
//                        datum_1.setThumbnail(list.get(i).getThumbnail());
//                        datum_1.setPublishedTime(list.get(i).getPublishedTime());
//                        datum_1.setShares(list.get(i).getShares());
//                        datum_1.setDownloads(list.get(i).getDownloads());
//                        datum_1.setStickyPosition(list.get(i).getStickyPosition());
//                        datum_1.setDownloads(list.get(i).getDownloads());
//                        datum_1.setCommentsFlag(list.get(i).getCommentsFlag());
//                        datum_1.setWriterType(list.get(i).getWriterType());
//                        datum_1.setShareLink(list.get(i).getShareLink());
//                        datum_1.setBackgroundImage(list.get(i).getBackgroundImage());
//                        datum_1.setPostId(list.get(i).getPostId());
//                        datum_1.setWriterId(list.get(i).getWriterId());
//                        datum_1.setSubPostId(list.get(i).getSubPostId());
//                        datum_1.setWriterName(list.get(i).getWriterName());
//                        datum_1.setWriterType(list.get(i).getWriterType());
//                        datum_1.setRole(list.get(i).getRole());
                        datum_1.setIsFollow(1);
                        list.set(i, datum_1);
                        showLog(list.get(i).getTitle() + ": Title " + list.get(i).getIsFollow());
                    }

                }

            } else {

                for (int j = 0; j < list.size(); j++) {

                    if (list.get(positionx).getSurveyStatus().equals(list.get(j).getSurveyStatus())) {

                        ModelClass.Datum datum_1 =list.get(j);

//                        datum_1.setLikeStatus(list.get(j).getLikeStatus());
//                        datum_1.setTitle(list.get(j).getTitle());
//                        datum_1.setDescription(list.get(j).getDescription());
//                        datum_1.setCategoryId(list.get(j).getCategoryId());
//                        datum_1.setPostType(list.get(j).getPostType());
//                        datum_1.setMediaType(list.get(j).getMediaType());
//                        datum_1.setImages(list.get(j).getImages());
//                        datum_1.setVideos(list.get(j).getVideos());
//                        datum_1.setVideoUrl(list.get(j).getVideoUrl());
//                        datum_1.setThumbnail(list.get(j).getThumbnail());
//                        datum_1.setPublishedTime(list.get(j).getPublishedTime());
//                        datum_1.setShares(list.get(j).getShares());
//                        datum_1.setDownloads(list.get(j).getDownloads());
//                        datum_1.setStickyPosition(list.get(j).getStickyPosition());
//                        datum_1.setDownloads(list.get(j).getDownloads());
//                        datum_1.setCommentsFlag(list.get(j).getCommentsFlag());
//                        datum_1.setWriterType(list.get(j).getWriterType());
//                        datum_1.setShareLink(list.get(j).getShareLink());
//                        datum_1.setBackgroundImage(list.get(j).getBackgroundImage());
//                        datum_1.setPostId(list.get(j).getPostId());
//                        datum_1.setWriterId(list.get(j).getWriterId());
//                        datum_1.setSubPostId(list.get(j).getSubPostId());
//                        datum_1.setWriterName(list.get(j).getWriterName());
//                        datum_1.setWriterType(list.get(j).getWriterType());
//                        datum_1.setRole(list.get(j).getRole());
                        datum_1.setIsFollow(0);

                        list.set(j, datum_1);
                    }

                }
            }
        }

    };

    ActivityResultLauncher<Intent> postCommentActivityListerner = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            new ActivityResultCallback<ActivityResult>() {
                @Override
                public void onActivityResult(ActivityResult result) {
                    showLog("someActivityResultLauncher in home");
                    if (result.getResultCode() == Activity.RESULT_OK) {
                        // There are no request codes
                        Intent data = result.getData();
                        if(data!=null){
                            String emailID=data.getStringExtra(AccountManager.KEY_ACCOUNT_NAME);
                            showLog("EmailID"+emailID);
                            allsharedpreference.setEmailID(emailID);
                            postComment();
                        }else{
                            Toast.makeText(HomePage.this,"Unable to pickup the account please try again later..",Toast.LENGTH_SHORT).show();
                        }
                    }
                }
            });
    ActivityResultLauncher<Intent> someActivityResultLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            new ActivityResultCallback<ActivityResult>() {
                @Override
                public void onActivityResult(ActivityResult result) {
                    showLog("someActivityResultLauncher in home");
                    if (result.getResultCode() == Activity.RESULT_OK) {
                        // There are no request codes
                        Intent data = result.getData();
                        if(data!=null){
                            String emailID=data.getStringExtra(AccountManager.KEY_ACCOUNT_NAME);
                            showLog("EmailID"+emailID);
                            allsharedpreference.setEmailID(emailID);

                        }else{
                            Toast.makeText(HomePage.this,"Unable to pickup the account please try again later..",Toast.LENGTH_LONG).show();
                        }
                    }
                }
            });

    ActivityResultLauncher<IntentSenderRequest> playAppUpdateLauncher = registerForActivityResult(
            new ActivityResultContracts.StartIntentSenderForResult(),
            result -> {
                try {
                    if (playInAppUpdateHelper != null) {
                        playInAppUpdateHelper.resumeIfDownloaded();
                    }
                } catch (Exception ignored) {
                }
            });

    public BroadcastReceiver DIS_LIKE_PAGE = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            showLog("DIS LIKE " + list.get(positionx).getLikeStatus());

            try {

                if (list.get(positionx).getLikeStatus() == 0) {

                    showLog("DIS LIKE 00 " + list.get(positionx).getLikeStatus());

                    ModelClass.Datum datum = list.get(positionx);
                    datum.setLikeStatus(2);
//                    datum.setTitle(list.get(positionx).getTitle());
//                    datum.setDescription(list.get(positionx).getDescription());
//                    datum.setCategoryId(list.get(positionx).getCategoryId());
//                    datum.setPostType(list.get(positionx).getPostType());
//                    datum.setMediaType(list.get(positionx).getMediaType());
//                    datum.setImages(list.get(positionx).getImages());
//                    datum.setVideos(list.get(positionx).getVideos());
//                    datum.setVideoUrl(list.get(positionx).getVideoUrl());
//                    datum.setThumbnail(list.get(positionx).getThumbnail());
//                    datum.setPublishedTime(list.get(positionx).getPublishedTime());
//                    datum.setShares(list.get(positionx).getShares());
//                    datum.setDownloads(list.get(positionx).getDownloads());
//                    datum.setStickyPosition(list.get(positionx).getStickyPosition());
//                    datum.setDownloads(list.get(positionx).getDownloads());
//                    datum.setCommentsFlag(list.get(positionx).getCommentsFlag());
//                    datum.setWriterType(list.get(positionx).getWriterType());
//                    datum.setShareLink(list.get(positionx).getShareLink());
//                    datum.setBackgroundImage(list.get(positionx).getBackgroundImage());
//                    datum.setPostId(list.get(positionx).getPostId());
//                    datum.setWriterId(list.get(positionx).getWriterId());
//                    datum.setSubPostId(list.get(positionx).getSubPostId());
//                    datum.setWriterName(list.get(positionx).getWriterName());
//                    datum.setWriterType(list.get(positionx).getWriterType());
//                    datum.setRole(list.get(positionx).getRole());
//                    datum.setIsFollow(list.get(positionx).getIsFollow());

                    list.set(positionx, datum);

                    //half_image_dislike.setImageResource(R.drawable.ic_selected_dislike_icon);
                    half_image_like.setImageResource(R.drawable.ic_dislike_half_selected1);


                    countforshareanddownload(list.get(positionx).getPostId(), list.get(positionx).getSubPostId(), 2);


                } else if (list.get(positionx).getLikeStatus() == 2) {

                    showLog("DIS LIKE 22 " + list.get(positionx).getLikeStatus());


                    ModelClass.Datum datum = list.get(positionx);
                    datum.setLikeStatus(0);
//                    datum.setTitle(list.get(positionx).getTitle());
//                    datum.setDescription(list.get(positionx).getDescription());
//                    datum.setCategoryId(list.get(positionx).getCategoryId());
//                    datum.setPostType(list.get(positionx).getPostType());
//                    datum.setMediaType(list.get(positionx).getMediaType());
//                    datum.setImages(list.get(positionx).getImages());
//                    datum.setVideos(list.get(positionx).getVideos());
//                    datum.setVideoUrl(list.get(positionx).getVideoUrl());
//                    datum.setThumbnail(list.get(positionx).getThumbnail());
//                    datum.setPublishedTime(list.get(positionx).getPublishedTime());
//                    datum.setShares(list.get(positionx).getShares());
//                    datum.setDownloads(list.get(positionx).getDownloads());
//                    datum.setStickyPosition(list.get(positionx).getStickyPosition());
//                    datum.setDownloads(list.get(positionx).getDownloads());
//                    datum.setCommentsFlag(list.get(positionx).getCommentsFlag());
//                    datum.setWriterType(list.get(positionx).getWriterType());
//                    datum.setShareLink(list.get(positionx).getShareLink());
//                    datum.setBackgroundImage(list.get(positionx).getBackgroundImage());
//                    datum.setPostId(list.get(positionx).getPostId());
//                    datum.setWriterId(list.get(positionx).getWriterId());
//                    datum.setSubPostId(list.get(positionx).getSubPostId());
//                    datum.setWriterName(list.get(positionx).getWriterName());
//                    datum.setWriterType(list.get(positionx).getWriterType());
//                    datum.setRole(list.get(positionx).getRole());
//                    datum.setIsFollow(list.get(positionx).getIsFollow());

                    list.set(positionx, datum);


                    //half_image_dislike.setImageResource(R.drawable.ic_new_dislike_icon);


                    countforshareanddownload(list.get(positionx).getPostId(), list.get(positionx).getSubPostId(), 0);

                    //  countforshareanddownload(post_id,subPostId,0);

                } else if (list.get(positionx).getLikeStatus() == 1) {


                    ModelClass.Datum datum = new ModelClass.Datum();
                    datum.setLikeStatus(2);
                    datum.setTitle(list.get(positionx).getTitle());
                    datum.setDescription(list.get(positionx).getDescription());
                    datum.setCategoryId(list.get(positionx).getCategoryId());
                    datum.setPostType(list.get(positionx).getPostType());
                    datum.setMediaType(list.get(positionx).getMediaType());
                    datum.setImages(list.get(positionx).getImages());
                    datum.setVideos(list.get(positionx).getVideos());
                    datum.setVideoUrl(list.get(positionx).getVideoUrl());
                    datum.setThumbnail(list.get(positionx).getThumbnail());
                    datum.setPublishedTime(list.get(positionx).getPublishedTime());
                    datum.setShares(list.get(positionx).getShares());
                    datum.setDownloads(list.get(positionx).getDownloads());
                    datum.setStickyPosition(list.get(positionx).getStickyPosition());
                    datum.setDownloads(list.get(positionx).getDownloads());
                    datum.setCommentsFlag(list.get(positionx).getCommentsFlag());
                    datum.setWriterType(list.get(positionx).getWriterType());
                    datum.setShareLink(list.get(positionx).getShareLink());
                    datum.setBackgroundImage(list.get(positionx).getBackgroundImage());
                    datum.setPostId(list.get(positionx).getPostId());
                    datum.setWriterId(list.get(positionx).getWriterId());
                    datum.setSubPostId(list.get(positionx).getSubPostId());
                    datum.setWriterName(list.get(positionx).getWriterName());
                    datum.setWriterType(list.get(positionx).getWriterType());
                    datum.setRole(list.get(positionx).getRole());
                    datum.setIsFollow(list.get(positionx).getIsFollow());

                    list.set(positionx, datum);

                    half_image_like.setImageResource(R.drawable.ic_like_half1);
                    //half_image_dislike.setImageResource(R.drawable.ic_selected_dislike_icon);

                    countforshareanddownload(list.get(positionx).getPostId(), list.get(positionx).getSubPostId(), 2);

                }
            } catch (Exception e) {
                e.printStackTrace();
            }

        }

    };

    public BroadcastReceiver LIKE_PAGE = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {

            try {
                showLog("LIKE_PAGE");
                // All like/dislike buttons now use applyLikeChange which updates model + UI
                // directly. No action needed here.
                int newStatus = intent.getIntExtra("new_status", -1);
                if (true) return; // all handlers migrated; legacy path no longer reached
                half_image_like = findViewById(R.id.half_image_like);
                full_image_selected_like = findViewById(R.id.full_image_selected_like);
                showLog("LIKE_PAGE 1 :POSITIONX:"+positionx);
                if (list.get(positionx).getLikeStatus() == 0) {

                    ModelClass.Datum datum = list.get(positionx);

                    datum.setLikeStatus(1);

//                    datum.setTitle(list.get(positionx).getTitle());
//                    datum.setDescription(list.get(positionx).getDescription());
//                    datum.setCategoryId(list.get(positionx).getCategoryId());
//                    datum.setPostType(list.get(positionx).getPostType());
//                    datum.setMediaType(list.get(positionx).getMediaType());
//                    datum.setImages(list.get(positionx).getImages());
//                    datum.setVideos(list.get(positionx).getVideos());
//                    datum.setVideoUrl(list.get(positionx).getVideoUrl());
//                    datum.setThumbnail(list.get(positionx).getThumbnail());
//                    datum.setPublishedTime(list.get(positionx).getPublishedTime());
//                    datum.setShares(list.get(positionx).getShares());
//                    datum.setDownloads(list.get(positionx).getDownloads());
//                    datum.setStickyPosition(list.get(positionx).getStickyPosition());
//                    datum.setDownloads(list.get(positionx).getDownloads());
//                    datum.setCommentsFlag(list.get(positionx).getCommentsFlag());
//                    datum.setWriterType(list.get(positionx).getWriterType());
//                    datum.setShareLink(list.get(positionx).getShareLink());
//                    datum.setBackgroundImage(list.get(positionx).getBackgroundImage());
//                    datum.setPostId(list.get(positionx).getPostId());
//                    datum.setWriterId(list.get(positionx).getWriterId());
//                    datum.setSubPostId(list.get(positionx).getSubPostId());
//                    datum.setWriterName(list.get(positionx).getWriterName());
//                    datum.setWriterType(list.get(positionx).getWriterType());
//                    datum.setRole(list.get(positionx).getRole());
//                    datum.setIsFollow(list.get(positionx).getIsFollow());
//                    datum.setStrip_content(list.get(positionx).getStrip_content());
//                    datum.setWriterProfile(list.get(positionx).getWriterProfile());


                    list.set(positionx, datum);

                    //half_image_like.setImageDrawable((ContextCompat.getDrawable(getApplicationContext(), R.drawable.ic_like_half_selected1)));

                    //half_image_dislike.setImageResource(R.drawable.ic_new_dislike_icon);
                    //full_image_selected_like.setImageDrawable((ContextCompat.getDrawable(getApplicationContext(), R.drawable.ic_like_half_selected1)));


                    //countforshareanddownload(list.get(positionx).getPostId(), list.get(positionx).getSubPostId(), 1);

                } else if (list.get(positionx).getLikeStatus() == 1) {

                    ModelClass.Datum datum = list.get(positionx);

                    datum.setLikeStatus(2);
//                    datum.setTitle(list.get(positionx).getTitle());
//                    datum.setDescription(list.get(positionx).getDescription());
//                    datum.setCategoryId(list.get(positionx).getCategoryId());
//                    datum.setPostType(list.get(positionx).getPostType());
//                    datum.setMediaType(list.get(positionx).getMediaType());
//                    datum.setImages(list.get(positionx).getImages());
//                    datum.setVideos(list.get(positionx).getVideos());
//                    datum.setVideoUrl(list.get(positionx).getVideoUrl());
//                    datum.setThumbnail(list.get(positionx).getThumbnail());
//                    datum.setPublishedTime(list.get(positionx).getPublishedTime());
//                    datum.setShares(list.get(positionx).getShares());
//                    datum.setDownloads(list.get(positionx).getDownloads());
//                    datum.setStickyPosition(list.get(positionx).getStickyPosition());
//                    datum.setDownloads(list.get(positionx).getDownloads());
//                    datum.setCommentsFlag(list.get(positionx).getCommentsFlag());
//                    datum.setWriterType(list.get(positionx).getWriterType());
//                    datum.setShareLink(list.get(positionx).getShareLink());
//                    datum.setBackgroundImage(list.get(positionx).getBackgroundImage());
//                    datum.setPostId(list.get(positionx).getPostId());
//                    datum.setWriterId(list.get(positionx).getWriterId());
//                    datum.setSubPostId(list.get(positionx).getSubPostId());
//                    datum.setWriterName(list.get(positionx).getWriterName());
//                    datum.setWriterType(list.get(positionx).getWriterType());
//                    datum.setRole(list.get(positionx).getRole());
//                    datum.setIsFollow(list.get(positionx).getIsFollow());
//                    datum.setStrip_content(list.get(positionx).getStrip_content());
//                    datum.setWriterProfile(list.get(positionx).getWriterProfile());

                    list.set(positionx, datum);
                   // half_image_like.setImageDrawable((ContextCompat.getDrawable(getApplicationContext(), R.drawable.ic_dislike_half_selected1)));
                    //full_image_selected_like.setImageDrawable((ContextCompat.getDrawable(getApplicationContext(), R.drawable.ic_dislike_half_selected1)));

                    //countforshareanddownload(list.get(positionx).getPostId(), list.get(positionx).getSubPostId(), 2);

                } else if (list.get(positionx).getLikeStatus() == 2) {


                    ModelClass.Datum datum = list.get(positionx);


                    datum.setLikeStatus(0);
//                    datum.setTitle(list.get(positionx).getTitle());
//                    datum.setDescription(list.get(positionx).getDescription());
//                    datum.setCategoryId(list.get(positionx).getCategoryId());
//                    datum.setPostType(list.get(positionx).getPostType());
//                    datum.setMediaType(list.get(positionx).getMediaType());
//                    datum.setImages(list.get(positionx).getImages());
//                    datum.setVideos(list.get(positionx).getVideos());
//                    datum.setVideoUrl(list.get(positionx).getVideoUrl());
//                    datum.setThumbnail(list.get(positionx).getThumbnail());
//                    datum.setPublishedTime(list.get(positionx).getPublishedTime());
//                    datum.setShares(list.get(positionx).getShares());
//                    datum.setDownloads(list.get(positionx).getDownloads());
//                    datum.setStickyPosition(list.get(positionx).getStickyPosition());
//                    datum.setDownloads(list.get(positionx).getDownloads());
//                    datum.setCommentsFlag(list.get(positionx).getCommentsFlag());
//                    datum.setWriterType(list.get(positionx).getWriterType());
//                    datum.setShareLink(list.get(positionx).getShareLink());
//                    datum.setBackgroundImage(list.get(positionx).getBackgroundImage());
//                    datum.setPostId(list.get(positionx).getPostId());
//                    datum.setWriterId(list.get(positionx).getWriterId());
//                    datum.setSubPostId(list.get(positionx).getSubPostId());
//                    datum.setWriterName(list.get(positionx).getWriterName());
//                    datum.setWriterType(list.get(positionx).getWriterType());
//                    datum.setRole(list.get(positionx).getRole());
//                    datum.setIsFollow(list.get(positionx).getIsFollow());
//                    datum.setStrip_content(list.get(positionx).getStrip_content());
//                    datum.setWriterProfile(list.get(positionx).getWriterProfile());

                    list.set(positionx, datum);
                    //half_image_dislike.setImageResource(R.drawable.ic_new_dislike_icon);
                   // half_image_like.setImageDrawable((ContextCompat.getDrawable(getApplicationContext(), R.drawable.ic_like_half1)));
                    //full_image_selected_like.setImageDrawable((ContextCompat.getDrawable(getApplicationContext(), R.drawable.ic_like_half1)));

                    //countforshareanddownload(list.get(positionx).getPostId(), list.get(positionx).getSubPostId(), 0);

                }
                if (adapter != null) {
                    adapter.notifyDataSetChangedFlipSafe();
                }

            } catch (Exception e) {
                e.printStackTrace();
            }

        }

    };
    public BroadcastReceiver SURVEY_POLL = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            initialCall=false;
            try {

                int optionID = intent.getExtras().getInt("extra");


                ModelClass.Datum datum = list.get(positionx);
                datum.setSelected_option(optionID);
//                datum.setLikeStatus(list.get(positionx).getLikeStatus());
//                datum.setTitle(list.get(positionx).getTitle());
//                datum.setDescription(list.get(positionx).getDescription());
//                datum.setCategoryId(list.get(positionx).getCategoryId());
//                datum.setPostType(list.get(positionx).getPostType());
//                datum.setMediaType(list.get(positionx).getMediaType());
//                datum.setImages(list.get(positionx).getImages());
//                datum.setVideos(list.get(positionx).getVideos());
//                datum.setVideoUrl(list.get(positionx).getVideoUrl());
//                datum.setThumbnail(list.get(positionx).getThumbnail());
//                datum.setPublishedTime(list.get(positionx).getPublishedTime());
//                datum.setShares(list.get(positionx).getShares());
//                datum.setDownloads(list.get(positionx).getDownloads());
//                datum.setStickyPosition(list.get(positionx).getStickyPosition());
//                datum.setDownloads(list.get(positionx).getDownloads());
//                datum.setCommentsFlag(list.get(positionx).getCommentsFlag());
//                datum.setWriterType(list.get(positionx).getWriterType());
//                datum.setShareLink(list.get(positionx).getShareLink());
//                datum.setBackgroundImage(list.get(positionx).getBackgroundImage());
//                datum.setPostId(list.get(positionx).getPostId());
//                datum.setWriterId(list.get(positionx).getWriterId());
//                datum.setSubPostId(list.get(positionx).getSubPostId());
//                datum.setWriterName(list.get(positionx).getWriterName());
//                datum.setWriterType(list.get(positionx).getWriterType());
//                datum.setRole(list.get(positionx).getRole());
//                datum.setIsFollow(list.get(positionx).getIsFollow());
//                datum.setStrip_content(list.get(positionx).getStrip_content());
//                datum.setWriterProfile(list.get(positionx).getWriterProfile());


                List<ModelClass.SurveyOptions> surveyOptionsArrayList = new ArrayList<>();
                surveyOptionsArrayList.clear();
                ModelClass.SurveyOptions surveyOptions = new ModelClass.SurveyOptions();
                for (int i = 0; i < list.get(positionx).getSurveyOptions().size(); i++) {

                    surveyOptions.setId(list.get(positionx).getSurveyOptions().get(i).getId());
                    surveyOptions.setPercent(list.get(positionx).getSurveyOptions().get(i).getPercent());
                    surveyOptions.setSurveyOptionsName(i + " A ");
                    surveyOptions.setCount(list.get(positionx).getSurveyOptions().get(i).getCount());
                    surveyOptionsArrayList.add(surveyOptions);
                    showLog("UPDATED VALUES 1" + list.get(positionx).getSurveyOptions().size() + " , " + optionID);
                }

                datum.setSurveyOptions(surveyOptionsArrayList);
                list.set(positionx, datum);


            } catch (Exception e) {
                e.printStackTrace();
            }

        }

    };
    public BroadcastReceiver CURRENT_LOCATION = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            if (currentLocationSwitchInFlight || isFinishing()) {
                return;
            }
            currentLocationSwitchInFlight = true;
            initialCall=false;

            try {
                showLog("CURRENT_LOCATION category_ID:"+category_id);


                if (category_id == 0) {

                    mFlipView.setVisibility(View.VISIBLE);
                    showHomeFeedLoadingReveal();
                    layout_with_data.setVisibility(View.GONE);
                    comment_page.setVisibility(View.GONE);
                    beginLocalDistrictFeedOpen(false);
                    category_id = -1;
                    requestSize = 0;
                    isFromLocalArticles = true;
                    positionx = 0;
                    list = new ArrayList<>();
                    inlist(-1);


                } else {
                  /*  un_selected_local.setVisibility(View.VISIBLE);

                    un_selected_my_feed.setVisibility(View.GONE);
                    selected_my_feed.setVisibility(View.VISIBLE);
                    selected_local.setVisibility(View.GONE);*/

                    showHomeFeedLoadingReveal();
                    layout_with_data.setVisibility(View.GONE);
                    comment_page.setVisibility(View.GONE);

                    /*linear_home_image.setImageResource(R.drawable.ic_new_home);*/
                    /*linear_home_text.setText("" + languageModelResponse.getData().getHome());*/
                    list=new ArrayList<>();
                    last_post_id = 0;
                    skip = 0;
                    actual_skip = 0;
                    category_id = 0;
                    requestSize=0;
                    isFromLocalArticles=true;
                    positionx=0;
                    inlist(0);
                }

                writeButtonClick("User", type_firebase_button, current_time_firebase, draft_id_firebase, device_id_firebase, button_name_local);

                LocalBroadcastManager.getInstance(HomePage.this).unregisterReceiver(CURRENT_LOCATION);
                new Handler().postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        currentLocationSwitchInFlight = false;
                        if (isFinishing()) {
                            return;
                        }
                        LocalBroadcastManager.getInstance(getApplicationContext()).registerReceiver(CURRENT_LOCATION,
                                new IntentFilter("CURRENT_LOCATION"));
                    }
                },4000);

            } catch (Exception e) {
                currentLocationSwitchInFlight = false;
                e.printStackTrace();
            }

        }

    };

    private final BroadcastReceiver TYPOGRAPHY_APPLIED_RECEIVER =
            new BroadcastReceiver() {
                @Override
                public void onReceive(Context context, Intent intent) {
                    if (adapter != null) {
                        adapter.notifyDataSetChangedFlipSafe();
                    }
                    applyFooterSlotVisibility();
                    applyFooterCenterShare();
                }
            };

    private final BroadcastReceiver CRICKET_SURFACE_RECEIVER =
            new BroadcastReceiver() {
                @Override
                public void onReceive(Context context, Intent intent) {
                    if (isDailyUpdatesMode() && dailyUpdatesController != null) {
                        try {
                            dailyUpdatesController.onHostResume();
                        } catch (Exception ignored) {
                        }
                    }
                }
            };

    public BroadcastReceiver COMMENT_PAGE_ACTIVE = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            boolean value = intent.getBooleanExtra("message", true);
            if (value) {


                top_item_layout.setVisibility(View.GONE);

            } else {
                top_item_layout.setVisibility(View.GONE);
            }
        }

    };

    public BroadcastReceiver COMMENTS_PAGE = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            String value = intent.getStringExtra("message");

            if (comment_page == null) {
                return;
            }
            if (comment_page.isShown()) {
                comment_page.setVisibility(View.GONE);
            } else {
                showLog("COMMENTS_PAGE");
                showProgress();
                comment_page.setVisibility(View.VISIBLE);
                if (comment_recycler_view != null) {
                    comment_recycler_view.setVisibility(View.GONE);
                }
                if (comment_totoal_count != null) {
                    comment_totoal_count.setVisibility(View.GONE);
                }

            }

        }

    };

    public void ininointernet() {
        no_internet = findViewById(R.id.no_internet);
        yes_internet = findViewById(R.id.yes_internet);

    }

    /** When connectivity returns, retry page-0 feed if the deck is still empty. */
    private void maybeRetryHomeFeedAfterReconnect() {
        if (isFinishing() || isDestroyed()) {
            return;
        }
        if (list != null && !list.isEmpty()) {
            return;
        }
        if (isDailyUpdatesMode() || isCalendarMode()) {
            return;
        }
        try {
            hideHomeFeedLoadingReveal(true);
            showHomeFeedLoadingReveal();
            ShowNews_Data_Values(category_id, 0);
        } catch (Exception ignored) {
        }
    }

    public void incomment() {

        if (comment_chooseLanguage_models == null) {
            comment_chooseLanguage_models = new ArrayList<>();
        }
        layoutCommentProgressbar = findViewById(R.id.layoutCommentProgressbar);
        commet_close = findViewById(R.id.commet_close);
        comment_page = findViewById(R.id.comment_page);
        comment_page.setVisibility(View.GONE);
        comment_recycler_view = findViewById(R.id.comment_recycler_view);
        comment_progress = findViewById(R.id.send_progress);

        comment_totoal_count = findViewById(R.id.comment_totoal_count);
        leave_comment_white = findViewById(R.id.leave_comment_white);
        send_btn_layout = findViewById(R.id.send_btn_layout);
        goHomePage = findViewById(R.id.goHomePage);
        comment_page.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                showLog("comment writtenr");
            }
        });

        commet_close.setOnClickListener(view -> closeCommentsOverlay());


        send_btn_layout.setOnClickListener(view -> submitCommentFromCompose());

        leave_comment_white.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == android.view.inputmethod.EditorInfo.IME_ACTION_SEND) {
                submitCommentFromCompose();
                return true;
            }
            return false;
        });

        leave_comment_white.addTextChangedListener(new android.text.TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (send_btn_layout != null) {
                    send_btn_layout.setVisibility(
                            s != null && s.toString().trim().length() > 0
                                    ? View.VISIBLE
                                    : View.GONE);
                }
            }
            @Override public void afterTextChanged(android.text.Editable s) {}
        });

        comment_gif_btn = findViewById(R.id.comment_gif_btn);
        comment_smiley_btn = findViewById(R.id.comment_smiley_btn);
        comment_lang_btn = findViewById(R.id.comment_lang_btn);
        emoji_chip_1 = findViewById(R.id.emoji_chip_1);
        emoji_chip_2 = findViewById(R.id.emoji_chip_2);
        emoji_chip_3 = findViewById(R.id.emoji_chip_3);
        emoji_chip_4 = findViewById(R.id.emoji_chip_4);
        emoji_chip_5 = findViewById(R.id.emoji_chip_5);
        wireCommentComposeChrome();

        goHomePage.setOnClickListener(
                view -> {
                    showLog("Check Point #1 : HomePage.setOnClickListener ");
                    beginInstantNewsFooterReturn(true);
                });



        textViewCommentsTag = findViewById(R.id.textViewCommentsTag);
        textViewCommentsTag.setText("Remember to follow our Terms and Conditions and be respectful when messaging other");
        Spannable spannable = new SpannableString("Remember to follow our Terms and Conditions and be respectful when messaging other");
        String str = spannable.toString();
        int iStart = str.indexOf("Terms and Conditions");
        int length = "Terms and Conditions".length();
        int iEnd = iStart + length;/*10 characters = in-network. */
        SpannableStringBuilder ssText = new SpannableStringBuilder(spannable);

        ClickableSpan clickableSpan = new ClickableSpan() {
            @Override
            public void onClick(View widget) {
                comment_page.setVisibility(View.GONE);
                Intent intent = new Intent(HomePage.this, PrivacyPolicy.class);
                startActivity(intent);
            }

            @Override
            public void updateDrawState(TextPaint ds) {
                super.updateDrawState(ds);
                ds.setUnderlineText(false);
                ds.setColor(0xFF3B5998);
            }
        };
        try {
            if (iStart >= 0 && iEnd <= str.length()) {
                ssText.setSpan(clickableSpan, iStart, iEnd, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                if (!TextUtils.isEmpty(descriptionDirectionLink)) {
                    int linkAt = str.indexOf(descriptionDirectionLink);
                    if (linkAt > 0 && iStart > linkAt) {
                        ssText = ssText.replace(linkAt - 1, iStart, " ");
                    }
                }
            }
        } catch (IndexOutOfBoundsException e) {
            e.printStackTrace();
        }
        if (textViewCommentsTag != null) {
            textViewCommentsTag.setText(ssText);
            textViewCommentsTag.setMovementMethod(new MovementMethodTV());
        }

    }
    private void submitCommentFromCompose() {
        if (commentPostInFlight) {
            return;
        }
        if (leave_comment_white == null) {
            return;
        }
        if (leave_comment_white.getText().toString().trim().length() <= 0) {
            Toast.makeText(HomePage.this, "Comment is empty", Toast.LENGTH_LONG).show();
            return;
        }
        if (allsharedpreference.getEmailId() != null
                && !allsharedpreference.getEmailId().equalsIgnoreCase("")) {
            postComment();
        } else {
            try {
                Intent intent =
                        AccountPicker.newChooseAccountIntent(
                                new AccountPicker.AccountChooserOptions.Builder()
                                        .setAllowableAccountsTypes(Arrays.asList("com.google"))
                                        .setAlwaysShowAccountPicker(true)
                                        .setTitleOverrideText("Choose Account For AnyNews")
                                        .build());
                postCommentActivityListerner.launch(intent);
            } catch (ActivityNotFoundException e) {
                // no Google account picker
            }
        }
    }

    public void postComment(){
        if (commentPostInFlight || leave_comment_white == null) {
            return;
        }
        try {
            InputMethodManager imm =
                    (InputMethodManager)
                            HomePage.this.getSystemService(Context.INPUT_METHOD_SERVICE);
            if (imm != null) {
                imm.hideSoftInputFromWindow(leave_comment_white.getWindowToken(), 0);
            }
        } catch (Exception ignored) {
        }

        if (comment_totoal_count != null) {
            int existing =
                    comment_chooseLanguage_models != null
                            ? comment_chooseLanguage_models.size()
                            : 0;
            comment_totoal_count.setText(" Comments ( " + (existing + 1) + " )");
        }
        WriteComments();
    }

    private static long subPostIdOrDefault(@Nullable Long subPostId) {
        return subPostId != null && subPostId > 0 ? subPostId : 1L;
    }

    private void wireCommentComposeChrome() {
        View.OnClickListener emojiClick =
                v -> {
                    if (v instanceof TextView) {
                        insertEmojiIntoComment(((TextView) v).getText().toString());
                    }
                };
        if (emoji_chip_1 != null) {
            emoji_chip_1.setOnClickListener(emojiClick);
        }
        if (emoji_chip_2 != null) {
            emoji_chip_2.setOnClickListener(emojiClick);
        }
        if (emoji_chip_3 != null) {
            emoji_chip_3.setOnClickListener(emojiClick);
        }
        if (emoji_chip_4 != null) {
            emoji_chip_4.setOnClickListener(emojiClick);
        }
        if (emoji_chip_5 != null) {
            emoji_chip_5.setOnClickListener(emojiClick);
        }
        if (comment_smiley_btn != null) {
            comment_smiley_btn.setOnClickListener(v -> insertEmojiIntoComment("😊"));
        }
        if (comment_gif_btn != null) {
            comment_gif_btn.setOnClickListener(
                    v ->
                            Toast.makeText(HomePage.this, "GIF coming soon", Toast.LENGTH_SHORT)
                                    .show());
        }
        if (comment_lang_btn != null) {
            comment_lang_btn.setOnClickListener(
                    v -> {
                        try {
                            InputMethodManager imm =
                                    (InputMethodManager)
                                            getSystemService(Context.INPUT_METHOD_SERVICE);
                            if (imm != null) {
                                imm.showInputMethodPicker();
                            }
                        } catch (Exception ignored) {
                        }
                    });
        }
    }

    private void insertEmojiIntoComment(String emoji) {
        if (leave_comment_white == null || TextUtils.isEmpty(emoji)) {
            return;
        }
        int start = Math.max(leave_comment_white.getSelectionStart(), 0);
        int end = Math.max(leave_comment_white.getSelectionEnd(), 0);
        leave_comment_white
                .getText()
                .replace(Math.min(start, end), Math.max(start, end), emoji);
        leave_comment_white.requestFocus();
    }

    private synchronized boolean tryClaimCommentPost() {
        if (commentPostInFlight) {
            return false;
        }
        commentPostInFlight = true;
        return true;
    }

    private void releaseCommentPostInFlight() {
        commentPostInFlight = false;
    }

    private void cancelActiveCommentListCall() {
        if (activeCommentListCall != null) {
            activeCommentListCall.cancel();
            activeCommentListCall = null;
        }
    }

    private int beginCommentListFetch() {
        return ++commentListFetchGen;
    }

    private boolean isCurrentCommentListFetch(int fetchGen) {
        return fetchGen == commentListFetchGen;
    }

    @NonNull
    private List<ListOfCommentsResponse.Datum> dedupeCommentRows(
            @Nullable List<ListOfCommentsResponse.Datum> rows) {
        if (rows == null || rows.isEmpty()) {
            return new ArrayList<>();
        }
        List<ListOfCommentsResponse.Datum> idKept = new ArrayList<>();
        List<ListOfCommentsResponse.Datum> noId = new ArrayList<>();
        Set<Long> seenIds = new HashSet<>();
        for (int i = 0; i < rows.size(); i++) {
            ListOfCommentsResponse.Datum row = rows.get(i);
            if (row == null) {
                continue;
            }
            Long id = row.getId();
            if (id != null && id > 0) {
                if (!seenIds.add(id)) {
                    continue;
                }
                idKept.add(row);
            } else {
                noId.add(row);
            }
        }
        List<ListOfCommentsResponse.Datum> out = new ArrayList<>(idKept.size() + noId.size());
        out.addAll(idKept);
        Set<String> seenVisible = new HashSet<>();
        for (ListOfCommentsResponse.Datum row : noId) {
            String key = commentListVisibleKey(row);
            if (!seenVisible.add(key)) {
                continue;
            }
            out.add(row);
        }
        return out;
    }

    @NonNull
    private static String commentListVisibleKey(@Nullable ListOfCommentsResponse.Datum row) {
        if (row == null) {
            return "";
        }
        String text =
                row.getComment() == null
                        ? ""
                        : row.getComment().replaceAll("\\s+", " ").trim();
        long parent =
                row.getParentCommentId() != null && row.getParentCommentId() > 0
                        ? row.getParentCommentId()
                        : 0L;
        long draft = row.getDraftId() != null ? row.getDraftId() : 0L;
        long post = row.getPostId() != null ? row.getPostId() : 0L;
        long minute = 0L;
        Long commentTime = row.getCommentTime();
        if (commentTime != null && commentTime > 0) {
            minute = commentTime / 60000L;
        }
        return post + "\u0001" + draft + "\u0001" + parent + "\u0001" + text + "\u0001" + minute;
    }

    private static ListOfCommentsResponse.Datum mapCommentDatum(
            @Nullable ListOfCommentsResponse.Datum source) {
        ListOfCommentsResponse.Datum datum = new ListOfCommentsResponse.Datum();
        if (source == null) {
            return datum;
        }
        datum.setId(source.getId());
        datum.setPostId(source.getPostId());
        datum.setDraftId(source.getDraftId());
        datum.setUserName(source.getUserName());
        datum.setComment(source.getComment());
        datum.setCreatedAt(source.getCreatedAt());
        datum.setCommentTime(source.getCommentTime());
        datum.setUser_profile_pic(source.getUser_profile_pic());
        datum.setEmail(source.getEmail());
        datum.setParentCommentId(source.getParentCommentId());
        datum.setReplyCount(source.getReplyCount());
        datum.setDistrict(source.getDistrict());
        datum.setUserCommentCount(source.getUserCommentCount());
        datum.setLikes(source.getLikes());
        datum.setLikedByMe(source.getLikedByMe());
        return datum;
    }

    private void bindCommentsListFromResponse(@Nullable ListOfCommentsResponse validateUserOtp) {
        bindCommentsListFromResponse(validateUserOtp, commentListFetchGen);
    }

    private void bindCommentsListFromResponse(
            @Nullable ListOfCommentsResponse validateUserOtp, int fetchGen) {
        if (isFinishing() || comment_recycler_view == null) {
            return;
        }
        if (validateUserOtp == null || !Boolean.TRUE.equals(validateUserOtp.getSuccess())) {
            return;
        }
        if (!isCurrentCommentListFetch(fetchGen)) {
            return;
        }
        List<ListOfCommentsResponse.Datum> rows =
                dedupeCommentRows(validateUserOtp.getData());
        ArrayList<ListOfCommentsResponse.Datum> mapped = new ArrayList<>(rows.size());
        for (int i = 0; i < rows.size(); i++) {
            mapped.add(mapCommentDatum(rows.get(i)));
        }
        comment_chooseLanguage_models = mapped;
        int headerCount = mapped.size();
        if (validateUserOtp.getCount() != null && validateUserOtp.getCount() >= 0) {
            headerCount = Math.max(validateUserOtp.getCount(), mapped.size());
        }
        applyCommentSheetListOnUiThread(fetchGen, headerCount);
    }

    private void updateCommentSheetCountDisplay(int count) {
        if (comment_totoal_count == null) {
            return;
        }
        if (count <= 0) {
            comment_totoal_count.setVisibility(View.GONE);
            return;
        }
        comment_totoal_count.setVisibility(View.VISIBLE);
        comment_totoal_count.setText(" Comments ( " + count + " )");
    }

    /** Paint sheet list + count on the UI thread; ignores stale fetch generations. */
    private void applyCommentSheetListOnUiThread(int fetchGen, int headerCount) {
        Runnable apply =
                () -> {
                    if (isFinishing()
                            || (fetchGen >= 0 && !isCurrentCommentListFetch(fetchGen))) {
                        return;
                    }
                    if (comment_recycler_view == null) {
                        return;
                    }
                    try {
                        if (comment_chooseLanguage_models == null
                                || comment_chooseLanguage_models.isEmpty()) {
                            comment_recycler_view.setVisibility(View.INVISIBLE);
                            if (linear_no_comment_page != null) {
                                linear_no_comment_page.setVisibility(View.VISIBLE);
                            }
                            updateCommentSheetCountDisplay(0);
                            return;
                        }
                        if (linear_no_comment_page != null) {
                            linear_no_comment_page.setVisibility(View.GONE);
                        }
                        updateCommentSheetCountDisplay(headerCount);
                        comment_recycler_view.setVisibility(View.VISIBLE);
                        if (comment_linearlayoutmanager == null) {
                            comment_linearlayoutmanager =
                                    new LinearLayoutManager(HomePage.this);
                            comment_recycler_view.setLayoutManager(comment_linearlayoutmanager);
                        }
                        if (commentMailAdapter == null) {
                            commentMailAdapter =
                                    new MailAdapter(
                                            HomePage.this,
                                            comment_chooseLanguage_models,
                                            position -> openReportPage(position),
                                            position -> { },
                                            position -> { },
                                            position -> { });
                            comment_recycler_view.setAdapter(commentMailAdapter);
                        } else {
                            commentMailAdapter.setComments(comment_chooseLanguage_models);
                        }
                    } catch (Exception e) {
                        Logone.w(e, "applyCommentSheetListOnUiThread");
                    }
                };
        if (Looper.myLooper() == Looper.getMainLooper()) {
            apply.run();
        } else {
            runOnUiThread(apply);
        }
    }

    private void mergeSavedCommentIntoSheet(
            long postId,
            long subPostId,
            @NonNull String textBody,
            @Nullable Long commentId,
            @Nullable Long parentCommentId) {
        if (commentId == null || commentId <= 0) {
            return;
        }
        String trimmed = textBody.trim();
        if (trimmed.isEmpty()) {
            return;
        }
        if (comment_chooseLanguage_models == null) {
            comment_chooseLanguage_models = new ArrayList<>();
        }
        for (ListOfCommentsResponse.Datum existing : comment_chooseLanguage_models) {
            if (existing != null
                    && existing.getId() != null
                    && existing.getId().equals(commentId)) {
                return;
            }
        }
        ListOfCommentsResponse.Datum row = new ListOfCommentsResponse.Datum();
        row.setId(commentId);
        row.setPostId(postId);
        row.setDraftId(
                (long)
                        SharedPrefsData.getInt(
                                getApplicationContext(), Constants.DraftID, Constants.PREF_NAME));
        row.setComment(trimmed);
        row.setCommentTime(System.currentTimeMillis());
        String email = allsharedpreference.getEmailId();
        if (!TextUtils.isEmpty(email)) {
            row.setEmail(email);
        }
        if (parentCommentId != null && parentCommentId > 0) {
            row.setParentCommentId(parentCommentId);
        }
        String district = DistrictLabelHelper.resolveDisplayLabel(HomePage.this);
        if (!TextUtils.isEmpty(district)) {
            row.setDistrict(district);
        }
        comment_chooseLanguage_models.add(0, mapCommentDatum(row));
        int shownAfterMerge =
                Math.max(
                        comment_chooseLanguage_models.size(),
                        headerCountHintForOpenSheet() + 1);
        applyCommentSheetListOnUiThread(-1, shownAfterMerge);
    }

    private int headerCountHintForOpenSheet() {
        if (comment_totoal_count == null || comment_totoal_count.getVisibility() != View.VISIBLE) {
            return comment_chooseLanguage_models != null ? comment_chooseLanguage_models.size() : 0;
        }
        try {
            String t = comment_totoal_count.getText().toString();
            int open = t.indexOf('(');
            int close = t.indexOf(')');
            if (open >= 0 && close > open) {
                return Integer.parseInt(t.substring(open + 1, close).trim());
            }
        } catch (Exception ignored) {
        }
        return comment_chooseLanguage_models != null ? comment_chooseLanguage_models.size() : 0;
    }

    @Override
    public void OpenComments(Long post_id, Long sub_post_id) {
        if (post_id == null || post_id <= 0 || isFinishing()) {
            return;
        }
        commentSheetPostId = post_id;
        commentSheetSubPostId = subPostIdOrDefault(sub_post_id);

        showProgress();

        comment_chooseLanguage_models = new ArrayList<>();
        comment_chooseLanguage_models.clear();
        JsonObject otp = getAllCommentRequestData(commentSheetPostId, commentSheetSubPostId);
        if (linear_no_comment_page != null) {
            linear_no_comment_page.setVisibility(View.GONE);
        }
        cancelActiveCommentListCall();
        final int fetchGen = beginCommentListFetch();
        APIService apiService = RestApiClient.getClient().create(APIService.class);
        activeCommentListCall = apiService.List_All_Comment_For_Article("v3", otp);
        try {
            activeCommentListCall.enqueue(
                    new Callback<EncreptionRequest>() {

                        @Override
                        public void onResponse(
                                Call<EncreptionRequest> call,
                                Response<EncreptionRequest> response) {
                            if (call.isCanceled()) {
                                return;
                            }
                            activeCommentListCall = null;
                            try {
                                if (!isCurrentCommentListFetch(fetchGen)) {
                                    return;
                                }
                                if (response == null || !response.isSuccessful()) {
                                    return;
                                }
                                EncreptionRequest encreptionRequest = response.body();
                                if (encreptionRequest == null || encreptionRequest.getData() == null) {
                                    return;
                                }
                                String encrpt_data = decrypt(encreptionRequest.getData());
                                showLog("comments response:" + encrpt_data);
                                ListOfCommentsResponse validateUserOtp =
                                        new Gson().fromJson(encrpt_data, ListOfCommentsResponse.class);
                                bindCommentsListFromResponse(validateUserOtp, fetchGen);
                            } catch (Exception e) {
                                Logone.w(e, "OpenComments onResponse");
                            } finally {
                                hideProgress();
                            }
                        }

                        @Override
                        public void onFailure(Call<EncreptionRequest> call, Throwable t) {
                            if (!call.isCanceled()) {
                                activeCommentListCall = null;
                                hideProgress();
                            }
                        }
                    });

        } catch (Exception e) {
            activeCommentListCall = null;
            hideProgress();
            Logone.w(e, "OpenComments");
        }
    }

    @Override
    public void shareInWhatsApp(SharePostToWhatsApp sharePostToWhatsApp) {
        this.sharePostToWhatsApp = sharePostToWhatsApp;

    }

    @Override
    public void closeBottomStrip(boolean closeStrip) {
        showLog("closeBottomStrip:" + closeStrip);
        updateHomePageNavigationForSeat();
        if (list != null
                && positionx >= 0
                && positionx < list.size()
                && list.get(positionx) != null
                && "ad".equalsIgnoreCase(list.get(positionx).getPostType())
                && home_page_navigation != null) {
            home_page_navigation.setVisibility(View.VISIBLE);
        }
    }

    private void openReportPage(int pos) {
        if (comment_chooseLanguage_models == null
                || pos < 0
                || pos >= comment_chooseLanguage_models.size()) {
            return;
        }
        if(allsharedpreference.getEmailId()!=null && !allsharedpreference.getEmailId().equalsIgnoreCase("")){
            ListOfCommentsResponse.Datum lDatum=  comment_chooseLanguage_models.get(pos);
            CommentsBottomSheetDialog commentsBottomSheetDialog =
                    CommentsBottomSheetDialog.newInstance();
            Bundle bundle=new Bundle();
            bundle.putSerializable("lDatum",lDatum);

            commentsBottomSheetDialog.setArguments(bundle);
            commentsBottomSheetDialog.show(getSupportFragmentManager(),
                    commentsBottomSheetDialog.TAG);
        }else{

            try {
                Intent intent =
                        AccountPicker.newChooseAccountIntent(
                                new AccountPicker.AccountChooserOptions.Builder()
                                        .setAllowableAccountsTypes(Arrays.asList("com.google"))
                                        .setAlwaysShowAccountPicker(true)
                                        .setTitleOverrideText("Choose Account For AnyNews")
                                        .build());
                someActivityResultLauncher.launch(intent);
            } catch (ActivityNotFoundException e) {
                // TODO
            }

        }
    }

    @Override
    public void reportBottomSheetDismiss() {
        try {
            comment_page.setVisibility(View.GONE);
            leave_comment_white.setText("");
            CommonMethods commonMethods = new CommonMethods(HomePage.this);
            InputMethodManager imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
            imm.hideSoftInputFromWindow(leave_comment_white.getWindowToken(), 0);
        } catch (Exception e) {
            e.printStackTrace();
        }

    }

    @Override
    public void onFlippedToAppear(FlipView v) {
        Logone.v(LOG_TAG, ""+v.getAdapter());
        showLog("onFlippedToAppear");
        try {
            if (isDailyUpdatesMode() || isCalendarMode()) {
                return;
            }
            if (list != null
                    && !list.isEmpty()
                    && layout_with_out_data != null
                    && layout_with_out_data.getVisibility() == View.VISIBLE) {
                hideHomeFeedLoadingReveal(true);
                if (layout_with_data != null) {
                    layout_with_data.setVisibility(View.VISIBLE);
                }
                if (mFlipView != null) {
                    mFlipView.setVisibility(View.VISIBLE);
                }
                if (txtNoData != null) {
                    txtNoData.setVisibility(View.GONE);
                }
            }
        } catch (Exception ignored) {
        }
        try {
            if (mFlipView != null
                    && mFlipView.isFlipAnimating()
                    && adapter != null
                    && adapter.isFeedAdSeat(positionx)) {
                adapter.showFlipAdMediaCovers(mFlipView);
            }
        } catch (Exception ignored) {
        }
    }

    /** Cover Google native video on buffered ad pages when a flip involves an ad seat. */
    private void maybeShowAdFlipMediaCovers(int fromListIndex, int toListIndex) {
        try {
            if (adapter == null || mFlipView == null || !mFlipView.isFlipAnimating()) {
                return;
            }
            boolean fromAd = adapter.isFeedAdSeat(fromListIndex);
            boolean toAd = adapter.isFeedAdSeat(toListIndex);
            if (!fromAd && !toAd) {
                return;
            }
            adapter.showFlipAdMediaCovers(mFlipView);
        } catch (Exception ignored) {
        }
    }

    private void hideAdFlipMediaCoversAfterSettle() {
        try {
            if (adapter != null && mFlipView != null) {
                adapter.hideFlipAdMediaCovers(mFlipView);
            }
        } catch (Exception ignored) {
        }
    }

    /**
     * Mid-flip pause: stop audible playback only. No seek/stop/release (janks 3D flip).
     * Full cleanup after settle via {@link #teardownFlipVideoPlayers()}.
     */
    private void pauseVideoLight() {
        try {
            FlipperAdapter.pauseVideo();
        } catch (Exception ignored) {
        }
        try {
            if (FlipperAdapter.youTubePlayerViewHalf != null) {
                FlipperAdapter.youTubePlayerViewHalf.pause();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        try {
            if (FlipperAdapter.exoPlayer != null) {
                FlipperAdapter.exoPlayer.setPlayWhenReady(false);
                try {
                    FlipperAdapter.exoPlayer.pause();
                } catch (Exception ignored) {
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * Heavier pause outside active flip (onPause, etc.). During flip use
     * {@link #pauseVideoLight()} + deferred {@link #teardownFlipVideoPlayers()}.
     */
    public void pauseVideo() {
        pauseVideoLight();
        try {
            if (FlipperAdapter.youTubePlayerViewHalf != null) {
                if (adapter != null) {
                    if (adapter.customPlayerUiController != null) {
                        adapter.customPlayerUiController.showUiControlls();
                    }
                    if (adapter.fullVideocustomPlayerUiController != null) {
                        adapter.fullVideocustomPlayerUiController.showUiControlls();
                    }
                }
            }
            FlipperAdapter.isFullYoutubeVideoIsInitialized = false;
        } catch (Exception e) {
            e.printStackTrace();
        }
        try {
            if (FlipperAdapter.exoPlayer != null) {
                FlipperAdapter.exoPlayer.stop();
                FlipperAdapter.exoPlayer.seekTo(0);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        try {
            if (adapter != null) {
                adapter.muteActiveNativeAdAudio();
                adapter.pauseAdMediaForLeaveGesture(positionx);
            }
        } catch (Exception ignored) {
        }
        try {
            if (adapter != null && mFlipView != null) {
                adapter.pauseOffscreenMedia(mFlipView);
            }
        } catch (Exception ignored) {
        }
    }

    /**
     * Stop flip audio when the feed is covered (Daily Updates, calendar, etc.).
     * Mirrors onPause / leave-article: Exo, YouTube, native ad/VAST/WebView, TTS.
     */
    private void stopFlipFeedMediaForAuxiliaryOpen() {
        try {
            ArticleTtsHelper.stopAll();
        } catch (Exception ignored) {
        }
        try {
            pauseVideo();
        } catch (Exception ignored) {
        }
        isPlayingVideoInFullScreen = false;
        try {
            FlipperAdapter.fullscreen = false;
        } catch (Exception ignored) {
        }
        try {
            if (FlipperAdapter.exoPlayer != null) {
                FlipperAdapter.exoPlayer.setPlayWhenReady(false);
                try {
                    FlipperAdapter.exoPlayer.pause();
                } catch (Exception ignored) {
                }
                FlipperAdapter.exoPlayer.stop();
                try {
                    FlipperAdapter.releaseActiveExoPlayer();
                } catch (Exception ignored) {
                }
            }
        } catch (Exception ignored) {
        }
        try {
            if (adapter != null && adapter.nativeAd != null
                    && adapter.nativeAd.getMediaContent() != null
                    && adapter.nativeAd.getMediaContent().getVideoController() != null) {
                adapter.nativeAd.getMediaContent().getVideoController().mute(true);
                adapter.nativeAd.getMediaContent().getVideoController().pause();
            }
        } catch (Exception ignored) {
        }
        try {
            if (player != null) {
                player.setPlayWhenReady(false);
                player.stop();
                player.seekTo(0);
            }
        } catch (Exception ignored) {
        }
    }

    /** Heavier video cleanup after flip animation finishes (not on video destinations). */
    private void teardownFlipVideoPlayers() {
        try {
            boolean landingOnVideo = post_type != null
                    && (post_type.equalsIgnoreCase("full_video")
                    || post_type.equalsIgnoreCase("normal_video")
                    || post_type.equalsIgnoreCase("google_vasttag"));
            if (landingOnVideo) {
                return;
            }
            if (!FlipperAdapter.hasActiveVideoPlayer()) {
                return;
            }
            FlipperAdapter.releaseActiveExoPlayer();
            try {
                if (FlipperAdapter.youTubePlayerViewHalf != null) {
                    FlipperAdapter.youTubePlayerViewHalf.pause();
                    FlipperAdapter.youTubePlayerViewHalf = null;
                }
            } catch (Exception ignored) {
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void scheduleFlipVideoTeardownAfterSettle() {
        if (flipVideoTeardownRunnable != null) {
            flipSettleHandler.removeCallbacks(flipVideoTeardownRunnable);
            flipVideoTeardownRunnable = null;
        }
        flipVideoTeardownRunnable =
                () -> {
                    flipVideoTeardownRunnable = null;
                    if (isFinishing() || isDestroyed()) {
                        return;
                    }
                    teardownFlipVideoPlayers();
                };
        flipSettleHandler.postDelayed(flipVideoTeardownRunnable, FLIP_VIDEO_TEARDOWN_MS);
    }

    @Override
    public void OnFlipCompletedListener(FlipView v) {
        showLog("OnFlipCompletedListener:::::::::");
        try {
            FlipAdWorkGate.setFlipAnimating(false);
            hideAdFlipMediaCoversAfterSettle();
            final int settled = positionx;
            v.postDelayed(
                    () -> {
                        try {
                            if (isFinishing() || isDestroyed() || adapter == null || mFlipView == null) {
                                return;
                            }
                            if (mFlipView.isFlipAnimating()) {
                                return;
                            }
                            adapter.resumeNativeAdVideoOnVisibleSeat(settled);
                        } catch (Exception ignored) {
                        }
                    },
                    FlipAdWorkGate.SETTLE_GRACE_MS);
            v.postDelayed(this::flushDeferredAdapterRefresh, FlipAdWorkGate.SETTLE_GRACE_MS);
        } catch (Exception ignored) {
        }
    }

    private void flushDeferredAdapterRefresh() {
        if (adapter == null) {
            return;
        }
        try {
            adapter.flushPendingAdapterNotifyIfNeeded();
        } catch (Exception ignored) {
        }
    }

    private void cancelVideoAutoplayStart() {
        if (videoAutoplayStartRunnable != null) {
            flipSettleHandler.removeCallbacks(videoAutoplayStartRunnable);
            if (mFlipView != null) {
                mFlipView.removeCallbacks(videoAutoplayStartRunnable);
            }
            videoAutoplayStartRunnable = null;
        }
    }

    /**
     * After FlipView settles, start the visible Exo/YouTube card when admin autoplay allows
     * (main, local, special, and other flip feeds).
     */
    private void scheduleSettledVideoAutoplay(final int settlePos) {
        cancelVideoAutoplayStart();
        if (isDailyUpdatesMode() || isCalendarMode()) {
            return;
        }
        if (list == null || settlePos < 0 || settlePos >= list.size()) {
            return;
        }
        ModelClass.Datum datum = list.get(settlePos);
        if (datum == null) {
            return;
        }
        EdgeFeedPostNormalizer.normalize(datum);
        final String postType = datum.getPostType();
        if (postType == null || !VideoAutoplayConfig.shouldAutoplayOnSettle(this, postType)) {
            return;
        }
        final long generation = ++videoAutoplayScheduleGeneration;
        videoAutoplayStartRunnable = () -> {
            videoAutoplayStartRunnable = null;
            if (generation != videoAutoplayScheduleGeneration) {
                return;
            }
            if (isFinishing() || isDestroyed() || positionx != settlePos) {
                return;
            }
            if (!VideoAutoplayConfig.shouldAutoplayOnSettle(HomePage.this, postType)) {
                return;
            }
            if (adapter == null || mFlipView == null) {
                return;
            }
            if (mFlipView.mIsFlipping) {
                flipSettleHandler.postDelayed(
                        () -> scheduleSettledVideoAutoplay(settlePos), 220L);
                return;
            }
            try {
                if (adapter != null) {
                    adapter.clearUserPausedVideoAutoplay();
                }
                View page = getCurrentFlipPageView();
                if (page == null) {
                    page = getFlipChildForShare();
                }
                adapter.tryAutoplaySettledExoVideo(settlePos, page);
                adapter.maybeAutoplayVisibleVideo(page, settlePos);
            } catch (Exception ignored) {
            }
        };
        flipSettleHandler.postDelayed(videoAutoplayStartRunnable, VIDEO_AUTOPLAY_START_DELAY_MS);
    }

    /**
     * Page-0 / special-tab feed paint: getView can finish before the first flip
     * settle, so Exo full-video cards need the same post-bind autoplay as main.
     */
    private void scheduleSettledVideoAutoplayAfterFeedPaint() {
        if (isDailyUpdatesMode() || isCalendarMode()) {
            return;
        }
        final int settlePos = positionx;
        if (list == null || settlePos < 0 || settlePos >= list.size()) {
            return;
        }
        Runnable retry =
                () -> {
                    if (isFinishing() || isDestroyed() || positionx != settlePos) {
                        return;
                    }
                    scheduleSettledVideoAutoplay(settlePos);
                };
        try {
            if (mFlipView != null) {
                mFlipView.post(retry);
                mFlipView.postDelayed(retry, VIDEO_AUTOPLAY_START_DELAY_MS + 150L);
                if (isSpecialFeedActive()) {
                    mFlipView.postDelayed(retry, VIDEO_AUTOPLAY_START_DELAY_MS + 600L);
                    mFlipView.postDelayed(retry, VIDEO_AUTOPLAY_START_DELAY_MS + 1200L);
                }
            } else {
                flipSettleHandler.postDelayed(retry, VIDEO_AUTOPLAY_START_DELAY_MS + 150L);
            }
        } catch (Exception ignored) {
            flipSettleHandler.postDelayed(retry, VIDEO_AUTOPLAY_START_DELAY_MS + 150L);
        }
    }

    /** Current flip list index (package-visible feed position). */
    public int getCurrentFlipListIndex() {
        return positionx;
    }

    /** Live FlipView page on screen (null if unavailable). */
    @Nullable
    public View getCurrentFlipPageView() {
        try {
            if (mFlipView != null) {
                return mFlipView.getCurrentPageView();
            }
        } catch (Exception ignored) {
        }
        return null;
    }

    public int getCurrentFeedPosition() {
        return positionx;
    }

    public class NetworkChangeReceiver extends BroadcastReceiver {

        @Override
        public void onReceive(final Context context, final Intent intent) {
            Logone.v(LOG_TAG, "Receieved notification about network status");
            isNetworkAvailable(context);
        }


        private boolean isNetworkAvailable(Context context) {
            ConnectivityManager connectivity = (ConnectivityManager)
                    context.getSystemService(Context.CONNECTIVITY_SERVICE);
            if (connectivity != null) {
                NetworkInfo[] info = connectivity.getAllNetworkInfo();
                if (info != null) {
                    for (int i = 0; i < info.length; i++) {
                        if (info[i].getState() == NetworkInfo.State.CONNECTED) {
                            if (!isConnected) {
                                Logone.v(LOG_TAG, "Now you are connected to Internet!");
                                //    networkStatus.setText("Now you are connected to Internet!");
                                yes_internet.setVisibility(View.VISIBLE);
                                no_internet.setVisibility(View.GONE);

                                isConnected = true;
                                maybeRetryHomeFeedAfterReconnect();
                            }
                            return true;
                        }
                    }
                }
            }


            Logone.v(LOG_TAG, "You are not connected to Internet!");
            yes_internet.setVisibility(View.GONE);
            no_internet.setVisibility(View.VISIBLE);

            //   one.setText("You are not connected to Internet!");
            isConnected = false;
            return false;
        }
    }

    private JsonObject getCommentRequestData(
            long post_id, long sub_post_id, String textBody, Long parentCommentId) {
        ListOfCommentsRequest requestModel = new ListOfCommentsRequest();
        requestModel.setDraftId(
                SharedPrefsData.getInt(getApplicationContext(), Constants.DraftID, Constants.PREF_NAME));
        requestModel.setPostId(post_id);
        requestModel.setSubPostId(sub_post_id);
        requestModel.setUserid(allsharedpreference.getEmailId());
        requestModel.setComment(textBody == null ? "" : textBody);

        if (parentCommentId != null && parentCommentId > 0) {
            requestModel.setParentCommentId(parentCommentId);
        }

        String jsonString = new com.google.gson.Gson().toJson(requestModel);
        showLog("API COMMENT REQUEST :" + jsonString);
        String encrpt_data = encrypt(jsonString);
        EncritonRequestData Encriton_Request = new EncritonRequestData();
        Encriton_Request.setData(encrpt_data);
        return new Gson().toJsonTree(Encriton_Request).getAsJsonObject();
    }

    private void WriteComments() {
        if (isFinishing() || leave_comment_white == null) {
            return;
        }
        if (!tryClaimCommentPost()) {
            return;
        }
        long post_id = commentSheetPostId > 0 ? commentSheetPostId : 0L;
        long sub_post_id = commentSheetSubPostId;
        if (post_id <= 0
                && list != null
                && positionx >= 0
                && positionx < list.size()
                && list.get(positionx) != null
                && list.get(positionx).getPostId() != null) {
            post_id = list.get(positionx).getPostId();
            sub_post_id = subPostIdOrDefault(list.get(positionx).getSubPostId());
        }
        if (post_id <= 0) {
            releaseCommentPostInFlight();
            Toast.makeText(this, "Unable to send comment", Toast.LENGTH_SHORT).show();
            return;
        }
        final String textBody =
                leave_comment_white.getText() != null
                        ? leave_comment_white.getText().toString()
                        : "";
        if (textBody.trim().isEmpty()) {
            releaseCommentPostInFlight();
            Toast.makeText(this, "Comment is empty", Toast.LENGTH_LONG).show();
            return;
        }
        final long postIdFinal = post_id;
        final long subPostIdFinal = sub_post_id;
        final long sentAtMs = System.currentTimeMillis();

        setCommentSendUiBusy(true);
        if (linear_no_comment_page != null) {
            linear_no_comment_page.setVisibility(View.GONE);
        }

        JsonObject otp;
        try {
            otp = getCommentRequestData(postIdFinal, subPostIdFinal, textBody, null);
        } catch (Exception e) {
            releaseCommentPostInFlight();
            setCommentSendUiBusy(false);
            toastCommentSendFailure(null);
            return;
        }

        APIService apiService = RestApiClient.getClient().create(APIService.class);
        Call<EncreptionRequest> otp_generation = apiService.comment("v3", otp);
        try {
            otp_generation.enqueue(
                    new Callback<EncreptionRequest>() {

                        @Override
                        public void onResponse(
                                Call<EncreptionRequest> call,
                                Response<EncreptionRequest> response) {
                            if (isFinishing()) {
                                releaseCommentPostInFlight();
                                setCommentSendUiBusy(false);
                                return;
                            }
                            CommentResponuse parsed = null;
                            boolean parsedOk = false;
                            try {
                                EncreptionRequest encreptionRequest =
                                        response != null ? response.body() : null;
                                if (encreptionRequest != null && encreptionRequest.getData() != null) {
                                    String encrpt_data = decrypt(encreptionRequest.getData());
                                    parsed =
                                            new Gson().fromJson(encrpt_data, CommentResponuse.class);
                                    parsedOk = parsed != null;
                                }
                            } catch (Exception e) {
                                Logone.w(e, "WriteComments decrypt");
                                parsedOk = false;
                            }

                            if (parsedOk && parsed.wasSaved()) {
                                applySuccessfulCommentSend(
                                        postIdFinal,
                                        subPostIdFinal,
                                        parsed,
                                        textBody);
                                return;
                            }
                            if (parsedOk
                                    && Boolean.FALSE.equals(parsed.getSuccess())
                                    && !Boolean.TRUE.equals(parsed.getSaved())) {
                                releaseCommentPostInFlight();
                                setCommentSendUiBusy(false);
                                toastCommentSendFailure(parsed.getMsg());
                                return;
                            }
                            confirmSavedCommentOrToast(
                                    postIdFinal, subPostIdFinal, textBody, null, sentAtMs);
                        }

                        @Override
                        public void onFailure(Call<EncreptionRequest> call, Throwable t) {
                            if (isFinishing()) {
                                releaseCommentPostInFlight();
                                setCommentSendUiBusy(false);
                                return;
                            }
                            confirmSavedCommentOrToast(
                                    postIdFinal, subPostIdFinal, textBody, null, sentAtMs);
                        }
                    });
        } catch (Exception e) {
            releaseCommentPostInFlight();
            setCommentSendUiBusy(false);
            Logone.w(e, "WriteComments");
            toastCommentSendFailure(null);
        }
    }

    private void applySuccessfulCommentSend(
            long post_id,
            long sub_post_id,
            CommentResponuse parsed,
            @NonNull String sentText) {
        Runnable afterSave =
                () -> {
                    if (isFinishing()) {
                        releaseCommentPostInFlight();
                        setCommentSendUiBusy(false);
                        return;
                    }
                    if (leave_comment_white != null) {
                        leave_comment_white.setText("");
                    }
                    try {
                        bumpLocalCommentCount(post_id, parsed);
                    } catch (Exception e) {
                        Logone.w(e, "bumpLocalCommentCount");
                    }
                    mergeSavedCommentIntoSheet(
                            post_id, sub_post_id, sentText, parsed.getCommentId(), null);
                    refreshCommentsListAfterPost(post_id, sub_post_id, true);
                };
        if (Looper.myLooper() == Looper.getMainLooper()) {
            afterSave.run();
        } else {
            runOnUiThread(afterSave);
        }
    }

    private void toastCommentSendFailure(String serverMsg) {
        String message = serverMsg == null ? "" : serverMsg.trim();
        String lower = message.toLowerCase(Locale.US);
        boolean showServer =
                !message.isEmpty()
                        && message.length() <= 140
                        && !lower.contains("e11000")
                        && !lower.contains("mongo")
                        && !lower.contains("exception")
                        && !lower.contains("syntax");
        Toast.makeText(
                        HomePage.this,
                        showServer ? message : "Comment failed — try again",
                        Toast.LENGTH_SHORT)
                .show();
    }

    /**
     * Add_Comment can save then drop the HTTP response (timeout/proxy). Re-list and
     * match this send before showing a generic failure.
     */
    private void confirmSavedCommentOrToast(
            long postId,
            long subPostId,
            String textBody,
            Long parentId,
            long sentAtMs) {
        try {
            cancelActiveCommentListCall();
            final int fetchGen = beginCommentListFetch();
            JsonObject otp = getAllCommentRequestData(postId, subPostId);
            APIService apiService = RestApiClient.getClient().create(APIService.class);
            activeCommentListCall = apiService.List_All_Comment_For_Article("v3", otp);
            activeCommentListCall.enqueue(
                    new Callback<EncreptionRequest>() {
                        @Override
                        public void onResponse(
                                Call<EncreptionRequest> call,
                                Response<EncreptionRequest> response) {
                            if (call.isCanceled()) {
                                return;
                            }
                            activeCommentListCall = null;
                            releaseCommentPostInFlight();
                            setCommentSendUiBusy(false);
                            if (isFinishing()) {
                                return;
                            }
                            boolean found = false;
                            ListOfCommentsResponse parsed = null;
                            try {
                                if (!isCurrentCommentListFetch(fetchGen)) {
                                    return;
                                }
                                EncreptionRequest body =
                                        response != null ? response.body() : null;
                                if (body != null && body.getData() != null) {
                                    parsed =
                                            new Gson()
                                                    .fromJson(
                                                            decrypt(body.getData()),
                                                            ListOfCommentsResponse.class);
                                    found =
                                            commentListContainsRecentSend(
                                                    parsed, textBody, parentId, sentAtMs);
                                }
                            } catch (Exception ignored) {
                            }
                            if (found && parsed != null) {
                                if (leave_comment_white != null) {
                                    leave_comment_white.setText("");
                                }
                                try {
                                    bumpLocalCommentCount(postId, null);
                                } catch (Exception e) {
                                    Logone.w(e, "bumpLocalCommentCount confirm");
                                }
                                bindCommentsListFromResponse(parsed, fetchGen);
                                return;
                            }
                            toastCommentSendFailure(null);
                        }

                        @Override
                        public void onFailure(Call<EncreptionRequest> call, Throwable t) {
                            if (call.isCanceled()) {
                                return;
                            }
                            activeCommentListCall = null;
                            releaseCommentPostInFlight();
                            setCommentSendUiBusy(false);
                            if (!isFinishing()) {
                                toastCommentSendFailure(null);
                            }
                        }
                    });
        } catch (Exception e) {
            releaseCommentPostInFlight();
            setCommentSendUiBusy(false);
            toastCommentSendFailure(null);
        }
    }

    private boolean commentListContainsRecentSend(
            ListOfCommentsResponse parsed,
            String textBody,
            Long parentId,
            long sentAtMs) {
        if (parsed == null
                || !Boolean.TRUE.equals(parsed.getSuccess())
                || parsed.getData() == null) {
            return false;
        }
        String want = textBody == null ? "" : textBody.trim();
        if (want.isEmpty()) {
            return false;
        }
        long wantParent = parentId != null && parentId > 0 ? parentId : 0L;
        int myDraft =
                SharedPrefsData.getInt(this, Constants.DraftID, Constants.PREF_NAME);
        for (int i = 0; i < parsed.getData().size(); i++) {
            ListOfCommentsResponse.Datum row = parsed.getData().get(i);
            if (row == null || row.getComment() == null) {
                continue;
            }
            if (!want.equals(row.getComment().trim())) {
                continue;
            }
            long rowParent =
                    row.getParentCommentId() != null ? row.getParentCommentId() : 0L;
            if (rowParent != wantParent) {
                continue;
            }
            if (myDraft > 0 && (row.getDraftId() == null || row.getDraftId() != myDraft)) {
                continue;
            }
            Long commentTime = row.getCommentTime();
            if (commentTime == null || commentTime < sentAtMs - 15000L) {
                continue;
            }
            return true;
        }
        return false;
    }

    private void setCommentSendUiBusy(boolean busy) {
        try {
            if (send_btn_layout != null) {
                send_btn_layout.setEnabled(!busy);
                send_btn_layout.setAlpha(busy ? 0.45f : 1f);
            }
            if (comment_progress != null) {
                comment_progress.setVisibility(busy ? View.VISIBLE : View.GONE);
            }
            if (!busy && send_btn_layout != null && leave_comment_white != null) {
                boolean hasText =
                        leave_comment_white.getText().toString().trim().length() > 0;
                send_btn_layout.setVisibility(hasText ? View.VISIBLE : View.GONE);
            } else if (busy && send_btn_layout != null) {
                send_btn_layout.setVisibility(View.GONE);
            }
            if (leave_comment_white != null) {
                leave_comment_white.setEnabled(!busy);
            }
        } catch (Exception ignored) {
        }
    }

    private JsonObject getAllCommentRequestData(long post_id, long sub_post_id) {

        ListOfCommentsRequest requestModel = new ListOfCommentsRequest();
        requestModel.setDraftId(SharedPrefsData.getInt(getApplicationContext(), Constants.DraftID, Constants.PREF_NAME));
        requestModel.setPostId(post_id);
        requestModel.setSubPostId(sub_post_id);
        requestModel.setUserid(allsharedpreference.getEmailId());


        String jsonString = new com.google.gson.Gson().toJson(requestModel);
        String encrpt_data = null;
        showLog("API REQUEST E" + jsonString.toString());
        encrpt_data = encrypt(jsonString);
        EncritonRequestData Encriton_Request = new EncritonRequestData();
        Encriton_Request.setData(encrpt_data);
        return new Gson().toJsonTree(Encriton_Request).getAsJsonObject();
    }

    private void bumpLocalCommentCount(long postId, @Nullable CommentResponuse parsed) {
        if (list == null || postId <= 0) {
            return;
        }
        for (ModelClass.Datum row : list) {
            if (row == null || row.getPostId() == null || row.getPostId() != postId) {
                continue;
            }
            long sub = subPostIdOrDefault(row.getSubPostId());
            int n = row.getComments() == null ? 0 : row.getComments();
            if (parsed != null
                    && parsed.getComments() != null
                    && parsed.getComments() >= n) {
                n = parsed.getComments();
            } else {
                n = n + 1;
                LocalEngagementStore.bumpComment(getApplicationContext(), postId, sub, 1);
            }
            row.setComments(n);
            LocalEngagementStore.rememberCounts(
                    getApplicationContext(), postId, sub, null, null, row.getComments());
            if (adapter != null) {
                adapter.applyCommentCountToVisibleFlipPage(postId, row.getComments());
            }
            break;
        }
    }

    /** Reload comment sheet after Add_Comment; optional send-lock release for post-send path. */
    private void refreshCommentsListAfterPost(
            long post_id, long sub_post_id, boolean releaseSendLock) {
        if (isFinishing()) {
            if (releaseSendLock) {
                releaseCommentPostInFlight();
                setCommentSendUiBusy(false);
            }
            return;
        }
        if (sub_post_id <= 0) {
            sub_post_id = 1L;
        }
        cancelActiveCommentListCall();
        final int fetchGen = beginCommentListFetch();
        JsonObject otp = getAllCommentRequestData(post_id, sub_post_id);
        if (linear_no_comment_page != null) {
            linear_no_comment_page.setVisibility(View.GONE);
        }
        APIService apiService = RestApiClient.getClient().create(APIService.class);
        activeCommentListCall = apiService.List_All_Comment_For_Article("v3", otp);
        try {
            activeCommentListCall.enqueue(
                    new Callback<EncreptionRequest>() {

                        @Override
                        public void onResponse(
                                Call<EncreptionRequest> call,
                                Response<EncreptionRequest> response) {
                            if (call.isCanceled()) {
                                return;
                            }
                            activeCommentListCall = null;
                            if (releaseSendLock) {
                                releaseCommentPostInFlight();
                                setCommentSendUiBusy(false);
                            }
                            try {
                                if (!isCurrentCommentListFetch(fetchGen)) {
                                    return;
                                }
                                if (response == null || !response.isSuccessful()) {
                                    return;
                                }
                                EncreptionRequest encreptionRequest = response.body();
                                if (encreptionRequest == null || encreptionRequest.getData() == null) {
                                    return;
                                }
                                String encrpt_data = decrypt(encreptionRequest.getData());
                                showLog("comments response:" + encrpt_data);
                                ListOfCommentsResponse validateUserOtp =
                                        new Gson().fromJson(encrpt_data, ListOfCommentsResponse.class);
                                bindCommentsListFromResponse(validateUserOtp, fetchGen);
                            } catch (Exception e) {
                                Logone.w(e, "refreshCommentsListAfterPost onResponse");
                            }
                        }

                        @Override
                        public void onFailure(Call<EncreptionRequest> call, Throwable t) {
                            if (call.isCanceled()) {
                                return;
                            }
                            activeCommentListCall = null;
                            if (releaseSendLock) {
                                releaseCommentPostInFlight();
                                setCommentSendUiBusy(false);
                                if (!isFinishing()) {
                                    toastCommentSendFailure(null);
                                }
                            }
                        }
                    });

        } catch (Exception e) {
            activeCommentListCall = null;
            if (releaseSendLock) {
                releaseCommentPostInFlight();
                setCommentSendUiBusy(false);
            }
            Logone.w(e, "refreshCommentsListAfterPost");
        }
    }

    public void inlist(int category_id) {
        if (skip <= 0L
                && category_id == 0
                && isShareResolvePending()) {
            inlistWhenShareResolveReady(category_id, 0);
            return;
        }

        if (skip <= 0L
                && category_id == this.category_id
                && listAllArticlesCall != null
                && !listAllArticlesCall.isCanceled()) {
            boolean special = isSpecialFeedMode();
            long pin = Math.max(resolvePushPostIdForFeed(), SHARE_ID);
            if (PublicEdgeFeedHelper.isPublicFeedGetInFlight(
                    getApplicationContext(),
                    category_id,
                    0,
                    pin,
                    special,
                    flashNewsModeActive)) {
                showLog("inlist skip — page-0 public GET in flight cat=" + category_id);
                return;
            }
        }
        if (skip <= 0L
                && category_id == this.category_id
                && !OpenPathCache.isForceFeedNetworkPending()) {
            boolean specialInlist = isSpecialFeedMode();
            boolean videoInlist =
                    SharedPrefsData.getBool(
                            HomePage.this, Constants.isVideoPostsSelected, Constants.PREF_NAME);
            if (flashNewsModeActive
                    && R2FlashFeedHelper.isFetchInFlight(getApplicationContext(), 0)) {
                showLog("inlist skip — R2 flash page-0 in flight");
                showFeedPage0PendingUi();
                return;
            }
            if (R2MainFeedHelper.isFetchInFlight(
                    getApplicationContext(), 0, specialInlist, category_id)) {
                showLog("inlist skip — R2 page-0 in flight cat=" + category_id);
                showFeedPage0PendingUi();
                return;
            }
            if (R2MainFeedHelper.canUseR2Feed(
                            getApplicationContext(),
                            category_id,
                            isSearchFeedActive(),
                            specialInlist,
                            videoInlist,
                            flashNewsModeActive)
                    && isMainPublicEdgePage0SatisfiedFor(category_id, specialInlist)
                    && !isStickyFeedOpen()
                    && !isShareResolvePending()) {
                showLog("inlist skip — R2 page-0 already painted cat=" + category_id);
                syncFooterTabToFeedMode();
                return;
            }
        }

        clearHomeFeedFlipForRefresh();
        showFeedPage0PendingUi();
        showLog("inlist called:"+category_id);
        initialCall=false;
        ShowNews_Data_Values(category_id,-1);

        try {

            allsharedpreference = new Allsharedpreference(HomePage.this);
            String Translation = allsharedpreference.getShared_String(Allsharedpreference.Translator);
            if (Translation != null
                    && !Translation.isEmpty()
                    && !Translation.equals(cachedTranslatorJson)) {
                cachedTranslatorJson = Translation;
                cachedTranslatorResponse =
                        new Gson().fromJson(Translation, LanguageModelResponse.class);
            } else if (Translation == null || Translation.isEmpty()) {
                cachedTranslatorJson = null;
                cachedTranslatorResponse = null;
            }
            languageModelResponse = cachedTranslatorResponse;

            if (languageModelResponse != null && languageModelResponse.getData() != null) {
                showLog("");
                showLog("Check Point #6 language response is not null");
                my_feed.setText("" + languageModelResponse.getData().getMyFeed());
                my_feed_text.setText("" + languageModelResponse.getData().getMyFeed());

                try {
                    FooterTabLabels.apply(this, bottomNavigationView, languageModelResponse.getData());
                } catch (Exception ignored) {
                    bottomNavigationView.getMenu().getItem(0).setTitle("" + languageModelResponse.getData().getReload());
                    bottomNavigationView.getMenu().getItem(1).setTitle("" + languageModelResponse.getData().getEvents());
                    bottomNavigationView.getMenu().getItem(3).setTitle("" + languageModelResponse.getData().getCategory());
                    bottomNavigationView.getMenu().getItem(4).setTitle("" + languageModelResponse.getData().getProfile());
                }
                fab_fullpost.setText("" + languageModelResponse.getData().getFullPost());
                fab_video.setText("" + languageModelResponse.getData().getVideoPost());
                fab_article.setText("" + languageModelResponse.getData().getArticle());
                nodatascreen.setText("" + languageModelResponse.getData().getNoData());
                leave_comment_white.setHint("" + languageModelResponse.getData().getWriteComments());

                if (category_id == 0) {
                    type = "" + String.valueOf(SharedPrefsData.getString(HomePage.this, Constants.Selected_Distric_Name1, Constants.PREF_NAME));
                } else if (category_id > 0) {
                    type = resolveCategoryFeedTitle();
                } else {
                    type = languageModelResponse.getData().getMyFeed().toString();
                }
                // Do not steal selection while Daily Updates covers the feed.
                if (!isDailyUpdatesMode()) {
                    syncFooterTabToFeedMode();
                }

                showLog("List size:"+list.size());

                ensureFlipperAdapter(category_id);

            }

        } catch (Exception e) {
            e.printStackTrace();
        }

    }

    private void ensureFlipperAdapter(int category_id) {
        if (adapter != null && flipperAdapterCategoryId == category_id) {
            return;
        }
        final boolean searchOpen = searchSession.isActive();
        if (languageModelResponse == null || languageModelResponse.getData() == null) {
            if (!searchOpen) {
                return;
            }
            type = "News";
        } else if (category_id == 0) {
            type = "" + String.valueOf(SharedPrefsData.getString(HomePage.this, Constants.Selected_Distric_Name1, Constants.PREF_NAME));
        } else if (category_id > 0) {
            type = resolveCategoryFeedTitle();
        } else {
            type = languageModelResponse.getData().getMyFeed().toString();
        }
        adapter = new FlipperAdapter(Activity, HomePage.this, type, category_id, getLifecycle());
        flipperAdapterCategoryId = category_id;
        adapter.setCallback(this);
        if (adScreenArticleOverlay != null) {
            adScreenArticleOverlay.setFeedAdapter(adapter);
        }
        mFlipView.setAdapter(adapter);
        mFlipView.setOnFlipListener(this);
        mFlipView.setOverFlipMode(OverFlipMode.GLOW);
        mFlipView.peakNext(false);
        mFlipView.setOnOverFlipListener(this);
        mFlipView.setOnFlipAppear(this);
    }


    private JsonObject Articles_All(int category_id) {
        int height=0,width=0;
        getWindowManager().getDefaultDisplay().getMetrics(displayMetrics);
        width = displayMetrics.widthPixels;
        height = displayMetrics.heightPixels;
        int isPermissionGranted=0;
        int SDK_VERSION=Build.VERSION.SDK_INT;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                isPermissionGranted=0;
            }else{
                isPermissionGranted=1;
            }
        }else{
            isPermissionGranted=1;
        }
        try {

            TITLE_VALUE = Integer.parseInt(pushUpdatedID);

        } catch (NumberFormatException e) {
            showLog("not a number");
        }

        ListAllArticlesRequest    requestModel = new ListAllArticlesRequest();
        requestModel.setDraftId(SharedPrefsData.getInt(getApplicationContext(), Constants.DraftID, Constants.PREF_NAME));
        requestModel.setCategoryId(category_id);
        requestModel.setLanguageId(SharedPrefsData.getInt(getApplicationContext(), Constants.LanguageID, Constants.PREF_NAME));
        requestModel.setSkip((long) skip);
        requestModel.setLastPostId((long) last_post_id);
        requestModel.setPushPostId((long) TITLE_VALUE);
        requestModel.setReferred_post_id(SharedPrefsData.getString(getApplicationContext(), Constants.REFERRER_POST,  Constants.PREF_NAME));
        requestModel.setSharePostId((long) SHARE_ID);
        requestModel.setActualSkip((long) actual_skip);
        requestModel.setAdvertiserID(allsharedpreference.getAdvertiserId(Allsharedpreference.ADVERTISER_ID));
        requestModel.setDatafrom2g(DATAFROM2G);
        boolean specialMode = isSpecialFeedMode();
        if (flashNewsModeActive) {
            specialMode = false;
        }
        requestModel.setSpecial_posts(specialMode);
        requestModel.setVideo_posts(false);
        requestModel.setPush_posts(flashNewsModeActive);
        requestModel.setScreenHeight(height);
        requestModel.setScreenWidth(width);
        requestModel.setUser_session_id(SharedPrefsData.getString(getApplicationContext(), Constants.USER_SESSION_ID, Constants.PREF_NAME));
        requestModel.setApp_version_name(""+BuildConfig.VERSION_NAME);
        requestModel.setApp_version_number(""+BuildConfig.VERSION_CODE);
        requestModel.setSdk_version(SDK_VERSION);
        requestModel.setNotif_perm_allowed(isPermissionGranted);
        // CF GET serves EDGE_FEED_PAGE_SIZE (50). Play-store APKs without edge still use
        // server default limit 8; dev edge soft-fallback must request 50 or FlipView stops ~8.
        requestModel.setLimit(PublicEdgeFeedHelper.EDGE_FEED_PAGE_SIZE);
        searchSession.augmentListAllArticlesRequest(requestModel);

        String jsonString = new com.google.gson.Gson().toJson(requestModel);
        String encrpt_data = null;
        encrpt_data = encrypt(jsonString);
        showLog("API REQUEST E" + jsonString.toString());
        EncritonRequestData Encriton_Request = new EncritonRequestData();
        Encriton_Request.setData(encrpt_data);
        return new Gson().toJsonTree(Encriton_Request).getAsJsonObject();

    }

    private boolean isListAllArticlesCallInflight() {
        return listAllArticlesCall != null
                && !listAllArticlesCall.isCanceled()
                && isApiRequested;
    }

    private void releaseListAllArticlesCallIfFinished(@Nullable Call<?> call) {
        if (call != null && listAllArticlesCall == call) {
            listAllArticlesCall = null;
        }
    }

    private void cancelListAllArticlesCall() {
        try {
            if (listAllArticlesCall != null && !listAllArticlesCall.isCanceled()) {
                listAllArticlesCall.cancel();
            }
        } catch (Exception ignored) {
        }
        listAllArticlesCall = null;
    }

    private boolean isPaginationInFlightForSkip(long forSkip) {
        try {
            return reqPosPaginationInFlight()
                    && paginationSkipInFlight == forSkip
                    && listAllArticlesCall != null
                    && !listAllArticlesCall.isCanceled();
        } catch (Exception ignored) {
            return false;
        }
    }

    private boolean reqPosPaginationInFlight() {
        return isApiRequested && paginationSkipInFlight >= 0L;
    }

    private void clearPaginationInFlight() {
        isApiRequested = false;
        paginationSkipInFlight = -1L;
    }

    void ShowNews_Data_Values(int category_id,int reqPos) {
        showLog("API CATEGORY ID:" + category_id);
        showLog("API CATEGORY REQPOS:" + reqPos);
        if (searchSession.shouldBlockFeedRequest(reqPos, skip)) {
            showLog("ANYNEWS_SEARCH blocked pagination reqPos=" + reqPos + " skip=" + skip);
            isApiRequested = false;
            searchSession.onBlockedFeedRequest();
            return;
        }
        if (reqPos == 3 && isPaginationInFlightForSkip(skip)) {
            showLog("ShowNews_Data_Values skip — pagination in flight skip=" + skip);
            return;
        }

        boolean specialEarly = isSpecialFeedMode();
        boolean videoEarly =
                SharedPrefsData.getBool(
                        HomePage.this, Constants.isVideoPostsSelected, Constants.PREF_NAME);
        boolean searchEarly = isSearchFeedActive();
        if (reqPos != 3
                && skip <= 0L
                && !OpenPathCache.isForceFeedNetworkPending()
                && PublicEdgeFeedHelper.canUsePublicEdge(
                        searchEarly, specialEarly, videoEarly, flashNewsModeActive, category_id)) {
            long pinEarly = Math.max(resolvePushPostIdForFeed(), SHARE_ID);
            if (PublicEdgeFeedHelper.isPublicFeedGetInFlight(
                    getApplicationContext(),
                    category_id,
                    0,
                    pinEarly,
                    specialEarly,
                    flashNewsModeActive)) {
                showLog(
                        "ShowNews_Data_Values coalesced — page-0 public GET already in flight");
                return;
            }
            if (isMainPublicEdgePage0SatisfiedFor(category_id, specialEarly)
                    && !isStickyFeedOpen()) {
                showLog(
                        "ShowNews_Data_Values skip — page-0 already painted from public edge");
                return;
            }
        }

        // Page-0 / refresh: cancel stale feed. Pagination: never cancel same-skip in flight.
        if (reqPos != 3) {
            cancelListAllArticlesCall();
            clearPaginationInFlight();
        } else if (listAllArticlesCall != null
                && paginationSkipInFlight >= 0L
                && paginationSkipInFlight != skip) {
            cancelListAllArticlesCall();
            clearPaginationInFlight();
        }
        final int gen = ++listAllArticlesGen;
        final int feedReqPos = reqPos;
        if (reqPos == 3) {
            isApiRequested = true;
            paginationSkipInFlight = skip;
        }

        boolean special = specialEarly;
        boolean video = videoEarly;
        boolean search = searchEarly;
        boolean useEdge =
                PublicEdgeFeedHelper.canUsePublicEdge(
                        search, special, video, flashNewsModeActive, category_id);
        if (feedCurrentPage > 4) {
            useEdge = false;
        }
        if (publicFeedListContinuumAfterEdgeMiss && reqPos == 3) {
            useEdge = false;
        }
        if (greetingQuietOriginPage0 && reqPos != 3 && skip <= 0L) {
            greetingQuietOriginPage0 = false;
            useEdge = false;
            showLog("greeting slot refresh — bypass public edge (origin List)");
        }

        if (reqPos != 3) {
            feedSeenPostIds.clear();
            feedCurrentPage = 0;
            publicFeedListContinuumAfterEdgeMiss = false;
            stampAdsOnListAfterR2Miss = false;
            clearMainPublicEdgePage0Satisfied();
        }

        final long pinPostId = Math.max(resolvePushPostIdForFeed(), SHARE_ID);
        final long edgePinPostId = skip <= 0L ? pinPostId : 0L;
        final boolean shareOnlySticky = isShareOnlyStickyOpen();
        final int edgePage =
                PublicEdgeFeedHelper.clampFeedPage(feedCurrentPage);

        // Flash R2 is one page-0 blob (full Redis cap). Pagination uses public edge / List.
        final boolean useR2Flash =
                flashNewsModeActive
                        && R2FlashFeedHelper.canUse()
                        && feedCurrentPage == 0
                        && reqPos != 3;
        final boolean useR2Feed =
                R2MainFeedHelper.canUseR2Feed(
                                getApplicationContext(),
                                category_id,
                                search,
                                special,
                                video,
                                flashNewsModeActive)
                        && feedCurrentPage <= 1
                        && !(special && (reqPos == 3 || feedCurrentPage > 0))
                        && !shareOnlySticky
                        && SHARE_ID <= 0L
                        && !isShareResolvePending();
        if (useR2Flash || useR2Feed) {
            useEdge = false;
        }
        if (shareOnlySticky && skip <= 0L && reqPos != 3 && feedCurrentPage == 0) {
            useEdge = false;
        }

        final long pushStickyId = resolvePushPostIdForFeed();
        if (pushStickyId > 0L
                && isPushStickyFeedOpen()
                && reqPos != 3
                && skip <= 0L) {
            resetFeedNativeAdPoolForFeedReload();
        }
        final boolean useR2StickyLocalPushOpen =
                pushStickyId > 0L
                        && isPushStickyFeedOpen()
                        && pushOpenLocalFeed
                        && R2PushOpenHelper.canUseStickyLocalPushOpen(
                                category_id,
                                special,
                                video,
                                flashNewsModeActive,
                                pushStickyId,
                                pushOpenStateId,
                                pushOpenDistId)
                        && feedCurrentPage == 0
                        && reqPos != 3
                        && skip <= 0L;
        if (useR2StickyLocalPushOpen) {
            final long pinForWrap = pushStickyId;
            final long skipForWrap = skip;
            final int r2LocalGen = gen;
            final int r2LocalCat = category_id;
            final int r2LocalReqPos = feedReqPos;
            final int geoState = pushOpenStateId;
            final int geoDist = pushOpenDistId;
            R2MainFeedHelper.getInstance()
                    .fetchLocalPageAtGeo(
                            getApplicationContext(),
                            0,
                            geoState,
                            geoDist,
                            (localBody, localFailure) -> {
                                if (isStaleFeedSession(r2LocalGen, false, r2LocalCat)) {
                                    return;
                                }
                                if (localBody != null
                                        && R2PushOpenHelper.isAcceptableForPin(
                                                localBody, skipForWrap, pinForWrap)) {                                    PublicEdgeFeedHelper.deliverPlainEdgeOnMain(
                                            getApplicationContext(),
                                            localBody,
                                            pinForWrap,
                                            skipForWrap,
                                            null,
                                            enc -> {
                                                if (isStaleFeedSession(
                                                        r2LocalGen, false, r2LocalCat)) {
                                                    return;
                                                }
                                                if (enc != null) {
                                                    if (shouldRecordPushOpenAck(pinForWrap)) {
                                                        PushOpenAckHelper.enqueueAckForPushTap(
                                                                getApplicationContext(),
                                                                pinForWrap,
                                                                getIntent());
                                                    }
                                                    convertListOfArticles(
                                                            Response.success(enc),
                                                            r2LocalReqPos);
                                                } else {
                                                    enqueueListAllArticlesOrigin(
                                                            r2LocalCat,
                                                            r2LocalReqPos,
                                                            r2LocalGen,
                                                            true);
                                                }
                                            });
                                    return;
                                }
                                showLog(
                                        "R2 local push miss pin="
                                                + pinForWrap
                                                + " geo="
                                                + geoState
                                                + "_"
                                                + geoDist
                                                + " reason="
                                                + localFailure
                                                + " → List_All");
                                enqueueListAllArticlesOrigin(
                                        r2LocalCat, r2LocalReqPos, r2LocalGen, false);
                            });
            return;
        }

        final boolean useR2StickyPushOpen =
                USE_R2_PUSHOPEN_PACK_FOR_PAINT
                        && pushStickyId > 0L
                        && isPushStickyFeedOpen()
                        && R2PushOpenHelper.canUseStickyPushOpen(
                                category_id,
                                special,
                                video,
                                flashNewsModeActive,
                                pushStickyId)
                        && feedCurrentPage == 0
                        && reqPos != 3
                        && skip <= 0L;
        if (useR2StickyPushOpen) {
            final long pinForWrap = pushStickyId;
            final long skipForWrap = skip;
            final int r2StickyGen = gen;
            final int r2StickyCat = category_id;
            final int r2StickyReqPos = feedReqPos;
            R2PushOpenHelper.getInstance()
                    .fetchPushOpenPage(
                            getApplicationContext(),
                            pushStickyId,
                            (pushBody, pushFailure) -> {
                                if (isStaleFeedSession(r2StickyGen, false, r2StickyCat)) {
                                    return;
                                }
                                final int pushOpenArticleRows =
                                        countArticleRowsInPublicEdge(pushBody);
                                if (pushBody != null
                                        && R2PushOpenHelper.isAcceptableForPin(
                                                pushBody, skipForWrap, pinForWrap)
                                        && pushOpenArticleRows
                                                >= MIN_ARTICLE_ROWS_FOR_CLIENT_AD_SEATS) {                                    PublicEdgeFeedHelper.deliverPlainEdgeOnMain(
                                            getApplicationContext(),
                                            pushBody,
                                            pinForWrap,
                                            skipForWrap,
                                            null,
                                            enc -> {
                                                if (isStaleFeedSession(
                                                        r2StickyGen, false, r2StickyCat)) {
                                                    return;
                                                }
                                                if (enc != null) {
                                                    if (shouldRecordPushOpenAck(pinForWrap)) {
                                                        PushOpenAckHelper.enqueueAckForPushTap(
                                                                getApplicationContext(),
                                                                pinForWrap,
                                                                getIntent());
                                                    }
                                                    convertListOfArticles(
                                                            Response.success(enc),
                                                            r2StickyReqPos);
                                                } else {
                                                    enqueueListAllArticlesOrigin(
                                                            r2StickyCat,
                                                            r2StickyReqPos,
                                                            r2StickyGen,
                                                            true);
                                                }
                                            });
                                    return;
                                }
                                final String pushOpenFailReason =
                                        pushBody != null
                                                        && R2PushOpenHelper.isAcceptableForPin(
                                                                pushBody,
                                                                skipForWrap,
                                                                pinForWrap)
                                                        && pushOpenArticleRows
                                                                < MIN_ARTICLE_ROWS_FOR_CLIENT_AD_SEATS
                                                ? "sparse_pack_articles="
                                                        + pushOpenArticleRows
                                                : pushFailure;
                                showLog(
                                        "R2 pushopen miss pin="
                                                + pinForWrap
                                                + " reason="
                                                + pushOpenFailReason
                                                + " → main R2 / List");
                                R2MainFeedHelper.getInstance()
                                        .fetchPage(
                                                getApplicationContext(),
                                                0,
                                                false,
                                                0,
                                                (mainBody, mainFailure) -> {
                                                    if (isStaleFeedSession(
                                                            r2StickyGen, false, r2StickyCat)) {
                                                        return;
                                                    }
                                                    if (mainBody != null
                                                            && R2MainFeedHelper.isAcceptable(
                                                                    mainBody, skipForWrap)
                                                            && R2PushOpenHelper.containsPostId(
                                                                    mainBody, pinForWrap)) {
                                                        PublicEdgeFeedHelper
                                                                .deliverPlainEdgeOnMain(
                                                                        getApplicationContext(),
                                                                        mainBody,
                                                                        pinForWrap,
                                                                        skipForWrap,
                                                                        null,
                                                                        enc -> {
                                                                            if (isStaleFeedSession(
                                                                                    r2StickyGen,
                                                                                    false,
                                                                                    r2StickyCat)) {
                                                                                return;
                                                                            }
                                                                            if (enc != null) {
                                                                                if (shouldRecordPushOpenAck(
                                                                                        pinForWrap)) {
                                                                                    PushOpenAckHelper
                                                                                            .enqueueAckForPushTap(
                                                                                                    getApplicationContext(),
                                                                                                    pinForWrap,
                                                                                                    getIntent());
                                                                                }
                                                                                convertListOfArticles(
                                                                                        Response
                                                                                                .success(
                                                                                                        enc),
                                                                                        r2StickyReqPos);
                                                                            } else {
                                                                                enqueueListAllArticlesOrigin(
                                                                                        r2StickyCat,
                                                                                        r2StickyReqPos,
                                                                                        r2StickyGen,
                                                                                        true);
                                                                            }
                                                                        });
                                                        return;
                                                    }
                                                    showLog(
                                                            "R2 sticky push pin missing on main — List_All push_post_id");
                                                    enqueueListAllArticlesOrigin(
                                                            r2StickyCat,
                                                            r2StickyReqPos,
                                                            r2StickyGen,
                                                            false);
                                                });
                            });
            return;
        }

        final long shareStickyId = shareOnlySticky ? SHARE_ID : 0L;
        final boolean useR2StickyShareOpen =
                shareStickyId > 0L
                        && R2PostHelper.canUseStickyShareOpen(
                                category_id,
                                special,
                                video,
                                flashNewsModeActive,
                                shareStickyId)
                        && feedCurrentPage == 0
                        && reqPos != 3
                        && skip <= 0L;
        if (useR2StickyShareOpen) {
            final long pinForWrap = shareStickyId;
            final long skipForWrap = skip;
            final int r2ShareGen = gen;
            final int r2ShareCat = category_id;
            final int r2ShareReqPos = feedReqPos;
            R2PostHelper.getInstance()
                    .fetchShareStickyPage(
                            getApplicationContext(),
                            shareStickyId,
                            (shareBody, shareFailure) -> {
                                if (isStaleFeedSession(r2ShareGen, false, r2ShareCat)) {
                                    return;
                                }
                                if (shareBody != null
                                        && R2PostHelper.isAcceptableForPin(
                                                shareBody, skipForWrap, pinForWrap)) {                                    PublicEdgeFeedHelper.deliverPlainEdgeOnMain(
                                            getApplicationContext(),
                                            shareBody,
                                            pinForWrap,
                                            skipForWrap,
                                            null,
                                            enc -> {
                                                if (isStaleFeedSession(
                                                        r2ShareGen, false, r2ShareCat)) {
                                                    return;
                                                }
                                                if (enc != null) {
                                                    convertListOfArticles(
                                                            Response.success(enc), r2ShareReqPos);
                                                } else {
                                                    enqueueListAllArticlesOrigin(
                                                            r2ShareCat,
                                                            r2ShareReqPos,
                                                            r2ShareGen,
                                                            true);
                                                }
                                            });
                                    return;
                                }
                                showLog(
                                        "R2 share API+main miss pin="
                                                + pinForWrap
                                                + " reason="
                                                + shareFailure
                                                + " → List_All share_post_id");
                                enqueueListAllArticlesOrigin(
                                        r2ShareCat, r2ShareReqPos, r2ShareGen, false);
                            });
            return;
        }

        if (useR2Flash) {
            final long pinForWrap = edgePinPostId;
            final long skipForWrap = skip;
            final int r2FlashPage = PublicEdgeFeedHelper.clampFeedPage(feedCurrentPage);
            final int r2FlashGen = gen;
            final boolean wantFlashSession = flashNewsModeActive;
            R2FlashFeedHelper.getInstance()
                    .fetchPage(
                            getApplicationContext(),
                            r2FlashPage,
                            (body, failure) -> {
                                if (isStaleFeedSession(
                                        r2FlashGen, false, category_id, wantFlashSession)) {
                                    return;
                                }
                                if (body != null
                                        && R2FlashFeedHelper.isAcceptable(body, skipForWrap)) {                                    PublicEdgeFeedHelper.deliverPlainEdgeOnMain(
                                            getApplicationContext(),
                                            body,
                                            pinForWrap,
                                            skipForWrap,
                                            skipForWrap > 0L ? feedSeenPostIds : null,
                                            enc -> {
                                                if (isStaleFeedSession(
                                                        r2FlashGen,
                                                        false,
                                                        category_id,
                                                        wantFlashSession)) {
                                                    return;
                                                }
                                                if (enc != null) {
                                                    convertListOfArticles(
                                                            Response.success(enc), reqPos);
                                                } else {
                                                    enqueueListAllArticlesOrigin(
                                                            category_id, reqPos, r2FlashGen, true);
                                                }
                                            });
                                    return;
                                }
                                showLog(
                                        "R2 flash miss page="
                                                + r2FlashPage
                                                + " reason="
                                                + failure
                                                + " → public edge / List");
                                fetchFlashPublicEdgeOrList(
                                        category_id,
                                        reqPos,
                                        gen,
                                        skip,
                                        edgePinPostId,
                                        special,
                                        edgePage,
                                        skipForWrap,
                                        pinForWrap);
                            });
            return;
        }

        if (useR2Feed) {
            final long pinForWrap = edgePinPostId;
            final long skipForWrap = skip;
            final int r2Page = PublicEdgeFeedHelper.clampFeedPage(feedCurrentPage);
            final boolean r2Special = special;
            final int r2CategoryId = category_id;
            final int r2Gen = gen;
            if (r2Page > 1) {
                showLog("R2 feed — beyond page 1 → List_All");
                enqueueListAllArticlesOrigin(category_id, reqPos, gen, false);
                return;
            }
            if (reqPos != 3) {
                R2MainFeedHelper.clearPage1Cache();
            }
            R2MainFeedHelper.getInstance()
                    .fetchPage(
                            getApplicationContext(),
                            r2Page,
                            r2Special,
                            r2CategoryId,
                            (body, failure) -> {
                                if (isStaleFeedSession(r2Gen, r2Special, r2CategoryId)) {
                                    return;
                                }
                                if (body != null
                                        && R2MainFeedHelper.isAcceptable(body, skipForWrap)) {
                                    if (r2Page == 0 && !r2Special && r2CategoryId <= 0) {
                                        TypographyFeedSyncHelper.maybeSyncAfterMainPage0(
                                                getApplicationContext(), body);
                                    }                                    PublicEdgeFeedHelper.deliverPlainEdgeOnMain(
                                            getApplicationContext(),
                                            body,
                                            pinForWrap,
                                            skipForWrap,
                                            skipForWrap > 0L ? feedSeenPostIds : null,
                                            enc -> {
                                                if (isStaleFeedSession(
                                                        r2Gen, r2Special, r2CategoryId)) {
                                                    return;
                                                }
                                                if (enc != null) {
                                                    if (shouldRecordPushOpenAck(pinForWrap)) {
                                                        PushOpenAckHelper.enqueueAckForPushTap(
                                                                getApplicationContext(),
                                                                pinForWrap,
                                                                getIntent());
                                                    }
                                                    convertListOfArticles(
                                                            Response.success(enc), reqPos);
                                                } else if (!shouldSkipOriginListForR2Session(
                                                        r2CategoryId,
                                                        search,
                                                        r2Special,
                                                        video,
                                                        reqPos,
                                                        skipForWrap)) {
                                                    enqueueListAllArticlesOrigin(
                                                            category_id, reqPos, r2Gen, true);
                                                } else if (list == null || list.isEmpty()) {
                                                    clearMainPublicEdgePage0Satisfied();
                                                    enqueueListAllArticlesOrigin(
                                                            category_id, reqPos, r2Gen, true);
                                                } else {
                                                    isApiRequested = false;
                                                }
                                            });
                                    return;
                                }
                                if (shouldSkipOriginListForR2Session(
                                        r2CategoryId,
                                        search,
                                        r2Special,
                                        video,
                                        reqPos,
                                        skipForWrap)) {
                                    if (list == null || list.isEmpty()) {
                                        clearMainPublicEdgePage0Satisfied();
                                        showLog(
                                                "R2 feed miss — empty deck, List fallback reason="
                                                        + failure);
                                        enqueueListAllArticlesOrigin(
                                                category_id, reqPos, gen, true);
                                        return;
                                    }
                                    showLog(
                                            "R2 feed miss — skip List (R2 session owns page 0)"
                                                    + " reason="
                                                    + failure);
                                    isApiRequested = false;
                                    return;
                                }
                                showLog(
                                        "R2 feed miss page="
                                                + r2Page
                                                + " cat="
                                                + r2CategoryId
                                                + " special="
                                                + r2Special
                                                + " reason="
                                                + failure);
                                enqueueListAllArticlesOrigin(
                                        category_id, reqPos, gen, true);
                            });
            return;
        }

        if (useEdge) {
            try {
                final long pinForWrap = edgePinPostId;
                final long skipForWrap = skip;
                Call<PublicEdgeFeedResponse> edgeCall =
                        PublicEdgeFeedHelper.enqueuePublicFeedCoalesced(
                                getApplicationContext(),
                                category_id,
                                skip,
                                edgePinPostId,
                                special,
                                flashNewsModeActive,
                                edgePage,
                                new Callback<PublicEdgeFeedResponse>() {
                        @Override
                        public void onResponse(
                                Call<PublicEdgeFeedResponse> call,
                                Response<PublicEdgeFeedResponse> response) {
                            try {
                            if (gen != listAllArticlesGen || isFinishing() || isDestroyed()) {
                                return;
                            }
                            if (call != null && call.isCanceled()) {
                                return;
                            }
                            PublicEdgeFeedResponse body =
                                    response != null ? response.body() : null;
                            if (response != null
                                    && response.isSuccessful()
                                    && PublicEdgeFeedHelper.isAcceptableEdgeResponse(
                                            body, skip)) {
                                String telKind =
                                        flashNewsModeActive
                                                ? "flash"
                                                : (special
                                                        ? "special"
                                                        : (category_id > 0
                                                                ? "category"
                                                                : "main"));
                                PublicEdgeTelemetry.reportFeedResponse(
                                        response,
                                        telKind,
                                        SharedPrefsData.getInt(
                                                getApplicationContext(),
                                                Constants.LanguageID,
                                                Constants.PREF_NAME),
                                        skip);
                                final Set<Long> seenForWrap =
                                        skipForWrap > 0L ? feedSeenPostIds : null;
                                PublicEdgeFeedHelper.deliverPlainEdgeOnMain(
                                        getApplicationContext(),
                                        body,
                                        pinForWrap,
                                        skipForWrap,
                                        seenForWrap,
                                        enc -> {
                                            if (gen != listAllArticlesGen
                                                    || isFinishing()
                                                    || isDestroyed()) {
                                                return;
                                            }
                                            if (call != null && call.isCanceled()) {
                                                return;
                                            }
                                            if (enc != null) {
                                                if (shouldRecordPushOpenAck(pinForWrap)) {
                                                    PushOpenAckHelper.enqueueAckForPushTap(
                                                            getApplicationContext(),
                                                            pinForWrap,
                                                            getIntent());
                                                }
                                                convertListOfArticles(
                                                        Response.success(enc), reqPos);
                                            } else {
                                                enqueueListAllArticlesOrigin(
                                                        category_id, reqPos, gen, true);
                                            }
                                        });
                                return;
                            }
                            String edgeReject =
                                    PublicEdgeFeedHelper.describeEdgeReject(response, skip);
                            showLog(
                                    "public edge miss cat="
                                            + category_id
                                            + " skip="
                                            + skip
                                            + " reason="
                                            + edgeReject);
                            if (skipForWrap <= 0L
                                    && reqPos != 3
                                    && edgeOpenTransientRetryGen != gen
                                    && PublicEdgeFeedHelper.isTransientEdgeFailure(
                                            response, null, skipForWrap)) {
                                edgeOpenTransientRetryGen = gen;
                                showLog(
                                        "public edge transient failure — retry GET once gen="
                                                + gen);
                                Call<PublicEdgeFeedResponse> retry =
                                        PublicEdgeFeedHelper.enqueuePublicFeedCoalesced(
                                                getApplicationContext(),
                                                category_id,
                                                skip,
                                                edgePinPostId,
                                                special,
                                                flashNewsModeActive,
                                                edgePage,
                                                this);
                                if (retry != null) {
                                    listAllArticlesCall = retry;
                                    return;
                                }
                            }
                            if (shouldDeferListFallbackAfterEdgeMiss(reqPos, skipForWrap)) {
                                showLog(
                                        "public edge miss — defer List (feed already painted) reason="
                                                + edgeReject);
                                isApiRequested = false;
                                return;
                            }
                            if (shouldSkipSoftListFallbackAfterEdgePage0(
                                    skipForWrap, reqPos, true)) {
                                showLog(
                                        "public edge-only session — skip List POST reason="
                                                + edgeReject);
                                isApiRequested = false;
                                return;
                            }
                            showLog(
                                    "public feed List_All_Articles fallback reqPos="
                                            + reqPos
                                            + " cat="
                                            + category_id
                                            + " skip="
                                            + skip
                                            + " page="
                                            + edgePage
                                            + " reason="
                                            + edgeReject);
                            // Soft-fall to encrypted List (Node → Redis → Mongo).
                            PublicEdgeFeedHelper.reportEdgeOriginBeacon(
                                    getApplicationContext(),
                                    "client_main_local_list_fallback",
                                    pinForWrap,
                                    SharedPrefsData.getInt(
                                            getApplicationContext(),
                                            Constants.LanguageID,
                                            Constants.PREF_NAME),
                                    PublicEdgeFeedHelper.edgeBeaconStateId(
                                            getApplicationContext(), category_id),
                                    PublicEdgeFeedHelper.edgeBeaconDistId(
                                            getApplicationContext(), category_id));
                            enqueueListAllArticlesOrigin(
                                    category_id, reqPos, gen, true);
                            } finally {
                                releaseListAllArticlesCallIfFinished(call);
                            }
                        }

                        @Override
                        public void onFailure(
                                Call<PublicEdgeFeedResponse> call, Throwable t) {
                            try {
                            if (gen != listAllArticlesGen) {
                                return;
                            }
                            if (call != null && call.isCanceled()) {
                                if (feedReqPos == 3) {
                                    clearPaginationInFlight();
                                }
                                return;
                            }
                            showLog(
                                    "public edge failure cat="
                                            + category_id
                                            + " skip="
                                            + skip
                                            + " err="
                                            + (t != null ? t.getClass().getSimpleName() : "?"));
                            if (skipForWrap <= 0L
                                    && feedReqPos != 3
                                    && edgeOpenTransientRetryGen != gen
                                    && PublicEdgeFeedHelper.isTransientEdgeFailure(
                                            null, t, skipForWrap)) {
                                edgeOpenTransientRetryGen = gen;
                                showLog(
                                        "public edge transient failure — retry GET once gen="
                                                + gen);
                                Call<PublicEdgeFeedResponse> retry =
                                        PublicEdgeFeedHelper.enqueuePublicFeedCoalesced(
                                                getApplicationContext(),
                                                category_id,
                                                skip,
                                                edgePinPostId,
                                                special,
                                                flashNewsModeActive,
                                                edgePage,
                                                this);
                                if (retry != null) {
                                    listAllArticlesCall = retry;
                                    return;
                                }
                            }
                            String failReason =
                                    t != null
                                            ? t.getClass().getSimpleName()
                                                    + ":"
                                                    + String.valueOf(t.getMessage())
                                            : "unknown";
                            if (shouldDeferListFallbackAfterEdgeMiss(reqPos, skipForWrap)) {
                                showLog(
                                        "public edge fail — defer List (feed already painted) reason="
                                                + failReason);
                                isApiRequested = false;
                                return;
                            }
                            if (shouldSkipSoftListFallbackAfterEdgePage0(
                                    skipForWrap, reqPos, true)) {
                                showLog(
                                        "public edge-only session — skip List POST reason="
                                                + failReason);
                                isApiRequested = false;
                                return;
                            }
                            showLog(
                                    "public feed List_All_Articles fallback reqPos="
                                            + reqPos
                                            + " cat="
                                            + category_id
                                            + " skip="
                                            + skip
                                            + " reason="
                                            + failReason);
                            PublicEdgeFeedHelper.reportEdgeOriginBeacon(
                                    getApplicationContext(),
                                    "client_main_local_list_fallback",
                                    pinForWrap,
                                    SharedPrefsData.getInt(
                                            getApplicationContext(),
                                            Constants.LanguageID,
                                            Constants.PREF_NAME),
                                    PublicEdgeFeedHelper.edgeBeaconStateId(
                                            getApplicationContext(), category_id),
                                    PublicEdgeFeedHelper.edgeBeaconDistId(
                                            getApplicationContext(), category_id));
                            enqueueListAllArticlesOrigin(
                                    category_id, reqPos, gen, true);
                            } finally {
                                releaseListAllArticlesCallIfFinished(call);
                            }
                        }
                    });
                if (edgeCall != null) {
                    showLog(
                            "API public edge feed cat="
                                    + category_id
                                    + " skip="
                                    + skip
                                    + " page="
                                    + edgePage);
                    listAllArticlesCall = edgeCall;
                    if (OpenPathCache.isForceFeedNetworkPending()) {
                        OpenPathCache.clearForceFeedNetwork();
                    }
                    return;
                }
                if (reqPos != 3
                        && PublicEdgeFeedHelper.isPublicFeedGetInFlight(
                                getApplicationContext(),
                                category_id,
                                edgePage,
                                edgePinPostId,
                                special,
                                flashNewsModeActive)) {
                    showLog(
                            "public edge coalesced — skip List POST cat="
                                    + category_id
                                    + " page="
                                    + edgePage);
                    return;
                }
            } catch (Exception e) {
                showLog(
                        "public feed List_All_Articles fallback reqPos="
                                + reqPos
                                + " cat="
                                + category_id
                                + " skip="
                                + skip
                                + " reason=edge_enqueue_exception");
            }
        }

        if (shouldSkipOriginListForR2Session(
                category_id, searchEarly, specialEarly, videoEarly, reqPos, skip)) {
            showLog(
                    "skip List POST — R2/CDN owns page 0–1 cat="
                            + category_id
                            + " reqPos="
                            + reqPos);
            isApiRequested = false;
            return;
        }
        showLog(
                "public feed List_All_Articles fallback reqPos="
                        + reqPos
                        + " cat="
                        + category_id
                        + " skip="
                        + skip
                        + " reason=edge_not_eligible_or_build_null");
        enqueueListAllArticlesOrigin(category_id, reqPos, gen, false);
    }

    private boolean shouldSkipOriginListForR2Session(
            int category_id,
            boolean search,
            boolean special,
            boolean video,
            int reqPos,
            long skipForWrap) {
        // Profile categories: Play Store uses List only; dev R2 miss must always POST List.
        if (category_id > 0) {
            return false;
        }
        if (skipForWrap > 0L || reqPos == 3) {
            return false;
        }
        if (isStickyFeedOpen()
                || OpenPathCache.isForceFeedNetworkPending()
                || isShareResolvePending()) {
            return false;
        }
        if (!R2MainFeedHelper.canUseR2Feed(
                getApplicationContext(), category_id, search, special, video, flashNewsModeActive)) {
            return false;
        }
        if (isMainPublicEdgePage0SatisfiedFor(category_id, special)) {
            return true;
        }
        return R2MainFeedHelper.isFetchInFlight(
                getApplicationContext(), PublicEdgeFeedHelper.clampFeedPage(feedCurrentPage), special, category_id);
    }

    private void annotateIntentionalListOrigin(int category_id) {
        try {
            if (flashNewsModeActive) {
                EdgeOriginCallWatch.annotateExpectedListOrigin("expected_flash_feed");
            } else {
                boolean special = isSpecialFeedMode();
                boolean video = SharedPrefsData.getBool(
                        HomePage.this,
                        Constants.isVideoPostsSelected,
                        Constants.PREF_NAME);
                boolean search = isSearchFeedActive();
                if (special) {
                    EdgeOriginCallWatch.annotateExpectedListOrigin(
                            "expected_special_posts");
                } else if (video) {
                    EdgeOriginCallWatch.annotateExpectedListOrigin(
                            "expected_video_posts");
                } else if (search) {
                    EdgeOriginCallWatch.annotateExpectedListOrigin(
                            "expected_search_feed");
                } else if (category_id != 0 && category_id != -1) {
                    EdgeOriginCallWatch.annotateExpectedListOrigin(
                            "expected_category_feed");
                }
            }
        } catch (Exception ignored) {
        }
    }

    /**
     * CF HIT twins already carry hot:eng counts from the edge builder — avoid a
     * background {@code List_All_Articles} on every successful edge paint (HUD noise).
     */
    private void scheduleEdgeEngagementHydrateFromOrigin() {
        // no-op — edge JSON already includes hot:eng counts; origin List duplicated open paint.
    }

    private void mergeOriginEngagementCounts(
            @Nullable java.util.List<ModelClass.Datum> originRows) {
        if (originRows == null || originRows.isEmpty() || list == null || list.isEmpty()) {
            return;
        }
        java.util.HashMap<Long, ModelClass.Datum> byPostId = new java.util.HashMap<>();
        for (ModelClass.Datum o : originRows) {
            if (o != null && o.getPostId() != null) {
                byPostId.put(o.getPostId(), o);
            }
        }
        boolean any = false;
        for (ModelClass.Datum row : list) {
            if (row == null || row.getPostId() == null) {
                continue;
            }
            ModelClass.Datum origin = byPostId.get(row.getPostId());
            if (origin == null) {
                continue;
            }
            long sub =
                    row.getSubPostId() != null && row.getSubPostId() > 0
                            ? row.getSubPostId()
                            : 1L;
            Integer ol = origin.getLikes();
            Integer oc = origin.getComments();
            Integer os = origin.getShares();
            int likes = row.getLikes() != null ? row.getLikes() : 0;
            int comments = row.getComments() != null ? row.getComments() : 0;
            int shares = row.getShares() != null ? row.getShares() : 0;
            int mergedLikes = ol != null ? LocalEngagementStore.displayCount(likes, ol) : likes;
            int likeStatus = row.getLikeStatus() != null ? row.getLikeStatus() : 0;
            mergedLikes = LocalEngagementStore.coerceLikeCount(mergedLikes, likeStatus);
            int mergedComments =
                    oc != null ? LocalEngagementStore.displayCount(comments, oc) : comments;
            int mergedShares =
                    os != null ? LocalEngagementStore.displayCount(shares, os) : shares;
            if (mergedLikes != likes || mergedComments != comments || mergedShares != shares) {
                row.setLikes(mergedLikes);
                row.setComments(mergedComments);
                row.setShares(mergedShares);
                LocalEngagementStore.rememberCounts(
                        getApplicationContext(), row.getPostId(), sub, mergedLikes, mergedShares, mergedComments);
                any = true;
            }
        }
        if (!any) {
            return;
        }
        LocalEngagementStore.applyToList(getApplicationContext(), list);
        try {
            if (mFlipView != null && adapter != null) {
                int page = mFlipView.getCurrentPage();
                if (page >= 0 && page < list.size()) {
                    mFlipView.rebindSettledPage(page);
                }
            }
        } catch (Exception ignored) {
        }
    }

    /** R2 flash miss → CDN {@code /public/flash} then encrypted List ({@code push_posts}). */
    private void fetchFlashPublicEdgeOrList(
            int category_id,
            int reqPos,
            int gen,
            long skip,
            long edgePinPostId,
            boolean special,
            int edgePage,
            long skipForWrap,
            long pinForWrap) {
        try {
            Call<PublicEdgeFeedResponse> edgeCall =
                    PublicEdgeFeedHelper.enqueuePublicFeedCoalesced(
                            getApplicationContext(),
                            category_id,
                            skip,
                            edgePinPostId,
                            special,
                            true,
                            edgePage,
                            new Callback<PublicEdgeFeedResponse>() {
                                @Override
                                public void onResponse(
                                        Call<PublicEdgeFeedResponse> call,
                                        Response<PublicEdgeFeedResponse> response) {
                                    try {
                                    if (gen != listAllArticlesGen || isFinishing() || isDestroyed()) {
                                        return;
                                    }
                                    PublicEdgeFeedResponse body =
                                            response != null ? response.body() : null;
                                    if (response != null
                                            && response.isSuccessful()
                                            && PublicEdgeFeedHelper.isAcceptableEdgeResponse(
                                                    body, skipForWrap)) {
                                        PublicEdgeFeedHelper.deliverPlainEdgeOnMain(
                                                getApplicationContext(),
                                                body,
                                                pinForWrap,
                                                skipForWrap,
                                                skipForWrap > 0L ? feedSeenPostIds : null,
                                                enc -> {
                                                    if (gen != listAllArticlesGen) {
                                                        return;
                                                    }
                                                    if (enc != null) {
                                                        convertListOfArticles(
                                                                Response.success(enc), reqPos);
                                                    } else {
                                                        enqueueListAllArticlesOrigin(
                                                                category_id,
                                                                reqPos,
                                                                gen,
                                                                true);
                                                    }
                                                });
                                        return;
                                    }
                                    showLog(
                                            "flash public edge miss — List_All_Articles fallback");
                                    enqueueListAllArticlesOrigin(
                                            category_id, reqPos, gen, true);
                                    } finally {
                                        releaseListAllArticlesCallIfFinished(call);
                                    }
                                }

                                @Override
                                public void onFailure(
                                        Call<PublicEdgeFeedResponse> call, Throwable t) {
                                    try {
                                    if (gen != listAllArticlesGen) {
                                        return;
                                    }
                                    showLog(
                                            "flash public edge failure — List_All_Articles fallback");
                                    enqueueListAllArticlesOrigin(
                                            category_id, reqPos, gen, true);
                                    } finally {
                                        releaseListAllArticlesCallIfFinished(call);
                                    }
                                }
                            });
            if (edgeCall != null) {
                listAllArticlesCall = edgeCall;
            } else {
                enqueueListAllArticlesOrigin(category_id, reqPos, gen, true);
            }
        } catch (Exception e) {
            enqueueListAllArticlesOrigin(category_id, reqPos, gen, true);
        }
    }

    /** Origin POST List_All_Articles (search/special/video/flash + CF soft-fallback). */
    private void enqueueListAllArticlesOrigin(
            int category_id, int reqPos, int gen, boolean fromEdgeFallback) {
        if (fromEdgeFallback
                && shouldSkipSoftListFallbackAfterEdgePage0(skip, reqPos, true)) {
            showLog("enqueue List skipped — edge page-0 already satisfied this session");
            isApiRequested = false;
            return;
        }
        boolean specialQ = isSpecialFeedMode();
        boolean videoQ =
                SharedPrefsData.getBool(
                        HomePage.this, Constants.isVideoPostsSelected, Constants.PREF_NAME);
        if (shouldSkipOriginListForR2Session(
                category_id, isSearchFeedActive(), specialQ, videoQ, reqPos, skip)) {
            showLog("enqueue List skipped — R2/CDN session (no duplicate origin)");
            isApiRequested = false;
            return;
        }
        if (fromEdgeFallback && skip <= 0L && reqPos != 3) {
            publicFeedListContinuumAfterEdgeMiss = true;
            if (R2MainFeedHelper.isEnabled()) {
                stampAdsOnListAfterR2Miss = true;
            }
        }
        if (!fromEdgeFallback) {
            annotateIntentionalListOrigin(category_id);
        }
        JsonObject otp = Articles_All(category_id);
        APIService apiService = RestApiClient.getClient().create(APIService.class);
        Call<EncreptionRequest> otp_generation;
        if (searchSession.useSearchStoriesEndpoint()) {
            showLog("ANYNEWS_SEARCH enqueue Search_Stories");
            otp_generation = apiService.Search_Stories("v3", otp);
        } else {
            otp_generation = apiService.List_All_Articles("v3", otp);
        }
        listAllArticlesCall = otp_generation;
        try {
            otp_generation.enqueue(new Callback<EncreptionRequest>() {
                @Override
                public void onResponse(Call<EncreptionRequest> call, Response<EncreptionRequest> response) {
                    try {
                        if (gen != listAllArticlesGen || isFinishing() || isDestroyed()) {
                            return;
                        }
                        if (call != null && call.isCanceled()) {
                            return;
                        }
                        convertListOfArticles(response, reqPos);
                    } finally {
                        releaseListAllArticlesCallIfFinished(call);
                    }
                }

                @Override
                public void onFailure(Call<EncreptionRequest> call, Throwable t) {
                    try {
                        if (gen != listAllArticlesGen) {
                            return;
                        }
                        if (reqPos == 3) {
                            clearPaginationInFlight();
                        } else {
                            isApiRequested = false;
                        }
                    } finally {
                        releaseListAllArticlesCallIfFinished(call);
                    }
                }
            });
        } catch (Exception e) {
            if (reqPos == 3) {
                clearPaginationInFlight();
            }
        }
    }
    /**
     * Append new articles while skipping any post already present in the list.
     * Prevents the same post showing twice when pagination returns overlapping data.
     * Ads / share_app / ratings (postId == null) are always kept since they are positional.
     */
    private void rememberFeedSeenPostIds(@Nullable java.util.List<ModelClass.Datum> rows) {
        if (rows == null) return;
        for (ModelClass.Datum d : rows) {
            if (d != null && d.getPostId() != null) {
                feedSeenPostIds.add(d.getPostId());
            }
        }
    }

    /**
     * Article rows in a plain edge / R2 body (no {@code post_type=ad} shells).
     */
    private static int countArticleRowsInPublicEdge(
            @Nullable com.anyNews.anynews.Pojo.PublicEdgeFeedResponse body) {
        if (body == null) {
            return 0;
        }
        JsonArray data = body.getData();
        if (data == null || data.size() == 0) {
            return 0;
        }
        int n = 0;
        for (JsonElement el : data) {
            if (el == null || !el.isJsonObject()) {
                continue;
            }
            JsonObject obj = el.getAsJsonObject();
            String pt = null;
            try {
                if (obj.has("post_type") && !obj.get("post_type").isJsonNull()) {
                    pt = obj.get("post_type").getAsString();
                }
            } catch (Exception ignored) {
            }
            if (pt != null
                    && ("ad".equalsIgnoreCase(pt)
                            || "share_app".equalsIgnoreCase(pt)
                            || "ratings".equalsIgnoreCase(pt))) {
                continue;
            }
            try {
                if (obj.has("post_id") && !obj.get("post_id").isJsonNull()) {
                    n++;
                }
            } catch (Exception ignored) {
            }
        }
        return n;
    }

    /** Drop pooled natives / coordinator state when sticky push reloads page-0. */
    private void resetFeedNativeAdPoolForFeedReload() {
        try {
            destroyLoadedNativeAds();
            AdPreloader.get().clear();
            NativeAdCacheCoordinator.get().clearAll();
        } catch (Exception ignored) {
        }
        if (nativeGoogleAdArray != null) {
            nativeGoogleAdArray.clear();
        }
        if (nativeFBAdArray != null) {
            nativeFBAdArray.clear();
        }
        synchronized (feedNativeAdSeatsInFlight) {
            feedNativeAdSeatsInFlight.clear();
        }
        synchronized (feedNativeSeatLoadDeferred) {
            feedNativeSeatLoadDeferred.clear();
        }
        synchronized (feedNativePrefetchArmedReqPos) {
            feedNativePrefetchArmedReqPos.clear();
        }
        synchronized (feedNativeAttemptedReqPos) {
            feedNativeAttemptedReqPos.clear();
        }
    }

    private static int countFeedArticleRows(@Nullable java.util.List<ModelClass.Datum> rows) {
        if (rows == null || rows.isEmpty()) {
            return 0;
        }
        int n = 0;
        for (ModelClass.Datum d : rows) {
            if (d == null) {
                continue;
            }
            String pt = d.getPostType();
            if (pt == null
                    || "ad".equalsIgnoreCase(pt)
                    || "share_app".equalsIgnoreCase(pt)
                    || "ratings".equalsIgnoreCase(pt)) {
                continue;
            }
            if (d.getPostId() != null) {
                n++;
            }
        }
        return n;
    }

    /**
     * R2/plain-edge page-0 must not wipe a richer {@code List_All_Articles} deck
     * when responses race on Special open.
     */
    private boolean shouldRejectEdgePageReplaceTruncatingDeck(
            @NonNull EncreptionRequest enc, int incomingArticleRows, int listSizeBefore) {
        if (!enc.isPublicEdgePlainPayload() || !isSpecialFeedActive() || listSizeBefore <= 0) {
            return false;
        }
        int existing = countFeedArticleRows(list);
        return existing > incomingArticleRows;
    }

    private void maybeEnqueueSparseR2ListSupplement(int reqPos, int paintedRows) {
        final boolean categoryFeed = category_id > 0;
        if ((!isSpecialFeedActive() && !categoryFeed) || reqPos == 3) {
            return;
        }
        if (!categoryFeed && skip > 0L) {
            return;
        }
        if (paintedRows <= 0 || paintedRows >= SPECIAL_R2_SUPPLEMENT_MIN_ROWS) {
            return;
        }
        if (specialListSupplementFeedGen == listAllArticlesGen) {
            return;
        }
        specialListSupplementFeedGen = listAllArticlesGen;
        clearMainPublicEdgePage0Satisfied();
        if (categoryFeed) {
            skip = 0;
            actual_skip = 0;
            feedCurrentPage = 0;
        }
        showLog(
                (categoryFeed ? "category" : "special")
                        + " R2 sparse rows="
                        + paintedRows
                        + " — supplement List_All_Articles once gen="
                        + listAllArticlesGen
                        + " cat="
                        + category_id);
        annotateIntentionalListOrigin(category_id);
        enqueueListAllArticlesOrigin(category_id, reqPos, listAllArticlesGen, false);
    }

    private void addUniqueArticles(java.util.List<ModelClass.Datum> newData) {
        if (newData == null) return;
        java.util.HashSet<String> existing = new java.util.HashSet<>();
        for (ModelClass.Datum d : list) {
            if (d != null && d.getPostId() != null) {
                existing.add(d.getPostId() + "_" + d.getSubPostId());
            }
        }
        for (ModelClass.Datum d : newData) {
            if (d == null) continue;
            EdgeFeedPostNormalizer.normalize(d);
            if (d.getPostId() == null) {
                list.add(d);
                continue;
            }
            String key = d.getPostId() + "_" + d.getSubPostId();
            if (!existing.contains(key)) {
                list.add(d);
                existing.add(key);
            } else {
                showLog("DEDUP skipped duplicate post key=" + key);
            }
        }
    }

    /**
     * Live Daily Updates + Birthday kill switches from every successful feed poll.
     * Null fields leave splash cache (error envelopes omit these keys on purpose).
     * When Daily Updates is open, reflow cards so master OFF hides immediately.
     */
    private void applyDailyUpdatesHubPollConfig(@Nullable EncreptionRequest enc) {
        if (enc == null) return;
        try {
            if (enc.hasEnable_birthday_special()) {
                ProfileHubConfigHelper.saveBirthdaySpecialEnabled(
                        this, enc.getEnable_birthday_special());
            }
            if (enc.hasBirthday_template_id()) {
                ProfileHubConfigHelper.saveBirthdayTemplate(
                        this,
                        enc.getBirthday_template_id(),
                        enc.hasBirthday_template_image_url()
                                ? enc.getBirthday_template_image_url()
                                : "");
            }
            if (enc.hasEnable_become_a_reporter()) {
                ProfileHubConfigHelper.saveBecomeAReporterEnabled(
                        this, enc.getEnable_become_a_reporter());
            }
            if (enc.getBecome_a_reporter_not_hiring_messages() != null) {
                ProfileHubConfigHelper.saveNotHiringMessages(
                        this, enc.getBecome_a_reporter_not_hiring_messages());
            }
            if (enc.getBecome_a_reporter_hiring_messages() != null) {
                ProfileHubConfigHelper.saveHiringMessages(
                        this, enc.getBecome_a_reporter_hiring_messages());
            }
            if (enc.getBecome_a_reporter_language_ids() != null
                    || enc.getBecome_a_reporter_state_ids() != null
                    || enc.getBecome_a_reporter_dist_ids() != null) {
                ProfileHubConfigHelper.saveBecomeReporterTargeting(
                        this,
                        enc.getBecome_a_reporter_language_ids(),
                        enc.getBecome_a_reporter_state_ids(),
                        enc.getBecome_a_reporter_dist_ids());
            }
            LocalUpdatesConfigHelper.saveMasterEnabledFromPoll(
                    this,
                    enc.getWeather_enabled(),
                    enc.getFuel_enabled(),
                    enc.getGold_enabled(),
                    enc.getJobs_enabled());
            if (enc.getGold() != null) {
                LocalUpdatesConfigHelper.saveGoldFromSplash(this, enc.getGold());
            }
            if (enc.getFuel() != null) {
                LocalUpdatesConfigHelper.saveFuelFromSplash(this, enc.getFuel());
            }
            if (enc.getWeather() != null) {
                LocalUpdatesConfigHelper.saveWeatherFromSplash(this, enc.getWeather());
                WeatherDetailActivity.onWeatherPackUpdated();
            }
            if (enc.getStock_market() != null) {
                DailyUpdatesConfigHelper.saveStockSummaryFromSplash(this, enc.getStock_market());
            }
            if (enc.getJobs() != null) {
                LocalUpdatesConfigHelper.saveJobsFromSplash(this, enc.getJobs());
            }
            if (enc.getTtd() != null) {
                TtdConfigHelper.saveFromSplash(this, enc.getTtd());
            }
            if (enc.getFlash_news() != null) {
                DailyUpdatesConfigHelper.saveFlashHeadlinesFromSplash(this, enc.getFlash_news());
            }
            if (enc.getLocal_headlines() != null) {
                DailyUpdatesConfigHelper.saveLocalHeadlinesFromSplash(this, enc.getLocal_headlines());
            }
            if (enc.getCalendar_panchang_source() != null) {
                ProfileHubConfigHelper.saveCalendarPanchangSource(
                        this, enc.getCalendar_panchang_source());
            }
            TtdConfigHelper.saveEnabledFromPoll(this, enc.getTtd_enabled());
            if (enc.getDaily_updates() != null) {
                DailyUpdatesConfigHelper.saveFromSplash(this, enc.getDaily_updates());
            }
            if (isDailyUpdatesMode() && dailyUpdatesController != null) {
                try {
                    dailyUpdatesController.onHostResume();
                } catch (Exception ignored) {
                }
            }
        } catch (Exception ignored) {
        }
    }

    /** List/Splash envelope ad knobs (pagination + origin fallback when R2 skipped). */
    private void maybePersistFeedAdConfigFromListEnvelope(@Nullable EncreptionRequest enc) {
        if (enc == null) {
            return;
        }
        if (enc.getAd_code() == null
                && enc.getFeed_ad_every_n() == null
                && enc.getAd_prefetch_lookahead() == null
                && enc.getMax_native_ad_loads_in_flight() == null
                && enc.getAd_impr_flush_every_n() == null
                && enc.getDestroy_native_ads_after_impression() == null
                && enc.getUse_second_native_ad_unit() == null
                && enc.getFeed_native_ad_unit_mode() == null
                && enc.getFeed_ad_format() == null
                && enc.getAd_code_secondary() == null) {
            return;
        }
        try {
            FeedAdConfig.saveFromServer(
                    getApplicationContext(),
                    enc.getFeed_ad_every_n(),
                    enc.getAd_prefetch_lookahead(),
                    enc.getMax_native_ad_loads_in_flight(),
                    enc.getAd_impr_flush_every_n(),
                    enc.getFeed_ad_format(),
                    enc.getAd_code(),
                    enc.getDestroy_native_ads_after_impression(),
                    enc.getUse_second_native_ad_unit(),
                    enc.getAd_code_secondary(),
                    enc.getFeed_native_ad_unit_mode());
            if (enc.getDefault_ad_position() != null) {
                FeedAdConfig.saveDefaultAdPositionFromServer(
                        getApplicationContext(), enc.getDefault_ad_position());
            }
            FeedAdConfig.warmFromPrefs(getApplicationContext());
        } catch (Exception ignored) {
        }
    }

    public void convertListOfArticles(Response<EncreptionRequest> response,int reqPos){
        no_article_message = "Please wait while loading ...";
        showLog("reqPos:::::"+reqPos);
        showLog("isFromLocalArticles:::::"+isFromLocalArticles);
        try {
            if (response!=null && response.body() != null) {
                showLog("response body not null");
                isDataParsed=true;
                if (reqPos == 3) {
                    clearPaginationInFlight();
                } else {
                    isApiRequested = false;
                }
                SharedPrefsData.putBool(getApplicationContext(), Constants.HOME_SCREEN, true, Constants.PREF_NAME);
                EncreptionRequest encreptionRequest = response.body();
                encreptionRequest__=encreptionRequest;
                maybePersistFeedAdConfigFromListEnvelope(encreptionRequest);
                applyDailyUpdatesHubPollConfig(encreptionRequest);
                String encrpt_data =
                        encreptionRequest.isPublicEdgePlainPayload()
                                ? encreptionRequest.getData()
                                : decrypt(encreptionRequest.getData());
                if (BuildConfig.DEBUG
                        && encrpt_data != null
                        && encrpt_data.length() > 1
                        && encrpt_data.length() <= 2000) {
                    android.util.Log.d("ALL ARTICLES DATA:", encrpt_data);
                }


                Gson gsonObj = new Gson();
                ModelClass validateUserOtp = gsonObj.fromJson(encrpt_data, ModelClass.class);
                if (Boolean.TRUE.equals(validateUserOtp.getSuccess())) {
                   if (encreptionRequest.getUpdateMenuStatus() != null && encreptionRequest.getUpdateMenuStatus()==3){
                       finish();
                        movetoappStore();
                    }
                    if (encreptionRequest.getUpdateMenuStatus() != null && encreptionRequest.getUpdateMenuStatus()==2 ){
                        PlaystoreUpdateDialog();
                    }
                    // ads_data / ad_positions: metadata only — AdLoader runs on seat land
                    // or scroll-ahead prefetch (one in-flight).
                    final boolean pageReplace = reqPos != 3;
                    if (validateUserOtp.getData() != null && validateUserOtp.getData().size() > 0) {
                        final int listSizeBefore = list.size();
                        final int incomingArticleRows =
                                countFeedArticleRows(validateUserOtp.getData());
                        if (pageReplace
                                && shouldRejectEdgePageReplaceTruncatingDeck(
                                        encreptionRequest, incomingArticleRows, listSizeBefore)) {
                            showLog(
                                    "special: skip R2/edge pageReplace — keeping List deck"
                                            + " existingArticles="
                                            + countFeedArticleRows(list)
                                            + " incoming="
                                            + incomingArticleRows);
                            isApiRequested = false;
                            return;
                        }
                        if (pageReplace) {
                            list.clear();
                            feedSeenPostIds.clear();
                            no_article_message = "Please wait while loading ...";
                        }
                        rememberFeedSeenPostIds(validateUserOtp.getData());
                        addUniqueArticles(validateUserOtp.getData());
                        if (pageReplace) {
                            try {
                                SessionAnalyticsTracker.get()
                                        .onHomeFeedPage0Painted(getApplicationContext());
                            } catch (Exception ignored) {
                            }
                        }
                        if (reqPos == 3
                                && list.size() == listSizeBefore
                                && validateUserOtp.getData().size() > 0) {
                            showLog(
                                    "feed pagination: server returned rows but all deduped"
                                            + " — soft List retry skip="
                                            + skip);
                            advanceFeedSkipAfterResponse(
                                    validateUserOtp,
                                    reqPos,
                                    countFeedArticleRows(validateUserOtp.getData()),
                                    encreptionRequest != null
                                            && encreptionRequest.isPublicEdgePlainPayload());
                            clearPaginationInFlight();
                            enqueueListAllArticlesOrigin(
                                    category_id, 3, listAllArticlesGen, true);
                            return;
                        }
                        if (isSpecialFeedActive()) {
                            stripSpecialFeedAdsIfNeeded();
                        } else {
                            ensureClientFeedAdsReady(encreptionRequest, pageReplace);
                        }
                        requestSize = list.size();
                        last_post_id = validateUserOtp.getLastPostId();
                        final int mergedArticleRows =
                                Math.max(0, list.size() - listSizeBefore);
                        advanceFeedSkipAfterResponse(
                                validateUserOtp,
                                reqPos,
                                mergedArticleRows > 0
                                        ? mergedArticleRows
                                        : incomingArticleRows,
                                encreptionRequest != null
                                        && encreptionRequest.isPublicEdgePlainPayload());
                        if (!list.isEmpty()
                                && list.get(0) != null
                                && list.get(0).getPostId() != null) {
                            updated_post_id_firebase = list.get(0).getPostId().intValue();
                        }
                        showLog("response body not null:"+isFromLocalArticles);
                        //writeNewUser("User", type_firebase, current_time_firebase, draft_id_firebase, device_id_firebase, language_id_firebase, updated_post_id_firebase, positionx);
                        if(isFromLocalArticles){
                           isFromLocalArticles=false;
                           ensureFlipperAdapter(category_id);
                       }
                        ensureFlipperAdapter(category_id);
                        if (adapter == null) {
                            setStaticData();
                            ensureFlipperAdapter(category_id);
                        }
                        if (searchSession.isActive()) {
                            searchSession.onFeedResponse(reqPos);
                        }
                        if (adapter == null) {
                            showLog("adapter null after articles response");
                            return;
                        }
                        showLog("response body not null after load data:");
                        adapter.hasStableIds();
                        final int seatBefore =
                                positionx >= 0 && positionx < list.size() ? positionx : 0;
                        final int flipCountBefore =
                                mFlipView != null ? mFlipView.getPageCount() : listSizeBefore;
                        final boolean feedGrew = list.size() > listSizeBefore;
                        LocalEngagementStore.applyToList(getApplicationContext(), list);
                        if (pageReplace
                                && encreptionRequest != null
                                && encreptionRequest.isPublicEdgePlainPayload()) {
                            scheduleEdgeEngagementHydrateFromOrigin();
                            if (skip <= 0L
                                    && (category_id == 0
                                            || category_id == -1
                                            || category_id > 0)) {
                                if ((isSpecialFeedMode() || category_id > 0)
                                        && incomingArticleRows > 0
                                        && incomingArticleRows
                                                < SPECIAL_R2_SUPPLEMENT_MIN_ROWS) {
                                    maybeEnqueueSparseR2ListSupplement(
                                            reqPos, incomingArticleRows);
                                } else {
                                    markMainPublicEdgePage0Satisfied(
                                            category_id, isSpecialFeedMode());
                                    if (isSpecialFeedMode() && R2MainFeedHelper.isEnabled()) {
                                        R2MainFeedHelper.preloadPage1(
                                                getApplicationContext(), true, category_id);
                                    }
                                }
                                if (!isSpecialFeedMode()
                                        && category_id == 0
                                        && R2MainFeedHelper.isEnabled()) {
                                    R2MainFeedHelper.preloadPage1(
                                            getApplicationContext(), false, 0);
                                }
                                if (OpenPathCache.isForceFeedNetworkPending()) {
                                    OpenPathCache.clearForceFeedNetwork();
                                }
                            }
                        }
                        final boolean quietGrow =
                                reqPos == 3 && feedGrew && listSizeBefore > 0;
                        if (pageReplace && mFlipView != null) {
                            mFlipView.resetSeatForNewFeed();
                        }
                        adapter.setData(list, quietGrow);
                        // Page-0 / reload: do not leave morning scrap under a CF HIT until flip settles.
                        if (pageReplace && !quietGrow) {
                            FlipAdWorkGate.setFlipAnimating(false);
                            adapter.flushPendingAdapterNotifyIfNeeded();
                        }
                        if (pageReplace
                                && !quietGrow
                                && !isSearchFeedActive()
                                && TITLE_VALUE <= 0
                                && SHARE_ID <= 0L
                                && ((category_id == 0 && !localFeedFromDailyUpdates)
                                        || isSpecialFeedActive())) {
                            try {
                                ensureGreetingFeedCoordinator().stampAfterSuccessfulPage0();
                            } catch (Exception ignored) {
                            }
                        }
                        if (reqPos == 3) {
                            clearPaginationInFlight();
                        } else {
                            isApiRequested = false;
                        }
                        if (pageReplace
                                && !quietGrow
                                && !isSearchFeedActive()
                                && TITLE_VALUE <= 0
                                && SHARE_ID <= 0L
                                && ((category_id == 0 && !localFeedFromDailyUpdates)
                                        || isSpecialFeedActive())) {
                            try {
                                ensureGreetingFeedCoordinator().onAfterPage0Paint();
                            } catch (Exception ignored) {
                            }
                        }
                        showLog(
                                "feed append seat="
                                        + seatBefore
                                        + " list="
                                        + list.size()
                                        + " skip="
                                        + skip
                                        + " actual_skip="
                                        + actual_skip);
                        // Append: keep seat on page N+; page-0 paint flips home.
                        if (list.size() > listSizeBefore) {
                            if (mFlipView != null && list.size() > flipCountBefore) {
                                mFlipView.pageCountGrewQuietly();
                            }
                            if (listSizeBefore > 0) {
                                positionx = Math.max(0, Math.min(seatBefore, list.size() - 1));
                                if (mFlipView != null && !mFlipView.isFlipAnimating()) {
                                    syncFlipViewToFeedIndex(seatBefore);
                                }
                            } else {
                                positionx = 0;
                                ppi = 0;
                                try {
                                    if (mFlipView != null) {
                                        mFlipView.flipTo(0);
                                    }
                                } catch (Exception ignored) {
                                }
                            }
                        } else if (reqPos == -1 || positionx < 0 || positionx >= list.size()) {
                            positionx = 0;
                            ppi = 0;
                            try {
                                if (mFlipView != null) {
                                    mFlipView.flipTo(0);
                                }
                            } catch (Exception ignored) {
                            }
                        } else {
                            syncFlipViewToFeedIndex(positionx);
                        }
                        txtNoData.setVisibility(View.GONE);
                        hideHomeFeedLoadingReveal(true);
                        if (isDailyUpdatesMode()) {
                            keepDailyUpdatesCovered();
                        } else if (isCalendarMode()) {
                            keepCalendarCovered();
                        } else if (mFlipView != null) {
                            mFlipView.setVisibility(View.VISIBLE);
                            layout_with_data.setVisibility(View.VISIBLE);
                        }
                        if (pageReplace && !quietGrow && !isDailyUpdatesMode() && !isCalendarMode()) {
                            scheduleSettledVideoAutoplayAfterFeedPaint();
                        }
                        if (pageReplace && category_id == 0 && !localFeedFromDailyUpdates) {
                            syncFooterTabToFeedMode();
                        }
                        if (localFeedFromDailyUpdates) {
                            try {
                                showLocalFeedChromeThin();
                            } catch (Exception ignored) {
                            }
                        }

                        if(allsharedpreference.getShowFirstTimeAnimation()){
                            Display display = getWindowManager().getDefaultDisplay();
                            DisplayMetrics displayMetrics = new DisplayMetrics();
                            getWindowManager().getDefaultDisplay().getMetrics(displayMetrics);
                            int height = displayMetrics.heightPixels;
                            int width = displayMetrics.widthPixels;

                            int resourceId = getResources().getIdentifier(
                                    "status_bar_height", "dimen", "android");
                            int  screenheight = (height - getResources().getDimensionPixelSize(
                                    resourceId));
                            int distance=0;
                            if (getResources().getDisplayMetrics().density <= 1.0) {
                                distance = (int) (screenheight / 2.0);
                            } else {
                                distance = (int) (screenheight / getResources()
                                        .getDisplayMetrics().density);
                            }
                            showLog("DISTANCE1:"+distance);
                            showLog("DISTANCE2:"+getResources()
                                    .getDisplayMetrics().density);
                            mFlipView.peakNext(false);

                            mFlipView.setFlipDistanceperpage(200, getResources()
                                    .getDisplayMetrics().density);
                            allsharedpreference.setShowFirstTimeAnimation(false);

                        }

                    } else {

                        if (validateUserOtp.getData() == null
                                || validateUserOtp.getData().size() == 0) {
                            if (searchSession.isActive()
                                    && searchSession.onEmptyFeedResponse(reqPos)) {
                                initialCall = true;
                                return;
                            }
                            if (reqPos == 3
                                    && isSpecialFeedActive()
                                    && list.size() > 0
                                    && encreptionRequest.isPublicEdgePlainPayload()) {
                                showLog(
                                        "special pagination: empty edge/R2 page —"
                                                + " List_All_Articles continuum skip="
                                                + skip
                                                + " actual_skip="
                                                + actual_skip);
                                publicFeedListContinuumAfterEdgeMiss = true;
                                enqueueListAllArticlesOrigin(
                                        category_id, reqPos, listAllArticlesGen, true);
                                return;
                            }
                            if (list.size() == 0) {
                                if (pageReplace
                                        && isStickyFeedOpen()
                                        && encreptionRequest.isPublicEdgePlainPayload()
                                        && stickyEdgeEmptyListFallbackGen != listAllArticlesGen) {
                                    stickyEdgeEmptyListFallbackGen = listAllArticlesGen;
                                    showLog(
                                            "sticky pin open — edge empty feed, List fallback gen="
                                                    + listAllArticlesGen);
                                    showFeedPage0PendingUi();
                                    isApiRequested = true;
                                    enqueueListAllArticlesOrigin(
                                            category_id, reqPos, listAllArticlesGen, true);
                                    initialCall = true;
                                    return;
                                }
                                if (pageReplace && isStickyFeedOpen()) {
                                    showFeedPage0PendingUi();
                                    initialCall = true;
                                    showLog("sticky pin open — empty feed, keep skeleton");
                                    return;
                                }
                                mFlipView.setVisibility(View.GONE);
                                layout_with_data.setVisibility(View.VISIBLE);
                                hideHomeFeedLoadingReveal(true);
                                post_news_scrren.setVisibility(View.GONE);
                                txtNoData.setVisibility(View.VISIBLE);
                                initialCall=true;
                                showLog("txtNoData VISIBLE::");
                            } else {
                                no_article_message="No articles to read further";
                                try {
                                    if (FeedEndHelper.ensureAtEnd(list, HomePage.this)
                                            && adapter != null) {
                                        LocalEngagementStore.applyToList(getApplicationContext(), list);
                                        adapter.setData(list);
                                    }
                                } catch (Exception ignored) {
                                }
                            }

                        }
                    }
                } else {
                    if (searchSession.isActive()
                            && searchSession.onFailedFeedResponse(reqPos)) {
                        initialCall = true;
                        return;
                    }
                    mFlipView.setVisibility(View.GONE);
                    layout_with_data.setVisibility(View.VISIBLE);
                    hideHomeFeedLoadingReveal(true);
                    post_news_scrren.setVisibility(View.GONE);
                    txtNoData.setVisibility(View.VISIBLE);
                    initialCall=true;
                    showLog("txtNoData VISIBLE::");

                }

                if(encreptionRequest.isUpdate_user_language()){
                    LanguageSelection(SharedPrefsData.getInt(getApplicationContext(), Constants.LanguageID, Constants.PREF_NAME));

                }


                showReporterLogin = encreptionRequest.isShow_reporter_login();
                showLog("showReporterLogin:" + showReporterLogin);
                // Footer center = WhatsApp only; reporter create lives on Profile (isFooterShowPlus false).
                floatingActionButtonHome.setVisibility(View.GONE);
                applyFooterCenterShare();
                if (encreptionRequest.getPrompt_notifications_on_open() != null) {
                    SharedPrefsData.putBool(
                            getApplicationContext(),
                            Constants.PROMPT_NOTIFICATIONS_ON_OPEN,
                            Boolean.TRUE.equals(
                                    encreptionRequest.getPrompt_notifications_on_open()),
                            Constants.PREF_NAME);
                }
                if (encreptionRequest.getNotification_reprompt_enabled() != null) {
                    SharedPrefsData.putBool(
                            getApplicationContext(),
                            Constants.NOTIFICATION_REPROMPT_ENABLED,
                            Boolean.TRUE.equals(
                                    encreptionRequest.getNotification_reprompt_enabled()),
                            Constants.PREF_NAME);
                }
                if (encreptionRequest.getNotification_reprompt_wave() != null) {
                    SharedPrefsData.putInt(
                            getApplicationContext(),
                            Constants.NOTIFICATION_REPROMPT_WAVE,
                            Math.max(
                                    0,
                                    encreptionRequest.getNotification_reprompt_wave()),
                            Constants.PREF_NAME);
                }
                if (encreptionRequest.getNotification_reprompt_due() != null) {
                    boolean serverDue = Boolean.TRUE.equals(
                            encreptionRequest.getNotification_reprompt_due());
                    SharedPrefsData.putBool(
                            getApplicationContext(),
                            Constants.NOTIFICATION_REPROMPT_DUE,
                            serverDue,
                            Constants.PREF_NAME);
                }
                boolean feedAskOnOpen = Boolean.TRUE.equals(
                        encreptionRequest.getPrompt_notifications_on_open());
                boolean feedCampaignOn = Boolean.TRUE.equals(
                        encreptionRequest.getNotification_reprompt_enabled());
                if (!feedAskOnOpen && !feedCampaignOn) {
                    clearNotificationRepromptDueLocal();
                } else if (encreptionRequest.getNotification_reprompt_due() != null
                        && !Boolean.TRUE.equals(
                                encreptionRequest.getNotification_reprompt_due())) {
                    clearNotificationRepromptDueLocal();
                }
                clearStaleNotificationAskPrefsIfModesOff();
                boolean duePreferPrefs = isAdminNotificationRepromptDue();
                if (duePreferPrefs) {
                    Boolean pushPermAlert = encreptionRequest.getShow_push_perm_alert();
                    boolean serverCampaignAlert =
                            pushPermAlert != null && pushPermAlert;
                    showNotificationAlert(serverCampaignAlert || duePreferPrefs);
                }
            }else{
                isDataParsed=true;
                showLog("response body null");
                no_article_message="No articles to read further";
                if (reqPos == 3) {
                    clearPaginationInFlight();
                } else {
                    isApiRequested = false;
                }
            }

            initialCall=true;
            updateHomePageNavigationForSeat();
            try {
                applyFooterSlotVisibility();
                ensureSpecialMenuIconAlwaysVisible();
                setupSpecialTabBulb();
                syncHomeFooterCenterColumn();
                scheduleRepositionCenterFabForVisibleTabs(0L);
            } catch (Exception ignored) {
            }

        } catch (NullPointerException e) {
            e.printStackTrace();
            hideHomeFeedLoadingReveal(true);
            if (reqPos == 3) {
                clearPaginationInFlight();
            } else {
                isApiRequested = false;
            }
        }

    }

    /**
     * Close comments overlay (toolbar X and system/gesture back). Runs before double-tap-exit
     * so edge swipe never finishes HomePage while comments are open.
     */
    private boolean closeCommentsOverlay() {
        if (comment_page == null || !comment_page.isShown()) {
            return false;
        }
        comment_page.setVisibility(View.GONE);
        if (leave_comment_white != null) {
            leave_comment_white.setText("");
        }
        try {
            InputMethodManager imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
            if (imm != null && leave_comment_white != null) {
                imm.hideSoftInputFromWindow(leave_comment_white.getWindowToken(), 0);
            }
        } catch (Exception ignored) {
        }
        return true;
    }

    /**
     * Predictive back (Android 13+): route gesture/system back through {@link #handleHomeBackNavigation}.
     */
    private void registerHomePredictiveBack() {
        if (commentsPredictiveBackCallback != null) {
            return;
        }
        commentsPredictiveBackCallback =
                new OnBackPressedCallback(true) {
                    @Override
                    public void handleOnBackPressed() {
                        handleHomeBackNavigation();
                    }
                };
        getOnBackPressedDispatcher().addCallback(this, commentsPredictiveBackCallback);
    }

    @Override
    public void onBackPressed() {
        handleHomeBackNavigation();
    }

    /**
     * Thin back stack: comments → local chrome → calendar → Daily Updates →
     * Special → fragment pop → nested gallery → fullscreen → double-tap home (no prev card).
     */
    private void handleHomeBackNavigation() {
        showLog("isPlayingVideoInFullScreen" + FlipperAdapter.fullscreen);
        showLog("isPlayingVideoInFullScreen" + isPlayingVideoInFullScreen);
        if (isFinishing() || isDestroyed()) {
            return;
        }
        try {
            if (adScreenArticleOverlay != null && adScreenArticleOverlay.isShowing()) {
                adScreenArticleOverlay.dismiss(true);
                return;
            }
        } catch (Exception ignored) {
        }
        if (closeCommentsOverlay()) {
            return;
        }
        if (localFeedFromDailyUpdates
                || (localFeedChromeRoot != null
                && localFeedChromeRoot.getVisibility() == View.VISIBLE)) {
            beginInstantNewsFooterReturn(true);
            return;
        }
        if (isCalendarMode()) {
            if (calendarFromDailyUpdates) {
                exitCalendarToDailyUpdates();
            } else {
                beginInstantNewsFooterReturn(false);
            }
            return;
        }
        if (isDailyUpdatesMode()) {
            beginInstantNewsFooterReturn(false);
            return;
        }
        if (flashNewsModeActive
                || SharedPrefsData.getBool(
                        HomePage.this, Constants.isUnreadPostsSelected, Constants.PREF_NAME)) {
            beginInstantNewsFooterReturn(true);
            return;
        }
        int count = this.getSupportFragmentManager().getBackStackEntryCount();
        if (count != 0) {
            getSupportFragmentManager().popBackStack();
            return;
        }
        if (mFlipView != null) {
            try {
                View page = mFlipView.getCurrentPageView();
                if (SpecialGalleryFlipHelper.tryConsumeBack(page != null ? page : mFlipView)) {
                    return;
                }
            } catch (Exception e) {
                android.util.Log.e("MagazineCrash", "onBack nested gallery: " + e.getMessage());
            }
        }
        if (isSearchFeedActive()) {
            exitSearchFeedMode();
            return;
        }
        if (txtNoData != null && txtNoData.getVisibility() == View.VISIBLE) {
            showLog("Check Point #2 : HomePage back from empty");
            beginInstantNewsFooterReturn(true);
            return;
        }
        if (FlipperAdapter.fullscreen) {
            try {
                if (mFlipView != null && ppi >= 0 && ppi < mFlipView.getChildCount()) {
                    View flipChild = mFlipView.getChildAt(ppi);
                    if (flipChild != null && adapter != null) {
                        PlayerView simpleExoPlayerView =
                                flipChild.findViewById(R.id.normal_video_player);
                        ConstraintLayout layoutParentTop =
                                flipChild.findViewById(R.id.layoutParentTop);
                        LinearLayout layoutParentTitle =
                                flipChild.findViewById(R.id.layoutParentTitle);
                        LinearLayout layoutParentReportDetails =
                                flipChild.findViewById(R.id.ll_footer_layout);
                        LinearLayout layoutParentMiddle =
                                flipChild.findViewById(R.id.layoutParentMiddle);
                        adapter.showExoPlayerInFullScreen(
                                FlipperAdapter.fullscreen,
                                simpleExoPlayerView,
                                layoutParentTop,
                                layoutParentMiddle,
                                layoutParentReportDetails,
                                layoutParentTitle);
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
            return;
        }
        if (isPlayingVideoInFullScreen) {
            try {
                if (adapter != null && adapter.customPlayerUiController != null) {
                    adapter.customPlayerUiController.onYouTubePlayerExitFullScreen();
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
            return;
        }
        if (floating_action_button != null && floating_action_button.isShown()) {
            floating_action_button.setVisibility(View.GONE);
            if (floatingActionButtonHome != null) {
                floatingActionButtonHome.setRotation(0);
            }
            try {
                if (fab1 != null) fab1.startAnimation(fab_close);
                if (fab2 != null) fab2.startAnimation(fab_close);
                if (fab4 != null) fab4.startAnimation(fab_close);
            } catch (Exception ignored) {
            }
            isOpen = false;
            if (mFlipView != null) {
                mFlipView.setVisibility(View.VISIBLE);
            }
            if (top_item_layout != null) {
                top_item_layout.setVisibility(View.GONE);
            }
            return;
        }
        performHomeExitGesture();
    }

    /** Article reader (main/special/local/DU feed flip): back exits app — not previous story. */
    private boolean isMainArticleFlipExitEligible() {
        if (mFlipView == null || mFlipView.getVisibility() != View.VISIBLE) {
            return false;
        }
        if (comment_page != null && comment_page.isShown()) {
            return false;
        }
        if (FlipperAdapter.fullscreen || isPlayingVideoInFullScreen) {
            return false;
        }
        if (isSearchFeedActive()) {
            return false;
        }
        return list != null && !list.isEmpty();
    }

    /**
     * Minimize to launcher on second back within 2s; first back shows tap-to-exit toast
     * (predictive back, flip over-drag, toolbar).
     */
    private void performHomeExitGesture() {
        if (mBackPressed + 2000 > System.currentTimeMillis()) {
            // Minimize to launcher — never finish HomePage from gesture / predictive back.
            Intent setIntent = new Intent(Intent.ACTION_MAIN);
            setIntent.addCategory(Intent.CATEGORY_HOME);
            setIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            if (getApplicationContext() != null
                    && getApplicationContext().getPackageName().equals(BuildConfig.APPLICATION_ID)) {
                startActivity(setIntent);
            }
            return;
        }
        try {
            if (languageModelResponse != null
                    && languageModelResponse.getData() != null
                    && languageModelResponse.getData().getTapToExit() != null) {
                Toast.makeText(
                                getBaseContext(),
                                languageModelResponse.getData().getTapToExit(),
                                Toast.LENGTH_SHORT)
                        .show();
            }
        } catch (Exception ignored) {
        }
        mBackPressed = System.currentTimeMillis();
    }

    private JsonObject ReportParams() {

        DilogeResest dilogeResest = new DilogeResest();
        dilogeResest.setLanguageId(SharedPrefsData.getInt(getApplicationContext(), Constants.LanguageID, Constants.PREF_NAME));


        return new Gson().toJsonTree(dilogeResest).getAsJsonObject();
    }

    private JsonObject DailogRequest(String reson, long last_post_id, String full_image_edt_news_headlines) {

        DialogSendRequest dilogeResest = new DialogSendRequest();

        dilogeResest.setDraftId(SharedPrefsData.getInt(getApplicationContext(), Constants.DraftID, Constants.PREF_NAME));
        dilogeResest.setLanguageId(SharedPrefsData.getInt(getApplicationContext(), Constants.LanguageID, Constants.PREF_NAME));
        dilogeResest.setOption("" + reson);
        dilogeResest.setPostId(last_post_id);
        dilogeResest.setReason("" + full_image_edt_news_headlines);


        return new Gson().toJsonTree(dilogeResest).getAsJsonObject();
    }

    @Override
    public boolean dispatchTouchEvent(MotionEvent ev) {
        if (ev.getActionMasked() == MotionEvent.ACTION_DOWN) {
            footerGestureDownItemId = 0;
            if (bottomNavigationView != null
                    && isRawTouchInsideView(bottomNavigationView, ev.getRawX(), ev.getRawY())) {
                footerGestureDownItemId = footerItemIdAt(ev.getRawX(), ev.getRawY());
            }
        }
        try {
            return super.dispatchTouchEvent(ev);
        } catch (Exception e) {
            android.util.Log.e("HomePage", "dispatchTouchEvent: " + e.getMessage());
            return true;
        }
    }

  /** Menu id of the visible footer item under this screen point, or 0. */
    private int footerItemIdAt(float rawX, float rawY) {
        try {
            if (bottomNavigationView == null) {
                return 0;
            }
            View menuChild = bottomNavigationView.getChildAt(0);
            if (!(menuChild instanceof ViewGroup)) {
                return 0;
            }
            ViewGroup menu = (ViewGroup) menuChild;
            for (int i = 0; i < menu.getChildCount(); i++) {
                View child = menu.getChildAt(i);
                if (!(child instanceof BottomNavigationItemView)
                        || child.getVisibility() != View.VISIBLE
                        || !isRawTouchInsideView(child, rawX, rawY)) {
                    continue;
                }
                MenuItem data = ((BottomNavigationItemView) child).getItemData();
                return data != null ? data.getItemId() : 0;
            }
        } catch (Exception ignored) {
        }
        return 0;
    }

    /**
     * Ignore footer clicks when Material rebinds the touched view to another menu id
     * between ACTION_DOWN and ACTION_UP (Reload tap mis-delivered as Profile).
     */
    private boolean ignoreReboundFooterNavigation(@NonNull MenuItem delivered) {
        int down = footerGestureDownItemId;
        if (down == 0 || delivered.getItemId() == down) {
            return false;
        }
        showLog(
                "footer nav ignored — rebound down="
                        + down
                        + " delivered="
                        + delivered.getItemId());
        if (bottomNavigationView != null
                && bottomNavigationView.getSelectedItemId() != down) {
            if (down == R.id.navigation_home
                    && ProfileHubConfigHelper.isFooterShowReload(this)) {
                beginInstantNewsFooterReturn(true);
            } else if (down == R.id.navigation_catagiries
                    && ProfileHubConfigHelper.isFooterShowSpecial(this)
                    && isDeviceOnline()) {
                performSpecialFeedOpen();
            }
        } else if (down == R.id.navigation_catagiries) {
            selectFooterTabWithoutMotion(R.id.navigation_catagiries);
        }
        return true;
    }

    private static boolean isRawTouchInsideView(@Nullable View v, float rawX, float rawY) {
        if (v == null || v.getVisibility() != View.VISIBLE) {
            return false;
        }
        int[] loc = new int[2];
        try {
            v.getLocationOnScreen(loc);
        } catch (Exception e) {
            return false;
        }
        return rawX >= loc[0]
                && rawX <= loc[0] + v.getWidth()
                && rawY >= loc[1]
                && rawY <= loc[1] + v.getHeight();
    }

    public boolean onTouchEvent(MotionEvent event) {

        switch (event.getAction()) {

            case MotionEvent.ACTION_DOWN:
                x1 = event.getX();

                break;

            case MotionEvent.ACTION_UP:

                x2 = event.getX();
                float deltaX = x2 - x1;
                if (Math.abs(deltaX) > MIN_DISTANCE) {
                } else {
                }
                break;
        }
        return super.onTouchEvent(event);
    }


    private void refreshDetails() {
        showLog("positionx::" + positionx);
        showLog("LIST SIZE:" + list.size() + ":positionx:" + positionx);
        if (feedPrefetchRunnable != null) {
            feedPaginationHandler.removeCallbacks(feedPrefetchRunnable);
        }
        final int seat = positionx;
        feedPrefetchRunnable =
                () -> {
                    if (seat != positionx) {
                        return;
                    }
                    runNearEndFeedPrefetch();
                };
        feedPaginationHandler.postDelayed(feedPrefetchRunnable, FEED_PREFETCH_DEBOUNCE_MS);

        if (list == null
                || list.isEmpty()
                || positionx < Math.max(0, list.size() - FEED_PREFETCH_FROM_END)) {
            refreshDetailsFooterOnly();
        }
    }

    /**
     * Prefetch when within {@link #FEED_PREFETCH_FROM_END} of list tail — debounced from
     * {@link #refreshDetails()} so rapid flip does not cancel the in-flight page.
     */
    private boolean feedHasMorePages() {
        if ("No articles to read further".equals(no_article_message)) {
            return false;
        }
        if (FeedEndHelper.hasAtEnd(list)) {
            return false;
        }
        return true;
    }

    private void runNearEndFeedPrefetch() {
        if (list == null || list.isEmpty()) {
            return;
        }
        if (isApiRequested || !feedHasMorePages()) {
            return;
        }
        int prefetchAt = Math.max(0, list.size() - FEED_PREFETCH_FROM_END);
        if (positionx < prefetchAt) {
            return;
        }
        maybePrefetchNextFeedPage(true);
    }

    private void maybePrefetchNextFeedPage(boolean fromNearEnd) {
        if (list == null || list.isEmpty()) {
            return;
        }
        if (isPaginationInFlightForSkip(skip)) {
            showLog("prefetch skip — page in flight skip=" + skip);
            return;
        }
        showLog(
                "request at position prefetch nearEnd="
                        + fromNearEnd
                        + " size="
                        + list.size()
                        + " seat="
                        + positionx
                        + " skip="
                        + skip);
        ShowNews_Data_Values(category_id, 3);
        if (fromNearEnd) {
            hideProgress();
        }
    }

    private void refreshDetailsFooterOnly() {
        if (bottomNavigationView == null) {
            return;
        }
        try {
            bottomNavigationView.getMenu().getItem(0).setIcon(R.drawable.refresh_icon);
            bottomNavigationView.getMenu().getItem(0).setTitle("" + languageModelResponse.getData().getReload());
        } catch (Exception ignored) {
        }
    }


    private JsonObject firebaseJSON() {
        FirebaseAnalyticsJSON requestModel = new FirebaseAnalyticsJSON();

        requestModel.setPostID("" + list.get(positionx).getPostId());
        requestModel.setDraftId(SharedPrefsData.getInt(getApplicationContext(), Constants.DraftID, Constants.PREF_NAME));

        return new Gson().toJsonTree(requestModel).getAsJsonObject();

    }

    @SuppressLint("SetTextI18n")
    @Override
    public void onFlippedToPage(FlipView view, int position, long id) {
        try {
            FlipAdWorkGate.setFlipAnimating(view != null && view.isFlipAnimating());
        } catch (Exception ignored) {
        }
        final int settledFrom = positionx;
        maybeShowAdFlipMediaCovers(settledFrom, position);
        try {
            if (view == mFlipView && adScreenArticleOverlay != null && adScreenArticleOverlay.isShowing()) {
                if (position != settledFrom) {
                    view.post(() -> view.flipTo(settledFrom));
                }
                return;
            }
        } catch (Exception ignored) {
        }
        // Samsung-critical: stop prior page audio (Exo/YT/native ad/VAST/WebView) + TTS
        // before the delayed settle work runs.
        try {
            if (position != positionx) {
                ArticleTtsHelper.stopAll();
            }
        } catch (Exception ignored) {
        }
        pauseVideoLight();
        try {
            if (adapter != null) {
                adapter.releaseOffscreenAdMediaAfterSettle(position);
            }
        } catch (Exception ignored) {
        }
        if (flipSettleRunnable != null) {
            flipSettleHandler.removeCallbacks(flipSettleRunnable);
        }
        final FlipView settleView = view;
        final int settlePosition = position;
        final long settleId = id;
        flipSettleRunnable =
                () -> onFlippedToPage1(settleView, settlePosition, settleId);
        flipSettleHandler.postDelayed(flipSettleRunnable, 50L);

    }

    private void clearWindowSecureFlagIfNeeded() {
        try {
            if ((getWindow().getAttributes().flags & WindowManager.LayoutParams.FLAG_SECURE) != 0) {
                getWindow().clearFlags(WindowManager.LayoutParams.FLAG_SECURE);
            }
        } catch (Exception ignored) {
        }
    }

    public void onFlippedToPage1(FlipView view, int position, long id) {
        showLog("onFlippedToPage1:::");
        try {
            FlipAdWorkGate.setFlipAnimating(false);
            hideAdFlipMediaCoversAfterSettle();
            flushDeferredAdapterRefresh();
        } catch (Exception ignored) {
        }
        if (list == null || position < 0 || position >= list.size() || list.get(position) == null) {
            showLog("onFlippedToPage1 skip: bad position=" + position);
            return;
        }
        isPlayingVideoInFullScreen=false;
        currentView=view;
        initialCall=true;
        positionx = position;
        post_type = list.get(position).getPostType();

        updateHomePageNavigationForSeat();
        try {
            updated_post_id_firebase = list.get(positionx).getPostId().intValue();
        } catch (NullPointerException e) {
            e.printStackTrace();
        }
        showLog("CHECK POINT ONFLIPPEDTOPAGE 2");
        if (position >= 0 && position < 2) {
            ppi = position;
        } else {
            ppi = 1;
        }
        clearWindowSecureFlagIfNeeded();
        if (post_type != null
                && post_type.equalsIgnoreCase("image_gallery")
                && adapter != null
                && mFlipView != null) {
            adapter.closeGalleryShareLayout(mFlipView.getChildAt(ppi));
        }
        refreshDetails();
        showLog("CHECK POINT ONFLIPPEDTOPAGE 4");
//        if (adapter != null) {
//            adapter.hasStableIds();
//            adapter.notifyDataSetChanged();
//        }
        showLog("CHECK POINT ONFLIPPEDTOPAGE 5");
        try {
            if (player != null) {
                player.setPlayWhenReady(false);
                player.stop();
                player.seekTo(0);
            }
            if (progress_bar_for_video != null) {
                progress_bar_for_video.setVisibility(View.VISIBLE);
            }
            if (mute_video_player_image != null) {
                mute_video_player_image.setImageResource(R.drawable.ic_volume_off);
            }
            if (mute_video_player_text != null) {
                mute_video_player_text.setText("Unmute");
            }
            if (time_for_video != null) {
                time_for_video.setText("00:00");
            }
            if (simpleSeekBar != null) {
                simpleSeekBar.setMax(0);
            }

        } catch (NullPointerException e) {
            e.printStackTrace();
        }
        showLog("CHECK POINT ONFLIPPEDTOPAGE 6");
//        AudioManager audio = (AudioManager) getApplicationContext().getSystemService(Context.AUDIO_SERVICE);
//        int maxVolume = audio.getStreamMaxVolume(AudioManager.STREAM_MUSIC);
//
//        int seventyVolume = (int) (maxVolume * percent);
//       // audio.setStreamVolume(AudioManager.STREAM_MUSIC, seventyVolume, 0);
//
        //youTubePlayerViewHalf= FlipperAdapter.youTubePlayerViewHalf;
       /* if (FlipperAdapter.youTubePlayerViewHalf != null) {
            FlipperAdapter.youTubePlayerViewHalf.pause();
            FlipperAdapter.youTubePlayerViewHalf=null;
            adapter.hasStableIds();
            adapter.notifyDataSetChanged();
        } else */

        //showNormalImage(view,position);
//        if (post_type.equals("normal_video")) {
//          //  FlipperAdapter.youTubePlayerViewHalf.cueVideo(list.get(position).getVideoUrl(),0);
//            //adapter.showNormalVideo(currentView,position);
//        }else{
//            pauseVideo();
//        }

        //loading Ad (flip-safe defer — no full native pool rewrite)
        if (!isSpecialFeedActive()
                && list.get(positionx).getPostType() != null
                && list.get(positionx).getPostType().equalsIgnoreCase("ad")) {
            final ModelClass.Datum adSeat = list.get(positionx);
            ensureAdSeatReqPositionOnDatum(positionx, adSeat);
            final int seatPos = resolveFeedAdSeatReqPosition(positionx, adSeat);
            final String seatCode =
                    FeedAdConfig.resolveLoadUnitId(
                            this,
                            !TextUtils.isEmpty(adSeat.getAd_code())
                                    ? adSeat.getAd_code()
                                    : adSeat.getNext_req_ad_code());
            final String seatType =
                    !TextUtils.isEmpty(adSeat.getAd_type()) ? adSeat.getAd_type() : "google";
            showLog("ad seat reached listIndex=" + positionx + " reqPos=" + seatPos
                    + " type=" + seatType + " unit=" + seatCode);
            clearFeedNativePrefetchArm(seatPos);
            final String coordType =
                    seatType != null ? seatType : "google";
            boolean sdkInFlight =
                    isFeedNativeSeatRequestInFlight(seatPos)
                            || NativeAdCacheCoordinator.get().isInFlight(
                                    coordType, seatCode, seatPos);
            if (isFeedAdSeatPoolReady(seatType, seatPos)) {
                showLog("ad seat pool ready — in-place paint only reqPos=" + seatPos);
                rebindAdsScreenAfterNativeLoad(seatPos);
                scheduleAdSeatStayRefresh();
            } else if (sdkInFlight) {
                showLog("ad seat in-flight — skip settle AdMob reqPos=" + seatPos);
                scheduleAdSeatStayRefresh();
                // Fill may complete before in-flight flag clears; onNativeAdLoaded also repaints.
                if (isFeedAdSeatPoolReady(seatType, seatPos)) {
                    rebindAdsScreenAfterNativeLoad(seatPos);
                }
            } else if (feedNativeSeatHadPriorLoadAttempt(coordType, seatCode, seatPos)) {
                // 2-ahead prefetch already tried this seat — no new AdMob on land; paint when pool fills.
                showLog("ad seat empty — skip settle AdMob (prefetch-only) reqPos=" + seatPos);
                scheduleAdSeatStayRefresh();
            } else {
                // First card is an ad (or user outran prefetch): one on-land load only if never warmed.
                showLog("ad seat empty — settle AdMob (prefetch never started) reqPos=" + seatPos);
                loadAds(seatCode, seatPos, seatType, false, false);
                scheduleAdSeatStayRefresh();
            }
        } else {
            cancelAdSeatStayRefresh();
            try {
                if (adapter != null) {
                    adapter.muteNativeAdIfOffSeat(positionx);
                }
            } catch (Exception ignored) {
            }
        }
        try {
            maybePrefetchNativeAdsForFeedSlots();
        } catch (Exception ignored) {
        }
        try {
            FlipAdWorkGate.noteFlipInteraction();
        } catch (Exception ignored) {
        }
        showLog("CHECK POINT ONFLIPPEDTOPAGE 7");
        try {
            int draftId = SharedPrefsData.getInt(getApplicationContext(), Constants.DraftID, Constants.PREF_NAME);
            long postId = list.get(position).getPostId();
            ViewsBatchTracker.get().onFlipSettled(
                    getApplicationContext(), postId, draftId, position, post_type);
        } catch (Exception ignored) {
        }
        trackingEvents.FireBase("post_type", list.get(position).getPostType()+"_pos_"+position);
        // Article onFlip → ViewsBatchTracker only when batch on; keep GCM for ad telemetry.
        if (!ViewsBatchTracker.isServerBatchEnabled()
                || "ad".equalsIgnoreCase(list.get(position).getPostType())) {
            // Defer flip telemetry so getView / touch handling is not blocked by GCM marshal.
            final int gcmPos = position;
            if (mFlipView != null) {
                mFlipView.post(() -> {
                    if (isFinishing() || isDestroyed()) return;
                    if (gcmPos < 0 || list == null || gcmPos >= list.size()) return;
                    BundleDataToGcmPush(gcmPos);
                });
            } else {
                BundleDataToGcmPush(gcmPos);
            }
        }

//        if(list.get(positionx).getPostType().equalsIgnoreCase("normal_image")){
//            LocalBroadcastManager.getInstance(getContext()).registerReceiver(CURRENT_LOCATION,
//                    new IntentFilter("CURRENT_LOCATION"));
//        }
        try {
            applyFooterCenterShare();
        } catch (Exception ignored) {
        }
        try {
            scheduleSettledVideoAutoplay(position);
        } catch (Exception ignored) {
        }
        try {
            scheduleFlipVideoTeardownAfterSettle();
        } catch (Exception ignored) {
        }
        try {
            if (adapter != null) {
                adapter.resumeNativeAdVideoOnVisibleSeat(positionx);
            }
        } catch (Exception ignored) {
        }

    }



    @Override
    public void onDestroy() {
        cancelInstallNotificationPermissionFallback();
        cancelAdSeatStayRefresh();
        synchronized (feedNativeAdSeatsInFlight) {
            feedNativeAdSeatsInFlight.clear();
        }
        try {
            cancelListAllArticlesCall();
        } catch (Exception ignored) {
        }
        try {
            hideHomeFeedLoadingReveal(true);
        } catch (Exception ignored) {
        }
        try {
            if (playInAppUpdateHelper != null) {
                playInAppUpdateHelper.unregister();
                playInAppUpdateHelper = null;
            }
        } catch (Exception ignored) {
        }
        adapter = null;
        super.onDestroy();
        isFromLocalArticles=false;

        if (player != null) {
            player.release();
        }
        if (FlipperAdapter.exoPlayer != null) {
            FlipperAdapter.exoPlayer.setPlayWhenReady(false);
            FlipperAdapter.exoPlayer.release();
        }
        try {
            LocalBroadcastManager lbm = LocalBroadcastManager.getInstance(getApplicationContext());
            lbm.unregisterReceiver(COMMENT_PAGE_ACTIVE);
            lbm.unregisterReceiver(COMMENTS_PAGE);
            lbm.unregisterReceiver(LIKE_PAGE);
            lbm.unregisterReceiver(WRITER_FOLLOW);
            lbm.unregisterReceiver(WRITER_FOLLOWER);
            lbm.unregisterReceiver(SURVEY_STATUS);
            lbm.unregisterReceiver(SURVEY_POLL);
            lbm.unregisterReceiver(CURRENT_LOCATION);
            lbm.unregisterReceiver(TYPOGRAPHY_APPLIED_RECEIVER);
            lbm.unregisterReceiver(CRICKET_SURFACE_RECEIVER);
            if (receiver != null) {
                unregisterReceiver(receiver);
                receiver = null;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        try {
            if (flipSettleRunnable != null) {
                flipSettleHandler.removeCallbacks(flipSettleRunnable);
                flipSettleRunnable = null;
            }
            if (flipVideoTeardownRunnable != null) {
                flipSettleHandler.removeCallbacks(flipVideoTeardownRunnable);
                flipVideoTeardownRunnable = null;
            }
            cancelVideoAutoplayStart();
            if (feedPrefetchRunnable != null) {
                feedPaginationHandler.removeCallbacks(feedPrefetchRunnable);
                feedPrefetchRunnable = null;
            }
            destroyLoadedNativeAds();
            AdPreloader.get().clear();
            NativeAdCacheCoordinator.get().clearAll();
        } catch (Exception ignored) {
        }
        showLog("isUnreadPostsSelected set to false #4");
    }

    private void destroyLoadedNativeAds() {
        try {
            synchronized (nativeGoogleAdListLock) {
                if (nativeGoogleAdList != null) {
                    while (!nativeGoogleAdList.isEmpty()) {
                        FlipGoogleNativeAds packed =
                                nativeGoogleAdList.remove(nativeGoogleAdList.size() - 1);
                        if (packed == null) {
                            continue;
                        }
                        NativeAd googleAd = packed.getAd();
                        packed.setAd(null);
                        if (googleAd != null) {
                            try {
                                googleAd.destroy();
                            } catch (Exception ignored) {
                            }
                        }
                        if (packed.getFbAd() != null) {
                            try {
                                packed.getFbAd().destroy();
                            } catch (Exception ignored) {
                            }
                            packed.setFbAd(null);
                        }
                    }
                }
            }
            if (nativeFBAdList != null) {
                for (FlipGoogleNativeAds packed : nativeFBAdList) {
                    if (packed == null) {
                        continue;
                    }
                    if (packed.getFbAd() != null) {
                        packed.getFbAd().destroy();
                        packed.setFbAd(null);
                    }
                }
                nativeFBAdList.clear();
            }
            if (nativeGoogleAdArray != null) {
                nativeGoogleAdArray.clear();
            }
            if (nativeFBAdArray != null) {
                nativeFBAdArray.clear();
            }
        } catch (Exception ignored) {
        }
    }


    @Override
    public void onResume() {
        super.onResume();
        homeLifecycleResumed = true;
        try {
            ensureGreetingFeedCoordinator().onHomeResumed();
        } catch (Exception ignored) {
        }
        try {
            applyFooterCenterShare();
        } catch (Exception ignored) {
        }
        try {
            ViewsBatchTracker.get().setHomeFlushActive(true);
            PostDwellTracker.get().onResumed(getApplicationContext());
        } catch (Exception ignored) {
        }
        try {
            if (isCurrentPageAdSeat()) {
                scheduleAdSeatStayRefresh();
            }
        } catch (Exception ignored) {
        }
        try {

            if (player != null) {
                player.setPlayWhenReady(true);

            }
            if (positionx > 0) {
               /* if (FlipperAdapter.youTubePlayerViewHalf != null) {
                    FlipperAdapter.youTubePlayerViewHalf.pause();
                    AudioManager audio = (AudioManager) getApplicationContext().getSystemService(Context.AUDIO_SERVICE);
                    int maxVolume = audio.getStreamMaxVolume(AudioManager.STREAM_MUSIC);
                    int seventyVolume = (int) (maxVolume * percent);
                   // audio.setStreamVolume(AudioManager.STREAM_MUSIC, seventyVolume, 0);
                }*/
                if (youTubePlayerView1 != null) {
                    youTubePlayerView1.release();
                    AudioManager audio = (AudioManager) getApplicationContext().getSystemService(Context.AUDIO_SERVICE);
                    int maxVolume = audio.getStreamMaxVolume(AudioManager.STREAM_MUSIC);
                    int seventyVolume = (int) (maxVolume * percent);
                    //audio.setStreamVolume(AudioManager.STREAM_MUSIC, seventyVolume, 0);
                }
            }
            try {
                showLog("onResume");
                if (adapter != null
                        && mFlipView != null
                        && list != null
                        && positionx >= 0
                        && positionx < list.size()) {
                    scheduleSettledVideoAutoplay(positionx);
                }
            } catch (Exception e) {
                e.printStackTrace();
            }

        } catch (Exception e) {
            e.printStackTrace();

        }
        try {
            // OS Settings tray toggled back ON while pref still false (e.g. after campaign
            // wrote OFF) — align before install/reprompt guards can short-circuit.
            if (isSystemNotificationsEnabledSafe() && hasPostNotificationsPermission()) {
                ensureNotificationPrefAlignedWithSystem(false);
            }
            if (notificationSoftAllowSettledThisOpen) {
                askOnOpenHandledThisResume = true;
                expectNotifSettingsOrPermReturn = false;
                if (isSystemNotificationsEnabledSafe() && hasPostNotificationsPermission()) {
                    ensureNotificationPrefAlignedWithSystem(true);
                    notificationSoftAllowSettledThisOpen = false;
                }
            } else if (postNotifPermissionHandledThisResume) {
                // OS sheet result ran before this resume — do not re-prompt or reset guards.
                postNotifPermissionHandledThisResume = false;
                expectNotifSettingsOrPermReturn = false;
            } else if (expectNotifSettingsOrPermReturn) {
                // Still on permission / Settings handoff — wait for result callback.
                askOnOpenHandledThisResume = true;
            } else {
                expectNotifSettingsOrPermReturn = false;
                askOnOpenHandledThisResume = false;
                maybeRequestInstallAndRepromptPermissions();
            }
        } catch (Exception ignored) {
        }
        try {
            scheduleFeedAdWarmAfterVisible();
        } catch (Exception ignored) {
        }
    }

    private JsonObject set_like_request(Long post_id, Long sub_post_id, int type) {

        LikeSelectionRequest requestModel = new LikeSelectionRequest();

        requestModel.setDraft_id((long) SharedPrefsData.getInt(getApplicationContext(), Constants.DraftID, Constants.PREF_NAME));
        requestModel.setPost_id(post_id);
        requestModel.setSub_post_id(sub_post_id);
        requestModel.setType(type);

        String jsonString = new com.google.gson.Gson().toJson(requestModel);
        String encrpt_data = null;
        encrpt_data = encrypt(jsonString);
        showLog("API REQUEST E" + jsonString.toString());
        EncritonRequestData Encriton_Request = new EncritonRequestData();
        Encriton_Request.setData(encrpt_data);
        return new Gson().toJsonTree(Encriton_Request).getAsJsonObject();
    }

    private void countforshareanddownload(Long post_id, Long sub_post_id, int type) {


        JsonObject otp = set_like_request(post_id, sub_post_id, type);

        APIService apiService = RestApiClient.getClient().create(APIService.class);
        Call<EncreptionRequest> apiResponse = apiService.update_like("v3", otp);
        apiResponse.enqueue(new Callback<EncreptionRequest>() {
            //@RequiresApi(api = Build.VERSION_CODES.O)
            @Override

            public void onResponse(Call<EncreptionRequest> call, Response<EncreptionRequest> response) {


                EncreptionRequest encreptionRequest = response.body();
                if (encreptionRequest == null || encreptionRequest.getData() == null) return;
                String encrpt_data = decrypt(encreptionRequest.getData());

                Gson gsonObj = new Gson();
                LikeDownloadRespouse likeDownloadRespouse = gsonObj.fromJson(encrpt_data, LikeDownloadRespouse.class);

                if (likeDownloadRespouse != null && Boolean.TRUE.equals(likeDownloadRespouse.getSuccess())) {
                    Logone.e(TAG, "Button Clicked Like");
                }


            }

            @Override
            public void onFailure(Call<EncreptionRequest> call, Throwable t) {

            }
        });

    }

    private JsonObject set_count_request(String share, long post_id) {

        LikeSelectionRequest requestModel = new LikeSelectionRequest();

        requestModel.setDraft_id((long) SharedPrefsData.getInt(getApplicationContext(), Constants.DraftID, Constants.PREF_NAME));
        requestModel.setPost_id(post_id);
        requestModel.setProperty(share);

        String jsonString = new com.google.gson.Gson().toJson(requestModel);
        String encrpt_data = null;
        encrpt_data = encrypt(jsonString);
        showLog("API REQUEST E" + jsonString.toString());
        EncritonRequestData Encriton_Request = new EncritonRequestData();
        Encriton_Request.setData(encrpt_data);
        return new Gson().toJsonTree(Encriton_Request).getAsJsonObject();
    }

    private JsonObject set_follow_un_follow_request(Long writer_id, int is_follow) {

        LikeSelectionRequest requestModel = new LikeSelectionRequest();

        requestModel.setDraft_id((long) SharedPrefsData.getInt(getApplicationContext(), Constants.DraftID, Constants.PREF_NAME));
        requestModel.setWriter_id(writer_id);
        requestModel.setIs_follow(is_follow);

        String jsonString = new com.google.gson.Gson().toJson(requestModel);
        String encrpt_data = null;
        encrpt_data = encrypt(jsonString);
        showLog("API REQUEST E" + jsonString.toString());
        EncritonRequestData Encriton_Request = new EncritonRequestData();
        Encriton_Request.setData(encrpt_data);
        return new Gson().toJsonTree(Encriton_Request).getAsJsonObject();
    }

    private void set_follow_un_follow(Long writer_id, int is_follow) {
        JsonObject otp = set_follow_un_follow_request(writer_id, is_follow);
        APIService apiService = RestApiClient.getClient().create(APIService.class);
        Call<EncreptionRequest> apiResponse = apiService.update_follow("v3", otp);
        apiResponse.enqueue(new Callback<EncreptionRequest>() {
            @Override

            public void onResponse(Call<EncreptionRequest> call, Response<EncreptionRequest> response) {


                EncreptionRequest encreptionRequest = response.body();
                String encrpt_data = null;
                encrpt_data = decrypt(encreptionRequest.getData());

                showLog("ENCRYPT" + encrpt_data);

                Gson gsonObj = new Gson();
                LikeDownloadRespouse likeDownloadRespouse = gsonObj.fromJson(encrpt_data, LikeDownloadRespouse.class);


                if (likeDownloadRespouse.getSuccess()) {

                }

            }

            @Override
            public void onFailure(Call<EncreptionRequest> call, Throwable t) {


            }
        });

    }

    @Override
    public void onPause() {
        homeLifecycleResumed = false;
        try {
            if (greetingFeedCoordinator != null) {
                greetingFeedCoordinator.onHomePaused();
            }
        } catch (Exception ignored) {
        }
        cancelAdSeatStayRefresh();
        try {
            PostDwellTracker.get().onPaused(getApplicationContext());
            ViewsBatchTracker.get().setHomeFlushActive(false);
            if (ViewsBatchTracker.isServerBatchEnabled()) {
                ViewsBatchTracker.get().flush(getApplicationContext(), true);
            }
        } catch (Exception ignored) {
        }
        //new flip
        try {
            ArticleTtsHelper.stopAll();
        } catch (Exception ignored) {
        }
        try {
            pauseVideo();
        } catch (Exception ignored) {
        }
        super.onPause();
        try {
            if (FlipperAdapter.exoPlayer != null) {
                FlipperAdapter.exoPlayer.setPlayWhenReady(false);
                try {
                    FlipperAdapter.exoPlayer.pause();
                } catch (Exception ignored) {
                }
                FlipperAdapter.exoPlayer.stop();
                try {
                    FlipperAdapter.releaseActiveExoPlayer();
                } catch (Exception ignored) {
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        try {
            if(adapter != null && adapter.nativeAd!=null){
                showLog("native Ad");
                if(adapter.nativeAd.getMediaContent()!=null){
                    showLog("native Ad getMediaContent");
                    if(adapter.nativeAd.getMediaContent().getVideoController()!=null){
                        showLog("native Ad getMediaContent pause");
                        adapter.nativeAd.getMediaContent().getVideoController().mute(true);
                        adapter.nativeAd.getMediaContent().getVideoController().pause();
                    }
                }
            }
        }catch (Exception e){
            e.printStackTrace();
        }

        if (player != null) {
            try {
                player.setPlayWhenReady(false);
                if (positionx > 0) {
                   /* if (FlipperAdapter.youTubePlayerViewHalf != null) {
                        FlipperAdapter.youTubePlayerViewHalf.pause();
                        AudioManager audio = (AudioManager) getApplicationContext().getSystemService(Context.AUDIO_SERVICE);
                        int maxVolume = audio.getStreamMaxVolume(AudioManager.STREAM_MUSIC);
                        int seventyVolume = (int) (maxVolume * percent);
                        audio.setStreamVolume(AudioManager.STREAM_MUSIC, seventyVolume, 0);
                    }*/
                    if (youTubePlayerView1 != null) {
                        youTubePlayerView1.release();
                        AudioManager audio = (AudioManager) getApplicationContext().getSystemService(Context.AUDIO_SERVICE);
                        int maxVolume = audio.getStreamMaxVolume(AudioManager.STREAM_MUSIC);
                        int seventyVolume = (int) (maxVolume * percent);
                        audio.setStreamVolume(AudioManager.STREAM_MUSIC, seventyVolume, 0);
                    }

                }

            } catch (NullPointerException e) {

            }

        }

    }

    private Context context;
    //botoom menu
    private final BottomNavigationView.OnNavigationItemReselectedListener
            mOnNavigationItemReselectedListener =
            item -> {
                if (suppressBottomNavCallbacks) {
                    return;
                }
                if (ignoreReboundFooterNavigation(item)) {
                    return;
                }
                if (item.getItemId() == R.id.navigation_home) {
                    if (initialCall) {
                        beginInstantNewsFooterReturn(true);
                    }
                } else if (item.getItemId() == R.id.navigation_catagiries) {
                    performSpecialFeedOpen();
                }
            };

    private BottomNavigationView.OnNavigationItemSelectedListener mOnNavigationItemSelectedListener
            = new BottomNavigationView.OnNavigationItemSelectedListener() {

        @Override
        public boolean onNavigationItemSelected(@NonNull MenuItem item) {
            if (suppressBottomNavCallbacks) {
                return true;
            }
            if (ignoreReboundFooterNavigation(item)) {
                return false;
            }
            final int tabId = item.getItemId();
            if (tabId == R.id.navigation_home
                    || tabId == R.id.navigation_catagiries
                    || tabId == R.id.navigation_status
                    || tabId == R.id.navigation_profile) {
                long now = android.os.SystemClock.uptimeMillis();
                if (now - lastFooterNavHandledMs < FOOTER_NAV_DEBOUNCE_MS
                        && bottomNavigationView != null
                        && bottomNavigationView.getSelectedItemId() != tabId) {
                    suppressBottomNavCallbacks = true;
                    try {
                        bottomNavigationView.setSelectedItemId(
                                bottomNavigationView.getSelectedItemId());
                    } catch (Exception ignored) {
                    } finally {
                        suppressBottomNavCallbacks = false;
                    }
                    return false;
                }
                lastFooterNavHandledMs = now;
            }
            switch (item.getItemId()) {
                // ... implement code here
                case R.id.navigation_home:
                    if (suppressBottomNavCallbacks) {
                        return true;
                    }
                    writeButtonClick("User", type_firebase_button, current_time_firebase, draft_id_firebase, device_id_firebase, button_name_home);
                    showLog("initialCall:::" + initialCall);
                    // Soft News return — never CLEAR_TASK + finish (that closed the app).
                    beginInstantNewsFooterReturn(true);
                    return true;
                case R.id.navigation_catagiries:
                    if (suppressBottomNavCallbacks) {
                        return true;
                    }
                    // Soft Special open — never recreate HomePage.
                    performSpecialFeedOpen();
                    return true;
                case R.id.navigation_stricker:
                    // firebase events triggered
                    showLog("isUnreadPostsSelected set to false #1");
                    writeButtonClick("User", type_firebase_button, current_time_firebase, draft_id_firebase, device_id_firebase, button_name_post);
                    showLog("showReporterLogin:"+showReporterLogin);
                    if (isMagazineShareFooterShowing()) {
                        return false;
                    }
                    if (imageVIewShareWhatsapp != null
                            && imageVIewShareWhatsapp.getVisibility() == View.VISIBLE) {
                        onFooterCenterWhatsappClicked();
                        return false;
                    }
                    if (!showReporterLogin) {
                        onFooterCenterShareTapped();
                    } else {
                        countDownTimer = new CountDownTimer(100, 100) {

                            public void onTick(long millisUntilFinished) {
                            }

                            public void onFinish() {
                                if (positionx > 0) {
                                    if (FlipperAdapter.youTubePlayerViewHalf != null) {
                                        FlipperAdapter.youTubePlayerViewHalf.pause();
                                        AudioManager audio = (AudioManager) getApplicationContext().getSystemService(Context.AUDIO_SERVICE);
                                        int maxVolume = audio.getStreamMaxVolume(AudioManager.STREAM_MUSIC);
                                        int seventyVolume = (int) (maxVolume * percent);
                                        // audio.setStreamVolume(AudioManager.STREAM_MUSIC, seventyVolume, 0);
                                    }
                                    if (youTubePlayerView1 != null) {
                                        youTubePlayerView1.release();
                                        AudioManager audio = (AudioManager) getApplicationContext().getSystemService(Context.AUDIO_SERVICE);
                                        int maxVolume = audio.getStreamMaxVolume(AudioManager.STREAM_MUSIC);
                                        int seventyVolume = (int) (maxVolume * percent);
                                        audio.setStreamVolume(AudioManager.STREAM_MUSIC, seventyVolume, 0);
                                    }
                                }
                                if (isOpen) {
                                    floating_action_button.setVisibility(View.GONE);
                                    floatingActionButtonHome.setRotation(0);
                                    fab1.startAnimation(fab_close);
                                    fab2.startAnimation(fab_close);
                                    fab4.startAnimation(fab_close);
                                    isOpen = false;


                                    /*post_artical_text.setText("" + languageModelResponse.getData().getPost());*/
                                    mFlipView.setVisibility(View.VISIBLE);
                                    floating_action_button.setVisibility(View.GONE);
                                    /*neo_home.setVisibility(View.VISIBLE);*/
                                    /*neo_profile.setVisibility(View.VISIBLE);*/
                                    top_item_layout.setVisibility(View.GONE);
//                                Intent intent = new Intent(HomePage.this, HomePage.class);
//                                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_CLEAR_TASK);
//                                if (getApplicationContext() != null && getApplicationContext().getPackageName().equals(BuildConfig.APPLICATION_ID)) {
//                                    startActivity(intent);
//                                }
//                                finish();
                                } else {
                                    boolean is_login = SharedPrefsData.getBool(HomePage.this, Constants.is_login, Constants.PREF_NAME);
                                    if (is_login) {
                                        floatingActionButtonHome.setRotation(45);
                                        fab1.startAnimation(fab_open);
                                        fab2.startAnimation(fab_open);
                                        fab4.startAnimation(fab_open);
                                        isOpen = true;
                                        txtNoData.setVisibility(View.GONE);
                                        mFlipView.setVisibility(View.GONE);
                                        post_news_scrren.setVisibility(View.VISIBLE);
                                        mFlipView.setVisibility(View.GONE);
                                        floating_action_button.setVisibility(View.VISIBLE);
                                        top_item_layout.setVisibility(View.GONE);

                                    } else {
                                        Intent intent = new Intent(HomePage.this, LoginActivityDetails.class);
                                        if (getApplicationContext() != null && getApplicationContext().getPackageName().equals(BuildConfig.APPLICATION_ID)) {
                                            startActivity(intent);
                                        }

                                    }

                                }

                            }
                        }.start();
                    }
                    return false;
                case R.id.navigation_status:
                    if (suppressBottomNavCallbacks) {
                        return true;
                    }
                    showLog("isUnreadPostsSelected set to false #2");
                    writeButtonClick("User", type_firebase_button, current_time_firebase, draft_id_firebase, device_id_firebase, button_name_category);
                    // Soft Daily Updates hub — not SearchActivity.
                    performDailyUpdatesOpen();
                    return true;
                case R.id.navigation_profile:
                    if (suppressBottomNavCallbacks) {
                        return false;
                    }
                    if (footerGestureDownItemId != 0
                            && footerGestureDownItemId != R.id.navigation_profile) {
                        showLog(
                                "navigation_profile ignored — down item="
                                        + footerGestureDownItemId);
                        if (footerGestureDownItemId == R.id.navigation_home
                                && ProfileHubConfigHelper.isFooterShowReload(HomePage.this)) {
                            beginInstantNewsFooterReturn(true);
                        }
                        return false;
                    }
                    showLog("isUnreadPostsSelected set to false #3");
                    writeButtonClick("User", type_firebase_button, current_time_firebase, draft_id_firebase, device_id_firebase, button_name_profile);
                    openProfileInstant();
                    return false;
                default:
                    return false;
            }
        }

    };

    private JsonObject set_static_data() {

        SurveyRequestFeedback requestModel = new SurveyRequestFeedback();
        requestModel.setDraftId(SharedPrefsData.getInt(getApplicationContext(), Constants.DraftID, Constants.PREF_NAME));   //
        requestModel.setPostId(postIDSurvey);
        requestModel.setResponse(responseSurvey);

        String jsonString = new com.google.gson.Gson().toJson(requestModel);
        String encrpt_data = null;
        showLog("API REQUEST E" + jsonString.toString());
        encrpt_data = encrypt(jsonString);
        EncritonRequestData Encriton_Request = new EncritonRequestData();
        Encriton_Request.setData(encrpt_data);
        return new Gson().toJsonTree(Encriton_Request).getAsJsonObject();
    }


    private void SurveyResponse(String response, long post_id, int position) {

        responseSurvey = response;
        postIDSurvey = post_id;
        JsonObject jsonObject = set_static_data();

        APIService apiService = RestApiClient.getClient().create(APIService.class);
        Call<EncreptionRequest> apiResponse = apiService.survey_response("v3", jsonObject);
        apiResponse.enqueue(new Callback<EncreptionRequest>() {
            @SuppressLint("SetTextI18n")
            @Override

            public void onResponse(Call<EncreptionRequest> call, Response<EncreptionRequest> response) {
                if (response.isSuccessful()) {

                    EncreptionRequest encreptionRequest = response.body();
                    String encrpt_data = null;
                    encrpt_data = decrypt(encreptionRequest.getData());

                    Gson gsonObj = new Gson();
                    surveyFeedbackResponse = gsonObj.fromJson(encrpt_data, SurveyFeedbackResponse.class);

                    if (surveyFeedbackResponse.getSuccess()) {
                        //list.get(position).setSurveyStatus(1);
                        ModelClass.Datum datum = new ModelClass.Datum();

                        datum.setSurveyStatus(1);

                        datum.setTitle(list.get(position).getTitle());
                        datum.setDescription(list.get(position).getDescription());
                        datum.setCategoryId(list.get(position).getCategoryId());
                        datum.setPostType(list.get(position).getPostType());
                        datum.setMediaType(list.get(position).getMediaType());
                        datum.setImages(list.get(position).getImages());
                        datum.setVideos(list.get(position).getVideos());
                        datum.setVideoUrl(list.get(position).getVideoUrl());
                        datum.setThumbnail(list.get(position).getThumbnail());
                        datum.setPublishedTime(list.get(position).getPublishedTime());
                        datum.setShares(list.get(position).getShares());
                        datum.setDownloads(list.get(position).getDownloads());
                        datum.setStickyPosition(list.get(position).getStickyPosition());
                        datum.setDownloads(list.get(position).getDownloads());
                        datum.setCommentsFlag(list.get(position).getCommentsFlag());
                        datum.setWriterType(list.get(position).getWriterType());
                        datum.setShareLink(list.get(position).getShareLink());
                        datum.setBackgroundImage(list.get(position).getBackgroundImage());
                        datum.setPostId(list.get(position).getPostId());
                        datum.setWriterId(list.get(position).getWriterId());
                        datum.setSubPostId(list.get(position).getSubPostId());
                        datum.setWriterName(list.get(position).getWriterName());
                        datum.setWriterType(list.get(position).getWriterType());
                        datum.setRole(list.get(position).getRole());
                        datum.setIsFollow(list.get(position).getIsFollow());
                        datum.setYes_percent(surveyFeedbackResponse.getData().get(0).getPercent());
                        datum.setNo_percent(surveyFeedbackResponse.getData().get(1).getPercent());
                        datum.setYes_option(list.get(position).getYes_option());
                        datum.setNo_option(list.get(position).getNo_option());


                        list.set(position, datum);
                        //list.get(position).setYes_percent();
                        //String percentageYes = " "+surveyFeedbackResponse.getData().get(position).getPercent();
                        percentageYes = " " + surveyFeedbackResponse.getData().get(0).getPercent();
                        percentageNo = " " + surveyFeedbackResponse.getData().get(1).getPercent();

                        tvYesPercent.setText(" " + surveyFeedbackResponse.getData().get(0).getPercent() + "%");
                        tvNoPercent.setText(" " + surveyFeedbackResponse.getData().get(1).getPercent() + "%");

                    }

                } else {

                }

            }

            @Override
            public void onFailure(Call<EncreptionRequest> call, Throwable t) {


            }
        });

    }

    public void setViewsApi() {

        try {
            JsonObject otp = jsonObjectRequest_Views();
            APIService apiService = RestApiClient.getClient().create(APIService.class);
            Call<JsonObject> apiResponse = apiService.get_views("v3", otp);

            apiResponse.enqueue(new Callback<JsonObject>() {
                @Override
                public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {

                    JsonObject encreptionRequest = response.body();
                }

                @Override
                public void onFailure(Call<JsonObject> call, Throwable t) {

                }
            });

        } catch (Exception e) {
            e.printStackTrace();
        }

    }

    private JsonObject jsonObjectRequest_Views() {

        ListOfUserArticlesRequest requestModel = new ListOfUserArticlesRequest();
        requestModel.setPostId((long) updated_post_id_firebase);
        requestModel.setDraftId(SharedPrefsData.getInt(getApplicationContext(), Constants.DraftID, Constants.PREF_NAME));   //


        String jsonString = new com.google.gson.Gson().toJson(requestModel);
        String encrpt_data = null;
        encrpt_data = encrypt(jsonString);
        showLog("API REQUEST E" + jsonString.toString());
        EncritonRequestData Encriton_Request = new EncritonRequestData();
        Encriton_Request.setData(encrpt_data);
        return new Gson().toJsonTree(Encriton_Request).getAsJsonObject();
    }

    public void writeNewUser(String userId, String type_firebase, long current_time, int draft_id, String device_id, int language_id, int post_id, int flip_count) {
        User user = new User(type_firebase, current_time, draft_id, device_id, language_id, post_id, flip_count);

        myRef.child("Events").push().setValue(user);
    }

    @IgnoreExtraProperties
    @Keep
    public class User {

        public String type;
        long current_time_view = System.currentTimeMillis();
        public long created_at;
        public int draft_id;
        public String device_id;
        public int language_id;
        public int post_id;
        public int flip_index;

        public User() {
            // Default constructor required for calls to DataSnapshot.getValue(User.class)
        }

        public User(String type_firebase, long current_time, int draft_id, String device_id, int language_id, int post_id, int flip_count) {
            this.type = type_firebase;
            this.created_at = current_time_view;
            this.draft_id = draft_id;
            this.device_id = device_id;
            this.language_id = language_id;
            this.post_id = post_id;
            this.flip_index = flip_count;
        }

    }

    // button click firebase event
    public void writeButtonClick(String userId, String type_firebase, long current_time, int draft_id, String device_id, String button_name) {
        ButtonClick user = new ButtonClick(type_firebase, current_time, draft_id, device_id, button_name);

        myRef.child("Events").push().setValue(user);
    }

    @IgnoreExtraProperties
    @Keep
    public class ButtonClick {

        public String type;
        long current_time_view = System.currentTimeMillis();
        public long created_at;
        public int draft_id;
        public String device_id;
        public String button_name;

        public ButtonClick() {
            // Default constructor required for calls to DataSnapshot.getValue(User.class)
        }

        public ButtonClick(String type_firebase, long current_time, int draft_id, String device_id, String button_name) {
            this.type = type_firebase;
            this.created_at = current_time_view;
            this.draft_id = draft_id;
            this.device_id = device_id;
            this.button_name = button_name;
        }

    }

    /**
     * This function assumes logger is an instance of AppEventsLogger and has been
     * created using AppEventsLogger.newLogger() call.
     */
    public void logSentFriendRequestEvent() {
        try {
            AppEventsLogger logger = AppEventsLogger.newLogger(this);
            //AppEventsLogger logger = null;
            logger.logEvent("sentFriendRequest");
        } catch (Exception e) {
            e.printStackTrace();
        }


    }

    /**
     * Play Store Special blink: attach overlay by menu id, never by child index.
     * Index-based inflate was parking the pulse on Daily Updates after center-slot rebuilds.
     */
    private void setupSpecialTabBulb() {
        if (bottomNavigationView == null || isFinishing() || isDestroyed()) {
            return;
        }
        if (!isFooterSpecialTabAllowed()) {
            stopSpecialTabBlinkAnimation();
            if (specialTabBulbOverlay != null) {
                specialTabBulbOverlay.setVisibility(View.GONE);
            }
            return;
        }
        ensureSpecialMenuIconAlwaysVisible();
        ensureSpecialTabBulbOverlay();
        stripSpecialPulseFromOtherFooterItems();
        if (!specialTabViewedThisSession) {
            startSpecialTabBlinkAnimation();
        } else {
            showSpecialTabStaticBulb();
        }
    }

    private boolean isFooterSpecialTabAllowed() {
        try {
            return isDeviceOnline() && ProfileHubConfigHelper.isFooterShowSpecial(this);
        } catch (Exception e) {
            return false;
        }
    }

    private void ensureSpecialMenuIconAlwaysVisible() {
        if (bottomNavigationView == null || !isFooterSpecialTabAllowed()) {
            return;
        }
        try {
            MenuItem special = bottomNavigationView.getMenu().findItem(R.id.navigation_catagiries);
            if (special != null) {
                special.setIcon(R.drawable.ic_footer_special);
                special.setVisible(true);
                special.setEnabled(true);
            }
            MenuItem profile = bottomNavigationView.getMenu().findItem(R.id.navigation_profile);
            if (profile != null) {
                profile.setIcon(R.drawable.ic_nav_profile);
            }
        } catch (Exception ignored) {
        }
        BottomNavigationItemView itemView = findSpecialTabItemView();
        if (itemView == null) {
            return;
        }
        View defaultIcon = itemView.findViewById(
                com.google.android.material.R.id.navigation_bar_item_icon_view);
        if (defaultIcon != null) {
            defaultIcon.setVisibility(View.VISIBLE);
            defaultIcon.setAlpha(1f);
            if (defaultIcon instanceof ImageView) {
                ImageView iv = (ImageView) defaultIcon;
                iv.setImageResource(R.drawable.ic_footer_special);
                iv.setScaleType(ImageView.ScaleType.FIT_CENTER);
            }
        }
        applyFooterTabIconTints();
    }

    private void applyFooterTabIconTints() {
        if (bottomNavigationView == null) {
            return;
        }
        ColorStateList tint = bottomNavigationView.getItemIconTintList();
        if (tint == null) {
            tint = FooterStyleHelper.resolveIconTextTint(this);
        }
        if (tint == null) {
            tint = ContextCompat.getColorStateList(this, R.color.selector_item_primary_color);
        }
        if (tint == null) {
            return;
        }
        try {
            bottomNavigationView.setItemIconTintList(tint);
            BottomNavigationMenuView menuView =
                    (BottomNavigationMenuView) bottomNavigationView.getChildAt(0);
            if (menuView == null) {
                return;
            }
            for (int i = 0; i < menuView.getChildCount(); i++) {
                View item = menuView.getChildAt(i);
                if (!(item instanceof BottomNavigationItemView)) {
                    continue;
                }
                View iconView = item.findViewById(
                        com.google.android.material.R.id.navigation_bar_item_icon_view);
                if (iconView instanceof ImageView) {
                    ImageView iv = (ImageView) iconView;
                    iv.clearColorFilter();
                    ImageViewCompat.setImageTintList(iv, tint);
                }
            }
            if (specialTabBulbOverlay != null
                    && specialTabBulbOverlay.getVisibility() == View.VISIBLE
                    && !specialTabViewedThisSession
                    && isViewInsideFooterItem(specialTabBulbOverlay, R.id.navigation_catagiries)) {
                specialTabBulbOverlay.setColorFilter(
                        ContextCompat.getColor(this, R.color.brand_orange), PorterDuff.Mode.SRC_ATOP);
            }
        } catch (Exception ignored) {
        }
    }

    private void ensureSpecialTabBulbOverlay() {
        if (bottomNavigationView == null || !isFooterSpecialTabAllowed()) {
            return;
        }
        if (specialTabBulbOverlay != null
                && specialTabBulbOverlay.getParent() != null
                && !isViewInsideFooterItem(specialTabBulbOverlay, R.id.navigation_catagiries)) {
            detachMisplacedSpecialOverlay();
            stripSpecialPulseFromOtherFooterItems();
        }
        if (specialTabBulbOverlay != null
                && specialTabBulbOverlay.getParent() != null
                && specialTabBulbOverlay.isAttachedToWindow()
                && isViewInsideFooterItem(specialTabBulbOverlay, R.id.navigation_catagiries)) {
            if (specialTabViewedThisSession) {
                specialTabBulbOverlay.setVisibility(View.GONE);
            } else {
                specialTabBulbOverlay.setVisibility(View.VISIBLE);
                specialTabBulbOverlay.setImageResource(R.drawable.ic_footer_special);
            }
            return;
        }
        specialTabBulbOverlay = null;
        BottomNavigationItemView itemView = findSpecialTabItemView();
        if (itemView == null) {
            if (specialTabBulbSetupRetryCount < 16) {
                specialTabBulbSetupRetryCount++;
                bottomNavigationView.postDelayed(this::ensureSpecialTabBulbOverlay, 50);
            }
            return;
        }
        specialTabBulbSetupRetryCount = 0;
        View existingOverlay = itemView.findViewById(R.id.special_tab_bulb_overlay);
        if (existingOverlay instanceof ImageView) {
            specialTabBulbOverlay = (ImageView) existingOverlay;
        } else {
            LayoutInflater.from(this).inflate(R.layout.badge_layout, itemView, true);
            specialTabBulbOverlay = itemView.findViewById(R.id.special_tab_bulb_overlay);
        }
        if (specialTabBulbOverlay != null) {
            specialTabBulbOverlay.setImageResource(R.drawable.ic_footer_special);
            specialTabBulbOverlay.setScaleType(ImageView.ScaleType.FIT_CENTER);
            specialTabBulbOverlay.setAlpha(1f);
            specialTabBulbOverlay.setVisibility(
                    specialTabViewedThisSession ? View.GONE : View.VISIBLE);
            specialTabBulbOverlay.bringToFront();
        }
        ensureSpecialMenuIconAlwaysVisible();
    }

    private void clearSpecialTabBlink() {
        specialTabViewedThisSession = true;
        SharedPrefsData.putBool(HomePage.this, Constants.Event_Status, false, Constants.PREF_NAME);
        showSpecialTabStaticBulb();
    }

    private void showSpecialTabStaticBulb() {
        stopSpecialTabBlinkAnimation();
        specialTabBulbSetupRetryCount = 0;
        ensureSpecialMenuIconAlwaysVisible();
        if (specialTabBulbOverlay != null) {
            specialTabBulbOverlay.setVisibility(View.GONE);
            specialTabBulbOverlay.clearColorFilter();
            specialTabBulbOverlay.setAlpha(1f);
        }
        stripSpecialPulseFromOtherFooterItems();
        applyFooterTabIconTints();
    }

    @Nullable
    private BottomNavigationItemView findSpecialTabItemView() {
        View found = findFooterMenuItemView(R.id.navigation_catagiries);
        return found instanceof BottomNavigationItemView
                ? (BottomNavigationItemView) found
                : null;
    }

    private void startSpecialTabBlinkAnimation() {
        if (specialTabViewedThisSession || !isFooterSpecialTabAllowed()) {
            return;
        }
        ensureSpecialTabBulbOverlay();
        stripSpecialPulseFromOtherFooterItems();
        View blinkTarget = null;
        if (specialTabBulbOverlay != null
                && specialTabBulbOverlay.getParent() != null
                && isViewInsideFooterItem(specialTabBulbOverlay, R.id.navigation_catagiries)) {
            specialTabBulbOverlay.setVisibility(View.VISIBLE);
            blinkTarget = specialTabBulbOverlay;
        }
        if (blinkTarget == null) {
            return;
        }
        if (specialTabBulbAnimator != null) {
            specialTabBulbAnimator.cancel();
            specialTabBulbAnimator = null;
        }
        blinkTarget.setVisibility(View.VISIBLE);
        if (blinkTarget instanceof ImageView) {
            ((ImageView) blinkTarget).setColorFilter(
                    ContextCompat.getColor(this, R.color.brand_orange), PorterDuff.Mode.SRC_ATOP);
        }
        final View pulseTarget = blinkTarget;
        ObjectAnimator animator = ObjectAnimator.ofFloat(pulseTarget, View.ALPHA, 1f, 0.4f);
        animator.setDuration(700);
        animator.setRepeatCount(ValueAnimator.INFINITE);
        animator.setRepeatMode(ValueAnimator.REVERSE);
        animator.setInterpolator(new AccelerateDecelerateInterpolator());
        animator.addUpdateListener(animation -> {
            if (pulseTarget == specialTabBulbOverlay
                    && isViewInsideFooterItem(pulseTarget, R.id.navigation_catagiries)) {
                return;
            }
            animation.cancel();
            if (specialTabBulbAnimator == animation) {
                specialTabBulbAnimator = null;
            }
            if (pulseTarget != null
                    && !isViewInsideFooterItem(pulseTarget, R.id.navigation_catagiries)) {
                pulseTarget.setVisibility(View.GONE);
                pulseTarget.clearAnimation();
                pulseTarget.setAlpha(1f);
                if (pulseTarget instanceof ImageView) {
                    ((ImageView) pulseTarget).clearColorFilter();
                }
                if (pulseTarget.getParent() instanceof ViewGroup) {
                    ((ViewGroup) pulseTarget.getParent()).removeView(pulseTarget);
                }
                if (specialTabBulbOverlay == pulseTarget) {
                    specialTabBulbOverlay = null;
                }
            }
            ensureSpecialTabBulbOverlay();
            if (!specialTabViewedThisSession && isFooterSpecialTabAllowed()) {
                startSpecialTabBlinkAnimation();
            }
        });
        specialTabBulbAnimator = animator;
        animator.start();
    }

    private void stopSpecialTabBlinkAnimation() {
        if (specialTabBulbAnimator != null) {
            specialTabBulbAnimator.cancel();
            specialTabBulbAnimator = null;
        }
        if (specialTabBulbOverlay != null) {
            specialTabBulbOverlay.clearAnimation();
            specialTabBulbOverlay.clearColorFilter();
            specialTabBulbOverlay.setAlpha(1f);
        }
        stripSpecialPulseFromOtherFooterItems();
    }

    /** Footer long-press opens the Origin/CF debug page (kept reachable from footer). */
    private void wireOriginCallsFooterLongPress() {
        if (bottomNavigationView == null || isFinishing() || isDestroyed()) {
            return;
        }
        View.OnLongClickListener open = v -> {
            try {
                startActivity(new Intent(HomePage.this, OriginCallsDebugActivity.class));
            } catch (Exception ignored) {
            }
            return true;
        };
        View status = findFooterItemViewById(R.id.navigation_status);
        if (status != null) {
            status.setOnLongClickListener(open);
        }
        View profile = findFooterItemViewById(R.id.navigation_profile);
        if (profile != null) {
            profile.setOnLongClickListener(open);
        }
    }

    @Nullable
    private View findFooterItemViewById(int itemId) {
        if (bottomNavigationView == null) {
            return null;
        }
        View menuChild = bottomNavigationView.getChildAt(0);
        if (!(menuChild instanceof BottomNavigationMenuView)) {
            return null;
        }
        BottomNavigationMenuView menuView = (BottomNavigationMenuView) menuChild;
        for (int i = 0; i < menuView.getChildCount(); i++) {
            View child = menuView.getChildAt(i);
            if (!(child instanceof BottomNavigationItemView)) {
                continue;
            }
            MenuItem data = ((BottomNavigationItemView) child).getItemData();
            if (data != null && data.getItemId() == itemId) {
                return child;
            }
        }
        return null;
    }

    private boolean isViewInsideFooterItem(@Nullable View view, int itemId) {
        View current = view;
        while (current != null) {
            if (current instanceof BottomNavigationItemView) {
                MenuItem data = ((BottomNavigationItemView) current).getItemData();
                return data != null && data.getItemId() == itemId;
            }
            if (!(current.getParent() instanceof View)) {
                return false;
            }
            current = (View) current.getParent();
        }
        return false;
    }

    private void detachMisplacedSpecialOverlay() {
        if (specialTabBulbOverlay == null) {
            return;
        }
        if (isViewInsideFooterItem(specialTabBulbOverlay, R.id.navigation_catagiries)) {
            return;
        }
        specialTabBulbOverlay.clearAnimation();
        specialTabBulbOverlay.clearColorFilter();
        specialTabBulbOverlay.setAlpha(1f);
        if (specialTabBulbOverlay.getParent() instanceof ViewGroup) {
            ((ViewGroup) specialTabBulbOverlay.getParent()).removeView(specialTabBulbOverlay);
        }
        specialTabBulbOverlay = null;
    }

    private void stripSpecialPulseFromOtherFooterItems() {
        if (bottomNavigationView == null) {
            return;
        }
        View menuChild = bottomNavigationView.getChildAt(0);
        if (!(menuChild instanceof BottomNavigationMenuView)) {
            return;
        }
        BottomNavigationMenuView menuView = (BottomNavigationMenuView) menuChild;
        for (int i = 0; i < menuView.getChildCount(); i++) {
            View child = menuView.getChildAt(i);
            if (!(child instanceof BottomNavigationItemView)) {
                continue;
            }
            BottomNavigationItemView itemView = (BottomNavigationItemView) child;
            MenuItem data = itemView.getItemData();
            if (data == null || data.getItemId() == R.id.navigation_catagiries) {
                continue;
            }
            removeSpecialOverlays(itemView);
            View icon = itemView.findViewById(
                    com.google.android.material.R.id.navigation_bar_item_icon_view);
            if (icon != null) {
                icon.clearAnimation();
                icon.setAlpha(1f);
                if (icon instanceof ImageView) {
                    ImageView iv = (ImageView) icon;
                    iv.clearColorFilter();
                    int iconRes = footerIconResForItem(data.getItemId());
                    if (iconRes != 0) {
                        iv.setImageResource(iconRes);
                        ColorStateList tint = bottomNavigationView.getItemIconTintList();
                        if (tint != null) {
                            ImageViewCompat.setImageTintList(iv, tint);
                        }
                    }
                }
            }
        }
    }

    private void removeSpecialOverlays(@Nullable ViewGroup item) {
        if (item == null) {
            return;
        }
        for (int i = item.getChildCount() - 1; i >= 0; i--) {
            View child = item.getChildAt(i);
            if (child.getId() != R.id.special_tab_bulb_overlay) {
                continue;
            }
            child.clearAnimation();
            child.setAlpha(1f);
            if (child instanceof ImageView) {
                ((ImageView) child).clearColorFilter();
            }
            item.removeViewAt(i);
            if (child == specialTabBulbOverlay) {
                specialTabBulbOverlay = null;
            }
        }
    }

    private static int footerIconResForItem(int itemId) {
        if (itemId == R.id.navigation_home) {
            return R.drawable.refresh_icon;
        }
        if (itemId == R.id.navigation_status) {
            return R.drawable.ic_footer_daily_updates;
        }
        if (itemId == R.id.navigation_profile) {
            return R.drawable.ic_nav_profile;
        }
        return 0;
    }

    private void liftSpecialPulseBeforeFooterRebind() {
        try {
            if (specialTabBulbAnimator != null) {
                Animator running = specialTabBulbAnimator;
                specialTabBulbAnimator = null;
                running.cancel();
            }
            if (specialTabBulbOverlay != null) {
                ImageView overlay = specialTabBulbOverlay;
                specialTabBulbOverlay = null;
                overlay.clearAnimation();
                overlay.animate().cancel();
                overlay.clearColorFilter();
                overlay.setAlpha(1f);
                overlay.setVisibility(View.GONE);
                if (overlay.getParent() instanceof ViewGroup) {
                    ((ViewGroup) overlay.getParent()).removeView(overlay);
                }
            }
        } catch (Exception ignored) {
        }
    }
    private void sendNotification2() {
        showLog("Notification:4444444444");
        Intent newIntent=new Intent(DownloadManager.ACTION_VIEW_DOWNLOADS);
        newIntent.setFlags(Intent.FLAG_ACTIVITY_NO_HISTORY|Intent.FLAG_GRANT_READ_URI_PERMISSION);
        PendingIntent pendingIntent1=PendingIntent.getActivity(context,0,newIntent,PendingIntent.FLAG_IMMUTABLE);


        NotificationManager notificationManager2 = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        NotificationChannel channel = new NotificationChannel("CHANNEL_ID", "HIGH", NotificationManager.IMPORTANCE_HIGH);
        channel.enableLights(true);
        channel.setLightColor(Color.GREEN);
        channel.enableVibration(false);
        notificationManager2.createNotificationChannel(channel);

        // Register the channel with the syste
        Notification.Builder n = new Notification.Builder(context,"CHANNEL_ID")
                .setContentTitle("14 version")
                .setContentText("Subject")
                .setSmallIcon(R.drawable.ic_launcher)
                .setContentIntent(pendingIntent1)
                .setAutoCancel(true);
        notificationManager2.notify(new Random().nextInt(5000), n.build());
    }
    private void sendNotification(Bitmap imgUrl, String title, String post_id, String object) {
        RemoteViews collapsedView = new RemoteViews(getPackageName(), R.layout.new_collapsed_request);
        RemoteViews expandedView = new RemoteViews(getPackageName(), R.layout.new_request);
        final Uri uri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION);
        String GROUP_KEY_WORK_EMAIL = "com.anyNews.anynews.Services.WORK_EMAIL";
        Spannable pnTitle=new SpannableString(title);
        try {
            // String  content = title.substring(title.indexOf("#") + 1);
            Pattern p = Pattern.compile("\\[.*?\\]");
            Matcher matcher = p.matcher(title);
            if(matcher.find()){
                String  content = (matcher.group().subSequence(1, matcher.group().length()-1)).toString();
                showLog("Content:"+content);
                showLog("Content:"+content.length());
                showLog("Content:"+title.length());
                title= title.replace("[","").replace("]","");
                Spannable spannable = new SpannableString(title);
                String str = spannable.toString();
                int iStart = str.indexOf(content);
                int length = content.length();
                int iEnd = iStart + length;/*10 characters = in-network. */
                final StyleSpan bss = new StyleSpan(android.graphics.Typeface.BOLD);
                spannable.setSpan(new ForegroundColorSpan(Color.BLUE), iStart, iEnd, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                spannable.setSpan(bss, iStart, iEnd, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                pnTitle=spannable;
            }

        } catch (IndexOutOfBoundsException e    ) {
            e.printStackTrace();
        }

        collapsedView.setTextViewText(R.id.notification_titleE,pnTitle);
        collapsedView.setTextViewText(R.id.notification_titleTEL,pnTitle);
        collapsedView.setTextViewText(R.id.notification_titleTa,pnTitle);

        int languageId = SharedPrefsData.getInt(getApplicationContext(), Constants.LanguageID, Constants.PREF_NAME);
        if (languageId == 4) {
            collapsedView.setViewVisibility(R.id.notification_titleE, View.GONE);
            collapsedView.setViewVisibility(R.id.notification_titleTEL,View.GONE);
            collapsedView.setViewVisibility(R.id.notification_titleTa,View.VISIBLE);
        } else if (languageId == 1) {
            collapsedView.setViewVisibility(R.id.notification_titleE,View.VISIBLE);
            collapsedView.setViewVisibility(R.id.notification_titleTEL,View.GONE);
            collapsedView.setViewVisibility(R.id.notification_titleTa,View.GONE);
        }else{
            collapsedView.setViewVisibility(R.id.notification_titleE,View.GONE);
            collapsedView.setViewVisibility(R.id.notification_titleTEL,View.VISIBLE);
            collapsedView.setViewVisibility(R.id.notification_titleTa,View.GONE);
        }


        expandedView.setTextViewText(R.id.notification_title,title);
        Intent resultIntent = new Intent(getApplicationContext(), StartingActivity.class);
        resultIntent.putExtra("notification", true);
        resultIntent.putExtra("TITILE", post_id);
        resultIntent.putExtra("TITLE_REWARDS",title);
        resultIntent.putExtra("OBJECT", object);

        // ary answe my call

        System.out.println("TITTIL_OBJECT" + post_id);
        resultIntent.setFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        // add notification one by one in case of multiple
        //PendingIntent pendingIntent = PendingIntent.getActivity(getApplicationContext(), Integer.parseInt(post_id), resultIntent, PendingIntent.FLAG_IMMUTABLE);
        // only updated one will show and over ride
        //final PendingIntent pendingIntent = PendingIntent.getActivity(getApplicationContext(), Integer.parseInt(post_id), resultIntent, PendingIntent.FLAG_UPDATE_CURRENT);
        /*PendingIntent resultPendingIntent = PendingIntent.getPendingIntent(Integer.parseInt(post_id)
                        , PendingIntent.FLAG_UPDATE_CURRENT);*/
        // flag mutable |
        PendingIntent pendingIntent;

        if (Build.VERSION.SDK_INT >= 31) {
            pendingIntent = PendingIntent.getActivity(
                    getApplicationContext(),
                    Integer.parseInt(post_id),
                    resultIntent,
                    PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT // setting the mutability flag
            );


        } else {
            pendingIntent = PendingIntent.getActivity(this,
                    Integer.parseInt(post_id), resultIntent, PendingIntent.FLAG_UPDATE_CURRENT);

        }

        try {

            NotificationCompat.Builder builder = new NotificationCompat.Builder(getApplicationContext(), Constants.Channel_ID)
                    // use xxxhdpi
                    .setSmallIcon(R.drawable.ic_arman_notificatio)
//                    .setContentTitle("" + title)
//                    .setContentText(body)
                    .setCustomContentView(collapsedView)
                    .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
                    .setVibrate(new long[]{1000, 1000, 1000, 1000})
                    .setSound(uri)
                    .setShowWhen(false)
                    .setGroup(GROUP_KEY_WORK_EMAIL)
                    .setGroupSummary(false)
                    .setStyle(new NotificationCompat.DecoratedCustomViewStyle())
                    .setContentIntent(pendingIntent)
                    .setAutoCancel(true);

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                builder.setSmallIcon(R.drawable.ic_arman_notificatio);
                builder.setColor(getResources().getColor(R.color.colorPrimary));
            } else {
                builder.setSmallIcon(R.drawable.ic_arman_notificatio);
            }
            NotificationManagerCompat notificationManager = NotificationManagerCompat.from(getApplicationContext());

            Random random = new Random();
            int m = (int) ((new Date().getTime() / 1000L) % Integer.MAX_VALUE);
            //notificationManager.notify(random.nextInt(), builder.build());
            notificationManager.notify(m, builder.build());
        } catch (Exception e) {
            Log.v("NotificationData", String.valueOf(e.getMessage()));
        }


    }
    public void showProgress() {
        if (layoutCommentProgressbar != null) {
            layoutCommentProgressbar.setVisibility(View.VISIBLE);
        }
    }

    public void hideProgress() {
        if (layoutCommentProgressbar != null) {
            layoutCommentProgressbar.setVisibility(View.GONE);
        }
    }

    private void BundleDataToGcmPush(int pos) {
        try {
            HashMap data = new HashMap();
            data.put("POST_TYPE",list.get(pos).getPostType());
            data.put("POSTID", ""+list.get(pos).getPostId());
            data.put("POST_POS", ""+pos);
            data.put("VERSION_CODE", ""+BuildConfig.VERSION_CODE);
            data.put("VERSION_NAME", ""+BuildConfig.VERSION_NAME);
            data.put("EVENT_NAME", "onFlip");
            data.put("PLATFORM", "ANDROID");
            data.put("DRAFTID", ""+SharedPrefsData.getInt(getApplicationContext(), Constants.DraftID, Constants.PREF_NAME));
            if(list!=null){
                if(list.get(positionx).getPostType().equalsIgnoreCase("ad")){
                    try{
                        if(adapter!=null && adapter.nativeAd.getResponseInfo()!=null && adapter.nativeAd.getResponseInfo().getLoadedAdapterResponseInfo()!=null &&
                                adapter.nativeAd.getResponseInfo().getLoadedAdapterResponseInfo().getAdapterClassName()!=null){
                            data.put("AD Type", adapter.nativeAd.getResponseInfo().getLoadedAdapterResponseInfo().getAdapterClassName());
                            data.put("AD Imps", ""+adImpress);
                            adImpress=false;
                        }
                    }catch (Exception e){
                        e.printStackTrace();
                        adImpress=false;
                    }

                    data.put("ADERROR", adError);
                    adError="";
                }
            }

            try {

                SimpleDateFormat s = new SimpleDateFormat("dd-MM-yyyy-hh-mm-ss aa");
                String format = s.format(new Date());
                data.put("DATE_TIME", format);

            } catch (Exception e) {

                e.printStackTrace();

            }

            UUID uuid = UUID.randomUUID();
            String uuidAsString = uuid.toString();
            showLog("UUID:"+uuidAsString);
            showLog("GCM DAta:::"+data);
            final String finalUuid = uuidAsString;
            final HashMap finalData = data;
            new android.os.AsyncTask<Void, Void, Void>() {
                @Override
                protected Void doInBackground(Void... voids) {
                    try {
                        firebaseMessaging.send(new RemoteMessage.Builder("291191833913" + "@gcm.googleapis.com")
                                .setMessageId(finalUuid)
                                .setData(finalData)
                                .build());
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                    return null;
                }
            }.execute();
        } catch (Exception e) {
            e.printStackTrace();

        }

    }
    private void PlaystoreUpdateDialog() {

        androidx.appcompat.app.AlertDialog.Builder alertDialogBuilder = new AlertDialog.Builder(this);
        alertDialogBuilder.setTitle(this.getString(R.string.app_name));
        alertDialogBuilder.setMessage(this.getString(R.string.update_message));
        alertDialogBuilder.setCancelable(false);
        alertDialogBuilder.setPositiveButton(R.string.update_now, new DialogInterface.OnClickListener() {
            public void onClick(DialogInterface dialog, int id) {
                try {
                    ensurePlayInAppUpdateHelper();
                    if (playInAppUpdateHelper != null) {
                        playInAppUpdateHelper.startFlexibleUpdate();
                        return;
                    }
                } catch (Exception ignored) {
                }
                PlayInAppUpdateHelper.openPlayStoreListing(HomePage.this);
            }
        });
        alertDialogBuilder.setNegativeButton(R.string.cancel, new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {

                dialog.dismiss();
            }
        });
        if (!isFinishing()){
            alertDialogBuilder.show();
        }
        //alertDialogBuilder.show();


    }
    private void movetoappStore() {

        final String appPackageName = getPackageName(); // getPackageName() from Context or Activity object
        try {
            if (getApplicationContext() != null && getApplicationContext().getPackageName().equals(BuildConfig.APPLICATION_ID)){
                startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=" + appPackageName)));
            }

        } catch (android.content.ActivityNotFoundException anfe) {
            if (getApplicationContext() != null && getApplicationContext().getPackageName().equals(BuildConfig.APPLICATION_ID)){
                startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("https://play.google.com/store/apps/details?id=" + appPackageName)));
            }
        }
    }
    private JsonObject SetUpdateLanguage(int language_id) {

        LanguageSelectionRequest requestModel = new LanguageSelectionRequest();
        requestModel.setDraftId(SharedPrefsData.getInt(context, Constants.DraftID, Constants.PREF_NAME));   //
        requestModel.setLanguageId(language_id);
        return new Gson().toJsonTree(requestModel).getAsJsonObject();

    }

    private void LanguageSelection(int language_id) {

        JsonObject otp = SetUpdateLanguage(language_id);

        showLog("API REQUEST E "+otp.toString());
        APIService apiService = RestApiClient.getClient().create(APIService.class);
        Call<JsonObject> otp_generation = apiService.Update_Language("v3",otp);
        otp_generation.enqueue(new Callback<JsonObject>() {

            @Override
            public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {

                if (response.isSuccessful()) {

                    JsonObject jsonObject = response.body().getAsJsonObject();
                    showLog("API REQUEST R "+jsonObject);
                    Gson gson = new Gson();
                    LanguageModelResponse languageSelectionResponse = gson.fromJson(jsonObject, LanguageModelResponse.class);
                    showLog("API REQUEST R "+languageSelectionResponse.toString());
                    if (languageSelectionResponse.getSuccess()) {
                        allsharedpreference.setShared_Booleen(Allsharedpreference.Language, true);
                        String json = gson.toJson(languageSelectionResponse); // myObject - instance of MyObject
                        allsharedpreference.setShared_String(Allsharedpreference.Translator, json);
                        FcmSyncHelper.syncFcmIfNeeded(getApplicationContext());
                    }

                }

            }

            @Override
            public void onFailure(Call<JsonObject> call, Throwable t) {

                //    Toast.makeText(context, t.getMessage(), Toast.LENGTH_LONG).show();


            }
        });

    }

    /** Lean stubs — keep calendar / fullscreen callers compiling without fat chrome. */
    public void exitCalendarToDailyUpdates() {
        try {
            performDailyUpdatesOpen();
        } catch (Exception ignored) {
        }
    }

    public void syncHomeCalendarSegmentThumb(boolean raasiSelected) {
        // no-op
    }

    public void revealHomeCalendarTtdChrome() {
        // no-op
    }

    public void checkpointFlipPositionForFullscreen() {
        try {
            setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_FULL_USER);
        } catch (Exception ignored) {
        }
    }

    public void restoreFlipPositionAfterFullscreen() {
        try {
            setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT);
        } catch (Exception ignored) {
        }
    }

    // -------------------------------------------------------------------------
    // Soft footer / Daily Updates (Hour 1–3). Product wiring only — does NOT
    // touch flip hot path (onFlippedToPage*, convert bind loop, fat settle).
    // -------------------------------------------------------------------------

    private GreetingFeedCoordinator ensureGreetingFeedCoordinator() {
        if (greetingFeedCoordinator == null) {
            greetingFeedCoordinator =
                    new GreetingFeedCoordinator(
                            new GreetingFeedCoordinator.Host() {
                                @Override
                                public boolean isLifecycleResumed() {
                                    return homeLifecycleResumed;
                                }

                                @Override
                                public boolean isActivityFinishing() {
                                    return isFinishing() || isDestroyed();
                                }

                                @Override
                                public boolean isOnline() {
                                    return isDeviceOnline();
                                }

                                @Override
                                public boolean isGreetingRefreshBlocked() {
                                    boolean video =
                                            SharedPrefsData.getBool(
                                                    HomePage.this,
                                                    Constants.isVideoPostsSelected,
                                                    Constants.PREF_NAME);
                                    return video
                                            || flashNewsModeActive
                                            || isCalendarMode()
                                            || isDailyUpdatesMode()
                                            || isSearchFeedActive()
                                            || (category_id == -1 && !isSpecialFeedActive())
                                            || localFeedFromDailyUpdates;
                                }

                                @Override
                                public boolean isStickyFeedOpen() {
                                    return HomePage.this.isStickyFeedOpen();
                                }

                                @Override
                                @Nullable
                                public java.util.List<ModelClass.Datum> getFeedList() {
                                    return list;
                                }

                                @Override
                                @Nullable
                                public com.anyNews.anynews.flipview.FlipView getFlipView() {
                                    return mFlipView;
                                }

                                @Override
                                public boolean isFeedRequestInFlight() {
                                    return isApiRequested;
                                }

                                @Override
                                public boolean isUserFlipping() {
                                    try {
                                        return mFlipView != null && mFlipView.isUserDrivingFlip();
                                    } catch (Exception ignored) {
                                        return false;
                                    }
                                }

                                @Override
                                public void triggerQuietPage0Refresh() {
                                    try {
                                        greetingQuietOriginPage0 = true;
                                        OpenPathCache.clearFeed(HomePage.this);
                                        OpenPathCache.forceNextFeedNetwork(HomePage.this);
                                        last_post_id = 0;
                                        skip = 0;
                                        actual_skip = 0;
                                        isApiRequested = true;
                                        ShowNews_Data_Values(category_id, 0);
                                    } catch (Exception e) {
                                        isApiRequested = false;
                                    }
                                }

                                @Override
                                public void logDebug(String msg) {
                                    showLog(msg);
                                }
                            });
        }
        return greetingFeedCoordinator;
    }

    private boolean isDeviceOnline() {
        try {
            ConnectivityManager connectivity =
                    (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);
            if (connectivity == null) {
                return true;
            }
            NetworkInfo active = connectivity.getActiveNetworkInfo();
            return active != null && active.isConnected();
        } catch (Exception e) {
            return true;
        }
    }

    private boolean isDailyUpdatesMode() {
        return dailyUpdatesModeActive;
    }

    private void persistDailyUpdatesDestination(boolean open) {
        try {
            getSharedPreferences(Constants.PREF_NAME, MODE_PRIVATE).edit()
                    .putBoolean(Constants.DAILY_UPDATES_RESTORE, open)
                    .putString(
                            Constants.DAILY_UPDATES_RESTORE_AT,
                            open ? String.valueOf(System.currentTimeMillis()) : "0")
                    .apply();
        } catch (Exception ignored) {
        }
    }

    /** Hide embedded Daily Updates page. */
    private void hideHomeDailyUpdatesMode() {
        dailyUpdatesModeActive = false;
        persistDailyUpdatesDestination(false);
        try {
            if (homeDailyUpdatesHost != null) {
                homeDailyUpdatesHost.setVisibility(View.GONE);
            }
        } catch (Exception ignored) {
        }
    }

    /**
     * Late feed paints can show FlipView under the hub. Keep DU above while
     * that mode is active.
     */
    private void keepDailyUpdatesCovered() {
        if (!isDailyUpdatesMode() || homeDailyUpdatesHost == null
                || isFinishing() || isDestroyed()) {
            return;
        }
        try {
            hideLocalFeedChromeThin();
            hideHomeFeedLoadingReveal(true);
            if (layout_with_out_data != null) {
                layout_with_out_data.setVisibility(View.GONE);
            }
            if (layout_with_data != null) {
                layout_with_data.setVisibility(View.GONE);
            }
            if (comment_page != null) {
                comment_page.setVisibility(View.GONE);
            }
            if (mFlipView != null) {
                mFlipView.setVisibility(View.GONE);
            }
            homeDailyUpdatesHost.setVisibility(View.VISIBLE);
            homeDailyUpdatesHost.bringToFront();
            hideFooterCenterShareOverlays();
        } catch (Exception ignored) {
        }
    }

    private void ensureDailyUpdatesController() {
        if (homeDailyUpdatesHost == null || isFinishing() || isDestroyed()) {
            return;
        }
        if (dailyUpdatesController != null) {
            return;
        }
        try {
            dailyUpdatesController = DailyUpdatesController.attachEmbedded(
                    this,
                    homeDailyUpdatesHost,
                    new DailyUpdatesController.HostCallbacks() {
                        @Override
                        public void openFlashNewsFromDailyUpdates() {
                            performFlashNewsOpen();
                        }

                        @Override
                        public void openLocalNewsFromDailyUpdates() {
                            performLocalFeedOpenFromDailyUpdates();
                        }

                        @Override
                        public void openPanchangamFromDailyUpdates() {
                            if (!isDeviceOnline()) {
                                return;
                            }
                            performCalendarOpen(false, true);
                        }

                        @Override
                        public void openRashiFromDailyUpdates() {
                            if (!isDeviceOnline()) {
                                return;
                            }
                            performCalendarOpen(true, true);
                        }

                        @Override
                        public void openCricketFromDailyUpdates() {
                            try {
                                Intent intent = new Intent(HomePage.this, MatchCenterActivity.class);
                                intent.putExtra(MatchCenterActivity.EXTRA_FROM_DAILY_UPDATES, true);
                                startActivity(intent);
                            } catch (Exception e) {
                                e.printStackTrace();
                            }
                        }
                    });
        } catch (Exception e) {
            e.printStackTrace();
            dailyUpdatesController = null;
        }
    }

    /** Soft Daily Updates tab open: hub above footer, FlipView covered. */
    private void performDailyUpdatesOpen() {
        showLog("performDailyUpdatesOpen");
        // Leave Special/main flip (full_video, half, ads, TTS) before covering FlipView.
        stopFlipFeedMediaForAuxiliaryOpen();
        if (!ProfileHubConfigHelper.isFooterShowVideos(this) || !isDeviceOnline()) {
            return;
        }
        try {
            OpenPathSplashConfigRefresher.maybeRefreshOnAuxiliaryOpen(this);
        } catch (Exception ignored) {
        }
        dailyUpdatesModeActive = true;
        hideLocalFeedChromeThin();
        armSnapFooterMotion();
        persistDailyUpdatesDestination(true);
        setFeedModeFlags(false, false);
        try {
            enforceExclusiveFooterSelection(R.id.navigation_status);
        } catch (Exception ignored) {
        }
        try {
            applyFooterCenterShare();
        } catch (Exception ignored) {
        }
        try {
            hideHomeFeedLoadingReveal(true);
            if (layout_with_out_data != null) {
                layout_with_out_data.setVisibility(View.GONE);
            }
            if (mFlipView != null) {
                mFlipView.setVisibility(View.GONE);
            }
            if (layout_with_data != null) {
                layout_with_data.setVisibility(View.GONE);
            }
            if (comment_page != null) {
                comment_page.setVisibility(View.GONE);
            }
            if (txtNoData != null) {
                txtNoData.setVisibility(View.GONE);
            }
            if (post_news_scrren != null) {
                post_news_scrren.setVisibility(View.GONE);
            }
            if (floating_action_button != null) {
                floating_action_button.setVisibility(View.GONE);
            }
        } catch (Exception ignored) {
        }
        try {
            if (homeDailyUpdatesHost != null) {
                homeDailyUpdatesHost.setVisibility(View.VISIBLE);
                homeDailyUpdatesHost.bringToFront();
                homeDailyUpdatesHost.post(() -> {
                    if (isFinishing() || isDestroyed() || !isDailyUpdatesMode()) {
                        return;
                    }
                    boolean alreadyAttached = dailyUpdatesController != null;
                    ensureDailyUpdatesController();
                    // Fresh attach runs full bind in ctor — skip resume (duplicate GET).
                    if (alreadyAttached && dailyUpdatesController != null) {
                        dailyUpdatesController.onHostResume();
                    }
                });
            } else {
                boolean alreadyAttached = dailyUpdatesController != null;
                ensureDailyUpdatesController();
                if (alreadyAttached && dailyUpdatesController != null) {
                    dailyUpdatesController.onHostResume();
                }
            }
        } catch (Exception ignored) {
            ensureDailyUpdatesController();
        }
        keepDailyUpdatesCovered();
        if (homeDailyUpdatesHost != null) {
            homeDailyUpdatesHost.post(this::keepDailyUpdatesCovered);
            homeDailyUpdatesHost.postDelayed(this::keepDailyUpdatesCovered, 250L);
        }
        try {
            suspendFooterMenuUpdates();
        } catch (Exception ignored) {
        }
        scheduleRestoreFooterMotion();
    }

    private boolean isStaleFeedSession(int gen, boolean wantSpecial, int wantCategoryId) {
        return isStaleFeedSession(gen, wantSpecial, wantCategoryId, flashNewsModeActive);
    }

    private boolean isStaleFeedSession(
            int gen, boolean wantSpecial, int wantCategoryId, boolean wantFlash) {
        if (gen != listAllArticlesGen || isFinishing() || isDestroyed()) {
            return true;
        }
        return isSpecialFeedMode() != wantSpecial
                || category_id != wantCategoryId
                || flashNewsModeActive != wantFlash;
    }

    /**
     * Local / district feed must never reuse Special tab R2 or {@code special_posts} origin.
     */
    private void beginLocalDistrictFeedOpen(boolean fromDailyUpdatesThinChrome) {
        setFeedModeFlags(false, false);
        flashNewsModeActive = false;
        localFeedFromDailyUpdates = fromDailyUpdatesThinChrome;
        try {
            selectFooterTabWithoutMotion(R.id.navigation_home);
        } catch (Exception ignored) {
        }
        resetFeedCursorsForSoftOpen();
    }

    private void resetFeedCursorsForSoftOpen() {
        try {
            listAllArticlesGen++;
            R2MainFeedHelper.cancelInflightFetches();
            R2PushOpenHelper.cancelInflightFetches();
            R2PostHelper.cancelInflightFetches();
            clearPaginationInFlight();
            if (feedPrefetchRunnable != null) {
                feedPaginationHandler.removeCallbacks(feedPrefetchRunnable);
                feedPrefetchRunnable = null;
            }
            publicFeedListContinuumAfterEdgeMiss = false;
            stampAdsOnListAfterR2Miss = false;
            destroyLoadedNativeAds();
            if (nativeGoogleAdArray != null) {
                nativeGoogleAdArray.clear();
            }
            if (nativeFBAdArray != null) {
                nativeFBAdArray.clear();
            }
            synchronized (feedNativeAdSeatsInFlight) {
                feedNativeAdSeatsInFlight.clear();
            }
            feedSeenPostIds.clear();
            cancelListAllArticlesCall();
            SHARE_ID = 0;
            SHARE_REDIRECT_ID = "0";
            DATAFROM2G = "0";
            last_post_id = 0;
            skip = 0;
            actual_skip = 0;
            positionx = 0;
            ppi = 0;
            requestSize = 0;
            feedCurrentPage = 0;
            clearMainPublicEdgePage0Satisfied();
            specialListSupplementFeedGen = -1;
            R2MainFeedHelper.clearPage1Cache();
            isApiRequested = false;
            isDataParsed = true;
            no_article_message = "Please wait while loading ...";
            isFromLocalArticles = false;
            category_id = 0;
            nativeFBAdList = new ArrayList<>();
            try {
                if (mFlipView != null) {
                    mFlipView.resetSeatForNewFeed();
                }
            } catch (Exception ignored) {
            }
        } catch (Exception ignored) {
        }
    }

    /** Align footer highlight with {@link #isSpecialFeedMode()} (not prefs alone). */
    private void syncFooterTabToFeedMode() {
        if (bottomNavigationView == null
                || isDailyUpdatesMode()
                || isCalendarMode()
                || localFeedFromDailyUpdates) {
            return;
        }
        boolean specialMode = isSpecialFeedMode();
        int want =
                specialMode ? R.id.navigation_catagiries : R.id.navigation_home;
        showLog(
                "syncFooterTabToFeedMode want="
                        + want
                        + " specialMode="
                        + specialMode);
        selectFooterTabWithoutMotion(want);
    }

    /**
     * Over-drag at the first card: reload page 0 without leaving the current feed
     * mode (Special tab, local district, Flash, profile category, or main).
     */
    private void reloadCurrentFeedFromPullToRefresh() {
        if (isFinishing() || isDestroyed() || isSearchFeedActive()) {
            return;
        }
        try {
            OpenPathCache.forceNextFeedNetwork(this);
        } catch (Exception ignored) {
        }
        listAllArticlesGen++;
        try {
            R2MainFeedHelper.cancelInflightFetches();
            R2PushOpenHelper.cancelInflightFetches();
            R2PostHelper.cancelInflightFetches();
            if (flashNewsModeActive) {
                R2FlashFeedHelper.cancelInflightFetches();
            }
        } catch (Exception ignored) {
        }
        cancelListAllArticlesCall();
        clearPaginationInFlight();
        last_post_id = 0;
        skip = 0;
        actual_skip = 0;
        positionx = 0;
        ppi = 0;
        feedCurrentPage = 0;
        clearMainPublicEdgePage0Satisfied();
        isApiRequested = false;
        no_article_message = "Please wait while loading ...";
        if (isSpecialFeedMode()) {
            explicitSpecialOpen = true;
            specialFeedModeActive = true;
            setFeedModeFlags(true, false);
        }
        try {
            syncFooterTabToFeedMode();
        } catch (Exception ignored) {
        }
        try {
            if (mFlipView != null) {
                mFlipView.setVisibility(View.VISIBLE);
            }
            if (comment_page != null) {
                comment_page.setVisibility(View.GONE);
            }
            if (post_news_scrren != null) {
                post_news_scrren.setVisibility(View.GONE);
            }
        } catch (Exception ignored) {
        }
        inlist(category_id);
    }

    /**
     * Footer News / Reload, pull-to-reload at page 0: exit Special in-memory +
     * prefs, cancel stale R2, and fetch only {@code main/lang/&lt;id&gt;/page/0.json}.
     */
    private void reloadHomeFeedFromNewsTabRefresh() {
        if (isFinishing() || isDestroyed()) {
            return;
        }
        if (isSearchFeedActive()) {
            return;
        }
        stopFlipFeedMediaForAuxiliaryOpen();
        hideLocalFeedChromeThin();
        flashNewsModeActive = false;
        localFeedFromDailyUpdates = false;
        explicitSpecialOpen = false;
        specialFeedModeActive = false;
        showLog("reloadHomeFeedFromNewsTabRefresh — force main page-0");
        setFeedModeFlags(false, false);
        isFromLocalArticles = false;
        category_id = 0;
        resetFeedCursorsForSoftOpen();
        try {
            OpenPathCache.clearFeed(this);
            OpenPathCache.forceNextFeedNetwork(this);
        } catch (Exception ignored) {
        }
        try {
            selectFooterTabWithoutMotion(R.id.navigation_home);
        } catch (Exception ignored) {
        }
        syncFooterTabToFeedMode();
        try {
            if (mFlipView != null) {
                mFlipView.setVisibility(View.VISIBLE);
            }
            if (comment_page != null) {
                comment_page.setVisibility(View.GONE);
            }
            if (post_news_scrren != null) {
                post_news_scrren.setVisibility(View.GONE);
            }
        } catch (Exception ignored) {
        }
        clearHomeFeedFlipForRefresh();
        showHomeFeedLoadingReveal();
        if (layout_with_data != null) {
            layout_with_data.setVisibility(View.GONE);
        }
        if (mFlipView != null) {
            mFlipView.setVisibility(View.GONE);
        }
        inlist(0);
    }

    /**
     * Page-0 reload (pin / News / Special): skeleton over an empty FlipView — never a blank card.
     */
    private void showFeedPage0PendingUi() {
        try {
            if (txtNoData != null) {
                txtNoData.setVisibility(View.GONE);
            }
            if (post_news_scrren != null) {
                post_news_scrren.setVisibility(View.GONE);
            }
            showHomeFeedLoadingReveal();
            if (layout_with_data != null) {
                layout_with_data.setVisibility(View.GONE);
            }
            if (mFlipView != null) {
                mFlipView.setVisibility(View.GONE);
            }
        } catch (Exception ignored) {
        }
    }

    /**
     * Article skeleton + L→R shimmer while first-page feed is pending.
     * Lightweight: one ObjectAnimator loop inside {@link HomeFeedRevealView}; no settle/prefetch.
     */
    private void showHomeFeedLoadingReveal() {
        try {
            if (txtNoData != null) {
                txtNoData.setVisibility(View.GONE);
            }
            if (layout_with_out_data != null) {
                layout_with_out_data.setVisibility(View.VISIBLE);
                layout_with_out_data.setClickable(true);
                layout_with_out_data.setFocusable(true);
            }
            if (homeFeedReveal != null) {
                homeFeedReveal.start();
            }
        } catch (Exception ignored) {
        }
    }

    /**
     * Footer News / page-0 refresh: drop stale FlipView seats (morning deck) before
     * the next network response — avoids quiet-grow append over an old adapter list.
     */
    private void clearHomeFeedFlipForRefresh() {
        if (list == null) {
            list = new ArrayList<>();
        } else {
            list.clear();
        }
        feedSeenPostIds.clear();
        FlipperAdapter attached = adapter;
        try {
            if (attached == null && mFlipView != null) {
                android.widget.ListAdapter la = mFlipView.getAdapter();
                if (la instanceof FlipperAdapter) {
                    attached = (FlipperAdapter) la;
                }
            }
        } catch (Exception ignored) {
        }
        if (attached != null) {
            try {
                attached.clearAllDataImmediate();
            } catch (Exception e) {
                try {
                    attached.setData(new ArrayList<>());
                } catch (Exception ignored) {
                }
            }
        }
        try {
            if (mFlipView != null) {
                mFlipView.resetSeatForNewFeed();
            }
        } catch (Exception ignored) {
        }
        if (txtNoData != null) {
            txtNoData.setVisibility(View.GONE);
        }
    }

    /**
     * Dismiss loading overlay when feed binds (or empty/error). Instant hide so the
     * solid surface never sticks over FlipView.
     */
    private void hideHomeFeedLoadingReveal(boolean instant) {
        try {
            if (layout_with_out_data != null) {
                layout_with_out_data.setVisibility(View.GONE);
                layout_with_out_data.setClickable(false);
                layout_with_out_data.setFocusable(false);
            }
            if (homeFeedReveal != null) {
                homeFeedReveal.stop(true, null);
            }
            if (list != null && !list.isEmpty() && layout_with_data != null) {
                layout_with_data.setVisibility(View.VISIBLE);
            }
            maybeRequestInstallNotificationPermissionAfterFeedReveal();
        } catch (Exception ignored) {
        }
    }

    /**
     * Soft Special-tab open: special_posts page 0 without recreating activity.
     */
    private void performSpecialFeedOpen() {
        showLog("performSpecialFeedOpen");
        if (!ProfileHubConfigHelper.isFooterShowSpecial(this) || !isDeviceOnline()) {
            return;
        }
        try {
            OpenPathSplashConfigRefresher.maybeRefreshOnAuxiliaryOpen(this);
        } catch (Exception ignored) {
        }
        hideHomeDailyUpdatesMode();
        hideHomeCalendarMode();
        hideLocalFeedChromeThin();
        flashNewsModeActive = false;
        localFeedFromDailyUpdates = false;
        showLog("Check Point #5 : HomePage performSpecialFeedOpen soft");
        setFeedModeFlags(true, false);
        explicitSpecialOpen = true;
        specialFeedModeActive = true;
        no_article_message = "Please wait while loading ...";
        try {
            clearSpecialTabBlink();
            enforceExclusiveFooterSelection(R.id.navigation_catagiries);
        } catch (Exception ignored) {
        }
        try {
            if (mFlipView != null) {
                mFlipView.setVisibility(View.VISIBLE);
            }
            showHomeFeedLoadingReveal();
            if (layout_with_data != null) {
                layout_with_data.setVisibility(View.GONE);
            }
            if (comment_page != null) {
                comment_page.setVisibility(View.GONE);
            }
            if (txtNoData != null) {
                txtNoData.setVisibility(View.GONE);
            }
            if (post_news_scrren != null) {
                post_news_scrren.setVisibility(View.GONE);
            }
        } catch (Exception ignored) {
        }
        resetFeedCursorsForSoftOpen();
        clearHomeFeedFlipForRefresh();
        inlist(0);
        syncFooterTabToFeedMode();
        try {
            applyFooterCenterShare();
        } catch (Exception ignored) {
        }
    }

    /**
     * Instant News footer UX: highlight News, hide DU, soft reload without finish().
     */
    private void beginInstantNewsFooterReturn(boolean forceNetworkRefresh) {
        if (isFinishing() || isDestroyed()) {
            return;
        }
        if (isSpecialFeedMode() || isDailyUpdatesMode()) {
            stopFlipFeedMediaForAuxiliaryOpen();
        }
        final boolean leavingOther = isDailyUpdatesMode()
                || isCalendarMode()
                || flashNewsModeActive
                || localFeedFromDailyUpdates
                || isSpecialFeedMode();
        try {
            hideHomeDailyUpdatesMode();
        } catch (Exception ignored) {
        }
        try {
            hideHomeCalendarMode();
        } catch (Exception ignored) {
        }
        hideLocalFeedChromeThin();
        flashNewsModeActive = false;
        localFeedFromDailyUpdates = false;
        showLog("isUnreadPostsSelected set to false #5");
        setFeedModeFlags(false, false);
        explicitSpecialOpen = false;
        specialFeedModeActive = false;
        no_article_message = "Please wait while loading ...";
        try {
            applyFooterCenterShare();
        } catch (Exception ignored) {
        }
        armSnapFooterMotion();
        try {
            selectFooterTabWithoutMotion(R.id.navigation_home);
        } catch (Exception ignored) {
        }
        try {
            suspendFooterMenuUpdates();
        } catch (Exception ignored) {
        }
        scheduleRestoreFooterMotion();
        try {
            if (mFlipView != null) {
                mFlipView.setVisibility(View.VISIBLE);
            }
            if (comment_page != null) {
                comment_page.setVisibility(View.GONE);
            }
            if (post_news_scrren != null) {
                post_news_scrren.setVisibility(View.GONE);
            }
        } catch (Exception ignored) {
        }
        final boolean contentReady = !leavingOther
                && list != null
                && !list.isEmpty()
                && layout_with_data != null
                && layout_with_data.getVisibility() == View.VISIBLE
                && !isSpecialFeedMode();
        if (!forceNetworkRefresh && contentReady) {
            try {
                hideHomeFeedLoadingReveal(true);
                layout_with_data.setVisibility(View.VISIBLE);
                syncFooterTabToFeedMode();
            } catch (Exception ignored) {
            }
            scheduleFeedAdWarmAfterVisible();
            scheduleSettledVideoAutoplayAfterFeedPaint();
            return;
        }
        final Runnable heavy = () -> {
            if (isFinishing() || isDestroyed()) {
                return;
            }
            try {
                reloadHomeFeedFromNewsTabRefresh();
            } catch (Exception e) {
                e.printStackTrace();
            }
        };
        try {
            if (bottomNavigationView != null) {
                bottomNavigationView.post(heavy);
            } else {
                heavy.run();
            }
        } catch (Exception e) {
            heavy.run();
        }
    }

    private void openProfileInstant() {
        if (getApplicationContext() == null
                || !getApplicationContext().getPackageName().equals(BuildConfig.APPLICATION_ID)) {
            return;
        }
        try {
            SharedPrefsData.putBool(HomePage.this, Constants.isUnreadPostsSelected, false, Constants.PREF_NAME);
        } catch (Exception ignored) {
        }
        Intent profile = new Intent(HomePage.this, newProfileDetails.class);
        profile.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT
                | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        startActivity(profile);
        try {
            overridePendingTransition(0, 0);
        } catch (Exception ignored) {
        }
    }

    /**
     * Profile / deep-link → News, Special, Daily Updates, or Profile without
     * CLEAR_TASK finish.
     */
    private void handleFooterTabExtra(@Nullable Intent intent) {
        if (intent == null || bottomNavigationView == null) {
            return;
        }
        if (!intent.hasExtra(EXTRA_FOOTER_TAB)) {
            return;
        }
        final int tabId = intent.getIntExtra(EXTRA_FOOTER_TAB, 0);
        intent.removeExtra(EXTRA_FOOTER_TAB);
        if (tabId == 0) {
            return;
        }
        if (tabId == R.id.navigation_home) {
            try {
                LanguageFeedInvalidator.clearDailyUpdatesHubRestore(this);
            } catch (Exception ignored) {
            }
            beginInstantNewsFooterReturn(true);
            return;
        }
        if (tabId == R.id.navigation_catagiries) {
            performSpecialFeedOpen();
            return;
        }
        if (tabId == R.id.navigation_status) {
            performDailyUpdatesOpen();
            return;
        }
        if (tabId == R.id.navigation_profile) {
            openProfileInstant();
        }
    }

    private void selectFooterTabWithoutMotion(int itemId) {
        if (bottomNavigationView == null || itemId == 0) {
            return;
        }
        if (bottomNavigationView.getSelectedItemId() != itemId) {
            final boolean prev = suppressBottomNavCallbacks;
            suppressBottomNavCallbacks = true;
            try {
                bottomNavigationView.setSelectedItemId(itemId);
            } catch (Exception ignored) {
            } finally {
                suppressBottomNavCallbacks = prev;
            }
        }
        enforceExclusiveFooterSelection(itemId);
    }

    private void enforceExclusiveFooterSelection(int wantId) {
        if (bottomNavigationView == null || wantId == 0) {
            return;
        }
        try {
            if (wantId != R.id.navigation_catagiries) {
                // Collapse dual-orange / misplaced pulse on DU, then re-anchor blink on Special
                // if Event_Status is still pending (Play Store keeps Special pulse while on News).
                stopSpecialTabBlinkAnimation();
                if (specialTabBulbOverlay != null) {
                    specialTabBulbOverlay.setVisibility(View.GONE);
                    specialTabBulbOverlay.clearColorFilter();
                    specialTabBulbOverlay.setAlpha(1f);
                }
                stripSpecialPulseFromOtherFooterItems();
                if (!specialTabViewedThisSession && isFooterSpecialTabAllowed()) {
                    bottomNavigationView.post(this::setupSpecialTabBulb);
                }
            }
        } catch (Exception ignored) {
        }
        try {
            Menu menu = bottomNavigationView.getMenu();
            for (int i = 0; i < menu.size(); i++) {
                MenuItem mi = menu.getItem(i);
                if (mi == null) {
                    continue;
                }
                final boolean want = mi.getItemId() == wantId;
                if (mi.isChecked() != want) {
                    mi.setChecked(want);
                }
            }
        } catch (Exception ignored) {
        }
        try {
            BottomNavigationMenuView menuView =
                    (BottomNavigationMenuView) bottomNavigationView.getChildAt(0);
            if (menuView == null) {
                return;
            }
            for (int i = 0; i < menuView.getChildCount(); i++) {
                View child = menuView.getChildAt(i);
                if (!(child instanceof BottomNavigationItemView)) {
                    continue;
                }
                BottomNavigationItemView itemView = (BottomNavigationItemView) child;
                MenuItem data = itemView.getItemData();
                if (data == null) {
                    continue;
                }
                final boolean want = data.getItemId() == wantId;
                if (itemView.isSelected() != want) {
                    itemView.setSelected(want);
                }
            }
        } catch (Exception ignored) {
        }
    }

    /**
     * Admin slot visibility: News | Special | empty center (WhatsApp/Share) | Daily Updates | Profile.
     * Calendar stays product-hidden ({@link ProfileHubConfigHelper#isFooterShowCalendar}).
     * Center never paints Panchangam — empty spacer under overlays (Play Store parity).
     */
    private void applyFooterSlotVisibility() {
        if (bottomNavigationView == null || bottomNavigationView.getMenu() == null) {
            return;
        }
        try {
            Menu menu = bottomNavigationView.getMenu();
            boolean online = isDeviceOnline();
            boolean showReload = ProfileHubConfigHelper.isFooterShowReload(this);
            boolean showSpecial = online && ProfileHubConfigHelper.isFooterShowSpecial(this);
            boolean showCalendar = online && ProfileHubConfigHelper.isFooterShowCalendar(this);
            boolean showVideos = online && ProfileHubConfigHelper.isFooterShowVideos(this);
            boolean showProfile = online && ProfileHubConfigHelper.isFooterShowProfile(this);

            setFooterMenuItemVisible(menu.findItem(R.id.navigation_home), showReload);
            setFooterMenuItemVisible(menu.findItem(R.id.navigation_catagiries), showSpecial);
            // Middle column: real Panchangam only if admin calendar on; else empty Share/WA spacer.
            MenuItem centerSlot = menu.findItem(R.id.navigation_stricker);
            if (!online) {
                hideFooterWhatsapp();
                hideMagazineFooterShare();
                centerFooterSpacerPrepared = false;
                setFooterMenuItemVisible(centerSlot, false);
            } else if (showCalendar) {
                hideMagazineFooterShare();
                centerFooterSpacerPrepared = false;
                if (centerSlot != null) {
                    centerSlot.setIcon(R.drawable.ic_footer_panchangam);
                }
                setFooterMenuItemVisible(centerSlot, true);
            } else {
                applyFooterCenterShare();
            }
            setFooterMenuItemVisible(menu.findItem(R.id.navigation_status), showVideos);
            setFooterMenuItemVisible(menu.findItem(R.id.navigation_profile), showProfile);
            syncHomeFooterCenterColumn();
            rebalanceHomeFooterTabs();

            if (!showSpecial) {
                try {
                    stopSpecialTabBlinkAnimation();
                    if (specialTabBulbOverlay != null) {
                        specialTabBulbOverlay.setVisibility(View.GONE);
                    }
                } catch (Exception ignored) {
                }
            } else {
                ensureSpecialMenuIconAlwaysVisible();
            }

            if (!online && showReload) {
                int selectedId = bottomNavigationView.getSelectedItemId();
                if (selectedId == R.id.navigation_catagiries
                        || selectedId == R.id.navigation_stricker
                        || selectedId == R.id.navigation_status
                        || selectedId == R.id.navigation_profile) {
                    try {
                        hideHomeDailyUpdatesMode();
                        selectFooterTabWithoutMotion(R.id.navigation_home);
                    } catch (Exception ignored) {
                    }
                }
            }
        } catch (Exception e) {
            showLog("applyFooterSlotVisibility: " + e.getMessage());
        }
    }

    private void setFooterMenuItemVisible(@Nullable MenuItem item, boolean visible) {
        if (item == null) {
            return;
        }
        try {
            boolean wasVisible = item.isVisible();
            // Pool release on setVisible can park Special overlay on Daily Updates for a frame.
            if (wasVisible != visible) {
                liftSpecialPulseBeforeFooterRebind();
            }
            item.setVisible(visible);
            item.setEnabled(visible);
            if (wasVisible != visible) {
                if (isFooterSpecialTabAllowed() && !specialTabViewedThisSession) {
                    if (bottomNavigationView != null) {
                        bottomNavigationView.post(this::setupSpecialTabBulb);
                    }
                } else {
                    stripSpecialPulseFromOtherFooterItems();
                }
            }
        } catch (Exception ignored) {
        }
    }

    /**
     * Empty middle menu column for WhatsApp / blinking Share. Special keeps its own glyph.
     */
    private void prepareMagazineShareCenterSlot(@Nullable MenuItem slot) {
        if (slot == null) {
            return;
        }
        try {
            CharSequence title = slot.getTitle();
            boolean titleEmpty = title == null || title.length() == 0;
            if (centerFooterSpacerPrepared && titleEmpty && slot.isVisible() && slot.isEnabled()) {
                return;
            }
            if (!centerFooterSpacerPrepared) {
                slot.setIcon(new ColorDrawable(Color.TRANSPARENT));
            }
            if (!titleEmpty) {
                slot.setTitle("");
            }
            if (!slot.isVisible()) {
                liftSpecialPulseBeforeFooterRebind();
                slot.setVisible(true);
            }
            if (!slot.isEnabled()) {
                slot.setEnabled(true);
            }
            centerFooterSpacerPrepared = slot.isVisible() && slot.isEnabled();
        } catch (Exception e) {
            showLog("prepareMagazineShareCenterSlot: " + e.getMessage());
        }
    }

    /** Hide spacer item icon/label; WhatsApp or magazine Share overlay is the control. */
    private void hideShareCenterSlotChrome() {
        View item = findFooterMenuItemView(R.id.navigation_stricker);
        if (item == null) {
            return;
        }
        try {
            View icon = item.findViewById(
                    com.google.android.material.R.id.navigation_bar_item_icon_view);
            if (icon != null) {
                icon.setVisibility(View.INVISIBLE);
            }
            int smallId = getResources().getIdentifier(
                    "navigation_bar_item_small_label_view", "id", getPackageName());
            int largeId = getResources().getIdentifier(
                    "navigation_bar_item_large_label_view", "id", getPackageName());
            View small = smallId != 0 ? item.findViewById(smallId) : null;
            View large = largeId != 0 ? item.findViewById(largeId) : null;
            if (small != null) {
                small.setVisibility(View.INVISIBLE);
            }
            if (large != null) {
                large.setVisibility(View.INVISIBLE);
            }
        } catch (Exception ignored) {
        }
    }

    /** Coalesce center overlay alignment to the next layout pass (avoids per-flip requestLayout). */
    private void scheduleRepositionCenterFabForVisibleTabs(long delayMs) {
        if (bottomNavigationView == null) {
            return;
        }
        bottomNavigationView.removeCallbacks(repositionCenterFabRunnable);
        if (delayMs <= 0L) {
            bottomNavigationView.post(repositionCenterFabRunnable);
        } else {
            bottomNavigationView.postDelayed(repositionCenterFabRunnable, delayMs);
        }
    }

    /**
     * Pin center WhatsApp / magazine Share / reporter + onto the empty middle column
     * ({@code navigation_stricker}), never onto Special.
     */
    private void repositionCenterFabForVisibleTabs() {
        scheduleRepositionCenterFabForVisibleTabs(0L);
    }

    /** @param slotNotReady true when the center column is not measured yet — will retry once. */
    private void repositionCenterFabForVisibleTabsInternal(boolean slotNotReady) {
        if (bottomNavigationView == null) {
            return;
        }
        try {
            View shareSlot = findFooterMenuItemView(R.id.navigation_stricker);
            boolean needCenterSlot = isMagazineShareFooterShowing()
                    || (imageVIewShareWhatsapp != null
                            && imageVIewShareWhatsapp.getVisibility() == View.VISIBLE);
            if (needCenterSlot && (shareSlot == null || shareSlot.getWidth() <= 0)) {
                if (!slotNotReady) {
                    scheduleRepositionCenterFabForVisibleTabs(32L);
                }
                return;
            }
            float dx = overlayDxForSlot(shareSlot);
            if (needCenterSlot && dx == 0f && shareSlot != null && shareSlot.getWidth() <= 0) {
                if (!slotNotReady) {
                    scheduleRepositionCenterFabForVisibleTabs(32L);
                }
                return;
            }
            if (floatingActionButtonHome != null && floatingActionButtonHome.getTranslationX() != dx) {
                floatingActionButtonHome.setTranslationX(dx);
            }
            if (imageVIewShareWhatsapp != null
                    && imageVIewShareWhatsapp.getVisibility() == View.VISIBLE) {
                if (imageVIewShareWhatsapp.getTranslationX() != dx) {
                    imageVIewShareWhatsapp.setTranslationX(dx);
                }
            }
            if (layoutMagazineShareFooter != null
                    && layoutMagazineShareFooter.getVisibility() == View.VISIBLE) {
                if (layoutMagazineShareFooter.getTranslationX() != dx) {
                    layoutMagazineShareFooter.setTranslationX(dx);
                }
                if (shareSlot != null && shareSlot.getWidth() > 0) {
                    ViewGroup.LayoutParams lp = layoutMagazineShareFooter.getLayoutParams();
                    if (lp != null && lp.width != shareSlot.getWidth()) {
                        lp.width = shareSlot.getWidth();
                        layoutMagazineShareFooter.setLayoutParams(lp);
                    }
                }
            }
            lastCenterOverlayDx = dx;
            hideShareCenterSlotChrome();
        } catch (Exception e) {
            showLog("repositionCenterFabForVisibleTabs: " + e.getMessage());
        }
    }

    /**
     * Middle column should be open for magazine Share or footer WhatsApp — not on Daily Updates.
     */
    private boolean wantsCenterFooterActionSlot() {
        if (!isDeviceOnline() || isDailyUpdatesMode() || isCalendarMode()) {
            return false;
        }
        if (isDeviceOnline() && ProfileHubConfigHelper.isFooterShowCalendar(this)) {
            return false;
        }
        if (shouldShowMagazineFooterShare()) {
            return true;
        }
        return shouldShowFooterWhatsapp();
    }

    private static boolean footerMenuItemMatches(@Nullable MenuItem item, boolean wantVisible) {
        return item != null && item.isVisible() == wantVisible && item.isEnabled() == wantVisible;
    }

    /**
     * True when News, Special, Daily Updates, and Profile already match admin flags.
     * The middle column can then open or close without a full footer rebalance.
     */
    private boolean footerTabsBesidesCenterAlreadyMatch() {
        if (bottomNavigationView == null || bottomNavigationView.getMenu() == null) {
            return false;
        }
        try {
            Menu menu = bottomNavigationView.getMenu();
            boolean online = isDeviceOnline();
            return footerMenuItemMatches(menu.findItem(R.id.navigation_home),
                    ProfileHubConfigHelper.isFooterShowReload(this))
                    && footerMenuItemMatches(menu.findItem(R.id.navigation_catagiries),
                    online && ProfileHubConfigHelper.isFooterShowSpecial(this))
                    && footerMenuItemMatches(menu.findItem(R.id.navigation_status),
                    online && ProfileHubConfigHelper.isFooterShowVideos(this))
                    && footerMenuItemMatches(menu.findItem(R.id.navigation_profile),
                    online && ProfileHubConfigHelper.isFooterShowProfile(this));
        } catch (Exception e) {
            return false;
        }
    }

    private void endFooterSelectionTransition() {
        try {
            if (bottomNavigationView == null) {
                return;
            }
            View menuChild = bottomNavigationView.getChildAt(0);
            if (menuChild instanceof ViewGroup) {
                TransitionManager.endTransitions((ViewGroup) menuChild);
            }
        } catch (Exception ignored) {
        }
    }

    private void armSnapFooterMotion() {
        setFooterSelectionAnimDuration(0L);
        endFooterSelectionTransition();
    }

    private void scheduleRestoreFooterMotion() {
        if (bottomNavigationView == null) {
            resumeFooterMenuUpdates();
            setFooterSelectionAnimDuration(FOOTER_SELECTION_ANIM_MS);
            return;
        }
        final View nav = bottomNavigationView;
        nav.getViewTreeObserver().addOnPreDrawListener(
                new android.view.ViewTreeObserver.OnPreDrawListener() {
                    @Override
                    public boolean onPreDraw() {
                        android.view.ViewTreeObserver obs = nav.getViewTreeObserver();
                        if (obs.isAlive()) {
                            obs.removeOnPreDrawListener(this);
                        }
                        try {
                            endFooterSelectionTransition();
                        } finally {
                            resumeFooterMenuUpdates();
                            setFooterSelectionAnimDuration(FOOTER_SELECTION_ANIM_MS);
                        }
                        return true;
                    }
                });
    }

    private void setFooterSelectionAnimDuration(long durationMs) {
        try {
            if (bottomNavigationView == null) {
                return;
            }
            View menuChild = bottomNavigationView.getChildAt(0);
            if (menuChild == null) {
                return;
            }
            Field setField = menuChild.getClass().getDeclaredField("set");
            setField.setAccessible(true);
            Object transition = setField.get(menuChild);
            if (transition instanceof Transition) {
                ((Transition) transition).setDuration(durationMs);
            }
        } catch (Exception e) {
            showLog("footer selection anim: " + e.getMessage());
        }
    }

    private void runWithoutFooterLayoutTransition(Runnable action) {
        ViewGroup host = home_page_navigation instanceof ViewGroup
                ? (ViewGroup) home_page_navigation : null;
        boolean outer = footerLayoutTransitionSuspendDepth == 0;
        if (outer && host != null) {
            footerLayoutTransitionSaved = host.getLayoutTransition();
            host.setLayoutTransition(null);
        }
        footerLayoutTransitionSuspendDepth++;
        try {
            action.run();
        } finally {
            footerLayoutTransitionSuspendDepth--;
            if (outer && host != null) {
                host.setLayoutTransition(footerLayoutTransitionSaved);
                footerLayoutTransitionSaved = null;
            }
        }
    }

    private void runWithFooterMenuUpdatesSuspended(Runnable action) {
        suspendFooterMenuUpdates();
        try {
            action.run();
        } finally {
            resumeFooterMenuUpdates();
        }
    }

    private void suspendFooterMenuUpdates() {
        if (footerMenuSuspendCount == 0) {
            Object presenter = footerNavPresenter();
            if (presenter == null) {
                return;
            }
            try {
                Method suspend = presenter.getClass().getMethod(
                        "setUpdateSuspended", boolean.class);
                suspend.invoke(presenter, true);
            } catch (Exception e) {
                showLog("footer suspend: " + e.getMessage());
                return;
            }
        }
        footerMenuSuspendCount++;
    }

    private void resumeFooterMenuUpdates() {
        if (footerMenuSuspendCount <= 0) {
            return;
        }
        footerMenuSuspendCount--;
        if (footerMenuSuspendCount > 0) {
            return;
        }
        Object presenter = footerNavPresenter();
        if (presenter == null) {
            return;
        }
        try {
            Method suspend = presenter.getClass().getMethod(
                    "setUpdateSuspended", boolean.class);
            suspend.invoke(presenter, false);
        } catch (Exception ignored) {
        }
    }

    @Nullable
    private Object footerNavPresenter() {
        try {
            if (bottomNavigationView == null) {
                return null;
            }
            Field field = bottomNavigationView.getClass().getDeclaredField("presenter");
            field.setAccessible(true);
            return field.get(bottomNavigationView);
        } catch (Exception e) {
            showLog("footer presenter: " + e.getMessage());
            return null;
        }
    }

    /**
     * Show or hide the middle footer column without {@code buildMenuView} when
     * the four outer tabs already match admin visibility.
     */
    private void setCenterFooterSlotVisibleWithoutRebuild(@Nullable MenuItem item, boolean visible) {
        if (item == null || bottomNavigationView == null) {
            return;
        }
        View slotView = findFooterMenuItemView(R.id.navigation_stricker);
        boolean viewMatches = slotView == null
                || (visible
                ? slotView.getVisibility() == View.VISIBLE
                : slotView.getVisibility() != View.VISIBLE);
        if (item.isVisible() == visible && item.isEnabled() == visible && viewMatches) {
            return;
        }
        boolean structureChange = item.isVisible() != visible;
        if (structureChange) {
            liftSpecialPulseBeforeFooterRebind();
        }
        endFooterSelectionTransition();
        runWithFooterMenuUpdatesSuspended(() -> {
            if (item.isVisible() != visible) {
                item.setVisible(visible);
            }
            if (item.isEnabled() != visible) {
                item.setEnabled(visible);
            }
        });
        forceFooterItemViewsMatchMenuVisibility();
        endFooterSelectionTransition();
    }

    /**
     * Material can keep item views VISIBLE after MenuItem.setVisible(false).
     * Force each item view (and weight) to match the menu flags in one pass.
     */
    private void forceFooterItemViewsMatchMenuVisibility() {
        if (bottomNavigationView == null) {
            return;
        }
        try {
            View menuChild = bottomNavigationView.getChildAt(0);
            if (!(menuChild instanceof BottomNavigationMenuView)) {
                return;
            }
            BottomNavigationMenuView menuView = (BottomNavigationMenuView) menuChild;
            for (int i = 0; i < menuView.getChildCount(); i++) {
                View child = menuView.getChildAt(i);
                if (!(child instanceof BottomNavigationItemView)) {
                    continue;
                }
                BottomNavigationItemView itemView = (BottomNavigationItemView) child;
                MenuItem data = itemView.getItemData();
                if (data == null) {
                    continue;
                }
                boolean wantVisible = data.isVisible();
                child.setVisibility(wantVisible ? View.VISIBLE : View.GONE);
                ViewGroup.LayoutParams lp = child.getLayoutParams();
                if (lp instanceof LinearLayout.LayoutParams) {
                    LinearLayout.LayoutParams llp = (LinearLayout.LayoutParams) lp;
                    if (wantVisible) {
                        llp.width = 0;
                        llp.weight = 1f;
                    } else {
                        llp.width = 0;
                        llp.weight = 0f;
                    }
                    child.setLayoutParams(llp);
                }
            }
            menuView.requestLayout();
        } catch (Exception e) {
            showLog("forceFooterItemViewsMatchMenuVisibility: " + e.getMessage());
        }
    }

    /**
     * Hide the empty center menu column when no WhatsApp / magazine Share / Panchangam
     * overlay is drawn — matches Profile {@code rebalanceProfileFooterTabs} (no white gap).
     */
    private void syncHomeFooterCenterColumn() {
        if (bottomNavigationView == null || bottomNavigationView.getMenu() == null) {
            return;
        }
        try {
            MenuItem centerSlot = bottomNavigationView.getMenu().findItem(R.id.navigation_stricker);
            if (centerSlot == null) {
                return;
            }
            boolean showCalendar =
                    isDeviceOnline()
                            && ProfileHubConfigHelper.isFooterShowCalendar(this);
            boolean wantSpacer = wantsCenterFooterActionSlot();
            boolean spacerOpen = centerSlot.isVisible() && !showCalendar;
            if (showCalendar) {
                boolean wasCenterVisible = centerSlot.isVisible();
                prepareMagazineShareCenterSlot(centerSlot);
                if (centerSlot.isVisible() != wasCenterVisible) {
                    if (footerTabsBesidesCenterAlreadyMatch()) {
                        runWithoutFooterLayoutTransition(() ->
                                setCenterFooterSlotVisibleWithoutRebuild(centerSlot, true));
                    } else {
                        rebalanceHomeFooterTabs();
                    }
                }
                scheduleRepositionCenterFabForVisibleTabs(0L);
                return;
            }
            if (wantSpacer == spacerOpen) {
                if (wantSpacer) {
                    prepareMagazineShareCenterSlot(centerSlot);
                    hideShareCenterSlotChrome();
                } else if (!wantSpacer) {
                    centerFooterSpacerPrepared = false;
                }
                scheduleRepositionCenterFabForVisibleTabs(0L);
                return;
            }
            if (footerRebalanceDepth > 0) {
                return;
            }
            if (footerTabsBesidesCenterAlreadyMatch()) {
                runWithoutFooterLayoutTransition(() -> {
                    setCenterFooterSlotVisibleWithoutRebuild(centerSlot, wantSpacer);
                    if (wantSpacer) {
                        prepareMagazineShareCenterSlot(centerSlot);
                        hideShareCenterSlotChrome();
                    } else {
                        centerFooterSpacerPrepared = false;
                    }
                });
                scheduleRepositionCenterFabForVisibleTabs(0L);
                return;
            }
            if (wantSpacer) {
                prepareMagazineShareCenterSlot(centerSlot);
                hideShareCenterSlotChrome();
            } else {
                centerFooterSpacerPrepared = false;
                setFooterMenuItemVisible(centerSlot, false);
            }
            rebalanceHomeFooterTabs();
        } catch (Exception e) {
            showLog("syncHomeFooterCenterColumn: " + e.getMessage());
        }
    }

    /** Equal-weight visible footer slots (hidden center = four tabs like Profile). */
    private void rebalanceHomeFooterTabs() {
        if (bottomNavigationView == null || footerRebalanceDepth > 0) {
            return;
        }
        footerRebalanceDepth++;
        try {
            View menuChild = bottomNavigationView.getChildAt(0);
            if (!(menuChild instanceof BottomNavigationMenuView)) {
                return;
            }
            BottomNavigationMenuView menuView = (BottomNavigationMenuView) menuChild;
            boolean needsLayout = false;
            for (int i = 0; i < menuView.getChildCount(); i++) {
                View child = menuView.getChildAt(i);
                if (!(child instanceof BottomNavigationItemView)) {
                    continue;
                }
                BottomNavigationItemView itemView = (BottomNavigationItemView) child;
                MenuItem data = itemView.getItemData();
                if (data == null) {
                    continue;
                }
                boolean wantVisible = data.isVisible();
                int wantVis = wantVisible ? View.VISIBLE : View.GONE;
                if (child.getVisibility() != wantVis) {
                    child.setVisibility(wantVis);
                    needsLayout = true;
                }
                ViewGroup.LayoutParams lp = child.getLayoutParams();
                if (lp instanceof LinearLayout.LayoutParams) {
                    LinearLayout.LayoutParams llp = (LinearLayout.LayoutParams) lp;
                    float wantWeight = wantVisible ? 1f : 0f;
                    if (llp.width != 0 || llp.weight != wantWeight) {
                        llp.width = 0;
                        llp.weight = wantWeight;
                        child.setLayoutParams(llp);
                        needsLayout = true;
                    }
                }
            }
            if (needsLayout) {
                menuView.requestLayout();
                bottomNavigationView.requestLayout();
                scheduleRepositionCenterFabForVisibleTabs(0L);
            }
        } catch (Exception ignored) {
        } finally {
            footerRebalanceDepth--;
        }
    }

    private float overlayDxForSlot(@Nullable View slot) {
        if (slot == null || bottomNavigationView == null
                || slot.getWidth() <= 0 || bottomNavigationView.getWidth() <= 0) {
            return 0f;
        }
        int[] navLoc = new int[2];
        int[] slotLoc = new int[2];
        bottomNavigationView.getLocationOnScreen(navLoc);
        slot.getLocationOnScreen(slotLoc);
        float slotCenterX = slotLoc[0] + slot.getWidth() / 2f;
        float navCenterX = navLoc[0] + bottomNavigationView.getWidth() / 2f;
        return slotCenterX - navCenterX;
    }

    @Nullable
    private View findFooterMenuItemView(int itemId) {
        if (bottomNavigationView == null) {
            return null;
        }
        View menuChild = bottomNavigationView.getChildAt(0);
        if (!(menuChild instanceof BottomNavigationMenuView)) {
            return null;
        }
        BottomNavigationMenuView menuView = (BottomNavigationMenuView) menuChild;
        for (int i = 0; i < menuView.getChildCount(); i++) {
            View child = menuView.getChildAt(i);
            if (!(child instanceof BottomNavigationItemView)) {
                continue;
            }
            BottomNavigationItemView itemView = (BottomNavigationItemView) child;
            if (itemView.getItemData() != null
                    && itemView.getItemData().getItemId() == itemId) {
                return itemView;
            }
        }
        return null;
    }

    /** Special tab → system share sheet; News tab → legacy WhatsApp-first paths. */
    private int footerSharePackagingFrom() {
        return isSpecialFeedActive() ? 0 : 1;
    }

    private boolean isMagazineShareFooterShowing() {
        return layoutMagazineShareFooter != null
                && layoutMagazineShareFooter.getVisibility() == View.VISIBLE;
    }

    private int getVisiblePostIndex() {
        if (list != null && positionx >= 0 && positionx < list.size()) {
            return positionx;
        }
        if (mFlipView != null) {
            return mFlipView.getCurrentPage();
        }
        return positionx;
    }

  public int visiblePostIndexForEngagement() {
    return getVisiblePostIndex();
  }

    /**
     * Play Store parity: glow footer Share only for card magazines and Magazines-category
     * specials — not every Special-tab row (full_video, normal_video, generic gallery).
     */
    public static boolean usesMagazineGlowShare(@Nullable ModelClass.Datum item) {
        return usesMagazineGlowShare(item, -1);
    }

    private static boolean usesMagazineGlowShare(@Nullable ModelClass.Datum item, int idx) {
        try {
            if (item == null) {
                return false;
            }
            String type = item.getPostType();
            if (type == null) {
                return false;
            }
            type = type.trim();
            boolean glow = type.equalsIgnoreCase("magazine")
                    || type.equalsIgnoreCase("magazines");
            Integer catId = item.getCategoryId();
            if (!glow && type.equalsIgnoreCase("image_gallery")
                    && catId != null && catId.intValue() == 15) {
                glow = true;
            }
            if (!glow && !"image_gallery".equalsIgnoreCase(type)
                    && "2".equals(String.valueOf(item.getMediaType()))) {
                String strip = item.getStrip_content();
                if (strip != null && strip.trim().length() > 2
                        && (strip.trim().startsWith("[") || strip.contains("http"))) {
                    glow = true;
                }
            }
            if (!glow && catId != null && catId.intValue() == 15
                    && "2".equals(String.valueOf(item.getMediaType()))
                    && !"image_gallery".equalsIgnoreCase(type)) {
                glow = true;
            }
            return glow;
        } catch (Exception ignored) {
            return false;
        }
    }

    private boolean visibleFlipIsInviteOrAdShell() {
        try {
            if (mFlipView == null) {
                return false;
            }
            View page = mFlipView.getCurrentPageView();
            if (page == null) {
                return false;
            }
            if (page.findViewById(R.id.ad_default_placeholder_root) != null) {
                return true;
            }
            if (page.findViewById(R.id.fl_adplaceholder) != null
                    && page.findViewById(R.id.magzine_viewPager_data) == null
                    && page.findViewById(R.id.viewpager) == null) {
                return true;
            }
            return page.findViewById(R.id.imageViewWhatsapp) != null
                    && page.findViewById(R.id.magzine_viewPager_data) == null
                    && page.findViewById(R.id.viewpager) == null
                    && page.findViewById(R.id.gallery_horizontal_flip) == null;
        } catch (Exception e) {
            return false;
        }
    }

    private boolean shouldShowMagazineFooterShare() {
        try {
            if (isDailyUpdatesMode() || isCalendarMode()) {
                return false;
            }
            if (visibleFlipIsInviteOrAdShell()) {
                return false;
            }
            int idx = getVisiblePostIndex();
            if (list == null || idx < 0 || idx >= list.size()) {
                return false;
            }
            ModelClass.Datum item = list.get(idx);
            if (item != null && (ReadArticleStore.isSyntheticFeedSlot(item)
                    || ReadArticleStore.isShareFeedSlot(item))) {
                return false;
            }
            if (usesMagazineGlowShare(item, idx)) {
                return true;
            }
            if (!isSpecialFeedActive() || item == null) {
                return false;
            }
            String type = item.getPostType();
            if (type == null) {
                return false;
            }
            type = type.trim();
            return type.equalsIgnoreCase("image_gallery")
                    || type.equalsIgnoreCase("magazine")
                    || type.equalsIgnoreCase("magazines");
        } catch (Exception e) {
            showLog("shouldShowMagazineFooterShare: " + e.getMessage());
            return false;
        }
    }

    /** Localized Share label from language pack (Telugu on Play Store builds). */
    private void applyMagazineShareFooterLabel() {
        if (tvMagazineShareFooter == null) {
            return;
        }
        String label = null;
        try {
            if (languageModelResponse != null
                    && languageModelResponse.getData() != null
                    && languageModelResponse.getData().getShare() != null) {
                label = languageModelResponse.getData().getShare().trim();
            }
        } catch (Exception ignored) {
        }
        if (label == null || label.isEmpty()) {
            label = getString(R.string.share);
        }
        tvMagazineShareFooter.setText(label);
        if (layoutMagazineShareFooter != null) {
            layoutMagazineShareFooter.setContentDescription(label);
        }
        if (ivMagazineShareFooter != null) {
            ivMagazineShareFooter.setContentDescription(label);
        }
    }

    /**
     * Center footer: magazine Share only on glow-eligible posts; WhatsApp on all others
     * (including Special full_video / normal_video).
     */
    private void applyFooterCenterShare() {
        if (isFinishing() || isDestroyed()) {
            return;
        }
        try {
            if (isDailyUpdatesMode() || isCalendarMode()) {
                hideFooterCenterShareOverlays();
                syncHomeFooterCenterColumn();
                return;
            }
            if (!isDeviceOnline()) {
                hideMagazineFooterShare();
                hideFooterWhatsapp();
                syncHomeFooterCenterColumn();
                return;
            }
            if (shouldShowMagazineFooterShare()) {
                hideFooterWhatsapp();
                applyMagazineShareFooterLabel();
                applyMagazineFooterShareOverlay();
            } else {
                hideMagazineFooterShare();
                if (shouldShowFooterWhatsapp()) {
                    applyFooterWhatsapp();
                } else {
                    hideFooterWhatsapp();
                }
            }
            syncHomeFooterCenterColumn();
        } catch (Exception e) {
            showLog("applyFooterCenterShare: " + e.getMessage());
        }
    }

    /** Play Store: footer WhatsApp on feed cards; not magazine Share or hub modes. */
    private boolean shouldShowFooterWhatsapp() {
        try {
            if (!isDeviceOnline() || shouldShowMagazineFooterShare()) {
                return false;
            }
            if (isDailyUpdatesMode() || isCalendarMode()) {
                return false;
            }
            int idx = getVisiblePostIndex();
            if (list == null || idx < 0 || idx >= list.size() || list.get(idx) == null) {
                return false;
            }
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    private void applyMagazineFooterShareOverlay() {
        if (layoutMagazineShareFooter == null) {
            return;
        }
        try {
            layoutMagazineShareFooter.setVisibility(View.VISIBLE);
            layoutMagazineShareFooter.setEnabled(true);
            if (home_page_navigation != null) {
                layoutMagazineShareFooter.bringToFront();
            }
            if (ivMagazineShareFooter != null) {
                ivMagazineShareFooter.clearAnimation();
                Animation pulse = AnimationUtils.loadAnimation(this, R.anim.pulse_share);
                ivMagazineShareFooter.startAnimation(pulse);
            }
            hideShareCenterSlotChrome();
            scheduleRepositionCenterFabForVisibleTabs(0L);
        } catch (Exception e) {
            showLog("applyMagazineFooterShareOverlay: " + e.getMessage());
        }
    }

    private void hideMagazineFooterShare() {
        if (layoutMagazineShareFooter == null) {
            return;
        }
        try {
            layoutMagazineShareFooter.setVisibility(View.GONE);
            if (ivMagazineShareFooter != null) {
                ivMagazineShareFooter.clearAnimation();
            }
        } catch (Exception ignored) {
        }
    }

    /** Daily Updates / calendar hub — no article center Share or WhatsApp overlay. */
    private void hideFooterCenterShareOverlays() {
        try {
            hideMagazineFooterShare();
            hideFooterWhatsapp();
        } catch (Exception ignored) {
        }
    }

    /** Center slot / footer Share tap — Play Store magazine payload via chooser on Special. */
    private void onFooterCenterShareTapped() {
        if (showReporterLogin || adapter == null || list == null
                || positionx < 0 || positionx >= list.size()) {
            return;
        }
        ModelClass.Datum item = list.get(positionx);
        if (item == null || item.getPostType() == null) {
            return;
        }
        if (item.getPostType().equalsIgnoreCase("ad")
                || item.getPostType().equalsIgnoreCase("share_app")) {
            shareAnyNewsAppPromotion();
            return;
        }
        CallShareListener listener = new CallShareListener();
        listener.setShareInterfaceListener(adapter);
        listener.triggerEvent();
        View flipChild = (mFlipView != null) ? mFlipView.getChildAt(ppi) : null;
        if (flipChild == null) {
            return;
        }
        final boolean specialShare = isSpecialFeedActive();
        final int shareFrom = footerSharePackagingFrom();
        String postType = item.getPostType();
        if (postType.equalsIgnoreCase("image_gallery")) {
            if (specialShare) {
                adapter.shareGalleryScreenShot(positionx, 0, flipChild);
            } else {
                adapter.shareGalleryScreenShotUI(flipChild);
            }
        } else if (postType.equalsIgnoreCase("full_image")) {
            adapter.shareFullImageScree(flipChild, positionx);
        } else if (postType.equalsIgnoreCase("normal_image")) {
            adapter.takeNormalImageScreenshot(flipChild, positionx, shareFrom);
        } else if (postType.equalsIgnoreCase("magazine")) {
            if (specialShare) {
                ImageView shareIcon = flipChild.findViewById(R.id.imageViewShare);
                RelativeLayout shareOpt = flipChild.findViewById(R.id.relativeLayoutShareOpt);
                RelativeLayout slider = flipChild.findViewById(R.id.magzine_relative_slider);
                adapter.shareMagazineScreenShot(shareIcon, shareOpt, positionx, slider);
            } else {
                adapter.showMagazineShareOptions(flipChild, 1);
            }
        } else if (postType.equalsIgnoreCase("normal_video")
                || postType.equalsIgnoreCase("full_video")) {
            adapter.toggleVideoPostShareOptions(flipChild);
        }
    }

    /** Footer-only article WhatsApp handoff (no half-row action chip). */
    public void onArticleWhatsappClicked(int position) {
        try {
            if (position >= 0) {
                positionx = position;
            }
            CallShareListener listener = new CallShareListener();
            listener.setShareInterfaceListener(adapter);
            listener.triggerEvent();
            shareCurrentPostViaWhatsAppFooter();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * Footer WhatsApp. An ad uses the default ad screen's "share app with your
     * friends" WhatsApp send. A news post uses the article WhatsApp handoff path.
     */
    private void onFooterCenterWhatsappClicked() {
        if (footerWhatsappSharesTheApp()) {
            if (adapter != null) {
                adapter.shareAppWithFriendsOnWhatsApp();
            }
            return;
        }
        onArticleWhatsappClicked(getVisiblePostIndex());
    }

    /**
     * The drawn card is an ad or the share-the-app invite, so the footer
     * WhatsApp must not take the article-share path.
     */
    private boolean footerWhatsappSharesTheApp() {
        if (visibleFlipIsInviteOrAdShell()) {
            return true;
        }
        try {
            int idx = getVisiblePostIndex();
            if (list == null || idx < 0 || idx >= list.size()) {
                return false;
            }
            ModelClass.Datum item = list.get(idx);
            if (item == null) {
                return false;
            }
            if (ReadArticleStore.isAdFeedSlot(item)
                    || ReadArticleStore.isShareFeedSlot(item)
                    || ReadArticleStore.isRatingsFeedSlot(item)) {
                return true;
            }
            String type = item.getPostType();
            return type != null && type.trim().equalsIgnoreCase("web");
        } catch (Exception e) {
            return false;
        }
    }

    private View getFlipChildForShare() {
        if (mFlipView == null || ppi < 0 || ppi >= mFlipView.getChildCount()) {
            return null;
        }
        return mFlipView.getChildAt(ppi);
    }

    private void shareCurrentPostViaWhatsAppFooter() {
        if (adapter == null) {
            return;
        }
        if (list == null || positionx < 0 || positionx >= list.size()) {
            return;
        }
        ModelClass.Datum item = list.get(positionx);
        if (item == null || item.getPostType() == null) {
            return;
        }
        String postType = item.getPostType();
        if (postType.equalsIgnoreCase("ad")
                || postType.equalsIgnoreCase("web_ads")
                || postType.equalsIgnoreCase("web")
                || postType.equalsIgnoreCase("ratings")
                || postType.equalsIgnoreCase("share_app")) {
            return;
        }

        View flipChild = getFlipChildForShare();
        if (flipChild == null) {
            return;
        }

        if (postType.equalsIgnoreCase("image_gallery")) {
            adapter.shareGalleryScreenShotUI(flipChild);
        } else if (postType.equalsIgnoreCase("full_image")) {
            adapter.shareFullImageScree(flipChild, positionx);
        } else if (postType.equalsIgnoreCase("normal_image")) {
            adapter.takeNormalImageScreenshot(flipChild, positionx, 1);
        } else if (postType.equalsIgnoreCase("magazine")) {
            adapter.showMagazineShareOptions(flipChild, 1);
        } else if (postType.equalsIgnoreCase("normal_video")
                || postType.equalsIgnoreCase("full_video")) {
            adapter.showVideoShareChooserForPost(positionx, flipChild);
        }
    }

    /**
     * Center WhatsApp polish — no blink spam; cancel scale/alpha before show.
     */
    private void applyFooterWhatsapp() {
        if (imageVIewShareWhatsapp == null || isFinishing() || isDestroyed()) {
            return;
        }
        try {
            imageVIewShareWhatsapp.clearAnimation();
            imageVIewShareWhatsapp.animate().cancel();
            imageVIewShareWhatsapp.setScaleX(1f);
            imageVIewShareWhatsapp.setScaleY(1f);
            imageVIewShareWhatsapp.setAlpha(1f);
            boolean alreadyShowing = imageVIewShareWhatsapp.getVisibility() == View.VISIBLE
                    && imageVIewShareWhatsapp.getDrawable() != null;
            if (!alreadyShowing) {
                imageVIewShareWhatsapp.setImageResource(R.drawable.ic_whatsapp_home);
                imageVIewShareWhatsapp.clearColorFilter();
                imageVIewShareWhatsapp.setVisibility(View.VISIBLE);
            }
            FooterStyleHelper.applyFooterWhatsappIcon(this, imageVIewShareWhatsapp);
            imageVIewShareWhatsapp.setEnabled(true);
            imageVIewShareWhatsapp.setClickable(true);
            imageVIewShareWhatsapp.setOnClickListener(v -> onFooterCenterWhatsappClicked());
            if (home_page_navigation != null) {
                imageVIewShareWhatsapp.bringToFront();
            }
            hideShareCenterSlotChrome();
            scheduleRepositionCenterFabForVisibleTabs(0L);
        } catch (Exception e) {
            showLog("applyFooterWhatsapp: " + e.getMessage());
        }
    }

    private void hideFooterWhatsapp() {
        if (imageVIewShareWhatsapp == null) {
            return;
        }
        try {
            imageVIewShareWhatsapp.setOnClickListener(null);
            imageVIewShareWhatsapp.setClickable(false);
            imageVIewShareWhatsapp.clearAnimation();
            imageVIewShareWhatsapp.animate().cancel();
            imageVIewShareWhatsapp.setAlpha(1f);
            imageVIewShareWhatsapp.setScaleX(1f);
            imageVIewShareWhatsapp.setScaleY(1f);
            imageVIewShareWhatsapp.setVisibility(View.GONE);
        } catch (Exception ignored) {
        }
    }

    private boolean isCalendarMode() {
        return calendarModeActive;
    }

    private void hideHomeCalendarMode() {
        calendarModeActive = false;
        calendarFromDailyUpdates = false;
        try {
            if (calendarController != null) {
                calendarController.setOpenedFromDailyUpdates(false);
            }
        } catch (Exception ignored) {
        }
        try {
            if (homeCalendarHost != null) {
                homeCalendarHost.setVisibility(View.GONE);
            }
        } catch (Exception ignored) {
        }
    }

    private void keepCalendarCovered() {
        if (!isCalendarMode() || homeCalendarHost == null
                || isFinishing() || isDestroyed()) {
            return;
        }
        try {
            if (layout_with_data != null) {
                layout_with_data.setVisibility(View.GONE);
            }
            if (mFlipView != null) {
                mFlipView.setVisibility(View.GONE);
            }
            homeCalendarHost.setVisibility(View.VISIBLE);
            homeCalendarHost.bringToFront();
            hideFooterCenterShareOverlays();
        } catch (Exception ignored) {
        }
    }

    private void ensureCalendarController() {
        if (homeCalendarHost == null || isFinishing() || isDestroyed()) {
            return;
        }
        if (calendarController != null) {
            return;
        }
        try {
            calendarController = TeluguCalendarController.attachEmbedded(this, homeCalendarHost);
        } catch (Exception e) {
            e.printStackTrace();
            calendarController = null;
        }
    }

    private void performCalendarOpen(boolean openRaasi, boolean fromDailyUpdates) {
        showLog("performCalendarOpen raasi=" + openRaasi + " fromDu=" + fromDailyUpdates);
        if (!isDeviceOnline() || isFinishing() || isDestroyed()) {
            return;
        }
        stopFlipFeedMediaForAuxiliaryOpen();
        calendarFromDailyUpdates = fromDailyUpdates;
        calendarModeActive = true;
        try {
            hideHomeDailyUpdatesMode();
        } catch (Exception ignored) {
        }
        try {
            if (mFlipView != null) {
                mFlipView.setVisibility(View.GONE);
            }
            if (layout_with_data != null) {
                layout_with_data.setVisibility(View.GONE);
            }
            if (comment_page != null) {
                comment_page.setVisibility(View.GONE);
            }
            if (txtNoData != null) {
                txtNoData.setVisibility(View.GONE);
            }
        } catch (Exception ignored) {
        }
        try {
            if (homeCalendarHost != null) {
                homeCalendarHost.setVisibility(View.VISIBLE);
                homeCalendarHost.bringToFront();
                homeCalendarHost.post(() -> {
                    if (isFinishing() || isDestroyed() || !isCalendarMode()) {
                        return;
                    }
                    ensureCalendarController();
                    if (calendarController != null) {
                        try {
                            calendarController.setOpenedFromDailyUpdates(fromDailyUpdates);
                            if (openRaasi) {
                                calendarController.selectRaasiPage(false);
                            } else {
                                calendarController.selectPanchangamPage(false);
                            }
                            calendarController.onHostResume();
                        } catch (Exception ignored) {
                        }
                    }
                });
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        keepCalendarCovered();
    }

    /**
     * Paint last Flash page-0 from OpenPath disk ({@link OpenPathCache#FEED_MODE_VIDEO}).
     * @return true when at least one card was bound
     */
    private boolean paintCachedFlashFeed() {
        try {
            EncreptionRequest cached =
                    OpenPathCache.loadFeed(this, 0, OpenPathCache.FEED_MODE_VIDEO);
            if (cached == null) {
                cached =
                        OpenPathCache.loadFeedForOffline(
                                this, 0, OpenPathCache.FEED_MODE_VIDEO);
            }
            if (cached == null || TextUtils.isEmpty(cached.getData())) {
                return false;
            }
            convertListOfArticles(Response.success(cached), 0);
            if (list == null || list.isEmpty()) {
                return false;
            }
            hideHomeFeedLoadingReveal(true);
            if (txtNoData != null) {
                txtNoData.setVisibility(View.GONE);
            }
            if (mFlipView != null) {
                mFlipView.setVisibility(View.VISIBLE);
            }
            if (layout_with_data != null) {
                layout_with_data.setVisibility(View.VISIBLE);
            }
            showLog("Flash: painted cached push feed size=" + list.size());
            return true;
        } catch (Exception e) {
            Logone.w(e, "paintCachedFlashFeed");
            return false;
        }
    }

    private void showFlashEmptyState() {
        try {
            if (list == null) {
                list = new ArrayList<>();
            } else {
                list.clear();
            }
            requestSize = 0;
            hideHomeFeedLoadingReveal(true);
            if (adapter != null) {
                adapter.setData(list);
            }
            if (mFlipView != null) {
                mFlipView.setVisibility(View.GONE);
            }
            if (layout_with_data != null) {
                layout_with_data.setVisibility(View.VISIBLE);
            }
            if (txtNoData != null) {
                txtNoData.setVisibility(View.VISIBLE);
            }
            if (nodatascreen != null) {
                nodatascreen.setText(getString(R.string.breaking_news_empty));
            }
        } catch (Exception ignored) {
        }
    }

    /** Thin Flash News: push_posts page-0 without fat video-tab settle. */
    private void performFlashNewsOpen() {
        if (isFinishing() || isDestroyed()) {
            return;
        }
        if (!isDeviceOnline()) {
            hideHomeDailyUpdatesMode();
            flashNewsModeActive = true;
            category_id = 0;
            resetFeedCursorsForSoftOpen();
            hideHomeFeedLoadingReveal(true);
            if (!paintCachedFlashFeed()) {
                showFlashEmptyState();
            }
            return;
        }
        try {
            hideHomeDailyUpdatesMode();
            hideHomeCalendarMode();
        } catch (Exception ignored) {
        }
        hideLocalFeedChromeThin();
        localFeedFromDailyUpdates = false;
        flashNewsModeActive = true;
        setFeedModeFlags(false, false);
        category_id = 0;
        clearMainPublicEdgePage0Satisfied();
        R2FlashFeedHelper.cancelInflightFetches();
        R2PushOpenHelper.cancelInflightFetches();
        R2PostHelper.cancelInflightFetches();
        try {
            selectFooterTabWithoutMotion(R.id.navigation_home);
        } catch (Exception ignored) {
        }
        try {
            if (mFlipView != null) {
                mFlipView.setVisibility(View.VISIBLE);
            }
            if (comment_page != null) {
                comment_page.setVisibility(View.GONE);
            }
        } catch (Exception ignored) {
        }
        resetFeedCursorsForSoftOpen();
        skip = 0;
        last_post_id = 0;
        actual_skip = 0;
        boolean warmed = paintCachedFlashFeed();
        if (!warmed) {
            showHomeFeedLoadingReveal();
            if (layout_with_data != null) {
                layout_with_data.setVisibility(View.GONE);
            }
        } else {
            skip = 0;
            last_post_id = 0;
            actual_skip = 0;
        }
        inlist(0);
    }

    private void performLocalFeedOpenFromDailyUpdates() {
        if (isFinishing() || isDestroyed()) {
            return;
        }
        hideHomeDailyUpdatesMode();
        hideHomeCalendarMode();
        try {
            if (mFlipView != null) {
                mFlipView.setVisibility(View.VISIBLE);
            }
            showHomeFeedLoadingReveal();
            if (layout_with_data != null) {
                layout_with_data.setVisibility(View.GONE);
            }
            if (comment_page != null) {
                comment_page.setVisibility(View.GONE);
            }
        } catch (Exception ignored) {
        }
        beginLocalDistrictFeedOpen(true);
        category_id = -1;
        isFromLocalArticles = true;
        inlist(-1);
        try {
            showLocalFeedChromeThin();
        } catch (Exception ignored) {
        }
    }

    private void setupLocalFeedChromeThin() {
        View include = findViewById(R.id.include_local_feed_chrome);
        if (include != null) {
            localFeedChromeRoot = include.findViewById(R.id.local_feed_chrome_root);
            if (localFeedChromeRoot == null) {
                localFeedChromeRoot = include;
            }
        } else {
            localFeedChromeRoot = findViewById(R.id.local_feed_chrome_root);
        }
        if (localFeedChromeRoot == null) {
            return;
        }
        localFeedChromeRoot.setVisibility(View.GONE);
        localFeedContextLabel = localFeedChromeRoot.findViewById(R.id.local_feed_context_label);
        localFeedBackBtn = localFeedChromeRoot.findViewById(R.id.local_feed_back);
        if (localFeedBackBtn != null) {
            localFeedBackBtn.setOnClickListener(v -> {
                if (isFinishing() || isDestroyed()) {
                    return;
                }
                beginInstantNewsFooterReturn(true);
            });
        }
    }

    private void showLocalFeedChromeThin() {
        if (localFeedChromeRoot == null || isFinishing() || isDestroyed()) {
            return;
        }
        try {
            if (localFeedContextLabel != null) {
                String district = SharedPrefsData.getString(
                        this, Constants.Selected_Distric_Name1, Constants.PREF_NAME);
                if (district == null || district.trim().isEmpty()
                        || "null".equalsIgnoreCase(district)) {
                    district = "Local";
                }
                localFeedContextLabel.setText(district.trim());
            }
            localFeedChromeRoot.setVisibility(View.VISIBLE);
            localFeedChromeRoot.bringToFront();
        } catch (Exception ignored) {
        }
    }

    private void hideLocalFeedChromeThin() {
        if (localFeedChromeRoot == null) {
            return;
        }
        try {
            localFeedChromeRoot.setVisibility(View.GONE);
        } catch (Exception ignored) {
        }
    }

    private void ensurePlayInAppUpdateHelper() {
        if (playInAppUpdateHelper != null || isFinishing() || isDestroyed()) {
            return;
        }
        try {
            playInAppUpdateHelper = new PlayInAppUpdateHelper(this);
            playInAppUpdateHelper.setUpdateLauncher(playAppUpdateLauncher);
            playInAppUpdateHelper.setListener(new PlayInAppUpdateHelper.Listener() {
                @Override
                public void onFlexibleUpdateDownloaded() {
                    runOnUiThread(() -> {
                        if (isFinishing() || isDestroyed()) {
                            return;
                        }
                        try {
                            Toast.makeText(HomePage.this,
                                    R.string.update_message, Toast.LENGTH_SHORT).show();
                        } catch (Exception ignored) {
                        }
                    });
                }

                @Override
                public void onFlexibleUpdateProgress(int percent) {
                }

                @Override
                public void onFlexibleUpdateUnavailable(@Nullable Exception error) {
                    runOnUiThread(() -> {
                        if (isFinishing() || isDestroyed()) {
                            return;
                        }
                        PlayInAppUpdateHelper.openPlayStoreListing(HomePage.this);
                    });
                }
            });
        } catch (Exception e) {
            playInAppUpdateHelper = null;
        }
    }

    // --- HomePageSearchSession package bridge ---

    void searchResetCursorsForKeywordOpen() {
        positionx = 0;
        last_post_id = 0;
        skip = 0;
        actual_skip = 0;
        isApiRequested = false;
        category_id = 0;
        isFromLocalArticles = false;
        flashNewsModeActive = false;
        localFeedFromDailyUpdates = false;
    }

    void searchRewindCursorsAndRefetch() {
        last_post_id = 0;
        skip = 0;
        actual_skip = 0;
        isApiRequested = false;
        searchPrepareEmptyFlipForFetch();
        try {
            showHomeFeedLoadingReveal();
        } catch (Exception ignored) {
        }
        try {
            inlist(0);
        } catch (Exception e) {
            ShowNews_Data_Values(0, -1);
        }
    }

    void searchPrepareEmptyFlipForFetch() {
        try {
            if (list == null) {
                list = new ArrayList<>();
            } else {
                list.clear();
            }
            FeedEndHelper.stripAll(list);
            if (mFlipView != null) {
                mFlipView.resetSeatForNewFeed();
                mFlipView.setVisibility(View.VISIBLE);
            }
            if (adapter != null) {
                adapter.setDataImmediate(list);
            }
            showHomeFeedLoadingReveal();
            if (layout_with_data != null) {
                layout_with_data.setVisibility(View.GONE);
            }
        } catch (Exception ignored) {
            list = new ArrayList<>();
        }
    }

    @Nullable
    ArrayList<ModelClass.Datum> searchFeedList() {
        return list;
    }

    void searchReplaceFeedList(ArrayList<ModelClass.Datum> next) {
        list = next;
    }

    @Nullable
    FlipView searchFlipView() {
        return mFlipView;
    }

    @Nullable
    FlipperAdapter searchFlipAdapter() {
        return adapter;
    }

    void searchParkCursorsFiniteDeck() {
        skip = Integer.MAX_VALUE / 4;
        actual_skip = skip;
        isApiRequested = false;
        if (list != null) {
            requestSize = list.size();
        }
    }

    void searchNotifyFlipImmediate(ArrayList<ModelClass.Datum> rows) {
        if (adapter != null) {
            adapter.setDataImmediate(rows);
        }
        positionx = 0;
    }

    void searchShowFeedChrome() {
        try {
            hideHomeFeedLoadingReveal(true);
            if (layout_with_data != null) {
                layout_with_data.setVisibility(View.VISIBLE);
            }
            if (mFlipView != null) {
                mFlipView.setVisibility(View.VISIBLE);
            }
        } catch (Exception ignored) {
        }
    }

    void searchReloadMainNews() {
        last_post_id = 0;
        skip = 0;
        actual_skip = 0;
        list = new ArrayList<>();
        inlist(0);
    }

    void searchReturnToMainNews() {
        beginInstantNewsFooterReturn(true);
    }

}

