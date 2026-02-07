package com.underworld.game.ui.character;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Rectangle;
import com.underworld.game.entities.jogador.Jogador;

public class CharacterStatsBlock {
    private final Rectangle bounds;
    private final BitmapFont font;
    private Jogador jogador;

    public CharacterStatsBlock(float x, float y, float width, float height, Jogador jogador) {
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
        font.draw(batch, "Atributos", bounds.x + 10, lineY);
        lineY -= 25;
        font.draw(batch, "Força: " + jogador.getForca(), bounds.x + 10, lineY);
        lineY -= 20;
        font.draw(batch, "Agilidade: " + jogador.getAgilidade(), bounds.x + 10, lineY);
        lineY -= 20;
        font.draw(batch, "Inteligência: " + jogador.getInteligencia(), bounds.x + 10, lineY);
        lineY -= 20;
        font.draw(batch, "Vitalidade: " + jogador.getVitalidade(), bounds.x + 10, lineY);
        lineY -= 20;
        font.draw(batch, "Defesa: " + jogador.getDefesa(), bounds.x + 10, lineY);
        lineY -= 20;
        font.draw(batch, "Atk Power: " + jogador.getPoderAtaque(), bounds.x + 10, lineY);
        lineY -= 20;
        font.draw(batch, "Speed: " + jogador.getVelocidade(), bounds.x + 10, lineY);
    }

    public Rectangle getBounds() {
        return bounds;
    }
}
