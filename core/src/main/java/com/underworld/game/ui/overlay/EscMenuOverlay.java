package com.underworld.game.ui.overlay;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.utils.Timer;
import com.underworld.Main;
import com.underworld.game.ui.menus.MenuEsc;

/**
 * EscMenuOverlay
 * Responsável somente pelo menu ESC (overlay).
 * Não depende do MapScreen, apenas dispara callbacks claros.
 *
 * Requisito:
 * - Antes de sair do jogo ou ir para seleção de personagem, tenta salvar posição
 *   (best-effort) e dá uma janela curta para a requisição sair do processo.
 */
public class EscMenuOverlay {

    private static final float FLUSH_DELAY_SECONDS = 0.35f; // 350ms (curto e efetivo)

    private final MenuEsc menuEsc;

    public EscMenuOverlay(Main game, Runnable onBeforeExitOrChangeScreen) {
        this.menuEsc = new MenuEsc(new MenuEsc.MenuListener() {

            @Override
            public void onCharacterSelect() {
                runBeforeThen(onBeforeExitOrChangeScreen, () -> Gdx.app.postRunnable(game::irParaSelecaoPersonagens));
            }

            @Override
            public void onQuit() {
                runBeforeThen(onBeforeExitOrChangeScreen, () -> Gdx.app.postRunnable(Gdx.app::exit));
            }
        });
    }

    /**
     * Executa o callback "before" (salvar posição, disconnect etc.) e depois executa "after"
     * com um pequeno delay para dar chance da requisição de save sair do processo.
     */
    private void runBeforeThen(Runnable before, Runnable after) {
        try {
            if (before != null) before.run();
        } catch (Throwable t) {
            // Não deixa exceção impedir a ação do usuário (trocar tela/sair).
            Gdx.app.error("EscMenuOverlay", "Erro no onBeforeExitOrChangeScreen: " + t.getMessage(), t);
        }

        // Delay curto, não-bloqueante
        Timer.schedule(new Timer.Task() {
            @Override
            public void run() {
                try {
                    if (after != null) after.run();
                } catch (Throwable t) {
                    Gdx.app.error("EscMenuOverlay", "Erro na ação pós-flush: " + t.getMessage(), t);
                }
            }
        }, FLUSH_DELAY_SECONDS);
    }

    public void toggle() {
        menuEsc.toggle();
    }

    public boolean isVisible() {
        return menuEsc.isVisible();
    }

    /** Prioridade de clique quando o menu estiver aberto. */
    public boolean handleClick(float x, float y) {
        if (!isVisible()) return false;
        return menuEsc.handleClick(x, y);
    }

    public void update(float delta) {
        if (isVisible()) menuEsc.update(delta);
    }

    public void render(Batch batch, OrthographicCamera cameraUI) {
        if (isVisible()) menuEsc.render(batch, cameraUI);
    }
}
