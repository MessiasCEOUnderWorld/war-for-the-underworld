package com.underworld.game.entities;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;

/**
 * ENTITIES (BASE)
 * Classe fundamental para qualquer entidade do jogo:
 * Jogador, NPC, Monstro, Interativos etc.
 *
 * Agora padronizada para:
 * - Lazy-load de sprites
 * - Sistema universal de atributos
 * - Detecção de colisão consistente
 * - Flags essenciais para o novo sistema de interações
 * - Preparada para extensões futuras (Animation, Components)
 */
public class Entities {

    // =====================================================
    // POSIÇÃO / TAMANHO / SPRITE
    // =====================================================
    protected float x, y;

    protected float width = 64f;
    protected float height = 64f;

    protected Texture sprite;
    protected String nome = "Entidade";

    // =====================================================
    // ATRIBUTOS UNIVERSAIS
    // =====================================================
    protected int hp = 100;
    protected int maxHp = 100;
    protected int mp = 50;
    protected int maxMp = 50;
    protected int exp = 0;
    protected int maxExp = 500;
    protected int nivel = 1;
    protected boolean morto = false;

    // =====================================================
    // FLAGS ESSENCIAIS PARA A NOVA ARQUITETURA
    // =====================================================
    protected boolean visivel = true;
    protected boolean interagivel = false;
    protected float interactionRange = 48f;

    // =====================================================
    // CONSTRUTOR
    // =====================================================
    public Entities() {
        // Construtor vazio intencional
    }

    // =====================================================
    // SPRITE (LAZY LOAD)
    // =====================================================
    public void setSprite(Texture sprite) {
        this.sprite = sprite;
        if (sprite != null) {
            this.width = sprite.getWidth();
            this.height = sprite.getHeight();
        }
    }

    /** Método compatível com antigos setSpriteTexture() */
    public void setSpriteTexture(Texture tex) {
        setSprite(tex);
    }

    public Texture getSprite() {
        return sprite;
    }

    public void draw(SpriteBatch batch) {
        if (!visivel) return;
        if (batch != null && sprite != null) {
            batch.draw(sprite, x, y, width, height);
        }
    }

    // =====================================================
    // COLISÃO
    // =====================================================
    public Rectangle getBoundingRectangle() {
        return new Rectangle(x, y, width, height);
    }

    // =====================================================
    // POSIÇÃO
    // =====================================================
    public float getX() { return x; }
    public float getY() { return y; }

    public void setX(float x) { this.x = x; }
    public void setY(float y) { this.y = y; }

    public void setPosition(float x, float y) { this.x = x; this.y = y; }

    public Vector2 getCenter() {
        return new Vector2(x + width * 0.5f, y + height * 0.5f);
    }

    // =====================================================
    // TAMANHO
    // =====================================================
    public float getWidth() { return width; }
    public float getHeight() { return height; }

    public void setSize(float width, float height) { this.width = width; this.height = height; }

    // =====================================================
    // NOME
    // =====================================================
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    // =====================================================
    // ATRIBUTOS (HP / MP / EXP / STATUS)
    // =====================================================
    public int getHp() { return hp; }
    public int getMaxHp() { return maxHp; }
    public void setHp(int hp) { this.hp = Math.max(0, Math.min(hp, maxHp)); morto = (this.hp <= 0); }
    public void setMaxHp(int maxHp) { this.maxHp = Math.max(1, maxHp); if (hp > this.maxHp) hp = this.maxHp; }

    public int getMp() { return mp; }
    public int getMaxMp() { return maxMp; }
    public void setMp(int mp) { this.mp = Math.max(0, Math.min(mp, maxMp)); }
    public void setMaxMp(int maxMp) { this.maxMp = Math.max(0, maxMp); if (mp > this.maxMp) mp = this.maxMp; }

    public int getExp() { return exp; }
    public int getMaxExp() { return maxExp; }
    public void setExp(int exp) { this.exp = Math.max(0, exp); }
    public void setMaxExp(int maxExp) { this.maxExp = Math.max(1, maxExp); }

    public int getNivel() { return nivel; }
    public void setNivel(int nivel) { this.nivel = Math.max(1, nivel); }

    public boolean isMorto() { return morto || hp <= 0; }
    public void setMorto(boolean morto) { this.morto = morto; }

    // =====================================================
    // FLAGS / INTERAÇÃO
    // =====================================================
    public boolean isVisivel() { return visivel; }
    public void setVisivel(boolean visivel) { this.visivel = visivel; }

    public boolean isInteragivel() { return interagivel; }
    public void setInteragivel(boolean interagivel) { this.interagivel = interagivel; }

    public float getInteractionRange() { return interactionRange; }
    public void setInteractionRange(float interactionRange) { this.interactionRange = interactionRange; }
}
