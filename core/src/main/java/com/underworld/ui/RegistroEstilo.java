package com.underworld.ui;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;

/**
 * RegistroEstilo
 * Apenas fontes e cores globais. Carregado uma vez.
 */
public class RegistroEstilo {

    public static final Color WHITE      = new Color(1f, 1f, 1f, 1f);
    public static final Color BLACK      = new Color(0f, 0f, 0f, 1f);
    public static final Color DARK_BLUE  = new Color(0.08f, 0.16f, 0.24f, 1f);
    public static final Color GOLD       = new Color(0.78f, 0.63f, 0.24f, 1f);
    public static final Color DARKER_RED = new Color(0.24f, 0.06f, 0.06f, 1f);
    public static final Color GRAY       = new Color(0.7f, 0.7f, 0.7f, 1f);

    public static BitmapFont FONT;
    public static BitmapFont SMALL_FONT;
    public static BitmapFont TITLE_FONT;

    static {
        FreeTypeFontGenerator generator =
                new FreeTypeFontGenerator(Gdx.files.internal("assets/fonts/consolas.ttf"));

        FreeTypeFontGenerator.FreeTypeFontParameter params =
                new FreeTypeFontGenerator.FreeTypeFontParameter();

        // Fonte padrão
        params.size = 22;
        params.borderWidth = 0;
        FONT = generator.generateFont(params);

        // Fonte menor
        params.size = 16;
        params.borderWidth = 0;
        SMALL_FONT = generator.generateFont(params);

        // Fonte para títulos
        params.size = 28;
        params.borderWidth = 1;
        TITLE_FONT = generator.generateFont(params);

        generator.dispose();
    }
}
