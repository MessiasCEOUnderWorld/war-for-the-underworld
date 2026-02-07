package com.underworld.services;

import com.badlogic.gdx.Gdx;

import java.util.HashMap;
import java.util.Map;

/**
 * Sincroniza posição do personagem com o servidor (throttle).
 * - Envia a cada N segundos
 * - E também se mover além de um threshold
 */
public class PositionSync {

    private final int characterId;

    private float lastSentX = Float.NaN;
    private float lastSentY = Float.NaN;
    private int lastSentZ = Integer.MIN_VALUE;
    private String lastSentMap = null;

    private float accumulator = 0f;

    // Ajuste fino
    private final float sendIntervalSec;
    private final float minDistanceToSend; // em pixels (ou unidades do teu mundo)

    public PositionSync(int characterId) {
        this(characterId, 3.0f, 48f); // 3s ou 48px
    }

    public PositionSync(int characterId, float sendIntervalSec, float minDistanceToSend) {
        this.characterId = characterId;
        this.sendIntervalSec = sendIntervalSec;
        this.minDistanceToSend = minDistanceToSend;
    }

    public void update(float delta, float x, float y, int z, String mapa) {
        accumulator += delta;

        boolean neverSent = Float.isNaN(lastSentX) || Float.isNaN(lastSentY);
        boolean timeUp = accumulator >= sendIntervalSec;
        boolean farMoved = !neverSent && distance(x, y, lastSentX, lastSentY) >= minDistanceToSend;
        boolean mapChanged = lastSentMap == null ? mapa != null : !lastSentMap.equals(mapa);
        boolean zChanged = z != lastSentZ;

        // Só envia quando fizer sentido
        if (neverSent || timeUp || farMoved || mapChanged || zChanged) {
            accumulator = 0f;
            send(x, y, z, mapa);
        }
    }

    /** Força envio imediato (use em dispose/hide/pause). */
    public void flush(float x, float y, int z, String mapa) {
        accumulator = 0f;
        send(x, y, z, mapa);
    }

    private void send(float x, float y, int z, String mapa) {
        // Evita spam de envio repetido idêntico
        if (!Float.isNaN(lastSentX)
                && x == lastSentX
                && y == lastSentY
                && z == lastSentZ
                && ((lastSentMap == null && mapa == null) || (lastSentMap != null && lastSentMap.equals(mapa)))) {
            return;
        }

        lastSentX = x;
        lastSentY = y;
        lastSentZ = z;
        lastSentMap = mapa;

        // Chama o service em thread separada para não travar render
        new Thread(() -> {
            try {
                Map<String, Object> resp = CharacterService.atualizarPosicao(characterId, x, y, z, mapa);
                System.out.println("[PositionSync] update pos => id=" + characterId
                        + " x=" + x + " y=" + y + " z=" + z + " mapa=" + mapa
                        + " resp=" + (resp != null ? resp : "null"));
            } catch (Exception e) {
                System.err.println("[PositionSync] Falha ao salvar posição: " + e.getMessage());
            }
        }).start();
    }

    private float distance(float x1, float y1, float x2, float y2) {
        float dx = x1 - x2;
        float dy = y1 - y2;
        return (float) Math.sqrt(dx * dx + dy * dy);
    }
}
