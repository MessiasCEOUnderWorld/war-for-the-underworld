package com.underworld.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input.Keys;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.utils.Json;
import com.badlogic.gdx.utils.viewport.ScreenViewport;

import java.util.HashMap;
import java.util.Map;

/**
 * Tela de configurações do jogo.
 * Equivalente ao settings_menu.py do protótipo em Python.
 */
public class SettingsMenuScreen implements Screen {

    private Stage stage;
    private Skin skin;
    private Table table;

    private Map<String, Object> config;

    public interface SettingsCallback {
        void onBack(Map<String, Object> config);
    }

    private final SettingsCallback callback;

    public SettingsMenuScreen(SettingsCallback callback) {
        this.callback = callback;
    }

    @Override
    public void show() {
        stage = new Stage(new ScreenViewport());
        Gdx.input.setInputProcessor(stage);

        skin = new Skin(Gdx.files.internal("uiskin.json")); // precisa do uiskin.json do LibGDX
        table = new Table();
        table.setFillParent(true);
        stage.addActor(table);

        config = loadConfig();

        // ===== Widgets =====
        Label title = new Label("Configurações", skin);

        final Slider volumeSlider = new Slider(0, 100, 1, false, skin);
        volumeSlider.setValue(((Number) config.getOrDefault("volume", 80)).floatValue());

        final CheckBox fullscreenCheck = new CheckBox(" Tela Cheia", skin);
        fullscreenCheck.setChecked((Boolean) config.getOrDefault("fullscreen", false));

        final SelectBox<String> resolutionBox = new SelectBox<>(skin);
        resolutionBox.setItems("1280x720", "1920x1080", "2560x1440", "3440x1440");
        resolutionBox.setSelected("1280x720");

        TextButton backButton = new TextButton("Voltar", skin);

        // ===== Layout =====
        table.add(title).colspan(2).padBottom(20).row();
        table.add(new Label("Volume", skin)).left();
        table.add(volumeSlider).width(200).row();
        table.add(fullscreenCheck).colspan(2).left().padTop(10).row();
        table.add(new Label("Resolução", skin)).left();
        table.add(resolutionBox).width(200).row();
        table.add(backButton).colspan(2).padTop(30);

        // ===== Listeners =====
        volumeSlider.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, com.badlogic.gdx.scenes.scene2d.Actor actor) {
                config.put("volume", (int) volumeSlider.getValue());
            }
        });

        fullscreenCheck.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, com.badlogic.gdx.scenes.scene2d.Actor actor) {
                config.put("fullscreen", fullscreenCheck.isChecked());
            }
        });

        resolutionBox.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, com.badlogic.gdx.scenes.scene2d.Actor actor) {
                config.put("resolution", resolutionBox.getSelected());
            }
        });

        backButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, com.badlogic.gdx.scenes.scene2d.Actor actor) {
                saveConfig(config);
                callback.onBack(config);
            }
        });
    }

    @Override
    public void render(float delta) {
        Gdx.gl.glClearColor(0.15f, 0.15f, 0.15f, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        stage.act(delta);
        stage.draw();

        if (Gdx.input.isKeyJustPressed(Keys.ESCAPE)) {
            saveConfig(config);
            callback.onBack(config);
        }
    }

    private Map<String, Object> loadConfig() {
        Map<String, Object> cfg = new HashMap<>();
        try {
            Json json = new Json();
            cfg = json.fromJson(HashMap.class, Gdx.files.local("config.json"));
        } catch (Exception e) {
            cfg.put("resolution", "1280x720");
            cfg.put("fullscreen", false);
            cfg.put("volume", 80);
        }
        return cfg;
    }

    private void saveConfig(Map<String, Object> cfg) {
        try {
            Json json = new Json();
            String data = json.prettyPrint(cfg);
            Gdx.files.local("config.json").writeString(data, false);
        } catch (Exception e) {
            System.out.println("[ERRO] Falha ao salvar config: " + e.getMessage());
        }
    }

    @Override public void resize(int width, int height) { stage.getViewport().update(width, height, true); }
    @Override public void pause() {}
    @Override public void resume() {}
    @Override public void hide() {}
    @Override public void dispose() { stage.dispose(); skin.dispose(); }
}
