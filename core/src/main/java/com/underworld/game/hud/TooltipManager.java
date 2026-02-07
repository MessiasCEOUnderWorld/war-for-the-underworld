package com.underworld.game.hud;

import com.badlogic.gdx.graphics.g2d.Batch;

/**
 * TooltipManager v2.0 - totalmente compatível com TooltipWindow v2.0.
 * - Fade-in/fade-out suave
 * - Delay inteligente
 * - Evita piscadas ao trocar de elementos
 * - Segue o mouse enquanto hover ativo
 * - Transição correta entre pendingTooltip → activeTooltip
 */
public class TooltipManager {

    private TooltipWindow activeTooltip;   // tooltip exibida
    private TooltipWindow pendingTooltip;  // tooltip aguardando delay

    private float hoverTimer = 0f;
    private float hoverDelay = 0.8f;       // tempo até aparecer (dinâmico)

    private float cursorX, cursorY;
    private boolean hovering = false;

    public void update(float delta) {

        // Se estamos hoverando um botão com tooltip configurado
        if (hovering && pendingTooltip != null) {

            hoverTimer += delta;

            if (hoverTimer >= hoverDelay) {
                // Ativar tooltip suavemente
                if (activeTooltip != pendingTooltip) {
                    if (activeTooltip != null) activeTooltip.hide();
                    activeTooltip = pendingTooltip;
                    activeTooltip.setPositionCentered(cursorX, cursorY);
                    activeTooltip.show();
                }

                pendingTooltip = null;
            }

        } else {
            // se mouse saiu de cima → fade-out do tooltip atual
            if (activeTooltip != null) {
                activeTooltip.hide();

                // quando terminar fade-out (alpha < 0.01), limpar
                if (activeTooltip.getText().isEmpty()) {
                    activeTooltip = null;
                }
            }

            hoverTimer = 0f;
        }

        // animações
        if (activeTooltip != null) {
            activeTooltip.update(delta);
        }
    }

    public void render(Batch batch) {
        if (activeTooltip != null) {
            activeTooltip.render(batch);
        }
    }

    /** O mouse entrou num botão: iniciar contagem de hover */
    public void startHover(TooltipWindow tooltip, float screenX, float screenY) {

        hovering = true;
        cursorX = screenX;
        cursorY = screenY;

        // se hover mudou de botão, iniciar transição suave
        if (pendingTooltip != tooltip) {
            pendingTooltip = tooltip;
            hoverTimer = 0f;
        }

        // se já tem tooltip ativo, atualiza posição
        if (activeTooltip != null) {
            activeTooltip.setPositionCentered(screenX, screenY);
        }
    }

    /** Atualiza a posição do mouse enquanto hover */
    public void updateHoverPosition(float screenX, float screenY) {
        cursorX = screenX;
        cursorY = screenY;

        if (activeTooltip != null) {
            activeTooltip.setPositionCentered(screenX, screenY);
        }
    }

    /** Mouse saiu da área do botão */
    public void stopHover() {
        hovering = false;
        pendingTooltip = null;
        hoverTimer = 0f;

        if (activeTooltip != null) {
            activeTooltip.hide();
        }
    }

    /** Ajusta o tempo para o tooltip aparecer */
    public void setHoverDelay(float seconds) {
        this.hoverDelay = seconds;
    }
}
