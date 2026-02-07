package com.underworld.services;

import com.google.gson.Gson;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

public class ApiClient {

    // RAIZ da API — NUNCA um endpoint específico
    private static final String BASE_URL = "http://192.168.0.104:3000/api/";
    private static final Gson gson = new Gson();
    private static final ApiClient instance = new ApiClient();

    private ApiClient() {}

    public static ApiClient getInstance() {
        return instance;
    }
	public boolean postBoolean(String endpoint) {
    Map<String, Object> resp = post(endpoint, null);
    return resp != null && Boolean.TRUE.equals(resp.get("success"));
	}

    /* =======================
       ASYNC
       ======================= */

    public static void get(String endpoint, ApiCallback callback) {
        asyncRequest("GET", endpoint, null, callback);
    }

    public static void post(String endpoint, Map<String, Object> body, ApiCallback callback) {
        asyncRequest("POST", endpoint, body, callback);
    }

    public static void delete(String endpoint, ApiCallback callback) {
        asyncRequest("DELETE", endpoint, null, callback);
    }

    /* =======================
       SYNC
       ======================= */

    public static Map<String, Object> get(String endpoint) {
        return sync("GET", endpoint, null);
    }

    public static Map<String, Object> post(String endpoint, Map<String, Object> body) {
        return sync("POST", endpoint, body);
    }

    public static Map<String, Object> delete(String endpoint) {
        return sync("DELETE", endpoint, null);
    }

    /* =======================
       CORE
       ======================= */

    private static void asyncRequest(String method, String endpoint, Map<String, Object> body, ApiCallback callback) {
        CompletableFuture.runAsync(() -> {
            try {
                Map<String, Object> resp = sync(method, endpoint, body);
                callback.onSuccess(resp);
            } catch (Exception e) {
                callback.onError(e);
            }
        });
    }

    @SuppressWarnings("unchecked")
    private static Map<String, Object> sync(String method, String endpoint, Map<String, Object> body) {
        try {
            URL url = new URL(BASE_URL + endpoint);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();

            conn.setRequestMethod(method);
            conn.setRequestProperty("Content-Type", "application/json");
            conn.setRequestProperty("Accept", "application/json");

            // JWT (se existir)
            String token = Session.getToken();
            if (token != null && !token.isEmpty()) {
                conn.setRequestProperty("Authorization", "Bearer " + token);
            }

            conn.setConnectTimeout(5000);
            conn.setReadTimeout(5000);

            if (body != null) {
                conn.setDoOutput(true);
                try (OutputStream os = conn.getOutputStream()) {
                    os.write(gson.toJson(body).getBytes(StandardCharsets.UTF_8));
                }
            }

            int status = conn.getResponseCode();

            BufferedReader reader = new BufferedReader(
                    new InputStreamReader(
                            status >= 400 ? conn.getErrorStream() : conn.getInputStream(),
                            StandardCharsets.UTF_8
                    )
            );

            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line);
            }

            String raw = sb.toString();

            // DEBUG CRÍTICO (pode remover depois)
            System.out.println("[API][" + method + " " + endpoint + "] STATUS " + status);
            System.out.println("[API RAW] " + raw);

            if (raw.isEmpty()) {
                throw new RuntimeException("Resposta vazia da API");
            }

            return gson.fromJson(raw, Map.class);

        } catch (Exception e) {
            throw new RuntimeException("API ERROR [" + method + " " + endpoint + "]", e);
        }
    }
}
