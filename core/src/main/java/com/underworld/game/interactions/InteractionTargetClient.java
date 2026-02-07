package com.underworld.game.interactions;

import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;

public interface InteractionTargetClient {

    // ---------------------------------------------------------------
    // HITBOX / BASE
    // ---------------------------------------------------------------

    /** Hitbox usada para detecção de proximidade e interação visual */
    Rectangle getBoundingRectangle();

    /** Alias compatível com versões antigas */
    default Rectangle getBoundingBox() { 
        return getBoundingRectangle(); 
    }

    /** Centro da hitbox no mundo (para HUD, distância, highlight) */
    default Vector2 getWorldPosition() {
        Rectangle r = getBoundingRectangle();
        return new Vector2(
                r.x + r.width * 0.5f,
                r.y + r.height * 0.5f
        );
    }

    // ---------------------------------------------------------------
    // TEXTO / HUD
    // ---------------------------------------------------------------

    /** Texto exibido no HUD para orientar o jogador */
    default String getInteractionText() {
        return "";
    }

    /** Tipo da interação (diálogo, quest, portal, cofre etc). */
    default String getInteractionType() { 
        return "dialogo"; 
    }

    // ---------------------------------------------------------------
    // RANGE DE INTERAÇÃO
    // ---------------------------------------------------------------

    /** Distância máxima para mostrar “E – Interagir” */
    default float getInteractionRange() {
        return 48f;
    }

    /** Auxiliar para Interactions.java */
    default boolean isPlayerInRange(Vector2 playerPos) {
        return playerPos.dst(getWorldPosition()) <= getInteractionRange();
    }

    // ---------------------------------------------------------------
    // CONTROLES DE INTERAÇÃO
    // ---------------------------------------------------------------

    /** Executado ao interagir (abrir diálogo, porta, quest, etc.) */
    void onInteract();

    /** Indica se o alvo aceita interação */
    boolean isInteractable();

    /** Retorna ID único para logs, API, networking */
    String getId();

    // ---------------------------------------------------------------
    // EFEITOS LOCAIS
    // ---------------------------------------------------------------

    /** Efeito visual/som local ao interagir */
    default void playLocalEffect() {
        // fallback seguro
    }

    // ---------------------------------------------------------------
    // COMPATIBILIDADE COM O NOVO SISTEMA
    // ---------------------------------------------------------------

    /**
     * Novo método usado pelo Interactions.java revisado.
     * Representa uma versão genérica de "é possível interagir?"
     */
    default boolean canInteract() {
        return isInteractable(); 
    }
}
