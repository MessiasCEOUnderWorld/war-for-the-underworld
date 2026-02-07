package com.underworld.config;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.utils.Json;
import com.badlogic.gdx.utils.ObjectMap;

/**
 * Carrega e salva config.json, e converte para/desde ConfigState.
 * Equivalente a load_config() e save_config() do Python.
 */
public class ConfigManager {

    private static final String CONFIG_PATH = "config.json";

    public static ConfigState load() {
        ConfigState state = new ConfigState();
        try {
            if (Gdx.files.local(CONFIG_PATH).exists()) {
                Json json = new Json();
                ObjectMap<String, Object> data = json.fromJson(ObjectMap.class, Gdx.files.local(CONFIG_PATH));

                // Resolution
                if (data.containsKey("resolution")) {
                    Object res = data.get("resolution");
                    if (res instanceof Object[]) {
                        Object[] arr = (Object[]) res;
                        state.setResolution(new int[]{
                                ((Number) arr[0]).intValue(),
                                ((Number) arr[1]).intValue()
                        });
                    } else if (res instanceof com.badlogic.gdx.utils.Array) {
                        com.badlogic.gdx.utils.Array<?> arr = (com.badlogic.gdx.utils.Array<?>) res;
                        state.setResolution(new int[]{
                                ((Number) arr.get(0)).intValue(),
                                ((Number) arr.get(1)).intValue()
                        });
                    } else if (res instanceof java.util.List) {
                        java.util.List<?> arr = (java.util.List<?>) res;
                        state.setResolution(new int[]{
                                ((Number) arr.get(0)).intValue(),
                                ((Number) arr.get(1)).intValue()
                        });
                    }
                }

                // Fullscreen
                if (data.containsKey("fullscreen")) {
                    state.setFullscreen(Boolean.parseBoolean(String.valueOf(data.get("fullscreen"))));
                }

                // Volume, brightness, fps
                if (data.containsKey("volume")) {
                    state.setVolume(((Number) data.get("volume")).intValue());
                }
                if (data.containsKey("brightness")) {
                    state.setBrightness(((Number) data.get("brightness")).intValue());
                }
                if (data.containsKey("fps")) {
                    state.setFps(((Number) data.get("fps")).intValue());
                }

                // Optional indices
                if (data.containsKey("res_index")) {
                    state.setResIndex(((Number) data.get("res_index")).intValue());
                }
                if (data.containsKey("fps_index")) {
                    state.setFpsIndex(((Number) data.get("fps_index")).intValue());
                }
            }
        } catch (Exception e) {
            Gdx.app.log("ConfigManager", "Falha ao carregar config, usando defaults: " + e.getMessage());
        }
        return state;
    }

    public static void save(ConfigState state) {
        try {
            Json json = new Json();
            ObjectMap<String, Object> data = new ObjectMap<>();

            data.put("resolution", state.getResolution());
            data.put("fullscreen", state.isFullscreen());
            data.put("volume", state.getVolume());
            data.put("brightness", state.getBrightness());
            data.put("fps", state.getFps());
            data.put("res_index", state.getResIndex());
            data.put("fps_index", state.getFpsIndex());

            String pretty = json.prettyPrint(data);
            Gdx.files.local(CONFIG_PATH).writeString(pretty, false);
        } catch (Exception e) {
            Gdx.app.error("ConfigManager", "Falha ao salvar config: " + e.getMessage());
        }
    }
}
