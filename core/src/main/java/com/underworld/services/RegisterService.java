package com.underworld.services;

import java.util.HashMap;
import java.util.Map;

public class RegisterService {

    public static Map<String, Object> register(String username, String password, String email, boolean acceptedTerms) {
        Map<String, Object> result = new HashMap<>();
        username = username.trim();
        password = password.trim();
        email = email.trim();

        if (username.isEmpty() || password.isEmpty() || email.isEmpty()) {
            result.put("success", false);
            result.put("message", "Usuário, senha e email são obrigatórios.");
            return result;
        }
        if (!acceptedTerms) {
            result.put("success", false);
            result.put("message", "Você deve aceitar os termos e responsabilidades.");
            return result;
        }
        if (!email.contains("@") || !email.contains(".")) {
            result.put("success", false);
            result.put("message", "Email inválido.");
            return result;
        }

        Map<String, Object> body = new HashMap<>();
        body.put("username", username);
        body.put("password", password);
        body.put("email", email);
        body.put("acceptedTerms", acceptedTerms);

        Map<String, Object> response = ApiClient.post("register", body);
        return response;
    }
}
