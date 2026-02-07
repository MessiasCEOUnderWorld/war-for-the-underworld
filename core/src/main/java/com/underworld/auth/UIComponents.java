package com.underworld.auth;

import com.underworld.ui.UIStyle;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Rectangle;

/**
 * Componentes de UI utilizados nas telas de autenticação.
 * Versão revisada e profissional:
 * - Centralização de texto usando GlyphLayout.
 * - Corte de texto proporcional ao espaço real disponível.
 * - Controle correto de begin/end.
 */
public class UIComponents {

    // ============================================================
    // BOTÃO CUSTOMIZADO (fora do Scene2D)
    // ============================================================
    public static class Botao {
        private final Rectangle rect;
        private final Color bgColor;
        private final Color textColor;
        private final String texto;
        private final BitmapFont font;

        private final GlyphLayout layout = new GlyphLayout();

        public Botao(Rectangle rect, Color bgColor, Color textColor, String texto, BitmapFont font) {
            this.rect = rect;
            this.bgColor = bgColor;
            this.textColor = textColor;
            this.texto = texto;
            this.font = font != null ? font : UIStyle.FONT;
        }

        public void desenhar(ShapeRenderer shape, SpriteBatch batch) {

            // Fundo
            shape.begin(ShapeRenderer.ShapeType.Filled);
            shape.setColor(bgColor);
            shape.rect(rect.x, rect.y, rect.width, rect.height);
            shape.end();

            // Texto
            layout.setText(font, texto);
            float tx = rect.x + (rect.width - layout.width) / 2f;
            float ty = rect.y + (rect.height + layout.height) / 2f;

            batch.begin();
            font.setColor(textColor);
            font.draw(batch, layout, tx, ty);
            batch.end();
        }

        public boolean foiClicado(float x, float y) {
            return rect.contains(x, y);
        }

        public Rectangle getRect() {
            return rect;
        }
    }

    // ============================================================
    // DESENHO DE TEXTO
    // ============================================================
    public static void drawText(SpriteBatch batch, String text, float x, float y, BitmapFont font, Color color) {
        if (text == null || text.isEmpty()) return;

        batch.begin();
        font.setColor(color != null ? color : UIStyle.WHITE);
        font.draw(batch, text, x, y);
        batch.end();
    }

    // ============================================================
    // INPUT BOX COM TEXTO CORTADO CORRETAMENTE
    // ============================================================
    public static void drawInputBox(ShapeRenderer shape, SpriteBatch batch, Rectangle rect, String text, boolean active) {
        Color borderColor = active ? UIStyle.GOLD : UIStyle.WHITE;

        // Caixa
        shape.begin(ShapeRenderer.ShapeType.Line);
        shape.setColor(borderColor);
        shape.rect(rect.x, rect.y, rect.width, rect.height);
        shape.end();

        // Texto
        String display = text != null ? text : "";
        BitmapFont font = UIStyle.FONT;
        GlyphLayout layout = new GlyphLayout();

        float maxWidth = rect.width - 10;

        // Corta o texto pela esquerda até caber
        layout.setText(font, display);
        while (layout.width > maxWidth && display.length() > 1) {
            display = display.substring(1);
            layout.setText(font, display);
        }

        float tx = rect.x + 5;
        float ty = rect.y + rect.height - 6;

        batch.begin();
        font.setColor(UIStyle.WHITE);
        font.draw(batch, display, tx, ty);
        batch.end();
    }
}
