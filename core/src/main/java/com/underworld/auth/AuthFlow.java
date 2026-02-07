package com.underworld.auth;

import com.underworld.services.ApiClient;
import com.underworld.services.Session; // ✅ PATCH: Session global do client
import com.underworld.data.Usuario;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class AuthFlow {

    private static class SecureSession {
        private String accessToken;
        private String refreshToken;
        private long expiresAt = 0L;
        private Integer userId = null;

        synchronized void setTokens(String accessToken, String refreshToken, long expiresInSeconds) {
            this.accessToken = accessToken;
            this.refreshToken = refreshToken;
            this.expiresAt = System.currentTimeMillis() + (expiresInSeconds * 1000L);
        }

        synchronized void clear() {
            this.accessToken = null;
            this.refreshToken = null;
            this.expiresAt = 0L;
            this.userId = null;
        }

        synchronized boolean isAccessTokenValid() {
            return accessToken != null && System.currentTimeMillis() < expiresAt;
        }

        synchronized String getAccessToken() { return accessToken; }
        synchronized String getRefreshToken() { return refreshToken; }
        synchronized void setUserId(Integer id) { this.userId = id; }
        synchronized Integer getUserId() { return this.userId; }
    }

    private static final SecureSession session = new SecureSession();

    public static Map<String, Object> login(String username, String password) {
        try {
            if (username == null || username.isBlank() || password == null || password.isBlank()) {
                Map<String, Object> err = new HashMap<>();
                err.put("success", false);
                err.put("message", "username e password são obrigatórios.");
                return err;
            }

            Map<String, Object> body = new HashMap<>();
            body.put("username", username.trim());
            body.put("password", password.trim());

            ensureSecureTransport();

            Map<String, Object> resp = safeApiPost("auth/login", body);

            if (resp == null) {
                Map<String, Object> err = new HashMap<>();
                err.put("success", false);
                err.put("message", "Resposta nula do servidor.");
                return err;
            }

            boolean success = Boolean.TRUE.equals(resp.get("success"));
            if (!success) {
                System.out.println("[AuthFlow] login falhou: " + String.valueOf(resp.get("message")));
                return resp;
            }

            // ============================
            // 🔥 AJUSTE PRINCIPAL AQUI 🔥
            // ============================

            // 1) tenta pegar token direto do ROOT (formato atual do backend)
            String accessToken = safeGetString(resp, "token", "accessToken", "access_token");

            @SuppressWarnings("unchecked")
            Map<String, Object> data = (Map<String, Object>) resp.get("data");

            // 2) fallback: tenta dentro do data (compatibilidade futura)
            if (accessToken == null && data != null) {
                accessToken = safeGetString(data, "token", "accessToken", "access_token");
            }

            String refreshToken = null;
            Number expiresNum = null;

            if (data != null) {
                refreshToken = safeGetString(data, "refreshToken", "refresh_token");
                expiresNum = safeGetNumber(data, "expiresIn", "expires_in", "ttl");
            }

            long expiresIn = (expiresNum != null) ? expiresNum.longValue() : 3600L;

            Integer userId = null;
            if (data != null) {
                if (data.get("userId") != null) {
                    try { userId = ((Number) data.get("userId")).intValue(); } catch (Exception ignored) {}
                } else if (data.get("id") != null) {
                    try { userId = ((Number) data.get("id")).intValue(); } catch (Exception ignored) {}
                }
            }

            if (accessToken != null) {
                // ✅ Sessão interna do AuthFlow
                session.setTokens(accessToken, refreshToken, expiresIn);
                if (userId != null) session.setUserId(userId);

                // ✅ PATCH: Sessão global do client (usada por MapScreen / API / WS)
                Session.setToken(accessToken);
                if (userId != null) Session.setUserId(userId);

                System.out.println("[AuthFlow] login bem-sucedido. Token JWT armazenado em sessão (redacted).");
            } else {
                System.out.println("[AuthFlow] login bem-sucedido, mas token não encontrado na resposta.");
            }

            return resp;

        } catch (Exception e) {
            System.err.println("[ERRO] Login falhou: " + e.getMessage());
            e.printStackTrace();
            Map<String, Object> err = new HashMap<>();
            err.put("success", false);
            err.put("message", "Erro interno no cliente ao tentar autenticar: " + e.getMessage());
            return err;
        }
    }

    public static Map<String, Object> criarConta(String username, String password, String email, String chaveAcesso) {
        try {
            if (username == null || username.isBlank() || password == null || password.isBlank()) {
                Map<String, Object> err = new HashMap<>();
                err.put("success", false);
                err.put("message", "username e password são obrigatórios.");
                return err;
            }

            Map<String, Object> body = new HashMap<>();
            body.put("username", username.trim());
            body.put("email", email != null && !email.isBlank() ? email.trim() : null);
            body.put("password", password.trim());
            body.put("chave_acesso", chaveAcesso != null ? chaveAcesso.trim() : null);
            body.put("idempotency_key", UUID.randomUUID().toString());

            ensureSecureTransport();

            return safeApiPost("register", body);

        } catch (Exception e) {
            Map<String, Object> err = new HashMap<>();
            err.put("success", false);
            err.put("message", "Erro interno ao contatar servidor: " + e.getMessage());
            return err;
        }
    }

    public static boolean criarConta(String username, String password, String email) {
        Map<String, Object> resp = criarConta(username, password, email, null);
        return resp != null && Boolean.TRUE.equals(resp.get("success"));
    }

    public static void logoutLocal() {
        // ✅ limpa AuthFlow + Session global
        session.clear();
        Session.clear();
        System.out.println("[AuthFlow] sessão local limpa.");
    }

    public static String getAccessToken() { return session.getAccessToken(); }
    public static String getRefreshToken() { return session.getRefreshToken(); }
    public static Integer getUserIdFromSession() { return session.getUserId(); }
    public static boolean isSessionActive() { return session.isAccessTokenValid(); }

    private static Map<String, Object> safeApiPost(String path, Map<String, Object> body) {
        try {
            return ApiClient.post(path, body);
        } catch (Exception e) {
            Map<String, Object> err = new HashMap<>();
            err.put("success", false);
            err.put("message", "Erro ao contatar API: " + e.getMessage());
            return err;
        }
    }

    private static void ensureSecureTransport() {
        try {
            String base = null;
            try {
                base = Class.forName("com.underworld.Main").getField("API_URL").get(null).toString();
            } catch (Throwable ignored) {}

            if (base != null && base.toLowerCase().startsWith("http://")) {
                System.err.println("[AuthFlow][SECURITY] API_URL está usando HTTP; recomendo migrar para HTTPS.");
            }
        } catch (Throwable ignored) {}
    }

    private static String safeGetString(Map<String, Object> m, String... keys) {
        if (m == null) return null;
        for (String k : keys) {
            Object v = m.get(k);
            if (v != null) return String.valueOf(v);
        }
        return null;
    }

    private static Number safeGetNumber(Map<String, Object> m, String... keys) {
        if (m == null) return null;
        for (String k : keys) {
            Object v = m.get(k);
            if (v instanceof Number) return (Number) v;
            try { if (v != null) return Long.parseLong(String.valueOf(v)); } catch (Exception ignored) {}
        }
        return null;
    }
}
