package com.underworld.game.hud;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.underworld.game.hud.windows.HudWindow;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Supplier;

/**
 * Controller central para gerenciar janelas do HUD (Singleton)
 *
 * Versão melhorada:
 * - Registro por ID (ex.: "character", "inventory")
 * - toggleOrCreate(id, factory) para criação lazy + toggle
 * - centraliza janela na primeira abertura
 * - garante bring-to-front/ordem correta
 * - compatível com chamadas antigas (registerWindow/HudWindow)
 */
public class HUDController {
    public static final int DEFAULT_WIDTH = 450;
    public static final int DEFAULT_HEIGHT = 550;
    private static HUDController instance;
    public static HUDController getInstance() {
        if (instance == null) instance = new HUDController();
        return instance;
    }
    // Mapeamento id -> janela (preserva ordem de inserção para lookup previsível)
    private final Map<String, HudWindow> registered = new LinkedHashMap<>();
    // Lista de janelas para render/ordenamento (a última é a que está no topo)
    private final List<HudWindow> windows = new ArrayList<>();
    // Construtor privado para singleton
    private HUDController() { }

    // ------------------------------------------------------------
    // Registro / Unregistro
    // ------------------------------------------------------------
    /**
     * Registra (ou substitui) uma janela com ID conhecido.
     * Se a janela já existir na lista de windows, mantém-a (apenas move a referência).
     */
    public void registerWindow(String id, HudWindow window) {
        if (id == null || window == null) return;
        HudWindow existing = registered.get(id);
        if (existing != null && existing != window) {
            // substitui o mapeamento e remove a instância antiga da lista (se presente)
            registered.put(id, window);
            windows.remove(existing);
        } else {
            registered.put(id, window);
        }
        if (!windows.contains(window)) windows.add(window);
    }
    /**
     * Registra uma janela sem ID (legacy). Gera um ID interno único caso seja necessário.
     * Não adiciona mapeamento por string (a não ser que se queira explicitamente).
     */
    public void registerWindow(HudWindow window) {
        if (window == null) return;
        if (!windows.contains(window)) windows.add(window);
    }
    public void unregisterWindow(String id) {
        if (id == null) return;
        HudWindow w = registered.remove(id);
        if (w != null) windows.remove(w);
    }
    public void unregisterWindow(HudWindow window) {
        if (window == null) return;
        // remove de values e da lista
        registered.values().removeIf(w -> w == window);
        windows.remove(window);
    }

    // ------------------------------------------------------------
    // Abertura / Fechamento / Toggle (por ID)
    // ------------------------------------------------------------
    public void openWindow(String id) {
        HudWindow w = registered.get(id);
        if (w == null) return;
        if (!w.isVisible()) {
            centerWindow(w);
            w.show();
        }
        bringToFront(w);
    }
    public void closeWindow(String id) {
        HudWindow w = registered.get(id);
        if (w == null) return;
        if (w.isVisible()) w.hide();
    }
    public void toggleWindow(String id) {
        HudWindow w = registered.get(id);
        if (w == null) return;
        if (w.isVisible()) {
            w.hide();
        } else {
            centerWindow(w);
            w.show();
            bringToFront(w);
        }
    }
    /**
     * Toggle por instância (compatível com código que manipula objeto diretamente).
     * Se a janela não estiver registrada, será registrada (sem ID).
     */
    public void toggleWindow(HudWindow w) {
        if (w == null) return;
        if (!windows.contains(w)) registerWindow(w);
        if (w.isVisible()) w.hide();
        else {
            centerWindow(w);
            w.show();
            bringToFront(w);
        }
    }
    /**
     * Cria (lazy) uma janela via factory se não existir, registra com o ID, e faz toggle.
     * Uso ideal no MenuHud: toggleOrCreate("character", () -> new CharacterWindow(...));
     */
    public void toggleOrCreate(String id, Supplier<HudWindow> factory) {
        if (id == null || factory == null) return;
        HudWindow existing = registered.get(id);
        if (existing != null) {
            toggleWindow(id);
            return;
        }
        // cria, registra e abre
        try {
            HudWindow w = factory.get();
            if (w == null) {
                Gdx.app.error("HUDController", "Factory retornou null para id=" + id);
                return;
            }
            registerWindow(id, w);
            centerWindow(w);
            w.show();
            bringToFront(w);
            Gdx.app.log("HUDController", "Janela criada e aberta: " + id);
        } catch (Throwable t) {
            Gdx.app.error("HUDController", "Erro criando janela para id=" + id + " -> " + t.getMessage(), t);
        }
    }
    /**
     * Fecha todas as janelas visíveis
     */
    public void closeAll() {
        for (HudWindow w : new ArrayList<>(windows)) {
            try {
                if (w.isVisible()) w.hide();
            } catch (Throwable ignored) {}
        }
    }
    /**
     * Fecha todas as janelas visíveis e retorna true se alguma janela foi fechada.
     * Útil para comportamento: ESC fecha janelas antes de abrir menu ESC.
     */
    public boolean closeAllIfAnyOpen() {
        boolean any = false;
        for (HudWindow w : new ArrayList<>(windows)) {
            try {
                if (w.isVisible()) {
                    w.hide();
                    any = true;
                }
            } catch (Throwable ignored) {}
        }
        return any;
    }

