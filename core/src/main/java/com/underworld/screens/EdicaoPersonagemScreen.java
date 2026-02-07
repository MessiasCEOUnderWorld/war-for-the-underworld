package com.underworld.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.*;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import com.underworld.Main;
import com.underworld.model.Personagem;
import com.underworld.services.CharacterService;
import com.underworld.ui.UIStyle;
import com.underworld.game.MapScreen;

import java.util.List;
import java.util.Map;
import java.util.HashMap;

public class EdicaoPersonagemScreen implements Screen {

    private final Main game;
    private final Object config;
    private final int usuarioId;

    private Stage stage;
    private Skin skin;
    private Texture backgroundTex;
    private Image backgroundImg;

    private List<Personagem> personagens;

    // UI refs (pra não destruir layout e não bagunçar alinhamento)
    private Table root;
    private Table slotsTable;
    private Label loadingLabel;

    // Cache simples pra não ficar recriando textura do slot toda hora
    private Texture slotBgTex;

    public EdicaoPersonagemScreen(Main game, Object config, int usuarioId) {
        this.game = game;
        this.config = config;
        this.usuarioId = usuarioId;
    }

    // Compatibilidade: método exibir com action (mantido)
    public static void exibir(Main game, String action, int usuarioId) {
        game.setScreen(new EdicaoPersonagemScreen(game, null, usuarioId));
    }

    // Compatibilidade: método exibir com config (mantido)
    public static void exibir(Main game, Object config, int usuarioId) {
        game.setScreen(new EdicaoPersonagemScreen(game, config, usuarioId));
    }

    // Caso especial: usuário sem personagens
    public static void exibirSemPersonagens(Main game, int usuarioId) {
        game.setScreen(new EdicaoPersonagemScreen(game, null, usuarioId));
    }

    private String formatarNomeMapa(String mapa) {
        if (mapa == null || mapa.isEmpty()) return "Nexus de Nhar'Zul";

        String mapaLower = mapa.toLowerCase().trim();

        switch (mapaLower) {
            case "inicial":
            case "nexus":
            case "nexus de nhar'zul":
            case "nexus.tmx":
                return "Nexus de Nhar'Zul";
            case "floresta":
            case "floresta dos sussurros":
                return "Floresta dos Sussurros";
            case "caverna":
            case "cavernas":
            case "cavernas da perdição":
                return "Cavernas da Perdição";
            case "castelo":
            case "castelo das almas perdidas":
                return "Castelo das Almas Perdidas";
            case "abismo":
            case "abismo profundo":
                return "Abismo Profundo";
            case "vila":
            case "vila inicial":
                return "Vila Inicial";
            case "dungeon":
            case "masmorra":
                return "Masmorra Abissal";
            case "montanha":
            case "montanhas":
                return "Montanhas Gélidas";
            case "deserto":
                return "Deserto da Perdição";
            case "pantano":
            case "pântano":
                return "Pântano Sombrio";
            default:
                if (mapa.contains(" ")) {
                    String[] palavras = mapa.split(" ");
                    StringBuilder resultado = new StringBuilder();
                    for (String palavra : palavras) {
                        if (!palavra.isEmpty()) {
                            resultado.append(palavra.substring(0, 1).toUpperCase())
                                    .append(palavra.substring(1).toLowerCase())
                                    .append(" ");
                        }
                    }
                    return resultado.toString().trim();
                } else {
                    return mapa.substring(0, 1).toUpperCase() + mapa.substring(1).toLowerCase();
                }
        }
    }

