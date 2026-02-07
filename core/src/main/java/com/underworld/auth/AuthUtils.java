package com.underworld.auth;

import com.underworld.ui.UIStyle;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Dialog;
import com.badlogic.gdx.scenes.scene2d.ui.Label;


/**
 * Utilidades para mensagens de autenticação.
 * Equivalente ao utils.py.
 */
public class AuthUtils {

    /**
     * Exibe uma mensagem na tela (Dialog) se houver Stage, ou loga no console caso contrário.
     */
    public static void mostrarMensagem(String mensagem, Stage stage, Color cor, int tempoMs) {
        String texto = String.valueOf(mensagem);

        if (stage != null) {
            Dialog d = new Dialog("", UIStyle.skin());
            Label label = new Label(texto, UIStyle.skin());
            if (cor != null) {
                label.setColor(cor);
            }
            d.text(label);
            d.show(stage);

            // fechamento automático
            Gdx.app.postRunnable(() -> {
                new Thread(() -> {
                    try {
                        Thread.sleep(Math.max(tempoMs, 500));
                    } catch (InterruptedException ignored) {}
                    Gdx.app.postRunnable(d::hide);
                }).start();
            });
        } else {
            Gdx.app.log("INFO", texto);
        }
    }

    public static void mostrarMensagem(String mensagem, Stage stage) {
        mostrarMensagem(mensagem, stage, UIStyle.WHITE, 1500);
    }
}
