package com.underworld.game.interactions;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.math.Rectangle;
import com.underworld.game.hud.HUDController;

import java.util.List;

/**
 * Controlador responsável por:
 * - Capturar entrada (E + clique)
 * - Perguntar ao InteractionManagerClient quem é o alvo
 * - Enviar pedido de interação ao servidor
 * - Impedir interação quando janelas HUD estão abertas
 */
public class InteractionController {

    private final InteractionManagerClient manager;
    private final HUDController hudController;
    private final InteractionApiClient apiClient; // novo cliente HTTP para interações

    public InteractionController(InteractionManagerClient manager, InteractionApiClient apiClient) {
        this.manager = manager;
        this.hudController = HUDController.getInstance();
        this.apiClient = apiClient;
    }

    /**
     * Atualiza lógica de interação baseada nos inputs.
     */
    public void update(Rectangle playerRect, List<? extends InteractionTargetClient> targets) {

        // Se HUD tem algo aberto → não interage
        if (hudController.isAnyWindowOpen())
            return;

        // Atualizar o gerente de proximidade
        manager.update(playerRect, targets);

        InteractionTargetClient alvo = manager.getNearest();
        if (alvo == null)
            return;

        // Tecla E
        if (Gdx.input.isKeyJustPressed(Input.Keys.E)) {
            tryInteract(alvo);
        }

        // Clique do mouse (botão esquerdo)
        if (Gdx.input.isButtonJustPressed(Input.Buttons.LEFT)) {
            tryInteract(alvo);
        }
    }

    /**
     * Dispara a interação enviando requisição ao servidor.
     */
    private void tryInteract(InteractionTargetClient alvo) {
        if (alvo == null || !alvo.isInteractable())
            return;

        try {
            System.out.println("[Interaction] Pedindo interação com alvo: " + alvo.getId());

            // NOVO: envia requisição de interação ao servidor
            apiClient.sendInteraction(alvo.getId());

            // Opcional: efeitos visuais locais podem rodar aqui (ex: animação)
            alvo.playLocalEffect();

        } catch (Exception e) {
            System.err.println("[Interaction] ERRO ao tentar interagir com " + alvo.getId() + ": " + e.getMessage());
        }
    }
}