    @Override
    public void show() {
        stage = new Stage(new ScreenViewport());
        skin = UIStyle.skin();
        Gdx.input.setInputProcessor(stage);

        // Background (mantido)
        try {
            backgroundTex = new Texture(Gdx.files.internal("backgrounds/char_select_bg.jpg"));
        } catch (Exception e) {
            backgroundTex = new Texture(Gdx.files.internal("backgrounds/default_bg.jpg"));
        }
        backgroundImg = new Image(backgroundTex);
        backgroundImg.setFillParent(true);
        stage.addActor(backgroundImg);

        // Cache do fundo do slot (evita recriar Texture 3x)
        try {
            slotBgTex = new Texture(Gdx.files.internal("ui/slot_bg.png"));
        } catch (Exception ignored) {
            slotBgTex = null;
        }

        // Root layout (igual ao seu)
        root = new Table(skin);
        root.setFillParent(true);
        root.top().padTop(40);
        stage.addActor(root);

        Label titulo = new Label("Seleção de Personagem", skin, "title");
        titulo.setFontScale(1.5f);
        titulo.setAlignment(Align.center);
        root.add(titulo).colspan(3).padBottom(30).row();

        // Slots table (fica dentro do root, centralizada)
        slotsTable = new Table();
        slotsTable.center();
        root.add(slotsTable).colspan(3).center().row();

        // Bottom bar (igual ao seu)
        Table bottom = new Table();
        bottom.setFillParent(true);
        bottom.bottom().pad(20);

        TextButton voltarBtn = new TextButton("Voltar", skin);
        voltarBtn.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                mostrarPopup("Voltando para o login...", Color.YELLOW);
                // LoginScreen.exibir(game); // descomente quando existir
            }
        });

        TextButton sairBtn = new TextButton("Sair", skin);
        sairBtn.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                Gdx.app.exit();
            }
        });

        bottom.add(voltarBtn).left().expandX();
        bottom.add(sairBtn).right().expandX();
        stage.addActor(bottom);

        // Estado inicial: mostra 3 slots vazios enquanto carrega
        personagens = null;
        renderizarSlots();

        // Label de loading (não interfere no layout)
        loadingLabel = new Label("Carregando personagens...", skin);
        loadingLabel.setAlignment(Align.center);
        loadingLabel.setPosition(
                (Gdx.graphics.getWidth() - loadingLabel.getPrefWidth()) / 2f,
                (Gdx.graphics.getHeight() / 2f) + 220
        );
        stage.addActor(loadingLabel);

        // Carregamento assíncrono (sem freeze da UI)
        System.out.println("[DEBUG] Carregando personagens para usuário ID: " + usuarioId);
        new Thread(() -> {
            try {
                List<Personagem> lista = CharacterService.listarPorUsuario(usuarioId);

                Gdx.app.postRunnable(() -> {
                    personagens = lista;
                    System.out.println("[DEBUG] Personagens carregados: " + (personagens != null ? personagens.size() : "null"));
                    if (loadingLabel != null) loadingLabel.remove();
                    renderizarSlots();
                });

            } catch (Exception e) {
                e.printStackTrace();
                Gdx.app.postRunnable(() -> {
                    if (loadingLabel != null) loadingLabel.remove();
                    mostrarPopup("Falha ao carregar personagens (timeout/API).", Color.YELLOW);
                    personagens = null; // mantém vazios
                    renderizarSlots();
                });
            }
        }).start();
    }

    /**
     * Renderiza exatamente 3 slots alinhados, mantendo seu padrão visual.
     * Não usa stage.clear e não desmonta o layout.
     */
    private void renderizarSlots() {
        if (slotsTable == null) return;

        slotsTable.clearChildren();
        slotsTable.center();

        for (int i = 0; i < 3; i++) {
            if (personagens != null && i < personagens.size()) {
                Personagem p = personagens.get(i);

                Table slot = new Table(skin);
                if (slotBgTex != null) {
                    slot.setBackground(new TextureRegionDrawable(new TextureRegion(slotBgTex)));
                }
                slot.pad(10);
                slot.setSize(240, 420);

                try {
                    String path = p.getSpriteUrl();
                    System.out.println("[DEBUG] Carregando sprite: " + path);
                    Texture portraitTex = new Texture(Gdx.files.internal(path));
                    Image portrait = new Image(portraitTex);
                    slot.add(portrait).size(96, 96).padBottom(10).row();
                } catch (Exception e) {
                    System.err.println("[ERRO] Erro ao carregar sprite: " + p.getSpriteUrl() + " - " + e.getMessage());
                    try {
                        Texture fallback = new Texture(Gdx.files.internal("personagens/default.png"));
                        Image portrait = new Image(fallback);
                        slot.add(portrait).size(96, 96).padBottom(10).row();
                    } catch (Exception e2) {
                        Image portrait = new Image();
                        portrait.setColor(Color.RED);
                        portrait.setSize(96, 96);
                        slot.add(portrait).size(96, 96).padBottom(10).row();
                    }
                }

                Label nomeLabel = new Label(p.getNome(), skin);
                nomeLabel.setAlignment(Align.center);
                slot.add(nomeLabel).padBottom(5).row();

                String hpText = "HP: " + p.getVidaAtual() + "/" + p.getVidaMax();
                String mpText = "MP: " + p.getManaAtual() + "/" + p.getManaMax();
                slot.add(new Label(hpText + " | " + mpText, skin)).padBottom(5).row();

                slot.add(new Label("Nível: " + p.getNivel(), skin)).padBottom(5).row();

                String nomeMapaFormatado = formatarNomeMapa(p.getMapa());
                slot.add(new Label("Mapa: " + nomeMapaFormatado, skin)).padBottom(5).row();

                String classeRaca = p.getClasse() + " - " + p.getRaca();
                Label classeLabel = new Label(classeRaca, skin);
                classeLabel.setAlignment(Align.center);
                slot.add(classeLabel).padBottom(5).row();

                TextButton selecionarBtn = new TextButton("Selecionar", skin);
                selecionarBtn.addListener(new ClickListener() {
                    @Override
                    public void clicked(InputEvent event, float x, float y) {
                        mostrarMenuPersonagem(p);
                    }
                });
                slot.add(selecionarBtn).padTop(10).row();

                slotsTable.add(slot).width(240).height(420).pad(15);

            } else {
                Table vazio = new Table(skin);
                if (slotBgTex != null) {
                    vazio.setBackground(new TextureRegionDrawable(new TextureRegion(slotBgTex)));
                }
                vazio.pad(10);

                Label plus = new Label("+", skin);
                plus.setFontScale(3f);
                plus.setAlignment(Align.center);
                vazio.add(plus).padBottom(10).row();

                vazio.add(new Label("Novo Personagem", skin)).padBottom(10).row();

                TextButton criarBtn = new TextButton("Criar", skin);
                criarBtn.addListener(new ClickListener() {
                    @Override
                    public void clicked(InputEvent event, float x, float y) {
                        mostrarPopup("Indo para criação de personagem...", Color.YELLOW);
                        CriacaoPersonagemScreen.exibir(game, usuarioId);
                    }
                });
                vazio.add(criarBtn).padTop(10).row();

                slotsTable.add(vazio).width(240).height(420).pad(15);
            }
        }
    }

    private void mostrarMenuPersonagem(Personagem p) {
        Dialog menu = new Dialog("Opções - " + p.getNome(), skin);

        TextButton entrarBtn = new TextButton("Entrar", skin);
        TextButton deletarBtn = new TextButton("Deletar", skin);
        TextButton voltarBtn = new TextButton("Voltar", skin);

        entrarBtn.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                menu.hide();
                mostrarPopup("Entrando com " + p.getNome(), Color.GREEN);

                game.setPersonagemSelecionado(p);

                // 1) Posição inicial: usa a posição do personagem se vier válida;
                // senão, não força (deixa MapScreen decidir spawn).
                Map<String, Object> posicaoInicial = new HashMap<>();

                String mapaPersonagem = p.getMapa(); // getter já tem default
                posicaoInicial.put("mapa", mapaPersonagem);

                int px = p.getX();
                int py = p.getY();
                int pz = p.getZ();

                // Evita forçar spawn em (0,0) se isso for "default" do backend.
                // Se (0,0) for posição válida no seu jogo, o ideal é o backend mandar um flag.
                if (!(px == 0 && py == 0)) {
                    posicaoInicial.put("x", (float) px);
                    posicaoInicial.put("y", (float) py);
                    posicaoInicial.put("z", pz);
                }

                // 2) Dados do personagem: id é crucial para salvar/atualizar no servidor
                Map<String, Object> personagemData = new HashMap<>();
                personagemData.put("id", p.getId());           // CRÍTICO
                personagemData.put("usuario_id", usuarioId);   // útil

                personagemData.put("nome", p.getNome());
                personagemData.put("vida", p.getVidaAtual());
                personagemData.put("vida_max", p.getVidaMax());
                personagemData.put("mana", p.getManaAtual());
                personagemData.put("mana_max", p.getManaMax());
                personagemData.put("spritePath", p.getSpriteUrl());
                personagemData.put("mapa", mapaPersonagem);

                // Repasse também posição para MapScreen/Sync/Debug
                personagemData.put("x", px);
                personagemData.put("y", py);
                personagemData.put("z", pz);

                System.out.println("[DEBUG][ENTER] id=" + p.getId()
                        + " mapa=" + mapaPersonagem
                        + " x=" + px + " y=" + py + " z=" + pz);

                String caminhoMapa = determinarCaminhoMapa(mapaPersonagem);

                game.setScreen(new MapScreen(game, caminhoMapa, posicaoInicial, personagemData));
            }
        });

        deletarBtn.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                menu.hide();
                confirmarDelecao(p);
            }
        });

        voltarBtn.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                menu.hide();
            }
        });

        menu.getContentTable().add(entrarBtn).width(200).pad(10).row();
        menu.getContentTable().add(deletarBtn).width(200).pad(10).row();
        menu.getContentTable().add(voltarBtn).width(200).pad(10).row();
        menu.show(stage);
    }

    private String determinarCaminhoMapa(String nomeMapa) {
        if (nomeMapa == null || nomeMapa.isEmpty()) return "mapas/nexus.tmx";

        String mapaLower = nomeMapa.toLowerCase().trim();

        switch (mapaLower) {
            case "nexus":
            case "nexus de nhar'zul":
            case "nexus.tmx":
                return "mapas/nexus.tmx";
            case "floresta dos sussurros":
                return "mapas/floresta.tmx";
            case "cavernas da perdição":
                return "mapas/cavernas.tmx";
            case "castelo das almas perdidas":
                return "mapas/castelo.tmx";
            case "abismo profundo":
                return "mapas/abismo.tmx";
            case "vila inicial":
                return "mapas/vila.tmx";
            case "masmorra abissal":
                return "mapas/dungeon.tmx";
            case "montanhas gélidas":
                return "mapas/montanha.tmx";
            case "deserto da perdição":
                return "mapas/deserto.tmx";
            case "pântano sombrio":
                return "mapas/pantano.tmx";
            default:
                // Se vier "Nexus.tmx" ou algo não mapeado, cai pro Nexus.
                return "mapas/nexus.tmx";
        }
    }

    private void confirmarDelecao(Personagem p) {
        Dialog confirm = new Dialog("Confirmar Deleção", skin);

        Label aviso = new Label("Deseja realmente deletar " + p.getNome() + "?", skin);
        confirm.getContentTable().add(aviso).pad(10).row();

        TextButton simBtn = new TextButton("Sim", skin);
        TextButton naoBtn = new TextButton("Não", skin);

        simBtn.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                confirm.hide();
                try {
                    Map<String, Object> resp = CharacterService.deleteCharacter(p.getId());
                    if (resp != null && Boolean.TRUE.equals(resp.get("success"))) {
                        mostrarPopup("Personagem deletado!", Color.RED);
                        EdicaoPersonagemScreen.exibir(game, config, usuarioId);
                    } else {
                        String msg = resp != null ? (String) resp.get("message") : "Erro desconhecido.";
                        mostrarPopup("Falha ao deletar: " + msg, Color.YELLOW);
                    }
                } catch (Exception e) {
                    mostrarPopup("Erro ao deletar personagem.", Color.YELLOW);
                }
            }
        });

        naoBtn.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                confirm.hide();
            }
        });

        confirm.getButtonTable().add(simBtn).pad(10);
        confirm.getButtonTable().add(naoBtn).pad(10);

        confirm.show(stage);
    }

    private void mostrarPopup(String msg, Color cor) {
        Label popup = new Label(msg, skin);
        popup.setColor(cor);
        popup.setFontScale(1.2f);
        popup.setAlignment(Align.center);

        popup.setPosition(
                (Gdx.graphics.getWidth() - popup.getPrefWidth()) / 2f,
                (Gdx.graphics.getHeight() / 2f) + 150
        );

        stage.addActor(popup);

        popup.getColor().a = 0f;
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

    @Override
    public void resize(int width, int height) {
        stage.getViewport().update(width, height, true);

        // Reposiciona loading label ao redimensionar (se existir)
        if (loadingLabel != null) {
            loadingLabel.setPosition(
                    (Gdx.graphics.getWidth() - loadingLabel.getPrefWidth()) / 2f,
                    (Gdx.graphics.getHeight() / 2f) + 220
            );
        }
    }

    @Override public void pause() {}
    @Override public void resume() {}
    @Override public void hide() {}

    @Override
    public void dispose() {
        if (stage != null) stage.dispose();
        if (skin != null) skin.dispose();
        if (backgroundTex != null) backgroundTex.dispose();
        if (slotBgTex != null) slotBgTex.dispose();
    }
}