    // ------------------------------------------------------------
    // Render / Update Input
    // ------------------------------------------------------------
    public void render(Batch batch) {
        for (HudWindow w : new ArrayList<>(windows)) {
            try {
                if (w.isVisible()) w.render(batch);
            } catch (Throwable t) {
                Gdx.app.error("HUDController", "Erro ao renderizar janela: " + t.getMessage(), t);
            }
        }
    }
    /**
     * Atualiza input do HUD (drag, trazer para frente, etc).
     * Mantém comportamento onde janelas superiores capturam clique primeiro.
     */
    public void updateInput() {
        float mouseX = Gdx.input.getX();
        float mouseY = Gdx.graphics.getHeight() - Gdx.input.getY();
        // Clique inicial - percorre de cima pra baixo
        if (Gdx.input.isButtonJustPressed(Input.Buttons.LEFT)) {
            for (int i = windows.size() - 1; i >= 0; i--) {
                HudWindow w = windows.get(i);
                if (!w.isVisible()) continue;
                try {
                    // título captura para iniciar drag
                    if (w.getTitleBarBounds() != null && w.getTitleBarBounds().contains(mouseX, mouseY)) {
                        w.startDragging(mouseX, mouseY);
                        bringToFront(w);
                        return;
                    }
                    // clique dentro da janela: apenas traga para frente (não consome input do jogo)
                    if (w.getBounds() != null && w.getBounds().contains(mouseX, mouseY)) {
                        bringToFront(w);
                        return;
                    }
                } catch (Throwable t) {
                    Gdx.app.error("HUDController", "Erro processando clique em janela: " + t.getMessage(), t);
                }
            }
        }
        // Enquanto arrastando
        if (Gdx.input.isButtonPressed(Input.Buttons.LEFT)) {
            for (HudWindow w : windows) {
                if (!w.isVisible()) continue;
                try { w.dragTo(mouseX, mouseY); } catch (Throwable ignored) {}
            }
        } else {
            for (HudWindow w : windows) {
                try { w.stopDragging(); } catch (Throwable ignored) {}
            }
        }
    }

    // ------------------------------------------------------------
    // Utilitários
    // ------------------------------------------------------------
    /**
     * Move a janela para o topo (final da lista)
     */
    public void bringToFront(HudWindow w) {
        if (w == null || !windows.contains(w)) return;
        windows.remove(w);
        windows.add(w);
    }
    /**
     * Centraliza a janela na tela (respeitando seu tamanho).
     * Se a janela já tiver posição definida (não 0,0) mantemos — mas por padrão
     * centralizamos na primeira abertura.
     */
    public void centerWindow(HudWindow w) {
        if (w == null) return;
        try {
            float ww = w.getBounds().width <= 0 ? DEFAULT_WIDTH : w.getBounds().width;
            float hh = w.getBounds().height <= 0 ? DEFAULT_HEIGHT : w.getBounds().height;
            float centerX = (Gdx.graphics.getWidth() - ww) / 2f;
            float centerY = (Gdx.graphics.getHeight() - hh) / 2f;
            // Se a janela já tiver uma posição visível e diferente de 0,0, não forçamos recenter.
            if (Float.compare(w.getBounds().x, 0f) == 0 && Float.compare(w.getBounds().y, 0f) == 0) {
                w.setPosition(centerX, centerY);
            } else {
                // se a janela estiver fora da tela, reposiciona
                if (w.getBounds().x < 0 || w.getBounds().y < 0 ||
                        w.getBounds().x + ww > Gdx.graphics.getWidth() ||
                        w.getBounds().y + hh > Gdx.graphics.getHeight()) {
                    w.setPosition(centerX, centerY);
                }
            }
        } catch (Throwable ignored) {}
    }

    public HudWindow getWindow(String id) { return registered.get(id); }
    @SuppressWarnings("unchecked")
    public <T extends HudWindow> T getWindow(Class<T> clazz) {
        if (clazz == null) return null;
        for (HudWindow w : windows) {
            if (clazz.isAssignableFrom(w.getClass())) return (T) w;
        }
        return null;
    }
    public List<HudWindow> getWindows() {
        return Collections.unmodifiableList(new ArrayList<>(windows));
    }
    /**
     * Abre todas as janelas (centraliza e mostra).
     */
    public void openAll() {
        for (HudWindow w : new ArrayList<>(windows)) {
            try {
                centerWindow(w);
                w.show();
            } catch (Throwable ignored) {}
        }
    }
    /**
     * Esvazia todo o controller (usa com cuidado).
     */
    public void clearAll() {
        for (HudWindow w : new ArrayList<>(windows)) {
            try { w.hide(); } catch (Throwable ignored) {}
        }
        registered.clear();
        windows.clear();
    }

    /**
     * Verifica se há ao menos uma janela visível aberta
     */
    public boolean isAnyOpen() {
        for (HudWindow w : windows) if (w.isVisible()) return true;
        return false;
    }

    /**
     * Método para compatibilidade com chamadas antigas (isAnyWindowOpen)
     */
    public boolean isAnyWindowOpen() {
        return isAnyOpen();
    }
}
