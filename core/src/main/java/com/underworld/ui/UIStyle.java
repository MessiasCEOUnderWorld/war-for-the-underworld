package com.underworld.ui;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;

/**
 * Estilo global compartilhado pelo cliente.
 * Serve como base para telas internas e menus gerais.
 */
public class UIStyle {

    // Paleta unificada
    public static final Color WHITE = new Color(1f, 1f, 1f, 1f);
    public static final Color BLACK = new Color(0f, 0f, 0f, 1f);
    public static final Color DARK_BLUE = new Color(0.08f, 0.16f, 0.24f, 1f);
    public static final Color GOLD = new Color(0.78f, 0.63f, 0.24f, 1f);
    public static final Color DARKER_RED = new Color(0.24f, 0.06f, 0.06f, 1f);
    public static final Color GRAY = new Color(0.7f, 0.7f, 0.7f, 1f);

    // Fontes globais
    public static BitmapFont FONT;
    public static BitmapFont SMALL_FONT;
    public static BitmapFont TITLE_FONT;

    // Skin global
    private static Skin skin;

    static {
        // Fonte padrão do projeto (mesma usada nos outros módulos)
        FreeTypeFontGenerator generator = new FreeTypeFontGenerator(
                Gdx.files.internal("assets/fonts/consolas.ttf")
        );

        // Fonte normal
        FreeTypeFontGenerator.FreeTypeFontParameter param = new FreeTypeFontGenerator.FreeTypeFontParameter();
        param.size = 22;
        FONT = generator.generateFont(param);

        // Fonte pequena
        FreeTypeFontGenerator.FreeTypeFontParameter smallParam = new FreeTypeFontGenerator.FreeTypeFontParameter();
        smallParam.size = 16;
        SMALL_FONT = generator.generateFont(smallParam);

        // Fonte de título
        FreeTypeFontGenerator.FreeTypeFontParameter titleParam = new FreeTypeFontGenerator.FreeTypeFontParameter();
        titleParam.size = 32;
        titleParam.borderWidth = 1;
        TITLE_FONT = generator.generateFont(titleParam);

        generator.dispose();
    }

    /** Carrega skin global do LibGDX */
    public static Skin skin() {
        if (skin == null) {
            skin = new Skin(Gdx.files.internal("ui/uiskin.json"));
        }
        return skin;
    }

    /** Libera memória de fontes e skin */
    public static void dispose() {
        if (FONT != null) FONT.dispose();
        if (SMALL_FONT != null) SMALL_FONT.dispose();
        if (TITLE_FONT != null) TITLE_FONT.dispose();
        if (skin != null) {
            skin.dispose();
            skin = null;
        }
    }
}
