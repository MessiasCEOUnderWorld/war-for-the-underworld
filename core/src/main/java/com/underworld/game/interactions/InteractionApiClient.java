package com.underworld.game.interactions;

import com.badlogic.gdx.Gdx;
import com.underworld.services.ApiClient;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/**
 * InteractionApiClient
 *
 * Responsável por gerenciar todas interações do jogador
 * com o servidor de forma segura e assíncrona.
 */
public class InteractionApiClient {

    private static InteractionApiClient instance;
    private final ExecutorService executor;

    // Timeout padrão de requisição (em segundos)
    private final int TIMEOUT = 5;

    private InteractionApiClient() {
        executor = Executors.newFixedThreadPool(2);
    }

    public static InteractionApiClient getInstance() {
        if (instance == null) {
            synchronized (InteractionApiClient.class) {
                if (instance == null) {
                    instance = new InteractionApiClient();
                }
            }
        }
        return instance;
    }

    /**
     * Envia requisição de interação para o servidor
     * @param targetId ID do alvo
     */
    public void interact(String targetId, InteractionCallback callback) {
        executor.submit(() -> {
            try {
                Gdx.app.log("InteractionApiClient", "Tentando interagir com alvo: " + targetId);

                // Chamada HTTP/REST usando ApiClient singleton
                String url = "/interactions/" + targetId + "/interact";
                ApiClient api = ApiClient.getInstance();

                // POST simples que retorna boolean
                boolean success = api.postBoolean(url);

                if (success) {
                    Gdx.app.log("InteractionApiClient", "Interação bem sucedida: " + targetId);
                    if (callback != null) callback.onSuccess();
                } else {
                    Gdx.app.error("InteractionApiClient", "Falha ao interagir com: " + targetId);
                    if (callback != null) callback.onFail("Servidor retornou falha");
                }

            } catch (Exception e) {
                Gdx.app.error("InteractionApiClient", "Erro ao interagir com: " + targetId, e);
                if (callback != null) callback.onFail(e.getMessage());
            }
        });
    }

    /** Método simples sem callback */
    public void sendInteraction(String targetId) {
        executor.submit(() -> {
            try {
                Gdx.app.log("InteractionApiClient", "Enviando interação para: " + targetId);

                // Usa ApiClient singleton
                ApiClient api = ApiClient.getInstance();
                boolean success = api.postBoolean("/interactions/" + targetId + "/interact");

                if (success) {
                    Gdx.app.log("InteractionApiClient", "Interação enviada com sucesso: " + targetId);
                } else {
                    Gdx.app.error("InteractionApiClient", "Falha ao enviar interação: " + targetId);
                }

            } catch (Exception e) {
                Gdx.app.error("InteractionApiClient", "Erro ao enviar interação: " + targetId, e);
            }
        });
    }

    /** Encerrar executor */
    public void dispose() {
        try {
            executor.shutdown();
            executor.awaitTermination(2, TimeUnit.SECONDS);
        } catch (InterruptedException ignored) {}
    }

    /** Callback para retorno de interação */
    public interface InteractionCallback {
        void onSuccess();
        void onFail(String reason);
    }
}
