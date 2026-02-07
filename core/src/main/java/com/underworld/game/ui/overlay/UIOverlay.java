package com.underworld.game.ui.overlay;

import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.underworld.Main;
import com.underworld.game.entities.jogador.Jogador;
import com.underworld.game.hud.HUDController;
import com.underworld.game.network.WebSocketManager;

/**
 * UIOverlay
 * Orquestra Chat + HUD + ESC menu como módulos separados.
 */
public class UIOverlay {

    private final ChatOverlay chat;
    private final HudOverlay hud;
    private final EscMenuOverlay esc;

    public UIOverlay(Main game,
                     Stage stage,
                     WebSocketManager ws,
                     HUDController hudController,
                     Runnable onBeforeExitOrLogout) {

        this.chat = new ChatOverlay(stage, ws);
        this.hud = new HudOverlay(hudController);
        this.esc = new EscMenuOverlay(game, onBeforeExitOrLogout);
    }

    public void init() {
        chat.init();
        hud.init();
    }

    public void bind(Batch batch, OrthographicCamera cameraWorld, OrthographicCamera cameraUI, Jogador jogador) {
        hud.bind(batch, cameraWorld, cameraUI, jogador);
    }

    public void update(float delta) {
        hud.update(delta);
        esc.update(delta);
    }

    /**
     * Render HUD + ESC (o Stage do chat é desenhado no MapScreen por cima depois).
     */
    public void renderHudAndEsc(Batch batch, OrthographicCamera cameraUI) {
        hud.render();
        esc.render(batch, cameraUI);
    }

    public void resize(int w, int h) {
        chat.resize(w, h);
        hud.resize(w, h);
    }

    public void dispose() {
        chat.dispose();
        hud.dispose();
    }

    public ChatOverlay chat() { return chat; }
    public HudOverlay hud() { return hud; }
    public EscMenuOverlay esc() { return esc; }
}
