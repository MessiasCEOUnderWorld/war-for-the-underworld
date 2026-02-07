package com.underworld.game;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.utils.Align;

import java.util.List;

/**
 * Sistema simples de diálogos para NPCs.
 */
public class Dialog {

    private final List<String> falas;
    private int indice = 0;
    private boolean ativo = true;

    private final BitmapFont fonte;
    private final Texture caixaFundo;
    private final GlyphLayout layout = new GlyphLayout();

    public Dialog(List<String> falas) {
        this.falas = falas != null ? falas : List.of("...");
        this.fonte = new BitmapFont();
        this.fonte.setColor(Color.WHITE);
        this.fonte.getData().setScale(1.2f); // aumenta legibilidade
        this.caixaFundo = new Texture("assets/ui/dialog_box.png");
    }

    public boolean isAtivo() {
        return ativo;
    }

    public void avancar() {
        indice++;
        if (indice >= falas.size()) {
            ativo = false;
        }
    }

    public void processarInput() {
        if (ativo && Gdx.input.isKeyJustPressed(Input.Keys.SPACE)) {
            avancar();
        }
    }

    public void render(SpriteBatch batch) {
        if (!ativo || indice >= falas.size()) return;

        float largura = Gdx.graphics.getWidth() - 40;
        float altura = 100;
        float x = 20;
        float y = 20;

        batch.setColor(1, 1, 1, 0.9f);
        batch.draw(caixaFundo, x, y, largura, altura);
        batch.setColor(Color.WHITE);

        String texto = falas.get(indice);
        layout.setText(fonte, texto, Color.WHITE, largura - 40, Align.left, true);

        fonte.draw(batch, layout, x + 20, y + altura - 20);
    }

    public void dispose() {
        fonte.dispose();
        caixaFundo.dispose();
    }
}
