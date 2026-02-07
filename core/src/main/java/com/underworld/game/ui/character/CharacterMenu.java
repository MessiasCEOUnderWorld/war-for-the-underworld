package com.underworld.game.ui.character;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.underworld.game.entities.jogador.Jogador;

/**
 * Tela/Overlay do Menu de Personagem
 * Controla abrir/fechar, desenhar fundo, capturar input e chamar o painel.
 */
public class CharacterMenu {
    private boolean ativo = false;
    private final Jogador jogador;
    private CharacterPanel panel;
    private CharacterHeader header;
    private CharacterStatsBlock statsBlock;
    private CharacterAttributes attributesPanel;
    private final ShapeRenderer shapeRenderer;
    // tecla padrão pra abrir (C)
    private int toggleKey = Input.Keys.C;

    public CharacterMenu(Jogador jogador) {
        this.jogador = jogador;
        this.panel = new CharacterPanel(jogador);
        this.shapeRenderer = new ShapeRenderer();
    }

    /** Liga/desliga o menu */
    public void toggle() {
        ativo = !ativo;
    }

    /** Força fechar */
    public void fechar() {
        ativo = false;
    }

    /** Define outra tecla para abrir/fechar */
    public void setToggleKey(int key) {
        this.toggleKey = key;
    }

    /** Define o header do menu */
    public void setHeader(CharacterHeader header) {
        this.header = header;
    }

    /** Define o painel do menu */
    public void setPanel(CharacterPanel panel) {
        this.panel = panel;
    }

    /** Define o bloco de stats do menu */
    public void setStatsBlock(CharacterStatsBlock statsBlock) {
        this.statsBlock = statsBlock;
    }

    /** Define o painel de atributos do menu */
    public void setAttributesPanel(CharacterAttributes attributesPanel) {
        this.attributesPanel = attributesPanel;
    }

    /** Deve ser chamado no MapScreen.render() */
    public void update(float delta) {
        if (Gdx.input.isKeyJustPressed(toggleKey)) {
            toggle();
        }
        if (!ativo) return;
        // Fecha se clicar fora do painel
        if (Gdx.input.justTouched()) {
            float x = Gdx.input.getX();
            float y = Gdx.graphics.getHeight() - Gdx.input.getY();
            if (!panel.contemPonto(x, y)) {
                fechar();
            }
        }
    }

    /** Desenha overlay + painel */
    public void render(SpriteBatch batch) {
        if (!ativo) return;
        // 1) fundo escuro semi-transparente
        drawOverlay();
        // 2) header (se existir)
        if (header != null) {
            header.render(batch);
        }
        // 3) painel do menu
        panel.render(batch);
        // 4) stats block (se existir)
        if (statsBlock != null) {
            statsBlock.render(batch);
        }
        // 5) attributes panel (se existir)
        if (attributesPanel != null) {
            attributesPanel.render(batch);
        }
    }

    /** Overlay preto transparente */
    private void drawOverlay() {
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        shapeRenderer.setColor(new Color(0, 0, 0, 0.55f));
        shapeRenderer.rect(0, 0, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
        shapeRenderer.end();
    }

    public boolean isAtivo() {
        return ativo;
    }
}
