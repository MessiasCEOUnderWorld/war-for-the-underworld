package com.underworld.screens;

import com.underworld.Main;
import com.underworld.auth.AuthFlow;
import com.underworld.sound.SoundManager;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.scenes.scene2d.*;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import java.util.Map;

/**
 * RegisterScreen atualizado para garantir envio correto de chave_acesso (não nulo)
 * e exibir resposta detalhada do servidor para debugging.
 */
public class RegisterScreen implements Screen {

    private final Main game;
    private Stage stage;
    private Skin skin;
    private Texture backgroundTex;
    private Image backgroundImg;

    public RegisterScreen(Main game) {
        this.game = game;
    }

    @Override
    public void show() {
        stage = new Stage(new ScreenViewport());

        // skin com fallback
        try {
            skin = new Skin(Gdx.files.internal("ui/uiskin.json"));
        } catch (Exception e) {
            skin = new Skin();
            Label.LabelStyle ls = new Label.LabelStyle();
            ls.font = new com.badlogic.gdx.graphics.g2d.BitmapFont();
            skin.add("default", ls);
            TextButton.TextButtonStyle tbs = new TextButton.TextButtonStyle();
            tbs.font = new com.badlogic.gdx.graphics.g2d.BitmapFont();
            skin.add("default", tbs);
            TextField.TextFieldStyle tfs = new TextField.TextFieldStyle();
            tfs.font = new com.badlogic.gdx.graphics.g2d.BitmapFont();
            skin.add("default", tfs);
            CheckBox.CheckBoxStyle cbs = new CheckBox.CheckBoxStyle();
            cbs.font = new com.badlogic.gdx.graphics.g2d.BitmapFont();
            skin.add("default", cbs);
        }

        Gdx.input.setInputProcessor(stage);

        // música (fallback para cave_ambience)
        try {
            SoundManager.tocarMusica("assets/sounds/cave_ambience.ogg", true);
            SoundManager.setVolumeMusica(0.45f);
        } catch (Exception ignored) {}

        // background (usar background_nova_conta se disponível)
        try {
            backgroundTex = new Texture(Gdx.files.internal("assets/backgrounds/background_nova_conta.jpg"));
            backgroundImg = new Image(backgroundTex);
            backgroundImg.setFillParent(true);
            stage.addActor(backgroundImg);
        } catch (Exception e) {
            Gdx.app.log("RegisterScreen", "Nenhum background encontrando, usando fundo simples.");
        }

        // layout
        Table root = new Table();
        root.setFillParent(true);
        stage.addActor(root);

        Table panel = new Table(skin);
        panel.pad(18);
        panel.defaults().pad(8).left();

        Label title = new Label("UnderWorld MMORPG", skin, "title");
        title.setAlignment(Align.center);
        title.setFontScale(1.1f);

        Label subtitle = new Label("Criar Nova Conta", skin);
        subtitle.setColor(Color.GOLD);
        subtitle.setAlignment(Align.center);

        final TextField usernameField = new TextField("", skin);
        final TextField emailField = new TextField("", skin);
        final TextField passwordField = new TextField("", skin);
        final TextField confirmPasswordField = new TextField("", skin);
        final TextField accessKeyField = new TextField("", skin);

        passwordField.setPasswordMode(true);
        passwordField.setPasswordCharacter('*');
        confirmPasswordField.setPasswordMode(true);
        confirmPasswordField.setPasswordCharacter('*');

        final Label strengthLabel = new Label("", skin);
        final Label matchLabel = new Label("", skin);
        final CheckBox acceptTerms = new CheckBox(" Eu aceito os termos de uso e políticas", skin);

        TextButton criarBtn = new TextButton("Criar Conta", skin);
        TextButton voltarBtn = new TextButton("Voltar", skin);

        panel.add(title).colspan(2).center().padBottom(6).row();
        panel.add(subtitle).colspan(2).center().padBottom(10).row();

        panel.add(new Label("Usuário:", skin)).width(160);
        panel.add(usernameField).width(360).row();

        panel.add(new Label("Email:", skin)).width(160);
        panel.add(emailField).width(360).row();

        panel.add(new Label("Senha:", skin)).width(160);
        panel.add(passwordField).width(360).row();

        panel.add(new Label("Confirmar Senha:", skin)).width(160);
        panel.add(confirmPasswordField).width(360).row();

        panel.add(new Label("Chave de Acesso:", skin)).width(160);
        panel.add(accessKeyField).width(360).row();

        panel.add(strengthLabel).colspan(2).left().row();
        panel.add(matchLabel).colspan(2).left().row();
        panel.add(acceptTerms).colspan(2).row();

        Table btnRow = new Table(skin);
        btnRow.add(criarBtn).width(180).padRight(12);
        btnRow.add(voltarBtn).width(180);
        panel.add(btnRow).colspan(2).center().padTop(8).row();

        root.center();
        root.add(panel).width(Math.min(960, Gdx.graphics.getWidth() - 80));

        stage.setKeyboardFocus(usernameField);

        // força da senha e confirmação visual
        TextField.TextFieldListener pwdListener = new TextField.TextFieldListener() {
            @Override
            public void keyTyped(TextField textField, char c) {
                String pwd = passwordField.getText();
                String confirm = confirmPasswordField.getText();
                String forca = avaliarForcaSenha(pwd);
                strengthLabel.setText("Força da senha: " + forca);
                strengthLabel.setColor(corForcaSenha(forca));
                if (!confirm.isEmpty()) {
                    if (pwd.equals(confirm)) {
                        matchLabel.setText("Senhas conferem");
                        matchLabel.setColor(Color.GREEN);
                    } else {
                        matchLabel.setText("Senhas diferentes");
                        matchLabel.setColor(Color.RED);
                    }
                } else {
                    matchLabel.setText("");
                }
            }
        };
        passwordField.setTextFieldListener(pwdListener);
        confirmPasswordField.setTextFieldListener(pwdListener);

        // criar conta: usa AuthFlow.criarConta(username,password,email,chaveAcesso)
        criarBtn.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                final String username = usernameField.getText().trim();
                final String email = emailField.getText().trim();
                final String pwd = passwordField.getText();
                final String confirm = confirmPasswordField.getText();
                // pegar a chave exatamente do campo de input e manter string vazia se em branco
                String chaveAcesso = accessKeyField.getText() != null ? accessKeyField.getText().trim() : "";
                if (chaveAcesso.isEmpty()) chaveAcesso = ""; // garante não ser null

                if (username.isEmpty() || email.isEmpty() || pwd.isEmpty() || confirm.isEmpty() || chaveAcesso.isEmpty()) {
                    mostrarPopup("Preencha todos os campos, incluindo a chave de acesso", Color.RED);
                    return;
                }
                if (!pwd.equals(confirm)) {
                    mostrarPopup("Senhas não conferem", Color.RED);
                    return;
                }
                String forca = avaliarForcaSenha(pwd);
                if (forca.equals("Fraca")) {
                    mostrarPopup("Senha muito fraca, aumente caracteres e variedade", Color.RED);
                    return;
                }
                if (!acceptTerms.isChecked()) {
                    mostrarPopup("Você precisa aceitar os termos", Color.RED);
                    return;
                }

                // Chamada ao AuthFlow com a chave correta
                Map<String, Object> resp = null;
                try {
                    resp = AuthFlow.criarConta(username, pwd, email, chaveAcesso);
                    Gdx.app.log("RegisterScreen", "Resposta criarConta: " + resp);
                } catch (Exception e) {
                    Gdx.app.error("RegisterScreen", "Erro ao chamar AuthFlow.criarConta", e);
                    mostrarPopup("Erro ao comunicar com servidor", Color.RED);
                    return;
                }

                if (resp != null && Boolean.TRUE.equals(resp.get("success"))) {
                    mostrarPopup("Conta criada com sucesso!", Color.GREEN);
                    stage.addAction(Actions.sequence(
                        Actions.delay(1.2f),
                        Actions.run(new Runnable() {
                            @Override
                            public void run() {
                                try { SoundManager.pararMusica(); } catch (Exception ignored) {}
                                game.setScreen(new com.underworld.screens.LoginScreen(game));
                            }
                        })
                    ));
                } else {
                    // Extrai motivo detalhado se houver
                    String motivo = "Falha ao criar conta";
                    if (resp != null) {
                        Object msgObj = resp.get("message");
                        Object errObj = resp.get("error");
                        if (msgObj instanceof String && !((String) msgObj).isEmpty()) motivo = (String) msgObj;
                        else if (errObj instanceof String && !((String) errObj).isEmpty()) motivo = (String) errObj;
                        else motivo = String.valueOf(resp);
                    }
                    Gdx.app.error("RegisterScreen", "Criar conta falhou: " + motivo + " | full resp: " + resp);
                    mostrarPopup("Falha: " + motivo, Color.RED);
                }
            }
        });

        voltarBtn.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                try { SoundManager.pararMusica(); } catch (Exception ignored) {}
                game.setScreen(new com.underworld.screens.LoginScreen(game));
            }
        });

        stage.addListener(new InputListener() {
            @Override public boolean keyDown(InputEvent event, int keycode) {
                if (keycode == com.badlogic.gdx.Input.Keys.ESCAPE) {
                    try { SoundManager.pararMusica(); } catch (Exception ignored) {}
                    game.setScreen(new com.underworld.screens.LoginScreen(game));
                    return true;
                }
                return false;
            }
        });

        Gdx.app.log("RegisterScreen", "Tela de registro carregada");
    }

    @Override
    public void render(float delta) {
        Gdx.gl.glClearColor(0, 0, 0, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        stage.act(delta);
        stage.draw();
    }

    @Override public void resize(int width, int height) {
        if (stage != null && stage.getViewport() != null) stage.getViewport().update(width, height, true);
    }
    @Override public void pause() {}
    @Override public void resume() {}
    @Override public void hide() {
        try { SoundManager.pararMusica(); } catch (Exception ignored) {}
    }

    @Override
    public void dispose() {
        if (stage != null) stage.dispose();
        if (skin != null) skin.dispose();
        if (backgroundTex != null) backgroundTex.dispose();
    }

    // helpers

    private void mostrarPopup(String msg, Color cor) {
        Label popup = new Label(msg, skin);
        popup.setColor(cor);
        popup.setFontScale(1.05f);
        popup.setAlignment(Align.center);
        popup.setPosition((Gdx.graphics.getWidth() - popup.getPrefWidth()) / 2f,
                (Gdx.graphics.getHeight() / 2f) + 120);
        stage.addActor(popup);
        popup.addAction(Actions.sequence(
                Actions.fadeIn(0.2f),
                Actions.delay(2.2f),
                Actions.fadeOut(0.5f),
                Actions.removeActor()
        ));
    }

    private String avaliarForcaSenha(String pwd) {
        if (pwd == null) return "Fraca";
        int len = pwd.length();
        boolean upper = pwd.matches(".*[A-Z].*");
        boolean digit = pwd.matches(".*\\d.*");
        boolean special = pwd.matches(".*[^A-Za-z0-9].*");
        int score = 0;
        if (len >= 8) score++;
        if (len >= 12) score++;
        if (upper) score++;
        if (digit) score++;
        if (special) score++;
        if (score >= 4 && len >= 10) return "Forte";
        if (score >= 2 && len >= 8) return "Média";
        return "Fraca";
    }

    private Color corForcaSenha(String forca) {
        if ("Forte".equals(forca)) return Color.GREEN;
        if ("Média".equals(forca)) return Color.ORANGE;
        return Color.RED;
    }
}