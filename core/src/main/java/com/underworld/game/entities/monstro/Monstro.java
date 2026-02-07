package com.underworld.game.entities;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;

/**
 * Representa monstros e inimigos comuns do jogo
 */
public class Monstro extends Entities {

    private int dano;
    private int defesa;
    private String spritePath;

    // =====================================================
    // CONSTRUTOR
    // =====================================================
    public Monstro(String nome, int hp, int dano, int defesa) {
        super();
        this.nome = nome;
        this.hp = this.maxHp = hp;
        this.dano = dano;
        this.defesa = defesa;
        carregarSpritePadrao("assets/monstros/default.png");
    }

    // =====================================================
    // SPRITE
    // =====================================================
    private void carregarSpritePadrao(String path) {
        if (path == null || path.isEmpty()) path = "assets/monstros/default.png";
        try {
            Texture tex = new Texture(Gdx.files.internal(path));
            setSpriteTexture(tex);
            this.spritePath = path;
            Gdx.app.log("Monstro", "Sprite carregado: " + path);
        } catch (Exception e) {
            Gdx.app.error("Monstro", "Falha ao carregar sprite: " + path + ". Usando default.", e);
            try {
                Texture tex = new Texture(Gdx.files.internal("assets/monstros/default.png"));
                setSpriteTexture(tex);
                this.spritePath = "assets/monstros/default.png";
            } catch (Exception ex) {
                Gdx.app.error("Monstro", "Falha ao carregar sprite default!", ex);
            }
        }
    }

    public void setSprite(String caminho) {
        carregarSpritePadrao(caminho);
    }

    public String getSpritePath() { return spritePath; }

    // =====================================================
    // GETTERS / SETTERS
    // =====================================================
    public int getDano() { return dano; }
    public void setDano(int dano) { this.dano = dano; }

    public int getDefesa() { return defesa; }
    public void setDefesa(int defesa) { this.defesa = defesa; }

    // =====================================================
    // UPDATE
    // =====================================================
    public void update(float delta) {
        // Aqui podem entrar lógicas de AI ou movimentação
    }
}
