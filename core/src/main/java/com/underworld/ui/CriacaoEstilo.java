package com.underworld.client.ui;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;

public class CriacaoEstilo {

    public static final Color WHITE = new Color(1f, 1f, 1f, 1f);
    public static final Color GOLD = new Color(0.78f, 0.63f, 0.24f, 1f);
    public static final Color DARK_BLUE = new Color(0.08f, 0.16f, 0.24f, 1f);
    public static final Color DARKER_RED = new Color(0.24f, 0.06f, 0.06f, 1f);
    public static final Color ERROR_RED = new Color(1f, 0.3f, 0.3f, 1f);

    public static BitmapFont FONT;
    public static BitmapFont SMALL_FONT;
    public static BitmapFont TITLE_FONT;

    private static final String FONT_PATH = "fonts/consolas.ttf";

    static {
        carregarFontes();
    }

    private static void carregarFontes() {
        FreeTypeFontGenerator generator = new FreeTypeFontGenerator(Gdx.files.internal(FONT_PATH));
        FreeTypeFontGenerator.FreeTypeFontParameter params = new FreeTypeFontGenerator.FreeTypeFontParameter();

        // Fonte padrão
        params.size = 22;
        FONT = generator.generateFont(params);

        // Fonte menor
        params.size = 16;
        SMALL_FONT = generator.generateFont(params);

        // Fonte título
        params.size = 28;
        params.borderWidth = 1;
        TITLE_FONT = generator.generateFont(params);

        generator.dispose();
    }
}
