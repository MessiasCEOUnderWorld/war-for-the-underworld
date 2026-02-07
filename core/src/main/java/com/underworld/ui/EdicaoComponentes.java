package com.underworld.client.ui;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.Gdx;
import com.underworld.model.Personagem;

import java.util.HashMap;
import java.util.Map;

public class EdicaoComponentes {

    private static Texture defaultSprite;
    private static Texture botaoTexture;
    private static final Map<String, Texture> cacheSprites = new HashMap<>();

    static {
        // Carrega apenas uma vez
        defaultSprite = new Texture(Gdx.files.internal("assets/personagens/default.png"));
        botaoTexture = new Texture(Gdx.files.internal("assets/ui/botao.png"));
    }

    private static Texture getSprite(Personagem p) {
        try {
            String key = p.getSpriteUrl();
            if (!cacheSprites.containsKey(key)) {
                cacheSprites.put(key, new Texture(Gdx.files.internal("assets/personagens/" + key)));
            }
            return cacheSprites.get(key);

        } catch (Exception e) {
            return defaultSprite;
        }
    }

    public static void drawPersonagemSlot(SpriteBatch batch, Personagem p,
                                          float x, float y, float width, float height) {

        Texture sprite = getSprite(p);
        batch.draw(sprite, x, y, width, height);

        EdicaoEstilo.SMALL_FONT.setColor(EdicaoEstilo.WHITE);
        EdicaoEstilo.SMALL_FONT.draw(batch, "Level: " + p.getNivel(), x + 10, y + 30);
        EdicaoEstilo.SMALL_FONT.draw(batch, "Vida: " + p.getVidaAtual() + "/" + p.getVidaMax(), x + 10, y + 50);
        EdicaoEstilo.SMALL_FONT.draw(batch, "Mana: " + p.getManaAtual() + "/" + p.getManaMax(), x + 10, y + 70);
        EdicaoEstilo.SMALL_FONT.draw(batch, p.getRaca() + " - " + p.getClasse(), x + 10, y + 90);
    }

    public static void drawSlotVazio(SpriteBatch batch, float x, float y, float width, float height) {
        EdicaoEstilo.TITLE_FONT.setColor(EdicaoEstilo.WHITE);
        EdicaoEstilo.TITLE_FONT.draw(batch, "+", x + width / 2 - 10, y + height / 2);
        EdicaoEstilo.SMALL_FONT.draw(batch, "Novo Personagem", x + width / 2 - 70, y + height / 2 + 40);
    }

    public static void drawBotao(SpriteBatch batch, String label, float x, float y, boolean destaque) {

        Color cor = destaque ? EdicaoEstilo.DARK_BLUE : EdicaoEstilo.DARKER_RED;

        batch.setColor(cor);
        batch.draw(botaoTexture, x, y, 180, 40);
        batch.setColor(Color.WHITE);

        EdicaoEstilo.FONT.setColor(EdicaoEstilo.WHITE);
        EdicaoEstilo.FONT.draw(batch, label, x + 40, y + 28);
    }
}
