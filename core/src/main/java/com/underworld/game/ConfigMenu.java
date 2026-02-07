package com.underworld.game;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.utils.viewport.ScreenViewport;

/**
 * Menu de Configurações em janela flutuante.
 * Agora não aparece automaticamente; deve ser aberto com abrir().
 */
public class ConfigMenu implements Screen {

    public interface ConfigCallback {
        void onLogout();
        void onTelaPersonagens();
        void onOpcoes();
        void onSair();
    }

    private final ConfigCallback callback;
    private Stage stage;
    private Skin skin;
    private Window window;
    private boolean ativo = false; // só renderiza quando true

    public ConfigMenu(ConfigCallback callback) {
        this.callback = callback;
        inicializar();
    }

    /** Inicializa todos os componentes, mas não ativa ainda */
    private void inicializar() {
        stage = new Stage(new ScreenViewport());
        skin = new Skin(Gdx.files.internal("uiskin.json")); // precisa do uiskin.json do LibGDX

        window = new Window("Configurações", skin);
        window.setSize(400, 300);
        window.setPosition(Gdx.graphics.getWidth() / 2f - 200, Gdx.graphics.getHeight() / 2f - 150);
        window.setMovable(true);

        TextButton logoutBtn = new TextButton("Logout", skin);
        TextButton personagensBtn = new TextButton("Tela de Personagens", skin);
        TextButton opcoesBtn = new TextButton("Opções do Jogo", skin);
        TextButton sairBtn = new TextButton("Sair do Jogo", skin);

        // Listeners
        logoutBtn.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, com.badlogic.gdx.scenes.scene2d.Actor actor) {
                callback.onLogout();
                fechar();
            }
        });

        personagensBtn.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, com.badlogic.gdx.scenes.scene2d.Actor actor) {
                callback.onTelaPersonagens();
                fechar();
            }
        });

        opcoesBtn.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, com.badlogic.gdx.scenes.scene2d.Actor actor) {
                callback.onOpcoes();
            }
        });

        sairBtn.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, com.badlogic.gdx.scenes.scene2d.Actor actor) {
                callback.onSair();
            }
        });

        // Layout
        window.row().pad(10);
        window.add(logoutBtn).width(300).height(40).row();
        window.add(personagensBtn).width(300).height(40).row();
        window.add(opcoesBtn).width(300).height(40).row();
        window.add(sairBtn).width(300).height(40).row();

        stage.addActor(window);
    }

    /** Abre o menu e ativa input */
    public void abrir() {
        ativo = true;
        Gdx.input.setInputProcessor(stage);
    }

    /** Fecha o menu */
    public void fechar() {
        ativo = false;
    }

    @Override
    public void show() {
        // Não faz nada; inicialização já ocorreu no construtor
    }

    @Override
    public void render(float delta) {
        if (!ativo) return; // só desenha se estiver ativo

        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glClearColor(0.1f, 0.1f, 0.1f, 0.8f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        stage.act(delta);
        stage.draw();
    }

    @Override public void resize(int width, int height) { stage.getViewport().update(width, height, true); }
    @Override public void pause() {}
    @Override public void resume() {}
    @Override public void hide() {}
    @Override
    public void dispose() {
        stage.dispose();
        skin.dispose();
    }
}
