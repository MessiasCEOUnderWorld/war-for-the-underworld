package com.underworld.game.ui.overlay;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.underworld.game.entities.jogador.Jogador;
import com.underworld.game.hud.HUDController;
import com.underworld.game.hud.MenuButton;
import com.underworld.game.hud.MenuHudRenderer;
import com.underworld.game.hud.TooltipManager;
import com.underworld.game.hud.TooltipWindow;
import com.underworld.game.hud.windows.CharacterWindow;
import com.underworld.game.hud.windows.HudWindow;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

/**
 * HudOverlay
 * Responsável pelo HUD/Menu (fora do Chat):
 * - TooltipManager + MenuHudRenderer (menu radial)
 * - Integração com HUDController (janelas)
 *
 * Agora ele também recria a configuração do menu do jogador
 * (ícones, botões, actions) que antes ficava no MapScreen.
 */
public class HudOverlay {

    private final HUDController hudController;

    private TooltipManager tooltipManager;
    private MenuHudRenderer menuHud;

    private Batch batch;
    private OrthographicCamera cameraWorld;
    private OrthographicCamera cameraUI;
    private Jogador jogador;

    // Ícones e botões do radial
    private Texture[] iconTextures;
    private List<MenuButton> menuButtons;

    // Janelas
    private CharacterWindow charWin;
    private HudWindow invWin;
    private HudWindow equipWin;
    private HudWindow classWin;
    private HudWindow raceWin;
    private HudWindow professionWin;
    private HudWindow mapWin;
    private HudWindow questsWin;
    private HudWindow petsWin;

    public HudOverlay(HUDController hudController) {
        this.hudController = hudController;
    }

    /** Cria estruturas base do HUD (chame 1x no show()) */
    public void init() {
        tooltipManager = new TooltipManager();
        menuHud = new MenuHudRenderer(tooltipManager);

        // engrenagem no topo-direita
        menuHud.setGearPosition(Gdx.graphics.getWidth() - 70, Gdx.graphics.getHeight() - 70);

        // cria ícones e botões do radial
        carregarIconesMenu();
        configurarMenuButtons();

        // injeta botões + inicializa layout do radial
        if (menuHud != null && menuButtons != null) {
            menuHud.setButtons(menuButtons);
            menuHud.initialize();
        }
    }

    /**
     * Injeta dependências (para não depender do MapScreen).
     * Chame após criar jogador/câmeras/batch.
     */
    public void bind(Batch batch, OrthographicCamera cameraWorld, OrthographicCamera cameraUI, Jogador jogador) {
        this.batch = batch;
        this.cameraWorld = cameraWorld;
        this.cameraUI = cameraUI;
        this.jogador = jogador;

        // MenuHudRenderer usa camera do mundo e jogador
        if (menuHud != null) {
            safeInvoke(menuHud, "setCamera", new Class[]{OrthographicCamera.class}, new Object[]{cameraWorld});
            safeInvoke(menuHud, "setJogador", new Class[]{Jogador.class}, new Object[]{jogador});
            safeInvoke(menuHud, "recalcIconPositions", new Class[]{}, new Object[]{});
        }

        // HudController: tenta setters comuns (sem quebrar se não existir)
        safeInvoke(hudController, "setBatch", new Class[]{Batch.class}, new Object[]{batch});
        safeInvoke(hudController, "setCamera", new Class[]{OrthographicCamera.class}, new Object[]{cameraUI});
        safeInvoke(hudController, "setJogador", new Class[]{Jogador.class}, new Object[]{jogador});
    }

    /** Atualizações do HUD */
    public void update(float delta) {
        // animações internas do radial (se existir update(delta))
        safeInvoke(menuHud, "update", new Class[]{float.class}, new Object[]{delta});

        // se seu HUDController tiver update(delta)
        safeInvoke(hudController, "update", new Class[]{float.class}, new Object[]{delta});
    }

    /** Render do HUD que desenha via Batch (MapScreen chama dentro do begin/end) */
    public void render() {
        if (batch == null) return;

        // menu radial
        if (menuHud != null) {
            boolean ok = safeInvoke(menuHud, "render", new Class[]{Batch.class}, new Object[]{batch});
            if (!ok) {
                safeInvoke(menuHud, "render", new Class[]{Batch.class, float.class}, new Object[]{batch, 1f});
            }
        }

        // janelas (inventário, personagem etc)
        safeInvoke(hudController, "render", new Class[]{Batch.class}, new Object[]{batch});
    }

    public MenuHudRenderer getMenuHud() {
        return menuHud;
    }

    public TooltipManager getTooltipManager() {
        return tooltipManager;
    }

    public void resize(int width, int height) {
        if (menuHud != null) {
            menuHud.setGearPosition(width - 70, height - 70);
            safeInvoke(menuHud, "recalcIconPositions", new Class[]{}, new Object[]{});
        }
        safeInvoke(hudController, "resize", new Class[]{int.class, int.class}, new Object[]{width, height});
    }

