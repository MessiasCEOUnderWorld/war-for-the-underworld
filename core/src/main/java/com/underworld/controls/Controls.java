package com.underworld.controls;

import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputProcessor;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.underworld.game.entities.jogador.Jogador;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.Map;
import java.util.Queue;
import java.util.function.Consumer;

/**
 * Controls - captura de input e envio para o servidor (input-based authoritative movement).
 */
public class Controls implements InputProcessor {
    // Estado de teclas/ações atuais
    private final Map<String, Boolean> estado = new HashMap<>();
    // Funções customizadas (callbacks)
    private final Map<String, Consumer<Map<String, Boolean>>> funcoes = new HashMap<>();
    // Velocidade do jogador (pode ajustar)
    private float velocidade = 150f;
    // Sequência de inputs para evitar replay e permitir reconciliacao
    private long nextInputSeq = 1;
    // Buffer de inputs não confirmados pelo servidor (FIFO)
    private final Queue<InputPacket> pendingInputs = new LinkedList<>();
    // Client de rede pluggable (injetar implementação real no jogo)
    private NetworkClient networkClient = new NoopNetworkClient();
    // PREDICTION: quando true, o cliente aplica predição local.
    private boolean enablePrediction = true;
    // Campo para armazenar a câmera
    private OrthographicCamera camera;

    // --- Construtor padrão
    public Controls() {
        // inicializa ações conhecidas
        estado.put("mover_cima", false);
        estado.put("mover_baixo", false);
        estado.put("mover_direita", false);
        estado.put("mover_esquerda", false);
        estado.put("zoom_mais", false);
        estado.put("zoom_menos", false);
        estado.put("debug", false);
    }

    // -----------------------
    // Injeção / configuração
    // -----------------------
    public void setNetworkClient(NetworkClient client) {
        this.networkClient = client != null ? client : new NoopNetworkClient();
    }

    public void setVelocidade(float velocidade) {
        this.velocidade = velocidade;
    }

    public float getVelocidade() {
        return velocidade;
    }

    public void setEnablePrediction(boolean enablePrediction) {
        this.enablePrediction = enablePrediction;
    }

    // Método para definir a câmera
    public void setCamera(OrthographicCamera camera) {
        this.camera = camera;
    }

    // -----------------------
    // API de funções customizadas
    // -----------------------
    public void definirFuncao(String acao, Consumer<Map<String, Boolean>> funcao) {
        funcoes.put(acao, funcao);
    }

    /** Atualiza funções customizadas registradas */
    public void atualizar() {
        for (Map.Entry<String, Consumer<Map<String, Boolean>>> entry : funcoes.entrySet()) {
            entry.getValue().accept(new HashMap<>(estado));
        }
    }

    /**
     * Atualiza posição do jogador: agora faz predição local (visual) usando o estado atual
     * e enfileira o input para envio ao servidor. Não supõe autoridade absoluta.
     */
    public void update(Jogador jogador, float delta) {
        if (jogador == null) return;
        // snapshot do estado atual (intenção)
        Map<String, Boolean> snapshot = new HashMap<>(estado);
        // criar pacote de input com sequence e timestamp
        long seq = nextInputSeq++;
        long timestamp = System.currentTimeMillis();
        InputPacket pkt = new InputPacket(seq, timestamp, snapshot);
        // enfileira para enviar ao servidor
        synchronized (pendingInputs) {
            pendingInputs.add(pkt);
        }
        // envia imediatamente (NetworkClient pode agrupar/esperar)
        networkClient.sendInput(pkt);
        // Aplicar predição local para suavidade visual (opcional)
        if (enablePrediction || networkClient instanceof NoopNetworkClient) {
            // comportamento compatível com o original: aplicar dx/dy local
            float dx = 0f, dy = 0f;
            if (snapshot.getOrDefault("mover_cima", false)) dy += velocidade * delta;
            if (snapshot.getOrDefault("mover_baixo", false)) dy -= velocidade * delta;
            if (snapshot.getOrDefault("mover_direita", false)) dx += velocidade * delta;
            if (snapshot.getOrDefault("mover_esquerda", false)) dx -= velocidade * delta;
            // Normalizar diagonal para mesma velocidade caso ambos eixos sejam usados
            if (dx != 0 && dy != 0) {
                float inv = (float) (1.0 / Math.sqrt(2.0));
                dx *= inv;
                dy *= inv;
            }
            // Aplicação local (predição). NOTA: servidor é a autoridade final.
            jogador.setPosition(jogador.getX() + dx, jogador.getY() + dy);
        }
    }

