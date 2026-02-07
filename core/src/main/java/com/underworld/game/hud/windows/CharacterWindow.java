package com.underworld.game.hud.windows;

import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.Texture;
import com.underworld.game.entities.jogador.Jogador;
import com.underworld.game.ui.character.CharacterMenu;
import com.underworld.game.ui.character.CharacterHeader;
import com.underworld.game.ui.character.CharacterPanel;
import com.underworld.game.ui.character.CharacterStatsBlock;
import com.underworld.game.ui.character.CharacterAttributes;

/**
 * CharacterWindow atualizado: contêiner principal do personagem.
 * Integra todos os módulos do novo sistema de forma modular e elegante.
 */
public class CharacterWindow extends HudWindow {
    private final Jogador jogador;
    // Menu modular que engloba todos os subcomponentes
    private final CharacterMenu menu;

    public CharacterWindow(Jogador jogador, Texture windowTexture) {
        super("Personagem", 80f, 120f, 450f, 550f, windowTexture);
        this.jogador = jogador;
        // Cria menu principal e passa o jogador
        this.menu = new CharacterMenu(jogador);
        // Inicializa subcomponentes dentro do menu
        this.menu.setHeader(new CharacterHeader(jogador));
        this.menu.setPanel(new CharacterPanel(jogador));
        this.menu.setStatsBlock(new CharacterStatsBlock(10f, 10f, 200f, 150f, jogador));
        this.menu.setAttributesPanel(new CharacterAttributes(10f, 10f, 200f, 150f, jogador));
    }

    @Override
    protected void renderContent(Batch batch) {
        if (jogador == null) return;
        // O CharacterMenu já cuida de renderizar:
        // - Header
        // - StatsBlock
        // - Panel
        // - AttributesPanel
        menu.render((SpriteBatch) batch);
    }

    /** Exposição de API auxiliar caso precise manipular o menu externamente */
    public CharacterMenu getMenu() {
        return menu;
    }
}
