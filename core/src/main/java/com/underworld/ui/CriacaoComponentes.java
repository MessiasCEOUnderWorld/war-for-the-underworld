package com.underworld.client.ui;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;

/**
 * Versão otimizada sem leaks de textura.
 * Todas as texturas são carregadas UMA VEZ e reutilizadas.
 */
public class CriacaoComponentes {

    // -------- TEXTURAS CACHHEADAS --------
    private static final Texture INPUT_BOX = new Texture("assets/ui/input_box.png");
    private static final Texture SELECT_BOX = new Texture("assets/ui/select_box.png");
    private static final Texture CHECKBOX = new Texture("assets/ui/checkbox.png");
    private static final Texture CHECKMARK = new Texture("assets/ui/checkmark.png");
    private static final Texture BOTAO = new Texture("assets/ui/botao.png");

    // -------- CAMPOS DE TEXTO --------
    public static void drawCampoTexto(SpriteBatch batch, String label, String value, float x, float y, boolean active) {
        CriacaoEstilo.FONT.setColor(CriacaoEstilo.WHITE);
        CriacaoEstilo.FONT.draw(batch, label, x, y + 50);

        Color borderColor = active ? CriacaoEstilo.GOLD : CriacaoEstilo.WHITE;
        batch.setColor(borderColor);
        batch.draw(INPUT_BOX, x, y, 300, 40);
        batch.setColor(Color.WHITE);

        CriacaoEstilo.FONT.setColor(CriacaoEstilo.GOLD);
        CriacaoEstilo.FONT.draw(batch, value, x + 10, y + 28);
    }

    // -------- CAMPOS DE SELEÇÃO --------
    public static void drawCampoSelecao(SpriteBatch batch, String label, String value, float x, float y, boolean active) {
        CriacaoEstilo.FONT.setColor(CriacaoEstilo.WHITE);
        CriacaoEstilo.FONT.draw(batch, label, x, y + 50);

        Color borderColor = active ? CriacaoEstilo.GOLD : CriacaoEstilo.WHITE;
        batch.setColor(borderColor);
        batch.draw(SELECT_BOX, x, y, 200, 30);
        batch.setColor(Color.WHITE);

        CriacaoEstilo.FONT.setColor(value != null ? CriacaoEstilo.GOLD : CriacaoEstilo.WHITE);
        CriacaoEstilo.FONT.draw(batch, value != null ? value : "Selecione", x + 10, y + 22);
    }

    // -------- CHECKBOX --------
    public static void drawCheckbox(SpriteBatch batch, String label, boolean ativo, float x, float y) {
        batch.setColor(CriacaoEstilo.WHITE);
        batch.draw(CHECKBOX, x, y, 20, 20);
        batch.setColor(Color.WHITE);

        if (ativo) {
            batch.draw(CHECKMARK, x, y, 20, 20);
        }

        CriacaoEstilo.FONT.setColor(CriacaoEstilo.WHITE);
        CriacaoEstilo.FONT.draw(batch, label, x + 30, y + 18);
    }

    // -------- BOTÃO --------
    public static void drawBotao(SpriteBatch batch, String label, float x, float y, boolean destaque) {
        Color cor = destaque ? CriacaoEstilo.DARK_BLUE : CriacaoEstilo.DARKER_RED;
        batch.setColor(cor);
        batch.draw(BOTAO, x, y, 180, 40);
        batch.setColor(Color.WHITE);

        CriacaoEstilo.FONT.setColor(CriacaoEstilo.WHITE);
        CriacaoEstilo.FONT.draw(batch, label, x + 40, y + 28);
    }

    // -------- LIBERAÇÃO (OPCIONAL) --------
    public static void dispose() {
        INPUT_BOX.dispose();
        SELECT_BOX.dispose();
        CHECKBOX.dispose();
        CHECKMARK.dispose();
        BOTAO.dispose();
    }
}
