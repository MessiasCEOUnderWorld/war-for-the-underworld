package com.underworld.game.ui.core;

import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.Batch;

/**
 * Interface base para qualquer menu ou overlay dentro do jogo.
 * Simples, leve e padronizada para o cliente.
 */
public interface GameMenu {

    /**
     * Atualiza lógica interna do menu.
     */
    void update(float delta);

    /**
     * Renderização do menu.
     */
    void render(Batch batch, OrthographicCamera camera);

    /**
     * Libera recursos quando o menu é descartado.
     */
    void dispose();

    /**
     * Controle de visibilidade.
     */
    boolean isVisible();
    void setVisible(boolean visible);

    /**
     * Notificação útil para menus que dependem do tamanho da tela.
     */
    default void resize(int width, int height) {
        // Implementação opcional
    }

    /**
     * Para menus que precisam reagir a eventos de abrir/fechar.
     */
    default void onShow() {}
    default void onHide() {}
}
