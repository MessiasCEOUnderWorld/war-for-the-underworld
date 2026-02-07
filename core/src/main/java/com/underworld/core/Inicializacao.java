package com.underworld.core;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Graphics.DisplayMode;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.utils.Json;
import com.badlogic.gdx.utils.JsonValue;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Responsável por carregar e aplicar configurações gráficas,
 * volume e demais parâmetros globais do jogo.
 */
public class Inicializacao {

    private static Map<String, Object> config = new HashMap<>();

    /**
     * Aplica resolução, fullscreen e título da janela.
     */
    public static void aplicarConfig(Map<String, Object> configDict) {
        int width = 1280;
        int height = 720;
        boolean fullscreen = false;

        // RESOLUTION =============================================
        if (configDict.containsKey("resolution")) {
            Object res = configDict.get("resolution");

            if (res instanceof int[]) {
                int[] arr = (int[]) res;
                width = arr[0];
                height = arr[1];

            } else if (res instanceof List) {
                List<?> arr = (List<?>) res;
                width = ((Number) arr.get(0)).intValue();
                height = ((Number) arr.get(1)).intValue();
            }
        }

        // FULLSCREEN =============================================
        if (configDict.containsKey("fullscreen")) {
            Object fs = configDict.get("fullscreen");

            if (fs instanceof Boolean) {
                fullscreen = (Boolean) fs;

            } else if (fs instanceof String) {
                fullscreen = Boolean.parseBoolean((String) fs);
            }
        }

        // APLICA MODO DE TELA =====================================
        if (fullscreen) {
            DisplayMode displayMode = Gdx.graphics.getDisplayMode();
            Gdx.graphics.setFullscreenMode(displayMode);
        } else {
            Gdx.graphics.setWindowedMode(width, height);
        }

        Gdx.graphics.setTitle("UnderWorld MMO");
    }

    /**
     * Inicializa o jogo, carrega config.json,
     * aplica resolução, fullscreen, volume etc.
     */
    public static Map<String, Object> inicializarJogo() {

        config = loadConfig();

        aplicarConfig(config);

        // Ajusta volume global =====================================
        float volume = ((Number) config.getOrDefault("volume", 80)).floatValue() / 100f;

        try {
            Music dummy = Gdx.audio.newMusic(Gdx.files.internal("assets/sounds/cave_ambience.ogg"));
            dummy.setVolume(volume);
            dummy.dispose();
        } catch (Exception e) {
            System.out.println("[INFO] Nenhuma música inicial carregada ainda.");
        }

        return config;
    }

    /**
     * Carrega config.json usando o sistema nativo da LibGDX.
     * Mantém o mesmo comportamento do seu original,
     * mas agora preserva tipos corretos.
     */
    private static Map<String, Object> loadConfig() {
        Map<String, Object> cfg = new HashMap<>();

        try {
            Json json = new Json();
            JsonValue root = json.fromJson(null, Gdx.files.local("config.json"));

            if (root != null) {
                for (JsonValue entry : root) {
                    // Usa auto-deteção de tipo do JsonValue
                    if (entry.isNumber()) {
                        cfg.put(entry.name, entry.asInt());

                    } else if (entry.isBoolean()) {
                        cfg.put(entry.name, entry.asBoolean());

                    } else if (entry.isArray()) {
                        int[] arr = new int[entry.size];
                        for (int i = 0; i < entry.size; i++) {
                            arr[i] = entry.get(i).asInt();
                        }
                        cfg.put(entry.name, arr);

                    } else {
                        cfg.put(entry.name, entry.asString());
                    }
                }
            }

        } catch (Exception e) {
            // Defaults idênticos aos seus =============================
            cfg.put("resolution", new int[]{1280, 720});
            cfg.put("fullscreen", false);
            cfg.put("volume", 80);
        }

        return cfg;
    }

    public static Map<String, Object> getConfig() {
        return config;
    }
}
