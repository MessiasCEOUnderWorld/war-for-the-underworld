package com.underworld.game.hud;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.underworld.game.interactions.InteractionTargetClient;

/**
 * Renderiza o texto Pressione E para interagir sobre a HUD,
 * com fade-in, fade-out, responsivo ao texto vindo do alvo,
 * e suporte a clique do mouse tambem.
 *
 *  totalmente independente da logica de interacao.
 */
public class InteractionHUDRenderer {

    private BitmapFont font;
    private GlyphLayout layout;

    // Fade e estado
    private float alpha = 0f;
    private final float fadeInSpeed = 3f;
    private final float fadeOutSpeed = 2f;

    // Último texto mostrado
    private String currentText = "";

    public InteractionHUDRenderer() {
        try {
            font = new BitmapFont(Gdx.files.internal("hud/font.fnt"), false);
        } catch (Throwable t) {
            font = new BitmapFont(); // fallback
        }
        layout = new GlyphLayout();
    }

    /**
     * Atualiza o fade baseado no alvo atual.
     */
    public void update(float delta, InteractionTargetClient target) {

        if (target != null && target.isInteractable()) {
            String t = target.getInteractionText();

            if (t == null || t.trim().isEmpty()) {
                currentText = "Pressione E para interagir";
            } else {
                currentText = t;
            }

            // Fade In
            alpha += fadeInSpeed * delta;
            if (alpha > 1f) alpha = 1f;

        } else {
            // Fade Out
            alpha -= fadeOutSpeed * delta;
            if (alpha < 0f) alpha = 0f;
        }
    }

    /**
     * Renderiza o HUD de interação no centro-inferior da tela (acima do chat).
     */
    public void render(Batch batch) {
        if (alpha <= 0f) return;

        font.setColor(1f, 1f, 1f, alpha);

        layout.setText(font, currentText);

        float screenW = Gdx.graphics.getWidth();
        float screenH = Gdx.graphics.getHeight();

        // Centralizado horizontalmente
        float x = (screenW - layout.width) * 0.5f;

        // Posição acima do rodapé (HUD fixa)
        float y = 140f; // Ajuste conforme quiser

        font.draw(batch, layout, x, y);
    }

    public void dispose() {
        if (font != null) font.dispose();
    }
}
