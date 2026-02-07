package com.underworld.utils;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Rectangle;

/**
 * Utilitário de desenho simples (UI primitiva).
 * Organizado e seguro para uso em telas diversas.
 */
public final class DrawUtils {

    public static final Color WHITE = new Color(1, 1, 1, 1);
    public static final Color GOLD = new Color(0.78f, 0.63f, 0.24f, 1);

    // Renderers internos
    private static final ShapeRenderer SHAPE = new ShapeRenderer();
    private static final BitmapFont FONT = new BitmapFont(Gdx.files.internal("fonts/default.fnt"));
    private static final GlyphLayout LAYOUT = new GlyphLayout();

    private DrawUtils() {}

    // =====================================================
    // TEXTO
    // =====================================================
    public static void drawText(SpriteBatch batch, String text, float x, float y, Color color) {
        if (text == null || text.isEmpty()) return;
        FONT.setColor(color);
        FONT.draw(batch, text, x, y);
    }

    // =====================================================
    // INPUT BOX
    // =====================================================
    public static void drawInputBox(SpriteBatch batch, Rectangle rect, String text, boolean active) {

        // Cor da borda
        Color borderColor = active ? GOLD : WHITE;

        // Desenha a caixa (linha)
        batch.end();
        SHAPE.begin(ShapeRenderer.ShapeType.Line);
        SHAPE.setColor(borderColor);
        SHAPE.rect(rect.x, rect.y, rect.width, rect.height);
        SHAPE.end();
        batch.begin();

        String displayText = text == null ? "" : text;

        // Medir largura real do texto
        LAYOUT.setText(FONT, displayText);

        // Se ultrapassar, cortamos o texto
        while (LAYOUT.width > rect.width - 10 && displayText.length() > 1) {
            displayText = displayText.substring(0, displayText.length() - 1);
            LAYOUT.setText(FONT, displayText);
        }

        FONT.setColor(WHITE);
        FONT.draw(batch, displayText, rect.x + 5, rect.y + rect.height - 5);
    }

    // =====================================================
    // BOTÃO
    // =====================================================
    public static void drawButton(SpriteBatch batch, Rectangle rect, String label, Color bgColor) {

        // Caixa
        batch.end();
        SHAPE.begin(ShapeRenderer.ShapeType.Filled);
        SHAPE.setColor(bgColor);
        SHAPE.rect(rect.x, rect.y, rect.width, rect.height);
        SHAPE.end();
        batch.begin();

        // Texto centralizado corretamente
        LAYOUT.setText(FONT, label);

        float textX = rect.x + (rect.width - LAYOUT.width) / 2f;
        float textY = rect.y + (rect.height + LAYOUT.height) / 2f;

        FONT.setColor(WHITE);
        FONT.draw(batch, label, textX, textY);
    }

    // =====================================================
    // CLEANUP
    // =====================================================
    public static void dispose() {
        FONT.dispose();
        SHAPE.dispose();
    }
}