    public void dispose() {
        if (iconTextures != null) {
            for (Texture tx : iconTextures) {
                try { if (tx != null) tx.dispose(); } catch (Throwable ignored) {}
            }
        }
        iconTextures = null;
        menuButtons = null;
    }

    // -------------------- Menu radial: ícones e botões --------------------

    private void carregarIconesMenu() {
        String[] iconFiles = new String[]{
                "hud/icons/character.png",
                "hud/icons/class.png",
                "hud/icons/race.png",
                "hud/icons/profession.png",
                "hud/icons/inventory.png",
                "hud/icons/equipment.png",
                "hud/icons/map.png",
                "hud/icons/quests.png",
                "hud/icons/pets.png"
        };

        iconTextures = new Texture[iconFiles.length];
        for (int i = 0; i < iconFiles.length; i++) {
            try {
                iconTextures[i] = new Texture(Gdx.files.internal(iconFiles[i]));
            } catch (Throwable t) {
                Gdx.app.error("HudOverlay", "Erro carregando ícone: " + iconFiles[i], t);
                iconTextures[i] = null;
            }
        }
    }

    private void configurarMenuButtons() {
        menuButtons = new ArrayList<>();

        Runnable[] actions = new Runnable[9];
        TooltipWindow[] tooltips = new TooltipWindow[9];
        for (int i = 0; i < 9; i++) tooltips[i] = new TooltipWindow();

        actions[0] = () -> {
            if (charWin == null) {
                charWin = new CharacterWindow(jogador, null);
                hudController.registerWindow(charWin);
            }
            hudController.toggleWindow(charWin);
        };
        tooltips[0].setText("Personagem");

        actions[1] = () -> {
            if (classWin == null) {
                classWin = new HudWindow("Classe", 100, 100, 450, 550, null) {
                    @Override protected void renderContent(Batch batch) {}
                };
                hudController.registerWindow(classWin);
            }
            hudController.toggleWindow(classWin);
        };
        tooltips[1].setText("Classe");

        actions[2] = () -> {
            if (raceWin == null) {
                raceWin = new HudWindow("Raça", 150, 150, 450, 550, null) {
                    @Override protected void renderContent(Batch batch) {}
                };
                hudController.registerWindow(raceWin);
            }
            hudController.toggleWindow(raceWin);
        };
        tooltips[2].setText("Raça");

        actions[3] = () -> {
            if (professionWin == null) {
                professionWin = new HudWindow("Profissão", 200, 200, 450, 550, null) {
                    @Override protected void renderContent(Batch batch) {}
                };
                hudController.registerWindow(professionWin);
            }
            hudController.toggleWindow(professionWin);
        };
        tooltips[3].setText("Profissão");

        actions[4] = () -> {
            if (invWin == null) {
                invWin = new HudWindow("Inventário", 50, 50, 450, 550, null) {
                    @Override protected void renderContent(Batch batch) {}
                };
                hudController.registerWindow(invWin);
            }
            hudController.toggleWindow(invWin);
        };
        tooltips[4].setText("Inventário");

        actions[5] = () -> {
            if (equipWin == null) {
                equipWin = new HudWindow("Equipamentos", 520, 50, 450, 550, null) {
                    @Override protected void renderContent(Batch batch) {}
                };
                hudController.registerWindow(equipWin);
            }
            hudController.toggleWindow(equipWin);
        };
        tooltips[5].setText("Equipamentos");

        actions[6] = () -> {
            if (mapWin == null) {
                mapWin = new HudWindow("Mapa", 100, 100, 450, 550, null) {
                    @Override protected void renderContent(Batch batch) {}
                };
                hudController.registerWindow(mapWin);
            }
            hudController.toggleWindow(mapWin);
        };
        tooltips[6].setText("Mapa");

        actions[7] = () -> {
            if (questsWin == null) {
                questsWin = new HudWindow("Missões", 150, 150, 450, 550, null) {
                    @Override protected void renderContent(Batch batch) {}
                };
                hudController.registerWindow(questsWin);
            }
            hudController.toggleWindow(questsWin);
        };
        tooltips[7].setText("Missões");

        actions[8] = () -> {
            if (petsWin == null) {
                petsWin = new HudWindow("Pets", 200, 200, 450, 550, null) {
                    @Override protected void renderContent(Batch batch) {}
                };
                hudController.registerWindow(petsWin);
            }
            hudController.toggleWindow(petsWin);
        };
        tooltips[8].setText("Pets");

        for (int i = 0; i < 9; i++) {
            if (iconTextures != null && iconTextures.length > i && iconTextures[i] != null) {
                menuButtons.add(new MenuButton(iconTextures[i], actions[i], tooltips[i]));
            }
        }
    }

    // ------------------ Utilitário de reflexão (anti-quebra) ------------------

    private boolean safeInvoke(Object target, String methodName, Class<?>[] paramTypes, Object[] args) {
        if (target == null) return false;
        try {
            Method m = target.getClass().getMethod(methodName, paramTypes);
            m.setAccessible(true);
            m.invoke(target, args);
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }
}
