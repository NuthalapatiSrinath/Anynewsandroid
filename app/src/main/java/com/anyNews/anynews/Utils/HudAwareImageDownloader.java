package com.anyNews.anynews.Utils;

import android.content.Context;

import com.nostra13.universalimageloader.core.download.BaseImageDownloader;

import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.util.Locale;

/**
 * UIL network fetch with {@link EdgeDebugHud} lines for media.anynews.co.in (R2 /oci vs OCI /n).
 */
public final class HudAwareImageDownloader extends BaseImageDownloader {

    public HudAwareImageDownloader(Context context) {
        super(context);
    }

    @Override
    protected InputStream getStreamFromNetwork(String imageUri, Object extra) throws IOException {
        HttpURLConnection conn = createConnection(imageUri, extra);
        int code = conn.getResponseCode();
        if (EdgeDebugHud.isEnabled()) {
            EdgeDebugHud.notifyMediaHttp(imageUri, conn, false);
        }
        if (code != HttpURLConnection.HTTP_OK) {
            throw new IOException("HTTP " + code + " for " + imageUri);
        }
        return conn.getInputStream();
    }
}