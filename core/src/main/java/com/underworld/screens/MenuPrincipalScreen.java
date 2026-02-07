package com.underworld.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.scenes.scene2d.*;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.underworld.Main;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;

/**
 * Tela principal do jogo (menu de opções).
 * Agora com Scene2D UI, estilo épico e abas de configuração.
 */
public class MenuPrincipalScreen implements Screen {

    public interface MenuCallback {
        void onApply();
        void onQuit();
    }

    private final Main game;
    private final MenuCallback callback;
    private Stage stage;
    private Skin skin;
    private Texture backgroundTex;
    private Image backgroundImg;

    // ✅ CORREÇÃO: Construtor que aceita Main
    public MenuPrincipalScreen(Main game) {
        this.game = game;
        this.callback = new MenuCallback() {
            @Override
            public void onApply() {
                System.out.println("[INFO] Configurações aplicadas (espelho).");
                // ✅ CORREÇÃO: Usa setScreen em vez de método estático
                game.setScreen(new LoginScreen(game));
            }

            @Override
            public void onQuit() {
                Gdx.app.exit();
            }
        };
    }

    /**
     * ✅ CORREÇÃO: Método estático atualizado
     */
    public static void exibir(Main game, Object config) {
        System.out.println("[INFO] Exibindo MenuPrincipalScreen...");
        // ✅ CORREÇÃO: Usa construtor correto
        game.setScreen(new MenuPrincipalScreen(game));
    }

    @Override
    public void show() {
        stage = new Stage(new ScreenViewport());
        
        // ✅ CORREÇÃO: Fallback se skin não existir
        try {
            skin = new Skin(Gdx.files.internal("ui/uiskin.json"));
        } catch (Exception e) {
            // Fallback para skin padrão do LibGDX
            skin = new Skin();
            // Configurações básicas de fallback
            Label.LabelStyle labelStyle = new Label.LabelStyle();
            labelStyle.font = new com.badlogic.gdx.graphics.g2d.BitmapFont();
            skin.add("default", labelStyle);
            
            TextButton.TextButtonStyle buttonStyle = new TextButton.TextButtonStyle();
            buttonStyle.font = new com.badlogic.gdx.graphics.g2d.BitmapFont();
            buttonStyle.up = skin.newDrawable("white", Color.DARK_GRAY);
            buttonStyle.down = skin.newDrawable("white", Color.GRAY);
            skin.add("default", buttonStyle);
        }
        
        Gdx.input.setInputProcessor(stage);

        // Fundo épico
        try {
            backgroundTex = new Texture(Gdx.files.internal("assets/backgrounds/menu_bg.jpg"));
            backgroundImg = new Image(backgroundTex);
            backgroundImg.setFillParent(true);
            stage.addActor(backgroundImg);
        } catch (Exception e) {
            Gdx.app.error("MenuPrincipal", "Erro ao carregar background", e);
        }

        // Layout principal
        Table root = new Table(skin);
        root.setFillParent(true);
        stage.addActor(root);

        Label titulo = new Label("UnderWorld MMORPG", skin);
        titulo.setColor(Color.GOLD);

        // Cria abas
        TabbedPane tabs = new TabbedPane(skin);

        // Aba Vídeo
        Table videoTab = new Table(skin);
        videoTab.add(new Label("Resolução:", skin)).left().pad(5);
        SelectBox<String> resolucao = new SelectBox<>(skin);
        resolucao.setItems("1280x720", "1600x900", "1920x1080", "2560x1440");
        resolucao.setSelected("1920x1080");
        videoTab.add(resolucao).width(200).pad(5).row();

        videoTab.add(new Label("Qualidade Gráfica:", skin)).left().pad(5);
        SelectBox<String> qualidade = new SelectBox<>(skin);
        qualidade.setItems("Baixa", "Média", "Alta", "Ultra");
        qualidade.setSelected("Alta");
        videoTab.add(qualidade).width(200).pad(5).row();

        // Aba Som
        Table somTab = new Table(skin);
        somTab.add(new Label("Volume Música:", skin)).left().pad(5);
        Slider volMusica = new Slider(0f, 1f, 0.05f, false, skin);
        volMusica.setValue(0.4f);
        somTab.add(volMusica).width(200).pad(5).row();

        somTab.add(new Label("Volume Efeitos:", skin)).left().pad(5);
        Slider volEfeitos = new Slider(0f, 1f, 0.05f, false, skin);
        volEfeitos.setValue(0.7f);
        somTab.add(volEfeitos).width(200).pad(5).row();

        // Aba Controles
        Table controlesTab = new Table(skin);
        controlesTab.add(new Label("Configuração de Teclas e Atalhos", skin)).pad(10);

        // Aba Gameplay
        Table gameplayTab = new Table(skin);
        gameplayTab.add(new Label("Opções de Jogabilidade", skin)).pad(10);

        // Adiciona abas
        tabs.addTab("Vídeo", videoTab);
        tabs.addTab("Som", somTab);
        tabs.addTab("Controles", controlesTab);
        tabs.addTab("Gameplay", gameplayTab);

        // Botões principais
        TextButton aplicarBtn = new TextButton("Aplicar", skin);
        TextButton quitBtn = new TextButton("Sair", skin);

        // Montagem
        root.add(titulo).padBottom(40).row();
        root.add(tabs.getTable()).expand().fill().pad(20).row();
        root.add(aplicarBtn).width(260).height(60).pad(10).row();
        root.add(quitBtn).width(260).height(60).pad(10).row();

        // Icones sociais no rodapé
        try {
            Texture fbTex = new Texture(Gdx.files.internal("assets/icons/facebook.png"));
            ImageButton fbBtn = new ImageButton(new TextureRegionDrawable(new TextureRegion(fbTex)));
            fbBtn.addListener(new ClickListener() {
                @Override
                public void clicked(InputEvent event, float x, float y) {
                    game.abrirFacebook();
                }
            });

            Texture discordTex = new Texture(Gdx.files.internal("assets/icons/discord.png"));
            ImageButton discordBtn = new ImageButton(new TextureRegionDrawable(new TextureRegion(discordTex)));
            discordBtn.addListener(new ClickListener() {
                @Override
                public void clicked(InputEvent event, float x, float y) {
                    Gdx.net.openURI("https://discord.gg/ZsNvMpcUUT");
                }
            });

            Table bottom = new Table();
            bottom.bottom().left();
            bottom.setFillParent(true);
            bottom.add(fbBtn).size(48).pad(10);
            bottom.add(discordBtn).size(48).pad(10);
            stage.addActor(bottom);
        } catch (Exception e) {
            Gdx.app.error("MenuPrincipal", "Erro ao carregar ícones sociais", e);
        }

        // Listeners
        aplicarBtn.addListener(new ChangeListener() {
            @Override public void changed(ChangeEvent event, Actor actor) {
                callback.onApply();
            }
        });

        quitBtn.addListener(new ChangeListener() {
            @Override public void changed(ChangeEvent event, Actor actor) {
                callback.onQuit();
            }
        });

        // ESC volta para tela inicial
        stage.addListener(new InputListener() {
            @Override
            public boolean keyDown(InputEvent event, int keycode) {
                if (keycode == Input.Keys.ESCAPE) {
                    callback.onApply();
                    return true;
                }
                return false;
            }
        });
    }

