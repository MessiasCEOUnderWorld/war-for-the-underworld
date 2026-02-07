package com.underworld.game.ui.menus;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.utils.Align;
import com.underworld.game.ui.core.GameMenu;

/**
 * MenuEsc — menu de pausa/escape.
 *
 * Ajustes:
 * - Render/Update continuam via GameMenu (render(batch,camera) e update(delta)).
 * - Clique com mouse: handleClick(x,y) seleciona opção e executa.
 * - Consumo opcional: se clicar dentro do fundo, consome o clique mesmo se não acertar opção.
 */
public class MenuEsc implements GameMenu {

    private boolean visible;

    private final Texture fundo;
    private final BitmapFont fonte;

    // Opções do menu
    private final String[] opcoes = {"Retornar ao Jogo", "Seleção de Personagem", "Sair do Jogo"};
    private int opcaoSelecionada = 0;

    // Centro do menu (screen-space)
    private float centerX;
    private float centerY;

    // Dimensões do painel
    private static final float PANEL_W = 500f;
    private static final float PANEL_H = 360f;
    private static final float PANEL_HALF_W = PANEL_W / 2f;
    private static final float PANEL_HALF_H = PANEL_H / 2f;

    // Layout helpers (reuso para evitar GC)
    private final GlyphLayout tmpLayout = new GlyphLayout();
    private final GlyphLayout tituloLayout = new GlyphLayout();

    // Listener de ações externas
    public interface MenuListener {
        void onCharacterSelect();
        void onQuit();
    }

    private final MenuListener listener;

    public MenuEsc(MenuListener listener) {
        this.listener = listener;

        this.fundo = new Texture(Gdx.files.internal("ui/menus/fundo_menu_esc.png"));

        this.fonte = new BitmapFont();
        this.fonte.getData().setScale(1.6f);
        this.fonte.setColor(Color.WHITE);

        this.visible = false;
    }

    @Override
    public boolean isVisible() {
        return visible;
    }

    @Override
    public void setVisible(boolean visible) {
        this.visible = visible;
    }

    @Override
    public void render(Batch batch, OrthographicCamera camera) {
        if (!visible) return;

        float width = Gdx.graphics.getWidth();
        float height = Gdx.graphics.getHeight();

        centerX = width / 2f;
        centerY = height / 2f;

        // Fundo
        batch.setColor(1f, 1f, 1f, 0.92f);
        batch.draw(fundo, centerX - PANEL_HALF_W, centerY - PANEL_HALF_H, PANEL_W, PANEL_H);
        batch.setColor(Color.WHITE);

        // Título
        tituloLayout.setText(fonte, "MENU DO JOGO", Color.GOLD, 0, Align.center, false);
        fonte.draw(batch, tituloLayout, centerX, centerY + 130);

        // Opções
        for (int i = 0; i < opcoes.length; i++) {
            Color cor = (i == opcaoSelecionada) ? Color.SKY : Color.WHITE;
            fonte.setColor(cor);

            tmpLayout.setText(fonte, opcoes[i]);
            float x = centerX - tmpLayout.width / 2f;
            float y = centerY + 40 - (i * 60);
            fonte.draw(batch, tmpLayout, x, y);
        }

        fonte.setColor(Color.WHITE);
    }

    @Override
    public void update(float delta) {
        if (!visible) return;

        if (Gdx.input.isKeyJustPressed(Input.Keys.UP)) {
            opcaoSelecionada = (opcaoSelecionada - 1 + opcoes.length) % opcoes.length;

        } else if (Gdx.input.isKeyJustPressed(Input.Keys.DOWN)) {
            opcaoSelecionada = (opcaoSelecionada + 1) % opcoes.length;

        } else if (Gdx.input.isKeyJustPressed(Input.Keys.ENTER)) {
            executarOpcao();
        }
    }

    @Override
    public void dispose() {
        fundo.dispose();
        fonte.dispose();
    }

    public void toggle() {
        visible = !visible;
    }

    public boolean handleClick(float x, float y) {
        if (!visible) return false;

        if (!containsPanel(x, y)) {
            visible = false;
            return true;
        }

        for (int i = 0; i < opcoes.length; i++) {
            if (hitOption(i, x, y)) {
                opcaoSelecionada = i;
                executarOpcao();
                return true;
            }
        }

        return true;
    }

    private boolean containsPanel(float x, float y) {
        float left = centerX - PANEL_HALF_W;
        float right = centerX + PANEL_HALF_W;
        float bottom = centerY - PANEL_HALF_H;
        float top = centerY + PANEL_HALF_H;
        return x >= left && x <= right && y >= bottom && y <= top;
    }

    private boolean hitOption(int i, float x, float y) {
        tmpLayout.setText(fonte, opcoes[i]);

        float textX = centerX - tmpLayout.width / 2f;
        float textY = centerY + 40 - (i * 60);

        float padX = 18f;
        float padY = 14f;

        float left = textX - padX;
        float right = textX + tmpLayout.width + padX;

        float bottom = textY - tmpLayout.height - padY;
        float top = textY + padY;

        return x >= left && x <= right && y >= bottom && y <= top;
    }

    private void executarOpcao() {
        switch (opcaoSelecionada) {
            case 0:
                visible = false; // retornar ao jogo
                break;

            case 1:
                visible = false; // fecha o menu antes de trocar tela
                if (listener != null) listener.onCharacterSelect();
                break;

            case 2:
                visible = false; // fecha o menu antes de sair
                if (listener != null) listener.onQuit();
                break;
        }
    }
}
