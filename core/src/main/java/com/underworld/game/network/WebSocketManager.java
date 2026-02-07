package com.underworld.game.network;

import com.badlogic.gdx.Gdx;
import io.socket.client.IO;
import io.socket.client.Socket;
import org.json.JSONException;
import org.json.JSONObject;

import java.net.URISyntaxException;

/**
 * WebSocketManager blindado - cliente.
 * Autenticação via token, envio seguro e tratamento de erros robusto.
 */
public class WebSocketManager {
    private Socket socket;
    private final String serverUrl;
    private final String sessionToken; // Token JWT ou sessionId
    private MessageListener messageListener;

    public interface MessageListener {
        void onMessageReceived(String channel, String sender, String message);
        void onConnectionError(String error);
    }

    public WebSocketManager(String serverUrl, String sessionToken) {
        this.serverUrl = serverUrl;
        this.sessionToken = sessionToken;
        Gdx.app.log("WebSocketManager", "WebSocketManager criado com URL: " + serverUrl);
    }

    public void setMessageListener(MessageListener listener) {
        this.messageListener = listener;
    }

    public void connect() {
        try {
            Gdx.app.log("WebSocketManager", "Tentando conectar ao servidor: " + serverUrl);

            IO.Options options = new IO.Options();
            options.forceNew = true;
            options.reconnection = true;
            options.timeout = 5000;
            options.query = "token=" + sessionToken; // envia token para autenticação no servidor

            socket = IO.socket(serverUrl, options);

            // Conexão bem-sucedida
            socket.on(Socket.EVENT_CONNECT, args -> {
                Gdx.app.log("WebSocketManager", "Conectado ao servidor Socket.IO.");
            });

            // Desconexão
            socket.on(Socket.EVENT_DISCONNECT, args -> {
                Gdx.app.log("WebSocketManager", "Desconectado do servidor Socket.IO.");
            });

            // Recebe novas mensagens
            socket.on("newMessage", args -> {
                JSONObject data = (JSONObject) args[0];
                try {
                    String channel = data.getString("channel");
                    String sender = data.getString("sender");
                    String message = data.getString("message");

                    Gdx.app.log("WebSocketManager", "Mensagem recebida no canal " + channel + ": " + message);
                    if (messageListener != null) {
                        messageListener.onMessageReceived(channel, sender, message);
                    }
                } catch (JSONException e) {
                    Gdx.app.error("WebSocketManager", "Erro ao processar mensagem: " + e.getMessage());
                }
            });

            // Histórico de mensagens
            socket.on("messagesHistory", args -> {
                Gdx.app.log("WebSocketManager", "Histórico de mensagens recebido: " + args[0]);
            });

            // Erro de conexão
            socket.on(Socket.EVENT_CONNECT_ERROR, args -> {
                String error = args[0].toString();
                Gdx.app.error("WebSocketManager", "Erro na conexão: " + error);
                if (messageListener != null) {
                    messageListener.onConnectionError(error);
                }
            });

            socket.connect();
            Gdx.app.log("WebSocketManager", "Tentativa de conexão iniciada.");
        } catch (URISyntaxException e) {
            Gdx.app.error("WebSocketManager", "URL inválida: " + e.getMessage());
            if (messageListener != null) {
                messageListener.onConnectionError(e.getMessage());
            }
        }
    }

    /**
     * Envia mensagem para o servidor.
     * Observação: o 'sender' agora é ignorado pelo cliente, servidor identifica jogador autenticado.
     */
    public void sendMessage(String channel, String message) {
        if (socket != null && socket.connected()) {
            JSONObject data = new JSONObject();
            try {
                data.put("channel", channel);
                data.put("message", message);
                socket.emit("sendMessage", data);
                Gdx.app.log("WebSocketManager", "Mensagem enviada para o canal " + channel + ": " + message);
            } catch (JSONException e) {
                Gdx.app.error("WebSocketManager", "Erro ao enviar mensagem: " + e.getMessage());
            }
        } else {
            Gdx.app.error("WebSocketManager", "Não está conectado ao servidor.");
        }
    }

    public void disconnect() {
        if (socket != null && socket.connected()) {
            socket.disconnect();
            Gdx.app.log("WebSocketManager", "Desconectado do servidor Socket.IO.");
        }
    }
}
