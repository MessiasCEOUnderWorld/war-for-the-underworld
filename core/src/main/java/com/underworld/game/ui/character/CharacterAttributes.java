package com.underworld.game.ui.character;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Rectangle;
import com.underworld.game.entities.jogador.Jogador;

public class CharacterAttributes {
    private final Rectangle bounds;
    private final BitmapFont font;
    private Jogador jogador;

    public CharacterAttributes(float x, float y, float width, float height, Jogador jogador) {
        this.bounds = new Rectangle(x, y, width, height);
        this.font = new BitmapFont();
        this.font.setColor(Color.WHITE);
        this.jogador = jogador;
    }

    public void setJogador(Jogador jogador) {
        this.jogador = jogador;
    }

    public void render(SpriteBatch batch) {
        if (jogador == null) return;
        float lineY = bounds.y + bounds.height - 20;
        font.draw(batch, "Atributos Detalhados", bounds.x + 10, lineY);
        lineY -= 25;
        font.draw(batch, "HP: " + jogador.getHp() + " / " + jogador.getMaxHp(), bounds.x + 10, lineY);
        lineY -= 20;
        font.draw(batch, "Mana: " + jogador.getMp() + " / " + jogador.getMaxMp(), bounds.x + 10, lineY);
        lineY -= 20;
        font.draw(batch, "XP: " + jogador.getExp() + " / " + jogador.getMaxExp(), bounds.x + 10, lineY);
        lineY -= 20;
        font.draw(batch, "Crítico: " + jogador.getChanceCritico() + "%", bounds.x + 10, lineY);
        lineY -= 20;
        font.draw(batch, "Vel. Ataque: " + jogador.getVelocidadeAtaque(), bounds.x + 10, lineY);
        lineY -= 20;
        font.draw(batch, "Vel. Movimento: " + jogador.getVelocidadeMovimento(), bounds.x + 10, lineY);
        lineY -= 20;
        font.draw(batch, "Regen HP: " + jogador.getRegenHp(), bounds.x + 10, lineY);
        lineY -= 20;
        font.draw(batch, "Regen Mana: " + jogador.getRegenMp(), bounds.x + 10, lineY);
    }

    public Rectangle getBounds() {
        return bounds;
    }
}
