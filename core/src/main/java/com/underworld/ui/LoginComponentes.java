package com.underworld.client.ui;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;

public class LoginComponentes {

    private static final Texture INPUT_BOX = new Texture("assets/ui/input_box.png");
    private static final Texture BUTTON_BOX = new Texture("assets/ui/botao.png");

    /**
     * Desenha texto simples com cor e fonte customizável.
     */
    public static void drawText(SpriteBatch batch, BitmapFont font, String text, float x, float y, Color color) {
        font.setColor(color);
        font.draw(batch, text, x, y);
    }

    /**
     * Campo de entrada de texto (input) seguindo padrão das outras UIs.
     */
    public static void drawInput(SpriteBatch batch, String label, String value, float x, float y, boolean active) {
        BitmapFont font = LoginEstilo.FONT;

        // Label
        font.setColor(LoginEstilo.WHITE);
        font.draw(batch, label, x, y + 48);

        // Box
        Color borderColor = active ? LoginEstilo.GOLD : LoginEstilo.WHITE;
        batch.setColor(borderColor);
        batch.draw(INPUT_BOX, x, y, 260, 38);
        batch.setColor(Color.WHITE);

        // Value
        font.setColor(LoginEstilo.GOLD);
        font.draw(batch, value != null ? value : "", x + 12, y + 26);
    }

    /**
     * Botão padrão do sistema de login.
     */
    public static void drawButton(SpriteBatch batch, String label, float x, float y, boolean primary) {
        Color cor = primary ? LoginEstilo.DARK_BLUE : LoginEstilo.DARKER_RED;

        batch.setColor(cor);
        batch.draw(BUTTON_BOX, x, y, 200, 40);
        batch.setColor(Color.WHITE);

        LoginEstilo.FONT.setColor(LoginEstilo.WHITE);
        LoginEstilo.FONT.draw(batch, label, x + 60, y + 26);
    }
}
