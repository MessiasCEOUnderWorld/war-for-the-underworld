package com.underworld.game.hud;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Interpolation;

/**
 * HUD de interação com fade-in / fade-out.
 */
public class InteractionHUD {

    private final BitmapFont font;
    private String mensagem = "";
    private float alpha = 0f;
    private boolean visible = false;
    private float fadeSpeed = 4f;

    public InteractionHUD() {
        font = new BitmapFont(); // usa default por enquanto
        font.setColor(Color.WHITE);
    }

    /**
     * Define a mensagem ("Pressione E para falar") e ativa o fade-in.
     */
    public void show(String mensagem) {
        this.mensagem = mensagem;
        this.visible = true;
    }

    /**
     * Oculta a HUD com fade-out.
     */
    public void hide() {
        this.visible = false;
    }

    /**
     * Atualiza fade-in / fade-out.
     */
    private void update(float delta) {
        if (visible) {
            alpha = Interpolation.linear.apply(alpha, 1f, delta * fadeSpeed);
        } else {
            alpha = Interpolation.linear.apply(alpha, 0f, delta * fadeSpeed);
        }
    }

    /**
     * Renderiza a HUD no centro inferior da tela.
     */
    public void render(SpriteBatch batch) {
        update(Gdx.graphics.getDeltaTime());

        if (alpha <= 0.01f) return;

        font.setColor(1, 1, 1, alpha);

        float x = (Gdx.graphics.getWidth() / 2f) - (font.getRegion().getRegionWidth() / 2f);
        float y = 80f;

        font.draw(batch, mensagem, x, y);
    }

    public boolean isVisible() {
        return alpha > 0.05f;
    }
}