    @Override
    public void render(float delta) {
        Gdx.gl.glClearColor(0, 0, 0, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        stage.act(delta);
        stage.draw();
    }

    @Override 
    public void resize(int width, int height) {
        stage.getViewport().update(width, height, true);
    }
    
    @Override 
    public void pause() {}
    
    @Override 
    public void resume() {}
    
    @Override 
    public void hide() {}

    @Override
    public void dispose() {
        if (stage != null) stage.dispose();
        if (skin != null) skin.dispose();
        if (backgroundTex != null) backgroundTex.dispose();
    }

    /**
     * Classe auxiliar simples para abas (tabs).
     */
    private static class TabbedPane {
        private final Table container;
        private final ButtonGroup<TextButton> buttons;
        private final Table content;
        private final Skin skin;

        public TabbedPane(Skin skin) {
            this.skin = skin;
            container = new Table(skin);
            buttons = new ButtonGroup<>();
            content = new Table(skin);
            container.top().center();
        }

        public void addTab(String title, final Table tabContent) {
            final TextButton tabBtn = new TextButton(title, skin);
            buttons.add(tabBtn);
            container.add(tabBtn).pad(5);
            if (buttons.getButtons().size == 1) {
                tabBtn.setChecked(true);
                content.clear();
                content.add(tabContent).expand().fill();
            }
            tabBtn.addListener(new ChangeListener() {
                @Override
                public void changed(ChangeEvent event, Actor actor) {
                    if (tabBtn.isChecked()) {
                        content.clear();
                        content.add(tabContent).expand().fill();
                    }
                }
            });
        }

        public Table getTable() {
            Table wrapper = new Table(skin);
            wrapper.add(container).center().row();
            wrapper.add(content).expand().fill().row();
            return wrapper;
        }
    }
}