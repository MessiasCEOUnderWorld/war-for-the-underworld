package com.underworld.game.hud;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.MathUtils;

/**
 * Tooltip moderno, com fade suave, bordas arredondadas e auto reposicionamento.
 * Versão 2.0 - totalmente estável para MMO.
 */
public class TooltipWindow {

    private String text = "";
    private BitmapFont font;
    private GlyphLayout layout;
    private ShapeRenderer shape;

    private float x, y;
    private float width, height;
    private float padding = 10f;

    private float alpha = 0f;         // fade atual
    private float targetAlpha = 0f;   // alvo (0 = invisível / 1 = visível)
    private float fadeSpeed = 6f;     // velocidade da animação

    private boolean visible = false;

    public TooltipWindow() {
        font = new BitmapFont();
        font.setColor(Color.WHITE);
        layout = new GlyphLayout(font, text);
        shape = new ShapeRenderer();
    }

    // --------------- CONFIGURAÇÃO DO TEXTO --------------- //

    public void setText(String text) {
        if(text == null) text = "";
        this.text = text;
        layout.setText(font, text);

        width = layout.width + padding * 2;
        height = layout.height + padding * 2;

        if(text.isEmpty()) {
            hide();
        }
    }

    public String getText() {
        return text;
    }

    // --------------- CONTROLE DE EXIBIÇÃO --------------- //

    public void show() {
        if(!text.isEmpty()) {
            visible = true;
            targetAlpha = 1f;
        }
    }

    public void hide() {
        targetAlpha = 0f;
        visible = false;
    }

    // Atualiza fade-in/fade-out
    public void update(float delta) {
        alpha = MathUtils.lerp(alpha, targetAlpha, delta * fadeSpeed);
    }

    // --------------- POSICIONAMENTO --------------- //

    public void setPositionCentered(float mouseX, float mouseY) {
        x = mouseX + 16f;
        y = mouseY - height - 16f;

        // ajuste para bordas da tela
        if (x + width > Gdx.graphics.getWidth())
            x = Gdx.graphics.getWidth() - width - 4;

        if (y < 0)
            y = 4;
    }

    // --------------- RENDERIZAÇÃO --------------- //

    public void render(Batch batch) {
        if(alpha <= 0.02f || text.isEmpty())
            return;

        batch.end();
        shape.begin(ShapeRenderer.ShapeType.Filled);

        // fundo com alpha
        shape.setColor(0f, 0f, 0f, 0.85f * alpha);

        // retângulo com bordas arredondadas
        float rad = 6f;
        drawRoundedRect(x, y, width, height, rad);

        shape.end();
        batch.begin();

        // texto
        font.setColor(1f, 1f, 1f, alpha);
        font.draw(batch, text, x + padding, y + height - padding);
    }

    // Desenho manual do retângulo arredondado
    private void drawRoundedRect(float x, float y, float w, float h, float r) {
        // centro
        shape.rect(x + r, y, w - 2*r, h); // horizontal
        shape.rect(x, y + r, w, h - 2*r); // vertical

        // cantos
        shape.arc(x + r, y + r, r, 180, 90);
        shape.arc(x + w - r, y + r, r, 270, 90);
        shape.arc(x + w - r, y + h - r, r, 0, 90);
        shape.arc(x + r, y + h - r, r, 90, 90);
    }

    // --------------- LIMPEZA --------------- //

    public void dispose() {
        if(font != null) font.dispose();
        if(shape != null) shape.dispose();
    }
}
