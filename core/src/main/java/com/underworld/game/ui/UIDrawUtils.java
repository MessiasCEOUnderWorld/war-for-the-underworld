package com.underworld.game.ui;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.Gdx;

/**
 * Utilitários de desenho de texto e caixas de input.
 * Equivalente ao draw_utils.py.
 */
public class UIDrawUtils {

    public static final Color WHITE = new Color(1, 1, 1, 1);
    public static final Color GOLD = new Color(200/255f, 160/255f, 60/255f, 1);

    private static final BitmapFont FONT = new BitmapFont(Gdx.files.internal("fonts/default.fnt")); // fonte padrão

    /**
     * Desenha texto na tela.
     */
    public static void drawText(SpriteBatch batch, String text, float x, float y, Color color) {
        if (text == null || text.isEmpty()) return;
        FONT.setColor(color);
        FONT.draw(batch, text, x, y);
    }

    /**
     * Desenha uma caixa de input simples (placeholder).
     * Em LibGDX normalmente usamos Scene2D UI (TextField), mas aqui deixamos utilitário básico.
     */
    public static void drawInputBox(SpriteBatch batch, String text, float x, float y, boolean active) {
        Color color = active ? GOLD : WHITE;
        FONT.setColor(color);
        FONT.draw(batch, text != null ? text : "", x + 5, y + 20);
    }
}
