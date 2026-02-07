package com.underworld.client.ui;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;

public class EdicaoEstilo {

    // Paleta de Cores
    public static final Color WHITE = new Color(1f, 1f, 1f, 1f);
    public static final Color DARK_BLUE = new Color(0.08f, 0.16f, 0.24f, 1f);
    public static final Color GOLD = new Color(0.78f, 0.63f, 0.24f, 1f);
    public static final Color DARKER_RED = new Color(0.24f, 0.06f, 0.06f, 1f);
    public static final Color BACKGROUND = new Color(0.12f, 0.12f, 0.12f, 1f);

    // Fontes padronizadas
    public static BitmapFont FONT;
    public static BitmapFont SMALL_FONT;
    public static BitmapFont TITLE_FONT;

    static {
        carregarFontes();
    }

    private static void carregarFontes() {
        FreeTypeFontGenerator generator =
            new FreeTypeFontGenerator(Gdx.files.internal("assets/fonts/consolas.ttf"));

        FreeTypeFontGenerator.FreeTypeFontParameter param = new FreeTypeFontGenerator.FreeTypeFontParameter();
        param.characters = FreeTypeFontGenerator.DEFAULT_CHARS;
        param.kerning = true;
        param.flip = false;
        param.borderColor = Color.BLACK;
        param.borderWidth = 0.8f;
        param.minFilter = com.badlogic.gdx.graphics.Texture.TextureFilter.Linear;
        param.magFilter = com.badlogic.gdx.graphics.Texture.TextureFilter.Linear;

        // Fonte principal
        param.size = 22;
        param.borderWidth = 0.6f;
        FONT = generator.generateFont(param);

        // Fonte menor
        param.size = 16;
        param.borderWidth = 0.5f;
        SMALL_FONT = generator.generateFont(param);

        // Fonte de títulos
        param.size = 28;
        param.borderWidth = 1.1f;
        TITLE_FONT = generator.generateFont(param);

        generator.dispose();
    }

    public static void dispose() {
        FONT.dispose();
        SMALL_FONT.dispose();
        TITLE_FONT.dispose();
    }
}
