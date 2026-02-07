package com.underworld.game;

import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.underworld.game.entities.jogador.Jogador;
import com.underworld.game.interactions.InteractionTargetClient;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Sistema de detecção de interações do jogador.
 * Ajustado para funcionar com o novo padrão universal InteractionTargetClient.
 */
public class Interactions {

    public static Map<String, Object> verificarInteracao(
            Jogador jogador,
            List<? extends InteractionTargetClient> interativos,   // NPCs, Portas, Cofres, Objetos...
            List<Rectangle> escadas,
            List<Map<String, Object>> luzes,
            List<Map<String, Object>> itens,
            List<Rectangle> zonas
    ) {

        Map<String, Object> resultado = new HashMap<>();
        Vector2 playerCenter = getCenter(jogador.getBoundingRectangle());

        // =============================================================
        // 1) INTERAÇÃO COM OBJETOS INTERATIVOS (NPCs, portas, baús etc.)
        // =============================================================
        if (interativos != null) {
            for (InteractionTargetClient alvo : interativos) {

                if (!alvo.canInteract())
                    continue;

                Rectangle rect = alvo.getBoundingRectangle();
                if (rect == null)
                    continue;

                float distance = playerCenter.dst(getCenter(rect));

                if (distance <= alvo.getInteractionRange()) {
                    resultado.put("tipo", "interacao");
                    resultado.put("alvo", alvo);
                    resultado.put("interactionText", alvo.getInteractionText());
                    resultado.put("interactionType", alvo.getInteractionType());
                    resultado.put("distance", distance);
                    return resultado;
                }
            }
        }

        // =============================================================
        // 2) ITENS
        // =============================================================
        if (itens != null) {
            for (Map<String, Object> item : itens) {
                if (item.containsKey("rect")) {
                    Rectangle rect = (Rectangle) item.get("rect");
                    if (jogador.getBoundingRectangle().overlaps(rect)) {
                        resultado.put("tipo", "item");
                        resultado.put("item", item);
                        return resultado;
                    }
                }
            }
        }

        // =============================================================
        // 3) ESCADAS
        // =============================================================
        if (escadas != null) {
            for (Rectangle e : escadas) {
                if (jogador.getBoundingRectangle().overlaps(e)) {
                    resultado.put("tipo", "escada");
                    resultado.put("escada", e);
                    return resultado;
                }
            }
        }

        // =============================================================
        // 4) ZONAS ESPECIAIS
        // =============================================================
        if (zonas != null) {
            for (Rectangle z : zonas) {
                if (jogador.getBoundingRectangle().overlaps(z)) {
                    resultado.put("tipo", "zona");
                    resultado.put("zona", z);
                    return resultado;
                }
            }
        }

        // =============================================================
        // 5) LUZES
        // =============================================================
        if (luzes != null) {
            for (Map<String, Object> luz : luzes) {
                if (luz.containsKey("rect")) {
                    Rectangle rect = (Rectangle) luz.get("rect");
                    if (jogador.getBoundingRectangle().overlaps(rect)) {
                        resultado.put("tipo", "luz");
                        resultado.put("luz", luz);
                        return resultado;
                    }
                }
            }
        }

        return resultado;
    }

    private static Vector2 getCenter(Rectangle rect) {
        return new Vector2(rect.x + rect.width / 2f, rect.y + rect.height / 2f);
    }
}
