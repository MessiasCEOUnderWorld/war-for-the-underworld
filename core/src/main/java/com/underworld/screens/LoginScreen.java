package com.underworld.screens;

import com.underworld.Main;
import com.underworld.services.Session;
import com.underworld.auth.AuthFlow;
import com.underworld.data.Usuario;
import com.underworld.ui.UIStyle;
import com.underworld.sound.SoundManager;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.scenes.scene2d.*;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.graphics.g2d.TextureRegion;

import java.util.Map;

public class LoginScreen implements Screen {

    private final Main game;
    private Stage stage;
    private Skin skin;
    private Texture backgroundTex;
    private Image backgroundImg;

    public LoginScreen(Main game) {
        this.game = game;
    }

    @Override
    public void show() {
        stage = new Stage(new ScreenViewport());
        skin = UIStyle.skin();
        Gdx.input.setInputProcessor(stage);

        try {
            SoundManager.tocarMusica("assets/sounds/cave_ambience.ogg", true);
            SoundManager.setVolumeMusica(0.4f);
        } catch (Exception ignored) {}

        try {
            backgroundTex = new Texture(Gdx.files.internal("assets/backgrounds/login_bg.jpg"));
        } catch (Exception e) {
            try {
                backgroundTex = new Texture(Gdx.files.internal("backgrounds/login_bg.jpg"));
            } catch (Exception e2) {
                backgroundTex = null;
            }
        }
        if (backgroundTex != null) {
            backgroundImg = new Image(backgroundTex);
            backgroundImg.setFillParent(true);
            stage.addActor(backgroundImg);
        }

        Table table = new Table(skin);
        table.setFillParent(true);
        table.center();

        Label titulo = new Label("Cliente Alpha-Teste", skin);
        titulo.setColor(Color.GOLD);

        final TextField usernameField = new TextField("", skin);
        final TextField passwordField = new TextField("", skin);
        passwordField.setPasswordMode(true);
        passwordField.setPasswordCharacter('*');

        Label userLabel = new Label("Usuário", skin);
        Label passLabel = new Label("Senha", skin);

        TextButton loginBtn = new TextButton("Login", skin);
        TextButton criarBtn = new TextButton("Criar Conta", skin);
        TextButton sairBtn = new TextButton("Sair", skin);

        table.add(titulo).colspan(2).padBottom(30).row();
        table.add(userLabel).left().pad(5);
        table.add(usernameField).width(250).pad(5).row();
        table.add(passLabel).left().pad(5);
        table.add(passwordField).width(250).pad(5).row();
        table.add(loginBtn).colspan(2).width(250).padTop(15).row();
        table.add(criarBtn).colspan(2).width(250).padTop(10).row();
        table.add(sairBtn).colspan(2).width(250).padTop(10).row();

        stage.addActor(table);

        Table bottomLeft = new Table();
        bottomLeft.bottom().left();
        bottomLeft.setFillParent(true);

        try {
            Texture fbTex = new Texture(Gdx.files.internal("assets/icons/facebook.png"));
            ImageButton fbBtn = new ImageButton(new TextureRegionDrawable(new TextureRegion(fbTex)));
            fbBtn.addListener(new ClickListener() {
                @Override public void clicked(InputEvent event, float x, float y) {
                    game.abrirFacebook();
                }
            });
            bottomLeft.add(fbBtn).size(48).pad(15);
        } catch (Exception ignored) {}

        try {
            Texture discordTex = new Texture(Gdx.files.internal("assets/icons/discord.png"));
            ImageButton discordBtn = new ImageButton(new TextureRegionDrawable(new TextureRegion(discordTex)));
            discordBtn.addListener(new ClickListener() {
                @Override public void clicked(InputEvent event, float x, float y) {
                    Gdx.net.openURI("https://discord.gg/ZsNvMpcUUT");
                }
            });
            bottomLeft.add(discordBtn).size(48).pad(15);
        } catch (Exception ignored) {}

        try {
            Texture instaTex = new Texture(Gdx.files.internal("assets/icons/instagram.png"));
            ImageButton instaBtn = new ImageButton(new TextureRegionDrawable(new TextureRegion(instaTex)));
            instaBtn.addListener(new ClickListener() {
                @Override public void clicked(InputEvent event, float x, float y) {
                    Gdx.net.openURI("https://www.instagram.com/underworldmmo/");
                }
            });
            bottomLeft.add(instaBtn).size(48).pad(15);
        } catch (Exception ignored) {}

        stage.addActor(bottomLeft);

        Table topRight = new Table();
        topRight.top().right();
        topRight.setFillParent(true);

        try {
            Texture gearTex = new Texture(Gdx.files.internal("assets/icons/gear.png"));
            ImageButton gearBtn = new ImageButton(new TextureRegionDrawable(new TextureRegion(gearTex)));
            gearBtn.addListener(new ClickListener() {
                @Override public void clicked(InputEvent event, float x, float y) {
                    game.abrirMenuPrincipal();
                }
            });
            topRight.add(gearBtn).size(48).pad(15);
            stage.addActor(topRight);
        } catch (Exception ignored) {}

        stage.setKeyboardFocus(usernameField);

        loginBtn.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                executarLogin(usernameField.getText().trim(), passwordField.getText());
            }
        });

        criarBtn.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                game.abrirCriacaoConta();
            }
        });

        sairBtn.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                Gdx.app.exit();
            }
        });

        stage.addListener(new InputListener() {
            @Override
            public boolean keyDown(InputEvent event, int keycode) {
                if (keycode == Input.Keys.ENTER) {
                    executarLogin(usernameField.getText().trim(), passwordField.getText());
                    return true;
                }
                return false;
            }
        });

        Gdx.app.log("LoginScreen", "Tela de login carregada");
    }


    private void executarLogin(String username, String password) {

        if (username == null || username.isEmpty() || password == null || password.isEmpty()) {
            mostrarPopup("Preencha usuário e senha", Color.RED);
            return;
        }

        Map<String, Object> resultado = null;

        try {
            resultado = AuthFlow.login(username, password);

            if (resultado != null) {
                Gdx.app.log("LoginScreen", "Resposta servidor (crua): " + resultado.toString());
            } else {
                Gdx.app.error("LoginScreen", "Resultado do login NULL. Possível falha de rede.");
            }

        } catch (Exception e) {
            Gdx.app.error("LoginScreen", "Erro ao executar login", e);
            mostrarPopup("Falha ao conectar com servidor.", Color.RED);
            return;
        }

        if (resultado != null && (Boolean) resultado.getOrDefault("success", false)) {

            // ======================================================
            // AJUSTE COMPLETO PARA O NOVO PADRÃO DO BACKEND
            // ======================================================
            try {
                // pega data direto do resultado
                Map<String, Object> data = (Map<String, Object>) resultado.get("data");
                if (data == null) {
                    mostrarPopup("Resposta inválida (sem dados do usuário)", Color.RED);
                    return;
                }

                Integer id = data.get("userId") != null ? ((Number) data.get("userId")).intValue() : null;
                String nome = (String) data.get("username");
                String email = (String) data.get("email");

                if (id == null || nome == null) {
                    mostrarPopup("Dados do usuário incompletos", Color.RED);
                    return;
                }

                // token opcional (já armazenado pelo AuthFlow)
               String token = (String) resultado.get("token");
				if (token == null || token.isEmpty()) {
				mostrarPopup("Token de autenticação não recebido", Color.RED);
				return;
				}

// salva sessão GLOBAL
Session.setToken(token);
Session.setUserId(id);

Gdx.app.log("LoginScreen", "Sessão iniciada para userId=" + id);

                mostrarPopup("Login realizado com sucesso!", Color.GREEN);

                Usuario usuario = new Usuario(id, nome, email, "ATIVO");
                game.loginBemSucedido(usuario);

            } catch (Exception e) {
                mostrarPopup("Erro ao processar dados do usuário", Color.RED);
                Gdx.app.error("LoginScreen", "Falha ao extrair dados do usuário", e);
            }

        } else {

            String mensagemErro = "Erro desconhecido";

            if (resultado == null) {
                mensagemErro = "Falha de comunicação com servidor";
            } else {
                Object msgObj = resultado.get("message");
                if (msgObj instanceof String) mensagemErro = (String) msgObj;
            }

            mostrarPopup("Falha no login: " + mensagemErro, Color.RED);
        }
    }


    private void mostrarPopup(String msg, Color cor) {
        Label popup = new Label(msg, skin);
        popup.setColor(cor);
        popup.setFontScale(1.1f);
        popup.setAlignment(Align.center);

        popup.setPosition(
            (Gdx.graphics.getWidth() - popup.getPrefWidth()) / 2f,
            (Gdx.graphics.getHeight() / 2f) + 120
        );

        stage.addActor(popup);

        popup.addAction(Actions.sequence(
            Actions.fadeIn(0.3f),
            Actions.delay(2.5f),
            Actions.fadeOut(0.7f),
            Actions.removeActor()
        ));
    }

    @Override
    public void render(float delta) {
        Gdx.gl.glClearColor(0, 0, 0, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        stage.act(delta);
        stage.draw();
    }

    @Override public void resize(int width, int height) {
        if (stage != null && stage.getViewport() != null) {
            stage.getViewport().update(width, height, true);
        }
    }

    @Override public void pause() {}
    @Override public void resume() {}
    @Override public void hide() { SoundManager.pararMusica(); }

    @Override
    public void dispose() {
        Gdx.app.log("LoginScreen", "Liberando recursos");
        if (stage != null) stage.dispose();
        if (backgroundTex != null) backgroundTex.dispose();
    }
}
