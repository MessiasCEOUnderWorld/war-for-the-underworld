package com.underworld.game.entities.jogador;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.underworld.game.entities.Entities;

import java.util.Map;
import java.util.UUID;

/**
 * Jogador — implementação compatível com MapScreen, HUDs e UI.
 */
public class Jogador extends Entities {

    private final String id = "player_" + UUID.randomUUID();

    private float x = 0f;
    private float y = 0f;

    private Texture sprite;
    private String spritePath;

    private float width = 32f;
    private float height = 48f;

    // Identidade
    private String nome = "Jogador";
    private String nomeReal = "Desconhecido";
    private String classe = "Guerreiro";
    private String raca = "Humano";
    private String genero = "Masculino";

    // Progressão
    private int level = 1;
    private int exp = 0;

    // Vida / Mana
    private int hp = 100;
    private int maxHp = 100;
    private int mp = 50;
    private int maxMp = 50;

    // Atributos
    private int forca = 10;
    private int agilidade = 10;
    private int inteligencia = 10;
    private int vitalidade = 10;
    private int defesa = 10;
    private int poderAtaque = 10;
    private int velocidade = 10;
    private int chanceCritico = 5;

    private int velocidadeAtaque = 10;
    private int velocidadeMovimento = 10;
    private int regenHp = 1;
    private int regenMp = 1;

    private float interactionRange = 48f;
    private boolean disposed = false;

    // ----------------------------
    // Construtores
    // ----------------------------
    public Jogador() {
        super();
    }

    public Jogador(float x, float y, Map<String, Object> data) {
        super();
        this.x = x;
        this.y = y;
        if (data != null) applyData(data);
    }

    // ----------------------------
    // Dados externos
    // ----------------------------
    private void applyData(Map<String, Object> data) {
        // Logs de diagnóstico: provam se o Map chega “capado” (sem pos_x/pos_y)
        try {
            Gdx.app.log("Jogador", "Chaves recebidas no applyData: " + data.keySet());
            Gdx.app.log("Jogador", "Raw pos_x=" + data.get("pos_x") + " pos_y=" + data.get("pos_y")
                    + " x=" + data.get("x") + " y=" + data.get("y")
                    + " ultima_posicao=" + data.get("ultima_posicao"));
        } catch (Throwable ignored) {}

        if (data.get("nome") instanceof String s) nome = s;
        if (data.get("nomeReal") instanceof String s) nomeReal = s;
        if (data.get("classe") instanceof String s) classe = s;
        if (data.get("raca") instanceof String s) raca = s;
        if (data.get("genero") instanceof String s) genero = s;

        // ✅ POSIÇÃO: robusta contra diferenças de parser/tipo/estrutura
        Float parsedX = readFloat(data, "pos_x");
        Float parsedY = readFloat(data, "pos_y");

        // fallback antigo (alguns fluxos podem usar x/y)
        if (parsedX == null) parsedX = readFloat(data, "x");
        if (parsedY == null) parsedY = readFloat(data, "y");

        // fallback: ultima_posicao {x,y} se vier como Map
        if ((parsedX == null || parsedY == null) && data.get("ultima_posicao") instanceof Map<?, ?> up) {
            @SuppressWarnings("unchecked")
            Map<String, Object> ultima = (Map<String, Object>) up;
            if (parsedX == null) parsedX = readFloat(ultima, "x");
            if (parsedY == null) parsedY = readFloat(ultima, "y");
        }

        if (parsedX != null) x = parsedX;
        if (parsedY != null) y = parsedY;

        // Log final (sem afetar gameplay)
        Gdx.app.log("Jogador", "Posição aplicada do servidor: x=" + x + " y=" + y);

        // Sprite: suporta sprite_url (padrão do teu backend)
        if (data.get("sprite_url") instanceof String s) carregarSprite(s);
        // fallback opcional (caso algum fluxo use outro nome)
        else if (data.get("sprite") instanceof String s) carregarSprite(s);
        else if (data.get("spritePath") instanceof String s) carregarSprite(s);
    }

    /**
     * Lê número de um Map aceitando:
     * - Number (Integer/Long/Double/Float)
     * - String numérica ("6400", "6200")
     */
    private Float readFloat(Map<String, Object> map, String key) {
        Object v = map.get(key);
        if (v == null) return null;

        if (v instanceof Number n) return n.floatValue();

        if (v instanceof String s) {
            try {
                return Float.parseFloat(s.trim());
            } catch (Throwable ignored) {
                return null;
            }
        }
        return null;
    }

    // ----------------------------
    // Movimento / posição (API extra, não quebra nada)
    // ----------------------------
    public void setPosition(float x, float y) {
        this.x = x;
        this.y = y;
    }

    public void translate(float dx, float dy) {
        this.x += dx;
        this.y += dy;
    }

    // ----------------------------
    // Render (NÃO controla batch)
    // ----------------------------
    public void render(SpriteBatch batch) {
        if (sprite == null || disposed) return;
        batch.draw(sprite, x - width / 2f, y - height / 2f);
    }

    // ----------------------------
    // Sprite
    // ----------------------------
    public void carregarSprite(String path) {
        try {
            if (sprite != null) sprite.dispose();
            sprite = new Texture(Gdx.files.internal(path));
            spritePath = path;
            width = sprite.getWidth();
            height = sprite.getHeight();
            Gdx.app.log("Jogador", "Sprite carregado: " + path);
        } catch (Exception e) {
            Gdx.app.error("Jogador", "Erro carregando sprite: " + path, e);
        }
    }

    // ----------------------------
    // Getters usados por HUD/UI
    // ----------------------------
    public String getId() { return id; }

    public float getX() { return x; }
    public float getY() { return y; }

    public String getNome() { return nome; }
    public String getNomeReal() { return nomeReal; }
    public String getClasse() { return classe; }
    public String getRaca() { return raca; }
    public String getGenero() { return genero; }

    public int getLevel() { return level; }
    public int getExp() { return exp; }

    public int getHp() { return hp; }
    public int getMaxHp() { return maxHp; }
    public int getMp() { return mp; }
    public int getMaxMp() { return maxMp; }

    public int getForca() { return forca; }
    public int getAgilidade() { return agilidade; }
    public int getInteligencia() { return inteligencia; }
    public int getVitalidade() { return vitalidade; }
    public int getDefesa() { return defesa; }
    public int getPoderAtaque() { return poderAtaque; }
    public int getVelocidade() { return velocidade; }
    public int getChanceCritico() { return chanceCritico; }

    public int getVelocidadeAtaque() { return velocidadeAtaque; }
    public int getVelocidadeMovimento() { return velocidadeMovimento; }
    public int getRegenHp() { return regenHp; }
    public int getRegenMp() { return regenMp; }

    public String getSpritePath() { return spritePath; }

    // ----------------------------
    // Mundo / interação
    // ----------------------------
    public Rectangle getBoundingRectangle() {
        return new Rectangle(x - width / 2f, y - height / 2f, width, height);
    }

    public Vector2 getWorldPosition() {
        return new Vector2(x, y);
    }

    public boolean isInteractable() { return true; }
    public String getInteractionText() { return nomeReal; }
    public float getInteractionRange() { return interactionRange; }

    // ----------------------------
    // Dispose
    // ----------------------------
    public void dispose() {
        if (disposed) return;
        disposed = true;
        if (sprite != null) sprite.dispose();
        sprite = null;
    }
}
