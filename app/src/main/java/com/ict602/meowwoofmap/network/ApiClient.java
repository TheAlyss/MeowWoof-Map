package com.ict602.meowwoofmap.network;

import android.content.Context;

import androidx.annotation.NonNull;

import com.android.volley.AuthFailureError;
import com.android.volley.DefaultRetryPolicy;
import com.android.volley.NetworkError;
import com.android.volley.NoConnectionError;
import com.android.volley.ParseError;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.TimeoutError;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.ict602.meowwoofmap.BuildConfig;
import com.ict602.meowwoofmap.R;
import com.ict602.meowwoofmap.model.AnimalReport;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

/**
 * Singleton Volley HTTP client communicating with the MeowWoof Map PHP JSON API.
 */
public class ApiClient {

    public interface ReportsCallback {
        void onSuccess(List<AnimalReport> reports);

        void onError(String errorMessage);
    }

    public interface SubmitCallback {
        void onSuccess(AnimalReport createdReport, String message);

        void onError(String errorMessage);
    }

    private static volatile ApiClient instance;
    private final Context appContext;
    private final RequestQueue requestQueue;

    private ApiClient(@NonNull Context context) {
        this.appContext = context.getApplicationContext();
        this.requestQueue = Volley.newRequestQueue(this.appContext);
    }

    public static ApiClient getInstance(@NonNull Context context) {
        if (instance == null) {
            synchronized (ApiClient.class) {
                if (instance == null) {
                    instance = new ApiClient(context);
                }
            }
        }
        return instance;
    }

    private String getReportsEndpoint() {
        String baseUrl = BuildConfig.API_BASE_URL != null ? BuildConfig.API_BASE_URL.trim() : "";
        if (!baseUrl.endsWith("/")) {
            baseUrl = baseUrl + "/";
        }
        return baseUrl + "api/reports.php";
    }

    public void fetchReports(@NonNull ReportsCallback callback) {
        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.GET,
                getReportsEndpoint(),
                null,
                response -> {
                    try {
                        String status = response.optString("status", "");
                        if (!"success".equalsIgnoreCase(status)) {
                            callback.onError(response.optString(
                                    "message",
                                    appContext.getString(R.string.error_network_parse)
                            ));
                            return;
                        }

                        JSONArray array = response.optJSONArray("reports");
                        List<AnimalReport> reports = new ArrayList<>();
                        if (array != null) {
                            for (int i = 0; i < array.length(); i++) {
                                JSONObject item = array.optJSONObject(i);
                                if (item != null) {
                                    reports.add(AnimalReport.fromJson(item));
                                }
                            }
                        }
                        callback.onSuccess(reports);
                    } catch (JSONException e) {
                        callback.onError(appContext.getString(R.string.error_network_parse));
                    }
                },
                error -> callback.onError(formatVolleyError(error))
        ) {
            @Override
            public Map<String, String> getHeaders() throws AuthFailureError {
                return withCloseConnectionHeader(super.getHeaders());
            }
        };

        request.setShouldCache(false);
        request.setRetryPolicy(new DefaultRetryPolicy(10000, 1, 1.0f));
        requestQueue.add(request);
    }

    public void submitReport(@NonNull JSONObject payload, @NonNull SubmitCallback callback) {
        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.POST,
                getReportsEndpoint(),
                payload,
                response -> {
                    String status = response.optString("status", "");
                    if (!"success".equalsIgnoreCase(status)) {
                        callback.onError(response.optString(
                                "message",
                                appContext.getString(R.string.error_network_parse)
                        ));
                        return;
                    }

                    AnimalReport created = null;
                    JSONObject reportJson = response.optJSONObject("report");
                    if (reportJson != null) {
                        try {
                            created = AnimalReport.fromJson(reportJson);
                        } catch (JSONException ignored) {
                            // Caller can still refresh the full list if created is null.
                        }
                    }
                    String message = response.optString("message", "Report submitted successfully.");
                    callback.onSuccess(created, message);
                },
                error -> callback.onError(formatVolleyError(error))
        ) {
            @Override
            public Map<String, String> getHeaders() throws AuthFailureError {
                return withCloseConnectionHeader(super.getHeaders());
            }
        };

        request.setShouldCache(false);
        request.setRetryPolicy(new DefaultRetryPolicy(12000, 0, 1.0f));
        requestQueue.add(request);
    }

    private Map<String, String> withCloseConnectionHeader(@NonNull Map<String, String> baseHeaders) {
        Map<String, String> headers = new HashMap<>(baseHeaders);
        headers.put("Connection", "close");
        return headers;
    }

    private String formatVolleyError(@NonNull VolleyError error) {
        if (error instanceof TimeoutError) {
            return appContext.getString(R.string.error_network_timeout);
        }
        if (error instanceof NoConnectionError || error instanceof NetworkError) {
            return appContext.getString(R.string.error_network_no_connection);
        }
        if (error instanceof ParseError) {
            return appContext.getString(R.string.error_network_parse);
        }
        if (error.networkResponse != null) {
            if (error.networkResponse.data != null && error.networkResponse.data.length > 0) {
                String body = new String(error.networkResponse.data, StandardCharsets.UTF_8);
                try {
                    JSONObject errJson = new JSONObject(body);
                    JSONObject fieldErrors = errJson.optJSONObject("errors");
                    if (fieldErrors != null) {
                        Iterator<String> keys = fieldErrors.keys();
                        if (keys.hasNext()) {
                            return fieldErrors.optString(keys.next(), errJson.optString("message"));
                        }
                    }
                    String msg = errJson.optString("message", "");
                    if (!msg.isEmpty()) {
                        return msg;
                    }
                } catch (JSONException ignored) {
                    // Fall back to HTTP status error string below.
                }
            }
            return appContext.getString(R.string.error_network_server, error.networkResponse.statusCode);
        }
        return appContext.getString(R.string.error_network_no_connection);
    }
}
