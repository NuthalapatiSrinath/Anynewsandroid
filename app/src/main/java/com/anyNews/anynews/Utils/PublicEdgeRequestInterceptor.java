package com.anyNews.anynews.Utils;

import androidx.annotation.NonNull;

import java.io.IOException;
import java.util.Locale;

import okhttp3.Interceptor;
import okhttp3.Request;
import okhttp3.Response;

/**
 * Anonymous public GETs must not carry personalized headers — they bust Cloudflare cache keys.
 */
public final class PublicEdgeRequestInterceptor implements Interceptor {

  @NonNull
  @Override
  public Response intercept(@NonNull Chain chain) throws IOException {
    Request request = chain.request();
    if (!"GET".equalsIgnoreCase(request.method())) {
      return chain.proceed(request);
    }
    String path = request.url().encodedPath().toLowerCase(Locale.US);
    if (!path.contains("/public/")) {
      return chain.proceed(request);
    }
    Request.Builder b = request.newBuilder();
    // Personalized / cache-busting request headers change CF cache keys or force origin revalidation.
    b.removeHeader("Cookie");
    b.removeHeader("Authorization");
    b.removeHeader("Platform");
    b.removeHeader("Cache-Control");
    b.removeHeader("Pragma");
    b.removeHeader("If-None-Match");
    b.removeHeader("If-Modified-Since");
    return chain.proceed(b.build());
  }
}