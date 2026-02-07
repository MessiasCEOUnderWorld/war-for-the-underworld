package com.underworld.game.ui.character;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.underworld.game.entities.jogador.Jogador;

/**
 * Painel principal do Menu de Personagem.
 * Renderiza o container e delega subcomponentes.
 */
public class CharacterPanel {
    private static final float WIDTH = 420f;
    private static final float HEIGHT = Gdx.graphics.getHeight();
    private static final float POS_X = 40f;        // borda esquerda
    private static final float POS_Y = 0f;
    private final Jogador jogador;
    private final ShapeRenderer shapeRenderer;
    // Submódulos
    private final CharacterHeader header;
    private final CharacterStatsBlock statsBlock;
    private final CharacterAttributes attributesBlock;

    public CharacterPanel(Jogador jogador) {
        this.jogador = jogador;
        this.shapeRenderer = new ShapeRenderer();
        this.header = new CharacterHeader(jogador);
        this.statsBlock = new CharacterStatsBlock(10f, 10f, 10f, 10f, jogador); // Ajuste os valores conforme necessário
        this.attributesBlock = new CharacterAttributes(10f, 10f, 10f, 10f, jogador); // Ajuste os valores conforme necessário
    }

    /** Desenha o painel e seus subcomponentes */
    public void render(SpriteBatch batch) {
        drawBackground();
        batch.begin();
        // 1) Cabeçalho (nome, lvl, ícone)
        header.render(batch);
        // 2) Bloco de atributos básicos (HP, MP, Exp)
        statsBlock.render(batch);
        // 3) Atributos detalhados (força, defesa, etc)
        attributesBlock.render(batch);
        batch.end();
    }

    /** Desenha o fundo do painel */
    private void drawBackground() {
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        Color bg = new Color(0.12f, 0.12f, 0.12f, 0.92f);
        shapeRenderer.setColor(bg);
        shapeRenderer.rect(POS_X, POS_Y, WIDTH, HEIGHT);
        shapeRenderer.end();
    }

    /** Verifica se o ponto clicado está dentro do painel */
    public boolean contemPonto(float x, float y) {
        return x >= POS_X && x <= POS_X + WIDTH
                && y >= POS_Y && y <= POS_Y + HEIGHT;
    }
}
