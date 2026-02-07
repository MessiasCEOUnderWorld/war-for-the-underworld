package com.underworld.game.hud;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.math.Vector3;

import java.util.ArrayList;
import java.util.List;

import com.underworld.game.entities.jogador.Jogador;

public class MenuHudRenderer {
    private Texture gearIcon;
    private Vector2 gearPos = new Vector2();
    private float gearSize = 50f;

    private boolean expanded = false;
    private float radius = 100f;

    private final List<MenuButton> buttons = new ArrayList<>();
    private TooltipManager tooltipManager;

    private boolean initialized = false;
    private boolean drawBackground = true;

    private Jogador jogador;
    private com.badlogic.gdx.graphics.OrthographicCamera camera;

    private Vector2 menuCenterPos = new Vector2();

    private final String[] iconNames = {
        "character", "class", "equipment",
        "inventory", "map", "pets",
        "profession", "quests", "race"
    };

    public MenuHudRenderer(TooltipManager tooltipManager) {
        this.tooltipManager = tooltipManager;
        try {
            gearIcon = new Texture(Gdx.files.internal("hud/gear.png"));
            Gdx.app.log("MenuHudRenderer", "gearIcon carregado com sucesso");
        } catch (Exception e) {
            Gdx.app.error("MenuHudRenderer", "Falha ao carregar hud/gear.png", e);
        }
    }

    public void setJogador(Jogador jogador) {
        this.jogador = jogador;
    }

    public void setCamera(com.badlogic.gdx.graphics.OrthographicCamera camera) {
        this.camera = camera;
    }

    public boolean isExpanded() {
        return expanded;
    }

    // ✅ NOVO: API explícita (MapScreen consegue controlar sem gambiarra)
    public void setExpanded(boolean expanded) {
        if (!initialized) {
            // Se ainda não inicializou, só registra estado.
            this.expanded = expanded;
            return;
        }

        this.expanded = expanded;

        if (this.expanded) {
            recalcIconPositions();
            for (MenuButton b : buttons) {
                b.show();
            }
        } else {
            for (MenuButton b : buttons) {
                b.hide();
            }
        }
    }

    // ✅ NOVO: helper
    public void toggleExpanded() {
        setExpanded(!expanded);
    }

    // ✅ NOVO: alias do clique na engrenagem (o MapScreen queria isso)
    public boolean isGearClicked(float x, float y) {
        return containsGear(x, y);
    }

    public void initializeButtons() {
        buttons.clear();
        for (int i = 0; i < iconNames.length; i++) {
            final int index = i;
            try {
                Texture icon = new Texture(Gdx.files.internal("hud/icons/" + iconNames[index] + ".png"));
                MenuButton button = new MenuButton(icon, () -> {
                    Gdx.app.log("MenuHudRenderer", "Icone " + iconNames[index] + " clicado!");
                });
                button.setSize(40f);
                buttons.add(button);
            } catch (Exception e) {
                Gdx.app.error("MenuHudRenderer", "Falha ao carregar ícone: " + iconNames[index], e);
            }
        }
        initialized = true;
        Gdx.app.log("MenuHudRenderer", "HUD inicializado com " + buttons.size() + " botões.");

        // garante estado visual coerente
        if (expanded) {
            setExpanded(true);
        } else {
            for (MenuButton b : buttons) b.hide();
        }
    }

    public void recalcIconPositions() {
        if (!initialized) return;

        if (jogador == null || camera == null) {
            menuCenterPos.set(Gdx.graphics.getWidth() / 2f, Gdx.graphics.getHeight() / 2f);
        } else {
            Vector3 worldPos = new Vector3(jogador.getX(), jogador.getY(), 0);
            Vector3 screenPos = camera.project(worldPos);
            menuCenterPos.set(screenPos.x, screenPos.y);
        }

        if (buttons.isEmpty()) return;

        float angleStep = 360f / buttons.size();

        for (int i = 0; i < buttons.size(); i++) {
            float angle = i * angleStep;
            float rad = (float) Math.toRadians(angle);
            float x = menuCenterPos.x + (float) Math.cos(rad) * radius - buttons.get(i).getSize() / 2f;
            float y = menuCenterPos.y + (float) Math.sin(rad) * radius - buttons.get(i).getSize() / 2f;

            buttons.get(i).setPosition(x, y);

            // mantém o seu comportamento original: recalc sempre esconde,
            // e quem decide mostrar é o setExpanded(true)/handleClick()
            buttons.get(i).hide();
        }
    }

    public void render(Batch batch, float alpha) {
        if (!initialized) return;

        // ✅ Engrenagem sempre visível no canto (teu requisito 1️⃣)
        if (drawBackground && gearIcon != null) {
            batch.draw(gearIcon, gearPos.x, gearPos.y, gearSize, gearSize);
        }

        if (expanded) {
            for (MenuButton b : buttons) {
                if (b != null) b.render(batch);
            }
        }

        if (tooltipManager != null) tooltipManager.render(batch);
    }

    public void update(float delta) {
        if (!initialized) return;

        for (MenuButton b : buttons) {
            b.update(delta);
        }

        if (tooltipManager != null) tooltipManager.update(delta);
    }

    public boolean handleClick(float x, float y) {
        if (!initialized) return false;

        if (containsGear(x, y)) {
            // Mantém sua lógica original, mas agora usando API
            setExpanded(!expanded);
            return true;
        }

        if (expanded) {
            for (MenuButton b : buttons) {
                if (b.contains(x, y)) {
                    b.trigger();
                    setExpanded(false);
                    return true;
                }
            }
        }

        return false;
    }

    public void handleHover(float x, float y) {
        if (!initialized) {
            if (tooltipManager != null) tooltipManager.stopHover();
            return;
        }

        boolean hovering = false;

        if (containsGear(x, y)) {
            if (tooltipManager != null) tooltipManager.stopHover();
            return;
        }

        if (expanded) {
            for (MenuButton b : buttons) {
                if (b.contains(x, y)) {
                    hovering = true;
                    break;
                }
            }
        }

        if (!hovering && tooltipManager != null) tooltipManager.stopHover();
    }

    private boolean containsGear(float px, float py) {
        return px >= gearPos.x && px <= gearPos.x + gearSize &&
               py >= gearPos.y && py <= gearPos.y + gearSize;
    }

    public void setMenuPosition(float x, float y) {
        setGearPosition(x, y);
    }

    public void setGearPosition(float x, float y) {
        this.gearPos.set(x, y);
    }

    public void setGearSize(float size) {
        this.gearSize = size;
    }

    public void setRadius(float radius) {
        this.radius = radius;
    }

    public void setButtons(List<MenuButton> newButtons) {
        buttons.clear();
        buttons.addAll(newButtons);
        initialized = true;

        recalcIconPositions();

        // mantém coerência visual
        if (expanded) setExpanded(true);
        else for (MenuButton b : buttons) b.hide();
    }

    public void initialize() {
        initializeButtons();
    }
}
