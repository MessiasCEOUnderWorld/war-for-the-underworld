package com.underworld.game;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.utils.viewport.ScreenViewport;

import java.util.List;
import java.util.Map;

/**
 * Menu de Quests do jogador.
 * Equivalente ao quest_menu.py em Pygame.
 */
public class QuestMenu implements Screen {

    private final List<Map<String, Object>> questsAtivas;
    private final List<Map<String, Object>> questsConcluidas;
    private final Runnable onClose;

    private Stage stage;
    private Skin skin;
    private Window window;

    public QuestMenu(List<Map<String, Object>> questsAtivas,
                     List<Map<String, Object>> questsConcluidas,
                     Runnable onClose) {
        this.questsAtivas = questsAtivas;
        this.questsConcluidas = questsConcluidas;
        this.onClose = onClose;
    }

    @Override
    public void show() {
        stage = new Stage(new ScreenViewport());
        Gdx.input.setInputProcessor(stage);

        skin = new Skin(Gdx.files.internal("uiskin.json"));

        window = new Window("Quests", skin);
        window.setSize(500, 400);
        window.setPosition(Gdx.graphics.getWidth() / 2f - 250, Gdx.graphics.getHeight() / 2f - 200);
        window.setMovable(true);

        Label ativasLabel = new Label("Ativas:", skin);
        window.add(ativasLabel).left().row();

        if (questsAtivas != null && !questsAtivas.isEmpty()) {
            for (Map<String, Object> quest : questsAtivas) {
                String nome = (String) quest.getOrDefault("nome", "Sem nome");
                String desc = (String) quest.getOrDefault("descricao", "");
                window.add(new Label("- " + nome + ": " + desc, skin)).left().row();
            }
        } else {
            window.add(new Label("Nenhuma quest ativa.", skin)).left().row();
        }

        window.add(new Label(" ", skin)).row(); // espaçamento

        Label concluidasLabel = new Label("Concluídas:", skin);
        window.add(concluidasLabel).left().row();

        if (questsConcluidas != null && !questsConcluidas.isEmpty()) {
            for (Map<String, Object> quest : questsConcluidas) {
                String nome = (String) quest.getOrDefault("nome", "Sem nome");
                window.add(new Label("- " + nome, skin)).left().row();
            }
        } else {
            window.add(new Label("Nenhuma quest concluída.", skin)).left().row();
        }

        TextButton fecharBtn = new TextButton("Fechar", skin);
        fecharBtn.addListener(event -> {
            if (onClose != null) onClose.run();
            return true;
        });

        window.add(fecharBtn).padTop(20).row();

        stage.addActor(window);
    }

    @Override
    public void render(float delta) {
        Gdx.gl.glClearColor(0.1f, 0.1f, 0.1f, 0.8f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        stage.act(delta);
        stage.draw();
    }

    @Override public void resize(int width, int height) { stage.getViewport().update(width, height, true); }
    @Override public void pause() {}
    @Override public void resume() {}
    @Override public void hide() {}
    @Override public void dispose() { stage.dispose(); skin.dispose(); }
}
