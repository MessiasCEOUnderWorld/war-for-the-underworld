package com.underworld.data;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;

/**
 * Representa o jogador no cliente.
 * O cliente só envia inputs de movimento e exibe o estado recebido do servidor.
 */
public class PlayerEntity {

    private float x = 100;
    private float y = 100;
    private Texture sprite;

    private String name = "";
    private String race = "";
    private String charClass = "";
    private String faction = "";

    public PlayerEntity() {
        sprite = new Texture(Gdx.files.internal("assets/placeholders/player.png"));
    }

    /**
     * No update, apenas detecta inputs e envia ao servidor
     */
    public void update() {
        boolean up = Gdx.input.isKeyPressed(Input.Keys.W);
        boolean down = Gdx.input.isKeyPressed(Input.Keys.S);
        boolean left = Gdx.input.isKeyPressed(Input.Keys.A);
        boolean right = Gdx.input.isKeyPressed(Input.Keys.D);

        // Enviar input para o servidor
        sendMovementInputToServer(up, down, left, right);
    }

    private void sendMovementInputToServer(boolean up, boolean down, boolean left, boolean right) {
        // Aqui você chamaria o ApiClient ou WebSocket para enviar os inputs
        // Servidor vai calcular a nova posição real
    }

    /**
     * Atualiza a posição recebida do servidor
     */
    public void setPosition(float x, float y) {
        this.x = x;
        this.y = y;
    }

    public void draw(SpriteBatch batch) {
        batch.begin();
        batch.draw(sprite, x, y, 40, 40);
        batch.end();
    }

    // Getters e setters (sem alteração)
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getRace() { return race; }
    public void setRace(String race) { this.race = race; }
    public String getCharClass() { return charClass; }
    public void setCharClass(String charClass) { this.charClass = charClass; }
    public String getFaction() { return faction; }
    public void setFaction(String faction) { this.faction = faction; }

    public void dispose() {
        if (sprite != null) sprite.dispose();
    }
}
