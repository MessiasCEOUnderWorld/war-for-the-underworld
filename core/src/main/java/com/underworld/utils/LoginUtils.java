package com.underworld.client.utils;

import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;

public class LoginUtils {

    public static void mostrarMensagem(SpriteBatch batch, BitmapFont font, String mensagem, float x, float y, Color cor) {
        font.setColor(cor);
        font.draw(batch, mensagem, x, y);
    }
}
