package com.sanskritisathi.app;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;

import androidx.annotation.NonNull;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

import org.json.JSONObject;

import java.io.IOException;
import java.util.Locale;
import java.util.concurrent.TimeUnit;

/**
 * Shared Supabase PostgREST client for all app sections.
 *
 * Uses only the public publishable key in the Android client and, when
 * available, the signed-in user's access token. Database RLS remains the
 * authorization boundary. Never place a Supabase secret/service-role key here.
 */
public final class SupabaseApiClient {

    private static final MediaType JSON =
            MediaType.get("application/json; charset=utf-8");

    private static final OkHttpClient HTTP = new OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(25, TimeUnit.SECONDS)
            .writeTimeout(25, TimeUnit.SECONDS)
            .build();

    private static final Handler MAIN =
            new Handler(Looper.getMainLooper());

    private SupabaseApiClient() {
    }

    public interface ApiCallback {
        void onResponse(int statusCode, String responseBody);
        void onFailure(String message);
    }

    /**
     * Executes a request against /rest/v1/.
     *
     * Examples:
     *   request("GET", "profiles?select=*", null, callback)
     *   request("POST", "posts", jsonBody, callback)
     *   request("PATCH", "profiles?id=eq.<uuid>", jsonBody, callback)
     *
     * Pass only a relative PostgREST path; do not pass a full URL.
     */
    public static Call request(
            @NonNull Context context,
            @NonNull String method,
            @NonNull String path,
            JSONObject body,
            @NonNull ApiCallback callback
    ) {
        String normalizedMethod = method.trim().toUpperCase(Locale.US);
        if (!("GET".equals(normalizedMethod)
                || "POST".equals(normalizedMethod)
                || "PATCH".equals(normalizedMethod)
                || "PUT".equals(normalizedMethod)
                || "DELETE".equals(normalizedMethod))) {
            deliverFailure(callback, "Unsupported HTTP method.");
            return null;
        }

        String relativePath = path.trim();
        while (relativePath.startsWith("/")) {
            relativePath = relativePath.substring(1);
        }

        if (relativePath.isEmpty()
                || relativePath.contains("://")
                || relativePath.contains("..")
                || relativePath.indexOf('\\') >= 0
                || relativePath.indexOf('\n') >= 0
                || relativePath.indexOf('\r') >= 0) {
            deliverFailure(callback, "Invalid Supabase API path.");
            return null;
        }

        if (("POST".equals(normalizedMethod)
                || "PATCH".equals(normalizedMethod)
                || "PUT".equals(normalizedMethod))
                && body == null) {
            deliverFailure(callback, "A JSON body is required for this request.");
            return null;
        }

        String url = SupabaseConfig.PROJECT_URL
                + "/rest/v1/" + relativePath;

        RequestBody requestBody = body == null
                ? null
                : RequestBody.create(body.toString(), JSON);

        Request.Builder builder = new Request.Builder()
                .url(url)
                .header("apikey", SupabaseConfig.PUBLISHABLE_KEY)
                .header("Accept", "application/json");

        String accessToken = SupabaseAuthManager.getAccessToken(context.getApplicationContext());
        if (accessToken != null && !accessToken.trim().isEmpty()) {
            builder.header("Authorization", "Bearer " + accessToken);
        }

        if (requestBody != null) {
            builder.header("Content-Type", "application/json");
        }

        if ("POST".equals(normalizedMethod)
                || "PATCH".equals(normalizedMethod)
                || "PUT".equals(normalizedMethod)) {
            builder.header("Prefer", "return=representation");
        }

        builder.method(normalizedMethod, requestBody);
        Call call = HTTP.newCall(builder.build());

        call.enqueue(new Callback() {
            @Override
            public void onFailure(@NonNull Call call, @NonNull IOException e) {
                deliverFailure(callback, e.getMessage() == null
                        ? "Network request failed." : e.getMessage());
            }

            @Override
            public void onResponse(@NonNull Call call, @NonNull Response response) {
                try (Response closeable = response) {
                    String responseText = closeable.body() == null
                            ? "" : closeable.body().string();
                    int status = closeable.code();
                    MAIN.post(() -> callback.onResponse(status, responseText));
                } catch (IOException e) {
                    deliverFailure(callback, e.getMessage() == null
                            ? "Could not read server response." : e.getMessage());
                }
            }
        });

        return call;
    }

    private static void deliverFailure(ApiCallback callback, String message) {
        MAIN.post(() -> callback.onFailure(message));
    }
}
