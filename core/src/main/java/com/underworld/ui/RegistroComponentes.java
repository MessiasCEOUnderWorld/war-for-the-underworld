package com.underworld.ui;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.ui.TextField;

/**
 * RegistroComponentes
 * Fábrica de componentes simples que usa RegistroEstilo para estilos.
 * Coloque esse arquivo em: core/src/main/java/com/underworld/ui/RegistroComponentes.java
 */
public class RegistroComponentes {

    // LABELS
    public static Label criarLabel(String texto) {
        Label.LabelStyle estilo = new Label.LabelStyle();
        estilo.font = RegistroEstilo.FONT;
        estilo.fontColor = RegistroEstilo.WHITE;
        return new Label(texto, estilo);
    }

    public static Label criarLabelPequena(String texto) {
        Label.LabelStyle estilo = new Label.LabelStyle();
        estilo.font = RegistroEstilo.SMALL_FONT;
        estilo.fontColor = RegistroEstilo.GRAY;
        return new Label(texto, estilo);
    }

    public static Label criarTitulo(String texto) {
        Label.LabelStyle estilo = new Label.LabelStyle();
        estilo.font = RegistroEstilo.TITLE_FONT;
        estilo.fontColor = RegistroEstilo.GOLD;
        return new Label(texto, estilo);
    }

    // BOTÕES
    public static TextButton criarBotao(String texto) {
        TextButton.TextButtonStyle estilo = new TextButton.TextButtonStyle();
        estilo.font = RegistroEstilo.FONT;
        estilo.fontColor = RegistroEstilo.WHITE;
        return new TextButton(texto, estilo);
    }

    public static TextButton criarBotaoPequeno(String texto) {
        TextButton.TextButtonStyle estilo = new TextButton.TextButtonStyle();
        estilo.font = RegistroEstilo.SMALL_FONT;
        estilo.fontColor = RegistroEstilo.WHITE;
        return new TextButton(texto, estilo);
    }

    // INPUT
    public static TextField criarInput(String placeholder) {
        TextField.TextFieldStyle estilo = new TextField.TextFieldStyle();
        estilo.font = RegistroEstilo.FONT;
        estilo.fontColor = Color.WHITE;
        TextField tf = new TextField("", estilo);
        tf.setMessageText(placeholder);
        return tf;
    }
}
