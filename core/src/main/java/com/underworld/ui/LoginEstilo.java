package com.underworld.client.ui;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;
import com.badlogic.gdx.Gdx;

public class LoginEstilo {

    public static final Color WHITE = new Color(1f, 1f, 1f, 1f);
    public static final Color BLACK = new Color(0f, 0f, 0f, 1f);
    public static final Color DARK_BLUE = new Color(0.08f, 0.16f, 0.24f, 1f);
    public static final Color GOLD = new Color(0.78f, 0.63f, 0.24f, 1f);
    public static final Color DARKER_RED = new Color(0.24f, 0.06f, 0.06f, 1f);

    public static BitmapFont FONT;
    public static BitmapFont TITLE_FONT;

    static {
        FreeTypeFontGenerator generator =
                new FreeTypeFontGenerator(Gdx.files.internal("assets/fonts/consolas.ttf"));

        FreeTypeFontGenerator.FreeTypeFontParameter p1 =
                new FreeTypeFontGenerator.FreeTypeFontParameter();
        p1.size = 22;
        p1.borderWidth = 0.6f;
        p1.magFilter = com.badlogic.gdx.graphics.Texture.TextureFilter.Linear;
        p1.minFilter = com.badlogic.gdx.graphics.Texture.TextureFilter.Linear;

        FONT = generator.generateFont(p1);

        FreeTypeFontGenerator.FreeTypeFontParameter p2 =
                new FreeTypeFontGenerator.FreeTypeFontParameter();
        p2.size = 28;
        p2.borderWidth = 1.0f;
        p2.magFilter = com.badlogic.gdx.graphics.Texture.TextureFilter.Linear;
        p2.minFilter = com.badlogic.gdx.graphics.Texture.TextureFilter.Linear;

        TITLE_FONT = generator.generateFont(p2);

        generator.dispose();
    }
}
