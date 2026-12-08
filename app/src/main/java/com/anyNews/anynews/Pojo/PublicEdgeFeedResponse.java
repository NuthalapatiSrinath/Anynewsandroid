package com.anyNews.anynews.Pojo;

import com.google.gson.JsonArray;
import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

/**
 * Plain JSON from {@code GET /app/v3/public/feed} (Cloudflare edge).
 * Engagement counts are snapshots at cache time — not live.
 */
public class PublicEdgeFeedResponse {

    @SerializedName("success")
    @Expose
    private Boolean success;

    @SerializedName("data")
    @Expose
    private JsonArray data;

    @SerializedName("data_count")
    @Expose
    private Integer data_count;

    @SerializedName("skip")
    @Expose
    private Integer skip;

    @SerializedName("actual_skip")
    @Expose
    private Integer actual_skip;

    @SerializedName("last_post_id")
    @Expose
    private Long last_post_id;

    @SerializedName("language_id")
    @Expose
    private Integer language_id;

    @SerializedName("state_id")
    @Expose
    private Integer state_id;

    @SerializedName("dist_id")
    @Expose
    private Integer dist_id;

    @SerializedName("edge")
    @Expose
    private Boolean edge;

    @SerializedName("eng")
    @Expose
    private String eng;

    /** Optional origin hint from Node (when present on CF MISS). */
    @SerializedName("serving")
    @Expose
    private String serving;

    @SerializedName("origin_redis")
    @Expose
    private Boolean origin_redis;

    @SerializedName("origin_mongo")
    @Expose
    private Boolean origin_mongo;

    @SerializedName("pinned_post_id")
    @Expose
    private Long pinned_post_id;

    @SerializedName("msg")
    @Expose
    private String msg;

    /** v4 main page/0 — typography revision hint (also under {@link #meta}). */
    @SerializedName("typography_revision")
    @Expose
    private Integer typography_revision;

    @SerializedName("meta")
    @Expose
    private FeedMeta meta;

    public static class FeedMeta {
        @SerializedName("typography_revision")
        @Expose
        private Integer typography_revision;

        public Integer getTypography_revision() {
            return typography_revision;
        }
    }

    public Boolean getSuccess() {
        return success;
    }

    public JsonArray getData() {
        return data;
    }

    public Integer getData_count() {
        return data_count;
    }

    public Integer getSkip() {
        return skip;
    }

    public Integer getActual_skip() {
        return actual_skip;
    }

    public Long getLast_post_id() {
        return last_post_id;
    }

    public Integer getLanguage_id() {
        return language_id;
    }

    public Integer getState_id() {
        return state_id;
    }

    public Integer getDist_id() {
        return dist_id;
    }

    public Boolean getEdge() {
        return edge;
    }

    public String getEng() {
        return eng;
    }

    public String getServing() {
        return serving;
    }

    public Boolean getOrigin_redis() {
        return origin_redis;
    }

    public Boolean getOrigin_mongo() {
        return origin_mongo;
    }

    public Long getPinned_post_id() {
        return pinned_post_id;
    }

    public String getMsg() {
        return msg;
    }

    public Integer getTypography_revision() {
        return typography_revision;
    }

    public FeedMeta getMeta() {
        return meta;
    }
}