    /**
     * Quando o servidor envia a posição autoritativa, chame este método para:
     * - aplicar correção de posição
     * - descartar inputs que o servidor já processou
     */
    public void reconciliarPosicao(Jogador jogador, float serverX, float serverY, long expectedSeq) {
        if (jogador == null) return;
        // Aplicar correção (pode ser suavizada por interpolação no MapScreen, mas aqui aplicamos direto)
        jogador.setPosition(serverX, serverY);
        // Remover inputs confirmados
        synchronized (pendingInputs) {
            while (!pendingInputs.isEmpty() && pendingInputs.peek().seq <= expectedSeq) {
                pendingInputs.poll();
            }
        }
    }

    // -----------------------
    // InputProcessor
    // -----------------------
    @Override
    public boolean keyDown(int keycode) {
        String acao = mapearTecla(keycode);
        if (acao != null) {
            estado.put(acao, true);
            return true;
        }
        return false;
    }

    @Override
    public boolean keyUp(int keycode) {
        String acao = mapearTecla(keycode);
        if (acao != null) {
            estado.put(acao, false);
            return true;
        }
        return false;
    }

    private String mapearTecla(int keycode) {
        switch (keycode) {
            case Input.Keys.W:
            case Input.Keys.UP:
                return "mover_cima";
            case Input.Keys.S:
            case Input.Keys.DOWN:
                return "mover_baixo";
            case Input.Keys.A:
            case Input.Keys.LEFT:
                return "mover_esquerda";
            case Input.Keys.D:
            case Input.Keys.RIGHT:
                return "mover_direita";
            case Input.Keys.Z:
                return "zoom_mais";
            case Input.Keys.X:
                return "zoom_menos";
            case Input.Keys.P:
                return "debug";
            default:
                return null;
        }
    }

    // --- Métodos da interface InputProcessor ---
    @Override public boolean keyTyped(char character) { return false; }
    @Override public boolean touchDown(int screenX, int screenY, int pointer, int button) { return false; }
    @Override public boolean touchUp(int screenX, int screenY, int pointer, int button) { return false; }
    @Override public boolean touchCancelled(int screenX, int screenY, int pointer, int button) { return false; }
    @Override public boolean touchDragged(int screenX, int screenY, int pointer) { return false; }
    @Override public boolean mouseMoved(int screenX, int screenY) { return false; }
    @Override public boolean scrolled(float amountX, float amountY) { return false; }

    // -----------------------
    // Helpers / Classes internas
    // -----------------------
    /**
     * Pacote de input a ser enviado ao servidor.
     */
    public static final class InputPacket {
        public final long seq;
        public final long timestamp;
        public final Map<String, Boolean> inputState;
        public InputPacket(long seq, long timestamp, Map<String, Boolean> inputState) {
            this.seq = seq;
            this.timestamp = timestamp;
            this.inputState = inputState;
        }
    }

    /**
     * Interface que o cliente de rede deve implementar.
     */
    public interface NetworkClient {
        void sendInput(InputPacket packet);
    }

    /**
     * Implementação padrão que não faz nada (mantém compatibilidade com comportamento single-player).
     */
    private static final class NoopNetworkClient implements NetworkClient {
        @Override
        public void sendInput(InputPacket packet) {
            // No-op: sem envio, comportamento local permanece (predição)
        }
    }
}
