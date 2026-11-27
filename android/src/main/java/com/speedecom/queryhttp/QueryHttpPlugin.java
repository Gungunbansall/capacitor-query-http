package com.speedecom.queryhttp;

import com.getcapacitor.JSObject;
import com.getcapacitor.Plugin;
import com.getcapacitor.PluginCall;
import com.getcapacitor.PluginMethod;
import com.getcapacitor.annotation.CapacitorPlugin;
import java.io.IOException;
import java.util.Iterator;
import java.util.Locale;
import java.util.concurrent.TimeUnit;
import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;
import okhttp3.ResponseBody;

// Sends requests with any HTTP method (e.g. QUERY); CapacitorHttp's native client only allows the standard ones.
@CapacitorPlugin(name = "QueryHttp")
public class QueryHttpPlugin extends Plugin {

    private final OkHttpClient client = new OkHttpClient();

    @PluginMethod
    public void request(PluginCall call) {
        String url = call.getString("url");
        if (url == null || url.isEmpty()) {
            call.reject("url is required");
            return;
        }
        String method = call.getString("method", "GET").toUpperCase(Locale.ROOT);
        String data = call.getString("data");
        JSObject headers = call.getObject("headers", new JSObject());
        int timeout = call.getInt("timeout", 0);

        Request.Builder builder = new Request.Builder().url(url);
        String contentType = "application/json; charset=utf-8";
        Iterator<String> keys = headers.keys();
        while (keys.hasNext()) {
            String key = keys.next();
            String value = headers.optString(key, null);
            if (value == null) continue;
            if (key.equalsIgnoreCase("Content-Type")) contentType = value;
            builder.header(key, value);
        }

        // GET/HEAD can't carry a body; POST/PUT/PATCH must have one.
        RequestBody body = null;
        boolean noBody = method.equals("GET") || method.equals("HEAD");
        if (data != null && !noBody) {
            body = RequestBody.create(data, MediaType.parse(contentType));
        } else if (method.equals("POST") || method.equals("PUT") || method.equals("PATCH")) {
            body = RequestBody.create("", MediaType.parse(contentType));
        }
        builder.method(method, body);

        OkHttpClient httpClient = timeout > 0
            ? client.newBuilder().callTimeout(timeout, TimeUnit.MILLISECONDS).build()
            : client;

        httpClient.newCall(builder.build()).enqueue(new Callback() {
            @Override
            public void onFailure(Call c, IOException e) {
                call.reject(e.getMessage() != null ? e.getMessage() : "Network error", "NETWORK_ERROR", e);
            }

            @Override
            public void onResponse(Call c, Response response) {
                try (ResponseBody responseBody = response.body()) {
                    JSObject responseHeaders = new JSObject();
                    for (String name : response.headers().names()) {
                        responseHeaders.put(name.toLowerCase(Locale.ROOT), response.header(name));
                    }
                    JSObject result = new JSObject();
                    result.put("status", response.code());
                    result.put("headers", responseHeaders);
                    result.put("data", responseBody != null ? responseBody.string() : "");
                    call.resolve(result);
                } catch (IOException e) {
                    call.reject(e.getMessage() != null ? e.getMessage() : "Network error", "NETWORK_ERROR", e);
                }
            }
        });
    }
}
