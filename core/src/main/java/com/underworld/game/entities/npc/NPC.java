package com.underworld.game.entities.npc;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.maps.MapProperties;
import com.badlogic.gdx.math.Rectangle;
import com.underworld.game.entities.Entities;
import com.underworld.game.interactions.InteractionTargetClient;

import java.util.List;
import java.util.Map;

/**
 * NPC padronizado com o novo sistema de Entidades + Interações.
 */
public class NPC extends Entities implements InteractionTargetClient {

    private List<String> dialogos;
    private String questId;
    private MapProperties propriedades;

    private String spritePath;
    private String interactionType = "dialogo";

    // ID único para logs, diálogos e referência interna
    private final String id = "npc_" + System.nanoTime();

    // =====================================================
    // CONSTRUTORES
    // =====================================================

    public NPC() {
        super();
        this.nome = "NPC";
        this.interagivel = true;
        this.interactionRange = 48f;
        inicializarAtributosPadrao();
        carregarSpritePadrao("assets/npcs/default.png");
    }

    public NPC(float x, float y, Map<String, Object> atributos, String spritePath) {
        super();
        this.setPosition(x, y);
        aplicarAtributos(atributos);
        this.interagivel = true;
        this.interactionRange = 48f;
        carregarSpritePadrao(spritePath);
    }

    // =====================================================
    // SPRITE
    // =====================================================

    private void carregarSpritePadrao(String path) {
        if (path == null || path.isEmpty()) path = "assets/npcs/default.png";
        try {
            Texture tex = new Texture(Gdx.files.internal(path));
            setSprite(tex);
            this.spritePath = path;
            Gdx.app.log("NPC", "Sprite carregado: " + path);
        } catch (Exception e) {
            Gdx.app.error("NPC", "Falha ao carregar sprite: " + path + ". Usando default.", e);
            try {
                Texture tex = new Texture(Gdx.files.internal("assets/npcs/default.png"));
                setSprite(tex);
                this.spritePath = "assets/npcs/default.png";
            } catch (Exception ex) {
                Gdx.app.error("NPC", "Falha ao carregar sprite default!", ex);
            }
        }
    }

    public void setSprite(String caminho) {
        carregarSpritePadrao(caminho);
    }

    public String getSpritePath() { return spritePath; }

    // =====================================================
    // ATRIBUTOS
    // =====================================================

    private void inicializarAtributosPadrao() {
        this.hp = 100;
        this.maxHp = 100;
        this.mp = 0;
        this.maxMp = 0;
        this.exp = 0;
        this.maxExp = 0;
    }

    public void aplicarAtributos(Map<String, Object> atributos) {
        if (atributos == null) {
            inicializarAtributosPadrao();
            return;
        }
        this.nome = safeGetString(atributos, "nome", "NPC");
        this.hp = safeGetInt(atributos, "hp", 100);
        this.maxHp = safeGetInt(atributos, "maxHp", 100);
        this.mp = safeGetInt(atributos, "mp", 0);
        this.maxMp = safeGetInt(atributos, "maxMp", 0);
        this.exp = safeGetInt(atributos, "exp", 0);
        this.maxExp = safeGetInt(atributos, "maxExp", 0);
    }

    // =====================================================
    // DIALOGOS / QUESTS
    // =====================================================

    public List<String> getDialogos() { return dialogos; }
    public void setDialogos(List<String> dialogos) { this.dialogos = dialogos; }

    public String getQuestId() { return questId; }
    public void setQuestId(String questId) { this.questId = questId; }

    public MapProperties getPropriedades() { return propriedades; }
    public void setPropriedades(MapProperties propriedades) { this.propriedades = propriedades; }

    public String obterPrimeiroDialogo() {
        if (dialogos == null || dialogos.isEmpty()) return "...";
        return dialogos.get(0);
    }

    // =====================================================
    // INTERAÇÃO
    // =====================================================

    public Rectangle getBoundingRectangle() { return super.getBoundingRectangle(); }

    @Override
    public void onInteract() {
        if (dialogos != null && !dialogos.isEmpty()) {
            System.out.println("[NPC] " + nome + " diz: " + dialogos.get(0));
        } else {
            System.out.println("[NPC] " + nome + " não tem diálogos configurados.");
        }
        if (questId != null) {
            System.out.println("[NPC] Este NPC possui quest: " + questId);
        }
    }

    @Override
    public boolean isInteractable() { return this.interagivel; }

    public String getInteractionText() { return "Falar com " + nome; }

    public float getInteractionRange() { return this.interactionRange; }

    @Override
    public String getId() { return id; }

    // =====================================================
    // GETTERS / SETTERS EXTRAS
    // =====================================================

    public String getInteractionType() { return interactionType; }
    public void setInteractionType(String type) { this.interactionType = type; }

    public boolean isInteragivel() { return interagivel; }
    public void setInteragivel(boolean interagivel) { this.interagivel = interagivel; }

    public void setInteractionRange(float range) { this.interactionRange = range; }

    public void playLocalEffect() {
        // Pode implementar efeito visual local ao interagir, se quiser
    }

    public void update(float delta) {
        // Atualizações do NPC (se necessário, AI ou animações)
    }

    // =====================================================
    // HELPERS
    // =====================================================

    private String safeGetString(Map<String, Object> map, String key, String fallback) {
        Object value = map.get(key);
        return (value instanceof String s && !s.isEmpty()) ? s : fallback;
    }

    private int safeGetInt(Map<String, Object> map, String key, int fallback) {
        Object value = map.get(key);
        if (value instanceof Number n) return n.intValue();
        try { return Integer.parseInt(value.toString()); } catch (Exception e) { return fallback; }
    }
}
