package com.underworld.game.interactions;

import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;

import java.util.List;

/**
 * InteractionManagerClient
 *
 * Apenas para UX/HUD:
 * - Detecta o alvo visual mais próximo
 * - Não executa nenhuma ação real
 * - Toda interação real passa pelo servidor
 */
public class InteractionManagerClient {

    private InteractionTargetClient nearest;

    public void update(Rectangle playerHitbox, List<? extends InteractionTargetClient> targets) {
        nearest = null;

        if (targets == null || playerHitbox == null)
            return;

        Vector2 playerCenter = getCenter(playerHitbox);
        float nearestDist = Float.MAX_VALUE;

        for (InteractionTargetClient target : targets) {
            if (target == null || !target.isInteractable())
                continue;

            Rectangle targetBox = target.getBoundingBox();
            if (targetBox == null)
                continue;

            float dist = playerCenter.dst(getCenter(targetBox));

            // apenas para exibição visual (HUD)
            float allowed = 64f;
            nearest = (dist < nearestDist) ? target : nearest;
            nearestDist = Math.min(nearestDist, dist);
        }
    }

    public InteractionTargetClient getNearest() {
        return nearest;
    }

    /** NÃO CHAMAR onInteract() aqui; apenas visual */
    public void requestInteract() {
        if (nearest != null) {
            // enviar request para servidor via API/WebSocket
            // ex: InteractionClient.sendInteractRequest(nearest.getId());
        }
    }

    private Vector2 getCenter(Rectangle r) {
        return new Vector2(r.x + r.width * 0.5f, r.y + r.height * 0.5f);
    }
}
