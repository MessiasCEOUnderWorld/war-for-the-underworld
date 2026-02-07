package com.underworld.game.ui.character;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.underworld.game.entities.jogador.Jogador;

public class CharacterHeader {
    private final Jogador jogador;
    private final BitmapFont fontTitle;
    private final BitmapFont fontSub;
    private Texture portrait;
    private static final float ICON_SIZE = 82f;
    private static final float BOX_WIDTH = 420f;
    private static final float BOX_HEIGHT = 120f;
    private static final float POS_X = 20f;
    private static final float POS_Y = Gdx.graphics.getHeight() - 140f;

    public CharacterHeader(Jogador jogador) {
        this.jogador = jogador;
        // fontes
        fontTitle = new BitmapFont();
        fontSub = new BitmapFont();
        fontTitle.setColor(Color.WHITE);
        fontSub.setColor(Color.LIGHT_GRAY);
        try {
            // por enquanto usa o próprio sprite do jogador como portrait
            portrait = new Texture(Gdx.files.internal(jogador.getSpritePath()));
        } catch (Exception e) {
            Gdx.app.error("CharacterHeader", "Falha ao carregar portrait. Usando fallback.");
            portrait = new Texture(Gdx.files.internal("assets/personagens/default.png"));
        }
    }

    /**
     * Renderiza o cabeçalho
     */
    public void render(SpriteBatch batch) {
        // BACKGROUND (usado para separar visualmente)
        ShapeRenderer sr = new ShapeRenderer();
        sr.begin(ShapeRenderer.ShapeType.Filled);
        sr.setColor(new Color(0f, 0f, 0f, 0.25f));
        sr.rect(POS_X, POS_Y - BOX_HEIGHT, BOX_WIDTH, BOX_HEIGHT);
        sr.end();
        // --------------------------------------
        // PORTRAIT (quadrado por enquanto)
        // --------------------------------------
        float iconX = POS_X + 20;
        float iconY = POS_Y - ICON_SIZE - 20;
        batch.draw(portrait, iconX, iconY, ICON_SIZE, ICON_SIZE);
        // --------------------------------------
        // TEXTOS
        // --------------------------------------
        float textX = iconX + ICON_SIZE + 20;
        float textY = POS_Y - 25;
        String nome = jogador.getNomeReal();
        String level = "Level " + jogador.getNivel();
        fontTitle.getData().setScale(1.2f);
        fontSub.getData().setScale(0.95f);
        fontTitle.draw(batch, nome, textX, textY);
        fontSub.draw(batch, level, textX, textY - 28);
    }
}
