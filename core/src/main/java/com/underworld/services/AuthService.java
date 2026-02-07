package com.underworld.services;

import java.util.HashMap;
import java.util.Map;

public class AuthService {

    public static Map<String, Object> login(String username, String password) {
        Map<String, Object> result = new HashMap<>();
        username = username.trim();
        password = password.trim();

        if (username.isEmpty() || password.isEmpty()) {
            result.put("success", false);
            result.put("message", "Usuário e senha são obrigatórios.");
            return result;
        }

        Map<String, Object> body = new HashMap<>();
        body.put("username", username);
        body.put("password", password);

        Map<String, Object> response = ApiClient.post("login", body);

        if (!(boolean) response.get("success")) {
            return response;
        }

        Map<?, ?> data = (Map<?, ?>) response.get("data");
        if (data != null && data.containsKey("userId")) {
            result.put("success", true);
            result.put("user_id", data.get("userId"));
        } else {
            result.put("success", false);
            result.put("message", "Usuário ou senha inválidos.");
        }
        return result;
    }
}
