package com.underworld.game.character;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.scenes.scene2d.*;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import com.underworld.ui.UIStyle;
import com.underworld.game.CharacterCreator;
import com.underworld.game.GameFlow;
import com.underworld.services.ApiClient;

import java.util.List;
import java.util.Map;

/**
 * Tela de gerenciamento de personagens.
 */
public class CharacterManagementScreen implements Screen {

    private final int contaId;
    private final Runnable onVoltar;
    private final Runnable onLogout;
    private final Runnable onExit;

    private Stage stage;
    private Skin skin;
    private Texture background;

    private List<Map<String, Object>> personagens;

    public CharacterManagementScreen(int contaId, Runnable onVoltar, Runnable onLogout, Runnable onExit) {
        this.contaId = contaId;
        this.onVoltar = onVoltar;
        this.onLogout = onLogout;
        this.onExit = onExit;
    }

    @Override
    public void show() {
        stage = new Stage(new ScreenViewport());
        skin = UIStyle.skin();
        Gdx.input.setInputProcessor(stage);

        try {
            background = new Texture(Gdx.files.internal("assets/backgrounds/account_edit_bg.jpg"));
        } catch (Exception e) {
            System.out.println("[AVISO] Fundo não encontrado, usando cor sólida.");
            background = null;
        }

        carregarPersonagens();
        montarUI();
    }

    private void carregarPersonagens() {
        personagens = CharacterLoader.carregarPersonagens(contaId);
    }

    private void montarUI() {
        Table root = new Table();
        root.setFillParent(true);
        stage.addActor(root);

        Label titulo = new Label("Gerenciamento de Personagens", skin, "title");
        root.add(titulo).colspan(3).padBottom(20).row();

        int numSlots = 3;
        for (int i = 0; i < numSlots; i++) {
            if (i < personagens.size()) {
                Map<String, Object> charData = personagens.get(i);
                root.add(criarSlotOcupado(charData)).pad(10);
            } else {
                root.add(criarSlotVazio()).pad(10);
            }
        }
        root.row().padTop(30);

        TextButton voltarBtn = new TextButton("Voltar", skin);
        TextButton logoutBtn = new TextButton("Logout", skin);
        TextButton exitBtn = new TextButton("Exit Game", skin);

        voltarBtn.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                if (onVoltar != null) onVoltar.run();
            }
        });
        logoutBtn.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                if (onLogout != null) onLogout.run();
            }
        });
        exitBtn.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                if (onExit != null) onExit.run();
            }
        });

        root.add(voltarBtn).pad(10);
        root.add(logoutBtn).pad(10);
        root.add(exitBtn).pad(10);
    }

    private Table criarSlotOcupado(Map<String, Object> charData) {
        Table slot = new Table(skin);
        slot.setBackground("default-round");

        String nome = safeGetString(charData, "nome", "???");
        String raca = safeGetString(charData, "raca", "?");
        String classe = safeGetString(charData, "classe", "?");
        int nivel = safeGetInt(charData, "nivel", 1);
        int vida = safeGetInt(charData, "vida", 100);
        int mana = safeGetInt(charData, "mana", 50);

        slot.add(new Label(nome, skin)).colspan(2).padBottom(5).row();
        slot.add(new Label(raca + " - " + classe, skin)).colspan(2).padBottom(10).row();
        slot.add(new Label("Level: " + nivel, skin)).left().pad(2);
        slot.add(new Label("Vida: " + vida, skin)).left().pad(2).row();
        slot.add(new Label("Mana: " + mana, skin)).left().pad(2).colspan(2).row();

        TextButton entrarBtn = new TextButton("Entrar", skin);
        TextButton deletarBtn = new TextButton("Deletar", skin);

        entrarBtn.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                System.out.println("[LOG] Entrando com personagem " + nome);
                GameFlow.entrarNoJogo(contaId, charData);
                carregarPersonagens();
                stage.clear();
                montarUI();
            }
        });

        deletarBtn.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                // CORREÇÃO: não usar getInstance(), CharacterInteractions já usa ApiClient static
                CharacterInteractions interacoes = new CharacterInteractions(stage, skin);
                interacoes.abrirMenuPersonagem(contaId, charData, () -> {
                    carregarPersonagens();
                    stage.clear();
                    montarUI();
                }, () -> {
                    carregarPersonagens();
                    stage.clear();
                    montarUI();
                });
            }
        });

        slot.add(entrarBtn).pad(5);
        slot.add(deletarBtn).pad(5);

        return slot;
    }

    private Table criarSlotVazio() {
        Table slot = new Table(skin);
        slot.setBackground("default-round");

        Label vazio = new Label("Novo Personagem", skin);
        TextButton criarBtn = new TextButton("+ Criar", skin);

        criarBtn.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                System.out.println("[LOG] Criando novo personagem...");
                CharacterCreator.abrirTelaCriacao(contaId, () -> {
                    carregarPersonagens();
                    stage.clear();
                    montarUI();
                });
            }
        });

        slot.add(vazio).padBottom(10).row();
        slot.add(criarBtn).pad(5);

        return slot;
    }

    @Override
    public void render(float delta) {
        Gdx.gl.glClearColor(0, 0, 0, 1f);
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
        if (stage != null) stage.dispose();
        if (background != null) background.dispose();
    }

    private String safeGetString(Map<String, Object> map, String key, String fallback) {
        Object value = map.get(key);
        return (value instanceof String s && !s.isEmpty()) ? s : fallback;
    }

    private int safeGetInt(Map<String, Object> map, String key, int fallback) {
        Object value = map.get(key);
        if (value instanceof Number n) return n.intValue();
        try { return Integer.parseInt(value.toString()); } catch (Exception e) { return fallback; }
    }
}
