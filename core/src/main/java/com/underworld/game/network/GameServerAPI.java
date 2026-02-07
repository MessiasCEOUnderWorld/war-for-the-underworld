package com.underworld.game.network;

import com.badlogic.gdx.Gdx;
import org.json.JSONObject;

import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

public class GameServerAPI {

    private final String baseUrl;
    private final String sessionToken; // Token JWT ou sessionId

    public GameServerAPI(String baseUrl, String sessionToken) {
        this.baseUrl = baseUrl;
        this.sessionToken = sessionToken;
    }

    /**
     * Envia intenção de movimento para o servidor.
     */
    public JSONObject moverJogador(int jogadorId, float x, float y) {
        JSONObject payload = new JSONObject();
        payload.put("jogadorId", jogadorId);
        payload.put("pos_x", x);
        payload.put("pos_y", y);

        return post("/personagem/mover", payload);
    }

    /**
     * Envia intenção de usar ou atualizar um atributo.
     */
    public JSONObject usarSkillOuAtributo(int jogadorId, String acao, String alvo, int valor) {
        JSONObject payload = new JSONObject();
        payload.put("jogadorId", jogadorId);
        payload.put("acao", acao); // ex: "usarSkill" ou "atualizarAtributo"
        payload.put("alvo", alvo); // ex: "HP", "MP", "Forca"
        payload.put("valor", valor);

        return post("/personagem/acao", payload);
    }

    /**
     * Método genérico de POST seguro.
     */
    private JSONObject post(String endpoint, JSONObject payload) {
        try {
            URL url = new URL(baseUrl + endpoint);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("POST");
            conn.setDoOutput(true);
            conn.setConnectTimeout(5000); // 5s timeout
            conn.setReadTimeout(5000);
            conn.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
            conn.setRequestProperty("Authorization", "Bearer " + sessionToken);

            try (OutputStream os = conn.getOutputStream()) {
                os.write(payload.toString().getBytes(StandardCharsets.UTF_8));
            }

            int responseCode = conn.getResponseCode();
            InputStream is = (responseCode >= 200 && responseCode < 300)
                    ? conn.getInputStream()
                    : conn.getErrorStream();

            String responseText = new String(is.readAllBytes(), StandardCharsets.UTF_8);
            Gdx.app.log("GameServerAPI", "[" + endpoint + "] Código: " + responseCode + " Resposta: " + responseText);

            return new JSONObject(responseText);

        } catch (Exception e) {
            Gdx.app.error("GameServerAPI", "Erro em POST para " + endpoint, e);
            return new JSONObject().put("erro", e.getMessage());
        }
    }
}
