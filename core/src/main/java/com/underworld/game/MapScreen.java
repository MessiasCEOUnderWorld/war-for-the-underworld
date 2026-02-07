package com.underworld.game;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputMultiplexer;
import com.badlogic.gdx.InputProcessor;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.maps.MapProperties;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;

import com.underworld.utils.MapLoader;
import com.underworld.utils.MapLoader.MapData;
import com.underworld.utils.MapLoader.NPCData;

import com.underworld.game.hud.HudFixaRenderer;
import com.underworld.game.hud.MiniHudRenderer;
import com.underworld.game.hud.HUDController;

import com.underworld.controls.Controls;
import com.underworld.game.entities.jogador.Jogador;
import com.underworld.game.entities.npc.NPC;

import com.underworld.game.interactions.InteractionDetectorClient;
import com.underworld.game.interactions.InteractionTargetClient;

import com.underworld.game.network.GameServerAPI;
import com.underworld.game.network.WebSocketManager;

import com.underworld.Main;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.underworld.game.ui.overlay.UIOverlay;

import com.underworld.services.Session;          // ✅ token global
import com.underworld.services.CharacterService; // ✅ salvar pos no endpoint certo

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class MapScreen implements Screen, InputProcessor {

    private final Main game;
    private final String caminhoMapa;
    private final Map<String, Object> posicaoInicial;
    private final Map<String, Object> personagemData;

    private OrthographicCamera camera;
    private OrthographicCamera cameraUI;
    private SpriteBatch batch;

    private MapData mapaData;
    private com.badlogic.gdx.maps.tiled.renderers.OrthogonalTiledMapRenderer mapRenderer;

    private Jogador jogador;
    private final List<NPC> npcs = new ArrayList<>();

    // HUDs antigos (mantidos, pois você usa)
    private HudFixaRenderer hudRenderer;
    private MiniHudRenderer miniHudRenderer;

    private Controls controls;

    private boolean debugMode = false;
    private float zoom = 1.0f;

    // Interações
    private InteractionDetectorClient interactionDetector;
    private InteractionTargetClient targetAtual;
    private float interactionTextTimer = 0f;

    // Infra
    private Stage stage;

    // Overlay unificado (Chat + HUD + (ESC, se existir no seu UIOverlay))
    private UIOverlay uiOverlay;

    private WebSocketManager webSocketManager;
    private GameServerAPI serverAPI;

    private final List<Rectangle> safeZones = new ArrayList<>();
    private final List<Rectangle> pvpZones = new ArrayList<>();
    private final List<Rectangle> dangerZones = new ArrayList<>();
    private final List<Stair> stairs = new ArrayList<>();
    private final List<LightSource> lightSources = new ArrayList<>();
    private final List<GenericObject> genericObjects = new ArrayList<>();

    private BitmapFont font;
    private ShapeRenderer shapeRenderer;

    // ---------------------------------------------------
    // ✅ Salvamento de posição (throttle + flush)
    // ---------------------------------------------------
    private float posSaveTimer = 0f;

    // Intervalo entre saves (segundos). Ajuste se quiser.
    private static final float POS_SAVE_INTERVAL = 2.0f;

    // Limiar mínimo de movimento para justificar save (em unidades do mundo).
    // Se seu mapa é em pixels, 16 = ~1 tile (típico).
    private static final float POS_SAVE_MOVE_THRESHOLD = 16f;

    private float lastSavedX = Float.NaN;
    private float lastSavedY = Float.NaN;

    private volatile boolean saveInFlight = false; // evita spawn de thread concorrente

    public MapScreen(Main game, String caminhoMapa, Map<String, Object> posicaoInicial, Map<String, Object> personagemData) {
        this.game = game;
        this.caminhoMapa = caminhoMapa;
        this.posicaoInicial = posicaoInicial;
        this.personagemData = personagemData;

        this.batch = new SpriteBatch();
        this.camera = new OrthographicCamera();
        this.cameraUI = new OrthographicCamera();
        this.cameraUI.setToOrtho(false, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());

        this.hudRenderer = new HudFixaRenderer();
        this.miniHudRenderer = new MiniHudRenderer();

        this.controls = new Controls();

        // ✅ PATCH: cria serverAPI já com token (best-effort).
        // OBS: ainda recriamos no show() pra garantir token atualizado na entrada do mapa.
        String token = Session.getToken();
        serverAPI = new GameServerAPI(Main.API_URL, token != null ? token : "");

        font = new BitmapFont();
        shapeRenderer = new ShapeRenderer();
    }

    public MapScreen(Main game, String caminhoMapa) {
        this(game, caminhoMapa, null, null);
    }

    @Override
    public void show() {
        interactionDetector = new InteractionDetectorClient();

        // ✅ PATCH: garante serverAPI com token atual no momento que entra no mapa
        try {
            String token = Session.getToken();
            serverAPI = new GameServerAPI(Main.API_URL, token != null ? token : "");
        } catch (Throwable ignored) {}

        carregarMapaComMapLoader();
        configurarCamera();
        configurarCameraUI();
        configurarControles();

        // Infra p/ UI
        stage = new Stage();

        // ✅ PATCH: WebSocket com token real
        String token = Session.getToken();
        webSocketManager = new WebSocketManager("http://localhost:3000", token != null ? token : "");
        try { webSocketManager.connect(); } catch (Throwable ignored) {}

        // Overlay unificado (suporta seu UIOverlay antigo e o novo com ESC)
        uiOverlay = instantiateUIOverlayCompat();
        if (uiOverlay != null) {
            safeInvoke(uiOverlay, "init", new Class[]{}, new Object[]{});

            // Garante chat fechado no start
            try {
                Object chat = safeInvokeRet(uiOverlay, "chat", new Class[]{}, new Object[] {});
                safeInvoke(chat, "setOpen", new Class[]{boolean.class}, new Object[]{false});
            } catch (Throwable ignored) {}
        }

        // Bind após overlay existir (se o jogador já existe)
        bindOverlayIfReady();

        // Input: Stage primeiro (chat prioridade), depois MapScreen, depois Controls
        InputMultiplexer multiplexer = new InputMultiplexer();
        multiplexer.addProcessor(stage);
        multiplexer.addProcessor(this);
        multiplexer.addProcessor(controls);
        Gdx.input.setInputProcessor(multiplexer);
    }

    /**
     * Instancia UIOverlay compatível com:
     * 1) UIOverlay(Stage, WebSocketManager, HUDController)  (seu atual antigo)
     * 2) UIOverlay(Main, Stage, WebSocketManager, HUDController, Runnable) (seu novo com ESC)
     */
    private UIOverlay instantiateUIOverlayCompat() {
        try {
            // tenta o construtor novo (com ESC)
            try {
                Constructor<UIOverlay> c = UIOverlay.class.getConstructor(
                        Main.class,
                        Stage.class,
                        WebSocketManager.class,
                        HUDController.class,
                        Runnable.class
                );
                return c.newInstance(game, stage, webSocketManager, HUDController.getInstance(), (Runnable) () -> salvarUltimaPosicao(true));
            } catch (Throwable ignored) {}

            // fallback: construtor antigo
            try {
                Constructor<UIOverlay> c2 = UIOverlay.class.getConstructor(
                        Stage.class,
                        WebSocketManager.class,
                        HUDController.class
                );
                return c2.newInstance(stage, webSocketManager, HUDController.getInstance());
            } catch (Throwable ignored) {}

        } catch (Throwable t) {
            Gdx.app.error("MapScreen", "Falha criando UIOverlay: " + t.getMessage(), t);
        }
        return null;
    }

    /** Faz bind do overlay quando já temos: overlay + batch + cameras + jogador. */
    private void bindOverlayIfReady() {
        if (uiOverlay == null) return;
        if (batch == null || camera == null || cameraUI == null) return;
        if (jogador == null) return;
        try {
            safeInvoke(uiOverlay, "bind",
                    new Class[]{Batch.class, OrthographicCamera.class, OrthographicCamera.class, Jogador.class},
                    new Object[]{batch, camera, cameraUI, jogador}
            );
        } catch (Throwable t) {
            Gdx.app.error("MapScreen", "Falha no bind do UIOverlay: " + t.getMessage(), t);
        }
    }

    private void carregarMapaComMapLoader() {
        try {
            if (caminhoMapa != null && !caminhoMapa.isEmpty()) {
                mapaData = MapLoader.carregarMapa(caminhoMapa);
                if (mapaData != null) {
                    if (mapaData.mapa != null) {
                        try {
                            mapRenderer = new com.badlogic.gdx.maps.tiled.renderers.OrthogonalTiledMapRenderer(mapaData.mapa);
                        } catch (Throwable tr) {
                            Gdx.app.error("MapScreen", "Erro criando mapRenderer: " + tr.getMessage());
                            mapRenderer = null;
                        }
                    }
                    try {
                        if (mapaData.propriedades != null) {
                            carregarAreasEspeciais(mapaData.propriedades);
                            carregarLuzes(mapaData.propriedades);
                            carregarEscadas(mapaData.propriedades);
                            carregarObjetosGenericos(mapaData.propriedades);
                        }
                    } catch (Throwable t) {
                        Gdx.app.error("MapScreen", "Erro processando propriedades do mapa: " + t.getMessage(), t);
                    }
                    criarNPCsDaMapData();
                    criarJogador();
                }
            } else {
                criarJogador();
            }
        } catch (Throwable t) {
            Gdx.app.error("MapScreen", "Falha ao carregar mapa via MapLoader: " + t.getMessage(), t);
            criarJogador();
        }
    }

    private void criarNPCsDaMapData() {
        try {
            if (mapaData == null) return;
            List<NPCData> list = mapaData.npcs;
            if (list == null) return;

            for (NPCData nd : list) {
                try {
                    float x = nd.rect != null ? nd.rect.x + nd.rect.width / 2f : 0f;
                    float y = nd.rect != null ? nd.rect.y + nd.rect.height / 2f : 0f;

                    Map<String, Object> atributos = mapPropertiesToMap(nd.propriedades);

                    String spritePath = null;
                    if (nd.propriedades != null) {
                        if (nd.propriedades.containsKey("sprite")) spritePath = String.valueOf(nd.propriedades.get("sprite"));
                        else if (nd.propriedades.containsKey("spritePath")) spritePath = String.valueOf(nd.propriedades.get("spritePath"));
                    }

                    NPC npc = new NPC(x, y, atributos, spritePath);
                    npcs.add(npc);

                    try {
                        Method m = interactionDetector.getClass().getMethod("registerTarget", InteractionTargetClient.class);
                        m.invoke(interactionDetector, npc);
                    } catch (Throwable ignored) {}

                } catch (Throwable t) {
                    Gdx.app.error("MapScreen", "Erro criando NPC do mapa: " + t.getMessage());
                }
            }
        } catch (Throwable t) {
            Gdx.app.error("MapScreen", "Erro ao criar NPCs: " + t.getMessage());
        }
    }

    private Map<String, Object> mapPropertiesToMap(MapProperties props) {
        Map<String, Object> out = new HashMap<>();
        if (props == null) return out;
        try {
            var it = props.getKeys();
            while (it.hasNext()) {
                String k = it.next();
                out.put(k, props.get(k));
            }
        } catch (Throwable ignored) {}
        return out;
    }

    private void criarJogador() {
        try {
            if (personagemData != null) {
                float px = readFloat(personagemData, "pos_x", "x");
                float py = readFloat(personagemData, "pos_y", "y");
                jogador = new Jogador(px, py, personagemData);
            } else if (posicaoInicial != null) {
                jogador = new Jogador(
                        ((Number) posicaoInicial.getOrDefault("x", 0)).floatValue(),
                        ((Number) posicaoInicial.getOrDefault("y", 0)).floatValue(),
                        null
                );
            } else {
                jogador = new Jogador();
            }

            camera.position.set(jogador.getX(), jogador.getY(), 0);

            // Inicializa referência do último save como a posição atual (evita salvar “parado” logo ao entrar)
            lastSavedX = jogador.getX();
            lastSavedY = jogador.getY();
            posSaveTimer = 0f;

            // Controls geralmente precisam do jogador também
            if (controls != null) {
                safeInvoke(controls, "setJogador", new Class[]{Jogador.class}, new Object[]{jogador});
                safeInvoke(controls, "setPlayer", new Class[]{Jogador.class}, new Object[]{jogador});
                safeInvoke(controls, "setTarget", new Class[]{Object.class}, new Object[]{jogador});
            }

            // Se overlay já existe, faz bind aqui também (caso jogador tenha sido criado depois do show())
            bindOverlayIfReady();

        } catch (Throwable t) {
            Gdx.app.error("MapScreen", "Erro criando jogador: " + t.getMessage(), t);
            jogador = new Jogador();
        }
    }

    private boolean safeInvoke(Object target, String methodName, Class<?>[] sig, Object[] args) {
        if (target == null) return false;
        try {
            Method m = target.getClass().getMethod(methodName, sig);
            m.setAccessible(true);
            m.invoke(target, args);
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    private Object safeInvokeRet(Object target, String methodName, Class<?>[] sig, Object[] args) {
        if (target == null) return null;
        try {
            Method m = target.getClass().getMethod(methodName, sig);
            m.setAccessible(true);
            return m.invoke(target, args);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private float readFloat(Map<String, Object> src, String primaryKey, String fallbackKey) {
        Float v = readFloat(src, primaryKey);
        if (v == null) v = readFloat(src, fallbackKey);
        return v != null ? v : 0f;
    }

    private Float readFloat(Map<String, Object> src, String key) {
        if (src == null || key == null) return null;
        Object val = src.get(key);
        if (val == null) return null;
        if (val instanceof Number n) return n.floatValue();
        if (val instanceof String s) {
            try { return Float.parseFloat(s.trim()); } catch (Throwable ignored) { return null; }
        }
        return null;
    }

    private void configurarCamera() {
        float w = Gdx.graphics.getWidth();
        float h = Gdx.graphics.getHeight();
        camera.viewportWidth = w / zoom;
        camera.viewportHeight = h / zoom;
        camera.update();
    }

    private void configurarCameraUI() {
        cameraUI.setToOrtho(false, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
        cameraUI.update();
    }

    private void configurarControles() {
        try {
            Method m = controls.getClass().getMethod("setCamera", OrthographicCamera.class);
            m.invoke(controls, camera);
        } catch (Throwable ignored) {}
    }

    // ---------------------------------------------------
    // HUD RADIAL (MenuHudRenderer) — acesso seguro via overlay
    // ---------------------------------------------------
    private static class MenuHudRendererRef {
        final Object menuHud;
        MenuHudRendererRef(Object menuHud) { this.menuHud = menuHud; }

        Object invoke(String method, Class<?>[] sig, Object[] args) {
            if (menuHud == null) return null;
            try {
                Method m = menuHud.getClass().getMethod(method, sig);
                m.setAccessible(true);
                return m.invoke(menuHud, args);
            } catch (Throwable ignored) {
                return null;
            }
        }

        boolean invokeBool(String method, Class<?>[] sig, Object[] args) {
            Object r = invoke(method, sig, args);
            return (r instanceof Boolean) && (Boolean) r;
        }
    }

    private MenuHudRendererRef getMenuHudRef() {
        try {
            if (uiOverlay == null) return new MenuHudRendererRef(null);
            Object hud = safeInvokeRet(uiOverlay, "hud", new Class[]{}, new Object[]{});
            if (hud == null) return new MenuHudRendererRef(null);

            Object menuHud = safeInvokeRet(hud, "getMenuHud", new Class[]{}, new Object[]{});
            return new MenuHudRendererRef(menuHud);
        } catch (Throwable t) {
            return new MenuHudRendererRef(null);
        }
    }

    private boolean isGearClicked(float x, float y) {
        MenuHudRendererRef mh = getMenuHudRef();
        if (mh.menuHud == null) return false;
        return mh.invokeBool("isGearClicked", new Class[]{float.class, float.class}, new Object[]{x, y});
    }

    private void toggleRadialMenu() {
        MenuHudRendererRef mh = getMenuHudRef();
        if (mh.menuHud == null || jogador == null) return;

        boolean expanded = mh.invokeBool("isExpanded", new Class[]{}, new Object[]{});
        boolean abrir = !expanded;

        if (abrir) {
            mh.invoke("setJogador", new Class[]{Jogador.class}, new Object[]{jogador});
            mh.invoke("recalcIconPositions", new Class[]{}, new Object[]{});
        }

        mh.invoke("setExpanded", new Class[]{boolean.class}, new Object[]{abrir});
    }

    @Override
    public void render(float delta) {
        // Controls update
        try {
            if (controls != null && jogador != null) {
                try {
                    Method atualizar = controls.getClass().getMethod("atualizar");
                    atualizar.invoke(controls);
                } catch (Throwable ignored) {}
                try {
                    Method update = controls.getClass().getMethod("update", Jogador.class, float.class);
                    update.invoke(controls, jogador, delta);
                } catch (Throwable ignored) {}
            }
        } catch (Throwable t) {
            Gdx.app.error("MapScreen", "Erro no update de Controls: " + t.getMessage(), t);
        }

        // ✅ Auto-save com throttle (não trava o render)
        autoSavePosicao(delta);

        // Interações
        if (jogador != null && interactionDetector != null) {
            try {
                Method m = interactionDetector.getClass().getMethod("getNearestTargetInRange", Vector2.class);
                Object res = m.invoke(interactionDetector, new Vector2(jogador.getX(), jogador.getY()));
                if (res instanceof InteractionTargetClient) targetAtual = (InteractionTargetClient) res;
                else targetAtual = null;
            } catch (Throwable ignored) {
                targetAtual = null;
            }

            if (targetAtual != null) interactionTextTimer = 2f;
            else if (interactionTextTimer > 0) interactionTextTimer -= delta;
        }

        try {
            Gdx.gl.glClearColor(0f, 0f, 0f, 1f);
            Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

            // Camera follow
            if (jogador != null) {
                camera.position.lerp(new com.badlogic.gdx.math.Vector3(jogador.getX(), jogador.getY(), 0), 0.2f);
            }
            camera.update();

            // Map
            if (mapRenderer != null) {
                mapRenderer.setView(camera);
                mapRenderer.render();
            }

            // Mundo
            batch.setProjectionMatrix(camera.combined);
            batch.begin();

            if (targetAtual != null && interactionTextTimer > 0) drawInteractionHint();
            renderEntitySafely(jogador, batch, delta);
            for (NPC npc : npcs) renderEntitySafely(npc, batch, delta);

            batch.end();

            // HUD/UI (screen space)
            batch.setProjectionMatrix(cameraUI.combined);
            batch.begin();

            // 1) HUDs antigos (vida/mana/exp etc.) — mantidos
            if (hudRenderer != null && jogador != null) {
                hudRenderer.render(batch, jogador);
            }
            if (miniHudRenderer != null && jogador != null) {
                miniHudRenderer.render(batch, jogador, camera);
            }

            // 2) Overlay novo (menu radial + janelas + (ESC se seu UIOverlay já tiver))
            if (uiOverlay != null) {
                safeInvoke(uiOverlay, "update", new Class[]{float.class}, new Object[]{delta});

                // Se existir renderHudAndEsc(batch,cameraUI) usa. Senão cai no renderHud().
                boolean rendered = safeInvoke(uiOverlay, "renderHudAndEsc",
                        new Class[]{Batch.class, OrthographicCamera.class},
                        new Object[]{batch, cameraUI}
                );
                if (!rendered) {
                    safeInvoke(uiOverlay, "renderHud", new Class[]{}, new Object[]{});
                }
            }

            batch.end();

            // Stage por cima (chat)
            if (stage != null) {
                stage.act(delta);
                stage.draw();
            }

        } catch (Throwable t) {
            Gdx.app.error("MapScreen", "Erro no render: " + t.getMessage(), t);
        }
    }

    private void renderEntitySafely(Object entity, SpriteBatch batch, float delta) {
        if (entity == null) return;

        try {
            Method m1 = entity.getClass().getMethod("render", SpriteBatch.class);
            m1.invoke(entity, batch);
            return;
        } catch (Throwable ignored) {}

        try {
            Method m2 = entity.getClass().getMethod("render", Batch.class);
            m2.invoke(entity, batch);
            return;
        } catch (Throwable ignored) {}

        try {
            Method m3 = entity.getClass().getMethod("render", SpriteBatch.class, float.class);
            m3.invoke(entity, batch, delta);
        } catch (Throwable ignored) {}
    }

    private void drawInteractionHint() {
        try {
            if (targetAtual == null) return;
            String texto;
            try { texto = targetAtual.getInteractionText(); }
            catch (Throwable t) { texto = "Interagir"; }

            Vector2 pos;
            try { pos = targetAtual.getWorldPosition(); }
            catch (Throwable t) { pos = new Vector2(camera.position.x, camera.position.y); }

            font.getData().setScale(1f);
            font.setColor(1f, 1f, 1f, 1f);
            font.draw(batch, texto, pos.x - 10, pos.y + 30);

        } catch (Throwable t) {
            Gdx.app.error("MapScreen", "Erro desenhando dica de interação: " + t.getMessage(), t);
        }
    }

    @Override
    public void resize(int width, int height) {
        try {
            if (camera != null) {
                camera.viewportWidth = width / zoom;
                camera.viewportHeight = height / zoom;
                camera.update();
            }
            if (cameraUI != null) {
                cameraUI.setToOrtho(false, width, height);
                cameraUI.update();
            }
            if (stage != null) stage.getViewport().update(width, height, true);

            if (uiOverlay != null) safeInvoke(uiOverlay, "resize", new Class[]{int.class, int.class}, new Object[]{width, height});

        } catch (Throwable t) {
            Gdx.app.error("MapScreen", "Erro no resize: " + t.getMessage());
        }
    }

    @Override public void pause() {}
    @Override public void resume() {}

    @Override
    public void hide() {
        // ✅ flush no hide (troca de tela)
        salvarUltimaPosicao(true);
    }

    @Override
    public void dispose() {
        try {
            // ✅ flush no dispose (fechando)
            salvarUltimaPosicao(true);

            if (uiOverlay != null) safeInvoke(uiOverlay, "dispose", new Class[]{}, new Object[]{});

            if (batch != null) batch.dispose();
            if (mapRenderer != null) {
                try { mapRenderer.getMap().dispose(); } catch (Throwable ignored) {}
            }
            if (stage != null) stage.dispose();
            if (webSocketManager != null) {
                try { webSocketManager.disconnect(); } catch (Throwable ignored) {}
            }
            if (serverAPI != null) {
                try {
                    Method m = serverAPI.getClass().getMethod("dispose");
                    m.invoke(serverAPI);
                } catch (Throwable ignored) {}
            }
            if (font != null) font.dispose();
            if (shapeRenderer != null) shapeRenderer.dispose();
        } catch (Throwable t) {
            Gdx.app.error("MapScreen", "Erro no dispose: " + t.getMessage(), t);
        }
    }

    @Override
    public boolean keyDown(int keycode) {

        // ENTER: abre/fecha chat
        if (keycode == Input.Keys.ENTER && uiOverlay != null) {
            Object chat = safeInvokeRet(uiOverlay, "chat", new Class[]{}, new Object[] {});
            if (chat != null) {
                safeInvoke(chat, "toggle", new Class[]{}, new Object[]{});
                return true;
            }
        }

        // ESC:
        // 1) se chat aberto -> fecha chat
        // 2) senão -> tenta abrir/fechar ESC menu via overlay (se existir)
        // 3) se não existir esc overlay -> fallback: volta tela anterior
        if (keycode == Input.Keys.ESCAPE) {
            if (uiOverlay != null) {
                Object chat = safeInvokeRet(uiOverlay, "chat", new Class[]{}, new Object[] {});
                if (chat != null) {
                    Object open = safeInvokeRet(chat, "isOpen", new Class[]{}, new Object[] {});
                    if (open instanceof Boolean && (Boolean) open) {
                        safeInvoke(chat, "setOpen", new Class[]{boolean.class}, new Object[]{false});
                        return true;
                    }
                }

                // tenta esc().toggle()
                Object esc = safeInvokeRet(uiOverlay, "esc", new Class[]{}, new Object[] {});
                if (esc != null) {
                    safeInvoke(esc, "toggle", new Class[]{}, new Object[]{});
                    return true;
                }
            }

            // fallback mínimo
            salvarUltimaPosicao(true);
            Gdx.app.postRunnable(() -> game.voltarParaTelaAnterior());
            return true;
        }

        // TAB: abre/fecha menu radial (HUD)
        if (keycode == Input.Keys.TAB) {
            toggleRadialMenu();
            return true;
        }

        return false;
    }

    @Override public boolean keyUp(int keycode) { return false; }
    @Override public boolean keyTyped(char character) { return false; }

    @Override
    public boolean touchDown(int screenX, int screenY, int pointer, int button) {
        if (button == Input.Buttons.LEFT) {
            float x = screenX;
            float y = Gdx.graphics.getHeight() - screenY;

            // Prioridade: ESC menu (se existir e estiver visível)
            if (uiOverlay != null) {
                Object esc = safeInvokeRet(uiOverlay, "esc", new Class[]{}, new Object[] {});
                if (esc != null) {
                    Object vis = safeInvokeRet(esc, "isVisible", new Class[]{}, new Object[] {});
                    if (vis instanceof Boolean && (Boolean) vis) {
                        Object handled = safeInvokeRet(esc, "handleClick", new Class[]{float.class, float.class}, new Object[]{x, y});
                        if (handled instanceof Boolean && (Boolean) handled) return true;
                    }
                }
            }

            // Depois: engrenagem do menu radial
            if (isGearClicked(x, y)) {
                toggleRadialMenu();
                return true;
            }
        }
        return false;
    }

    @Override public boolean touchUp(int screenX, int screenY, int pointer, int button) { return false; }
    @Override public boolean touchDragged(int screenX, int screenY, int pointer) { return false; }

    @Override
    public boolean mouseMoved(int screenX, int screenY) {
        float x = screenX;
        float y = Gdx.graphics.getHeight() - screenY;

        MenuHudRendererRef mh = getMenuHudRef();
        if (mh.menuHud != null) {
            mh.invoke("handleHover", new Class[]{float.class, float.class}, new Object[]{x, y});
        }
        return false;
    }

    @Override
    public boolean scrolled(float amountX, float amountY) {
        zoom += amountY * 0.1f;
        if (zoom < 0.5f) zoom = 0.5f;
        if (zoom > 3f) zoom = 3f;
        configurarCamera();
        return true;
    }

    @Override
    public boolean touchCancelled(int screenX, int screenY, int pointer, int button) {
        return false;
    }

    // ---------------------------------------------------
    // ✅ Auto-save / flush (CharacterService.atualizarPosicao)
    // ---------------------------------------------------
    private void autoSavePosicao(float delta) {
        if (jogador == null || personagemData == null) return;

        int personagemId = getPersonagemId();
        if (personagemId <= 0) return;

        posSaveTimer += delta;
        if (posSaveTimer < POS_SAVE_INTERVAL) return;

        float x = jogador.getX();
        float y = jogador.getY();

        boolean movedEnough = Float.isNaN(lastSavedX) || Float.isNaN(lastSavedY)
                || (Math.abs(x - lastSavedX) >= POS_SAVE_MOVE_THRESHOLD)
                || (Math.abs(y - lastSavedY) >= POS_SAVE_MOVE_THRESHOLD);

        if (!movedEnough) {
            // reseta timer mas não spam salva parado
            posSaveTimer = 0f;
            return;
        }

        // salva “best-effort” async
        salvarUltimaPosicao(false);
    }

    /**
     * Salva posição. Se force=true, ignora threshold/intervalo (flush).
     * Observação: ainda respeita saveInFlight pra não empilhar threads.
     */
    private void salvarUltimaPosicao(boolean force) {
        if (jogador == null || personagemData == null) return;

        int personagemId = getPersonagemId();
        if (personagemId <= 0) {
            Gdx.app.log("MapScreen", "salvarUltimaPosicao: personagemId inválido. Ignorando save.");
            return;
        }

        float x = jogador.getX();
        float y = jogador.getY();

        if (!force) {
            boolean movedEnough = Float.isNaN(lastSavedX) || Float.isNaN(lastSavedY)
                    || (Math.abs(x - lastSavedX) >= POS_SAVE_MOVE_THRESHOLD)
                    || (Math.abs(y - lastSavedY) >= POS_SAVE_MOVE_THRESHOLD);

            if (!movedEnough) {
                posSaveTimer = 0f;
                return;
            }
        }

        // evita flood de threads
        if (saveInFlight) {
            // se já tem um save em andamento, não empilha
            return;
        }
        saveInFlight = true;

        final String mapa = getMapaAtualParaSalvar();
        final int z = getZAtualParaSalvar();

        // atualiza contadores localmente já (pra não salvar repetido se a thread demorar)
        lastSavedX = x;
        lastSavedY = y;
        posSaveTimer = 0f;

        new Thread(() -> {
            try {
                Map<String, Object> resp = CharacterService.atualizarPosicao(personagemId, x, y, z, mapa);

                boolean ok = resp != null && Boolean.TRUE.equals(resp.get("success"));
                if (!ok) {
                    String msg = resp != null ? String.valueOf(resp.get("message")) : "resp=null";
                    System.out.println("[WARN][SAVE_POS] falhou: " + msg);
                } else {
                    System.out.println("[DEBUG][SAVE_POS] ok id=" + personagemId + " x=" + Math.round(x) + " y=" + Math.round(y) + " z=" + z + " mapa=" + mapa);
                }
            } catch (Throwable t) {
                System.out.println("[WARN][SAVE_POS] exceção salvando pos: " + t.getMessage());
            } finally {
                saveInFlight = false;
            }
        }, "pos-save-thread").start();
    }

    private int getPersonagemId() {
        Object idObj = personagemData != null ? personagemData.get("id") : null;
        if (idObj == null) return -1;

        if (idObj instanceof String s) {
            String v = s.trim();
            if (v.isEmpty() || v.equalsIgnoreCase("null")) return -1;
            try { return Integer.parseInt(v); } catch (Throwable ignored) { return -1; }
        }

        if (idObj instanceof Number n) return n.intValue();

        try { return Integer.parseInt(String.valueOf(idObj).trim()); }
        catch (Throwable ignored) { return -1; }
    }

    /**
     * Decide qual "mapa" mandar pro backend.
     * Preferência:
     * 1) personagemData["mapa"] (normalmente "nexus")
     * 2) extrai do caminhoMapa (ex: mapas/nexus.tmx -> "nexus")
     * 3) fallback "nexus"
     */
    private String getMapaAtualParaSalvar() {
        try {
            if (personagemData != null) {
                Object m = personagemData.get("mapa");
                if (m != null) {
                    String s = String.valueOf(m).trim();
                    if (!s.isEmpty() && !s.equalsIgnoreCase("null")) {
                        // normaliza: "nexus.tmx" -> "nexus"
                        if (s.toLowerCase().endsWith(".tmx")) s = s.substring(0, s.length() - 4);
                        return s.toLowerCase();
                    }
                }
            }

            if (caminhoMapa != null && !caminhoMapa.trim().isEmpty()) {
                String p = caminhoMapa.replace("\\", "/");
                int slash = p.lastIndexOf('/');
                String file = (slash >= 0) ? p.substring(slash + 1) : p;
                if (file.toLowerCase().endsWith(".tmx")) file = file.substring(0, file.length() - 4);
                if (!file.trim().isEmpty()) return file.trim().toLowerCase();
            }
        } catch (Throwable ignored) {}

        return "nexus";
    }

    private int getZAtualParaSalvar() {
        try {
            if (personagemData != null && personagemData.get("z") instanceof Number n) return n.intValue();
            if (personagemData != null && personagemData.get("pos_z") instanceof Number n2) return n2.intValue();
        } catch (Throwable ignored) {}
        return 0;
    }

    // ---------------------------------------------------

    private void carregarAreasEspeciais(MapProperties props) {
        Object areas = props.get("areas");
        if (!(areas instanceof ArrayList<?> list)) return;
        for (Object obj : list) {
            if (!(obj instanceof Map)) continue;
            @SuppressWarnings("unchecked")
            Map<String, Object> area = (Map<String, Object>) obj;
            String tipo = (String) area.get("tipo");
            float x = ((Number) area.getOrDefault("x", 0)).floatValue();
            float y = ((Number) area.getOrDefault("y", 0)).floatValue();
            float w = ((Number) area.getOrDefault("w", 0)).floatValue();
            float h = ((Number) area.getOrDefault("h", 0)).floatValue();
            Rectangle ret = new Rectangle(x, y, w, h);
            switch (tipo) {
                case "safezone" -> safeZones.add(ret);
                case "pvpzone" -> pvpZones.add(ret);
                case "danger" -> dangerZones.add(ret);
            }
        }
    }

    private void carregarLuzes(MapProperties props) {
        Object luzesObj = props.get("lights");
        if (!(luzesObj instanceof ArrayList<?> list)) return;
        for (Object obj : list) {
            if (!(obj instanceof Map map)) continue;
            float x = ((Number) map.getOrDefault("x", 0)).floatValue();
            float y = ((Number) map.getOrDefault("y", 0)).floatValue();
            float intensidade = ((Number) map.getOrDefault("intensity", 0.8f)).floatValue();
            lightSources.add(new LightSource(x, y, intensidade));
        }
    }

    private void carregarEscadas(MapProperties props) {
        Object escadasObj = props.get("stairs");
        if (!(escadasObj instanceof ArrayList<?> list)) return;
        for (Object obj : list) {
            if (!(obj instanceof Map map)) continue;
            float x = ((Number) map.getOrDefault("x", 0)).floatValue();
            float y = ((Number) map.getOrDefault("y", 0)).floatValue();
            float w = ((Number) map.getOrDefault("w", 0)).floatValue();
            float h = ((Number) map.getOrDefault("h", 0)).floatValue();
            String destinoMapa = (String) map.getOrDefault("destinoMapa", null);
            float destinoX = ((Number) map.getOrDefault("destinoX", 0)).floatValue();
            float destinoY = ((Number) map.getOrDefault("destinoY", 0)).floatValue();
            Rectangle area = new Rectangle(x, y, w, h);
            stairs.add(new Stair(area, destinoMapa, destinoX, destinoY));
        }
    }

    private void carregarObjetosGenericos(MapProperties props) {
        Object objs = props.get("objects");
        if (!(objs instanceof ArrayList<?> list)) return;
        for (Object obj : list) {
            if (!(obj instanceof Map map)) continue;
            float x = ((Number) map.getOrDefault("x", 0)).floatValue();
            float y = ((Number) map.getOrDefault("y", 0)).floatValue();
            float w = ((Number) map.getOrDefault("w", 0)).floatValue();
            float h = ((Number) map.getOrDefault("h", 0)).floatValue();
            String tipo = (String) map.getOrDefault("tipo", "unknown");
            Rectangle rect = new Rectangle(x, y, w, h);
            genericObjects.add(new GenericObject(tipo, rect));
        }
    }

    private static class Stair {
        public final Rectangle area;
        public final String destinoMapa;
        public final float destinoX, destinoY;
        public Stair(Rectangle area, String destinoMapa, float destinoX, float destinoY) {
            this.area = area; this.destinoMapa = destinoMapa; this.destinoX = destinoX; this.destinoY = destinoY;
        }
    }

    private static class LightSource {
        public final float x, y, intensidade;
        public LightSource(float x, float y, float intensidade) {
            this.x = x; this.y = y; this.intensidade = intensidade;
        }
    }

    private static class GenericObject {
        public final String tipo;
        public final Rectangle rect;
        public GenericObject(String tipo, Rectangle rect) { this.tipo = tipo; this.rect = rect; }
    }
}
