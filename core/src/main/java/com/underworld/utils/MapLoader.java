package com.underworld.utils;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.maps.MapLayer;
import com.badlogic.gdx.maps.MapObject;
import com.badlogic.gdx.maps.MapObjects;
import com.badlogic.gdx.maps.MapProperties;
import com.badlogic.gdx.maps.objects.RectangleMapObject;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.maps.tiled.TmxMapLoader;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;

import java.util.*;

/**
 * Carrega mapas TMX e extrai metadados - VERSÃO AJUSTADA
 * Observação: seus assets ficam em assets/mapas e assets/tilesets.
 * Este loader tenta resolver caminhos comuns e falhar de forma controlada.
 */
public class MapLoader {

    public static class MapData {
        public TiledMap mapa;
        public List<Rectangle> escadas = new ArrayList<>();
        public List<NPCData> npcs = new ArrayList<>();
        public List<LightData> luzes = new ArrayList<>();
        public List<ItemData> itens = new ArrayList<>();
        public List<ZoneData> zonas = new ArrayList<>();
        public Vector2 spawn = null;
        public MapProperties propriedades = new MapProperties();
        public String musicaAmbiente = null;
        public String efeitoSonoro = null;
    }

    public static class NPCData {
        public String nome;
        public Rectangle rect;
        public MapProperties propriedades = new MapProperties();
        public List<String> dialogos = new ArrayList<>();
        public String questId;

        public NPCData(String nome, Rectangle rect) {
            this.nome = nome;
            this.rect = rect;
        }
    }

    public static class LightData {
        public Rectangle rect;
        public String tipo;
        public ColorData cor;
        public float intensidade;
        public boolean piscante;
        public float raio;

        public LightData(Rectangle rect, String tipo) {
            this.rect = rect;
            this.tipo = tipo;
        }
    }

    public static class ItemData {
        public String nome;
        public Rectangle rect;
        public String tipo;
        public int quantidade = 1;
        public MapProperties propriedades = new MapProperties();

        public ItemData(String nome, Rectangle rect, String tipo) {
            this.nome = nome;
            this.rect = rect;
            this.tipo = tipo;
        }
    }

    public static class ZoneData {
        public String nome;
        public Rectangle rect;
        public String tipo;
        public MapProperties propriedades = new MapProperties();

        public ZoneData(String nome, Rectangle rect, String tipo) {
            this.nome = nome;
            this.rect = rect;
            this.tipo = tipo;
        }
    }

    public static class ColorData {
        public float r, g, b, a;

        public ColorData(float r, float g, float b, float a) {
            this.r = r;
            this.g = g;
            this.b = b;
            this.a = a;
        }
    }

    /**
     * Carrega um mapa TMX e extrai todos os metadados.
     * Aceita caminhos relativos como "mapas/nexus.tmx" ou "nexus.tmx" e tenta resolver em assets/.
     */
    public static MapData carregarMapa(String caminhoTmx) {
        MapData data = new MapData();

        if (caminhoTmx == null || caminhoTmx.trim().isEmpty()) {
            Gdx.app.error("MapLoader", "caminhoTmx vazio");
            return data;
        }

        String tentativa = caminhoTmx.trim();

        // Normalizar: remover "assets/" se for passado, garantir não duplicar
        if (tentativa.startsWith("assets/")) {
            tentativa = tentativa.substring("assets/".length());
        }

        // Possíveis variações a tentar, na ordem
        String[] candidatos = new String[] {
            tentativa,
            "mapas/" + tentativa,
            "assets/" + tentativa,
            "assets/mapas/" + tentativa
        };

        FileHandle handle = null;
        String usado = null;
        for (String cand : candidatos) {
            FileHandle fh = Gdx.files.internal(cand);
            if (fh != null && fh.exists()) {
                handle = fh;
                usado = cand;
                break;
            }
        }

        if (handle == null) {
            Gdx.app.error("MapLoader", "Arquivo TMX não encontrado em caminhos esperados: " + Arrays.toString(candidatos));
            return data;
        }

        try {
            Gdx.app.log("MapLoader", "Carregando TMX de: " + usado);
            TmxMapLoader loader = new TmxMapLoader();
            data.mapa = loader.load(usado);
            if (data.mapa == null) {
                Gdx.app.error("MapLoader", "TmxMapLoader retornou mapa nulo para: " + usado);
                return data;
            }
            data.propriedades = data.mapa.getProperties();

            extrairPropriedadesGlobais(data);

            for (MapLayer layer : data.mapa.getLayers()) {
                processarCamada(layer, data);
            }

            Gdx.app.log("MapLoader", "Mapa carregado: " + usado);
            Gdx.app.log("MapLoader", "Escadas: " + data.escadas.size());
            Gdx.app.log("MapLoader", "NPCs: " + data.npcs.size());
            Gdx.app.log("MapLoader", "Luzes: " + data.luzes.size());
            Gdx.app.log("MapLoader", "Itens: " + data.itens.size());
            Gdx.app.log("MapLoader", "Zonas: " + data.zonas.size());

        } catch (Exception e) {
            Gdx.app.error("MapLoader", "Erro ao carregar mapa: " + usado, e);
            // garantir que mapa não fique parcialmente preenchido
            if (data.mapa != null) {
                try { data.mapa.dispose(); } catch (Exception ignored) {}
                data.mapa = null;
            }
        }

        return data;
    }

    private static void extrairPropriedadesGlobais(MapData data) {
        if (data == null || data.propriedades == null) return;

        // Música e efeitos sonoros
        if (data.propriedades.containsKey("musica")) {
            data.musicaAmbiente = String.valueOf(data.propriedades.get("musica"));
        }
        if (data.propriedades.containsKey("efeito_sonoro")) {
            data.efeitoSonoro = String.valueOf(data.propriedades.get("efeito_sonoro"));
        }

        // Spawn point global - aceitar tipos Number ou String
        if (data.propriedades.containsKey("spawn_x") && data.propriedades.containsKey("spawn_y")) {
            try {
                float spawnX = toFloat(data.propriedades.get("spawn_x"));
                float spawnY = toFloat(data.propriedades.get("spawn_y"));
                data.spawn = new Vector2(spawnX, spawnY);
            } catch (Exception e) {
                Gdx.app.error("MapLoader", "Erro ao parsear spawn_x/spawn_y: " + e.getMessage());
            }
        }
    }

    private static void processarCamada(MapLayer layer, MapData data) {
        if (layer == null || data == null) return;

        String layerName = layer.getName() != null ? layer.getName().toLowerCase() : "";
        MapObjects objects = layer.getObjects();

        for (MapObject object : objects) {
            if (object instanceof RectangleMapObject) {
                Rectangle rect = ((RectangleMapObject) object).getRectangle();
                MapProperties props = object.getProperties();

                // Determina o tipo do objeto baseado no nome da layer e propriedades
                if (layerName.contains("escada") || layerName.contains("stair") ||
                        props.containsKey("escada") || props.containsKey("stair")) {
                    processarEscada(rect, props, data);
                } else if (layerName.contains("npc") || props.containsKey("npc")) {
                    processarNPC(rect, props, data);
                } else if (layerName.contains("luz") || layerName.contains("light") ||
                        props.containsKey("luz") || props.containsKey("light")) {
                    processarLuz(rect, props, data);
                } else if (layerName.contains("item") || props.containsKey("item")) {
                    processarItem(rect, props, data);
                } else if (layerName.contains("zona") || layerName.contains("zone") ||
                        props.containsKey("zona") || props.containsKey("zone")) {
                    processarZona(rect, props, data);
                } else if (props.containsKey("spawn")) {
                    processarSpawn(rect, props, data);
                }
            }
        }
    }

    private static void processarEscada(Rectangle rect, MapProperties props, MapData data) {
        if (rect == null || data == null) return;
        data.escadas.add(rect);

        String destino = props != null && props.containsKey("destino") ? String.valueOf(props.get("destino")) : "Nenhum";
        Gdx.app.log("MapLoader", "Escada encontrada: " + rect + ", destino: " + destino);
    }

    private static void processarNPC(Rectangle rect, MapProperties props, MapData data) {
        if (rect == null || data == null) return;

        String nome = "NPC Desconhecido";
        if (props != null) {
            if (props.containsKey("nome")) nome = String.valueOf(props.get("nome"));
            else if (props.containsKey("name")) nome = String.valueOf(props.get("name"));
        }

        NPCData npc = new NPCData(nome, rect);

        if (props != null) {
            Iterator<String> keys = props.getKeys();
            while (keys.hasNext()) {
                String key = keys.next();
                npc.propriedades.put(key, props.get(key));
            }

            // Processa diálogos (chave 'dialogo' contendo frases separadas por ;)
            if (props.containsKey("dialogo")) {
                String dialogoStr = String.valueOf(props.get("dialogo"));
                if (dialogoStr != null) {
                    String[] falas = dialogoStr.split(";");
                    for (String fala : falas) {
                        if (!fala.trim().isEmpty()) {
                            npc.dialogos.add(fala.trim());
                        }
                    }
                }
            }

            if (props.containsKey("quest")) {
                npc.questId = String.valueOf(props.get("quest"));
            }
        }

        data.npcs.add(npc);
        Gdx.app.log("MapLoader", "NPC encontrado: " + nome + " em " + rect);
    }

    private static void processarLuz(Rectangle rect, MapProperties props, MapData data) {
        if (rect == null || data == null) return;

        String tipo = "torch";
        if (props != null) {
            if (props.containsKey("tipo")) tipo = String.valueOf(props.get("tipo"));
            else if (props.containsKey("type")) tipo = String.valueOf(props.get("type"));
        }

        LightData luz = new LightData(rect, tipo);

        if (props != null && props.containsKey("cor_r") && props.containsKey("cor_g") &&
                props.containsKey("cor_b") && props.containsKey("cor_a")) {
            try {
                float r = toFloat(props.get("cor_r"));
                float g = toFloat(props.get("cor_g"));
                float b = toFloat(props.get("cor_b"));
                float a = toFloat(props.get("cor_a"));
                luz.cor = new ColorData(r, g, b, a);
            } catch (Exception ignored) {
                luz.cor = new ColorData(1.0f, 0.6f, 0.2f, 0.8f);
            }
        } else {
            luz.cor = new ColorData(1.0f, 0.6f, 0.2f, 0.8f);
        }

        luz.intensidade = props != null && (props.containsKey("intensidade") || props.containsKey("intensity"))
                ? toFloat(props.containsKey("intensidade") ? props.get("intensidade") : props.get("intensity"))
                : 1.0f;

        luz.raio = props != null && (props.containsKey("raio") || props.containsKey("radius"))
                ? toFloat(props.containsKey("raio") ? props.get("raio") : props.get("radius"))
                : 128f;

        luz.piscante = props != null && (props.containsKey("piscante") || props.containsKey("flickering"))
                ? toBoolean(props.containsKey("piscante") ? props.get("piscante") : props.get("flickering"))
                : false;

        data.luzes.add(luz);
        Gdx.app.log("MapLoader", "Luz encontrada: " + tipo + " em " + rect);
    }

    private static void processarItem(Rectangle rect, MapProperties props, MapData data) {
        if (rect == null || data == null) return;

        String nome = "Item Desconhecido";
        if (props != null) {
            if (props.containsKey("nome")) nome = String.valueOf(props.get("nome"));
            else if (props.containsKey("name")) nome = String.valueOf(props.get("name"));
        }

        String tipo = "misc";
        if (props != null) {
            if (props.containsKey("tipo")) tipo = String.valueOf(props.get("tipo"));
            else if (props.containsKey("type")) tipo = String.valueOf(props.get("type"));
        }

        ItemData item = new ItemData(nome, rect, tipo);

        if (props != null && (props.containsKey("quantidade") || props.containsKey("quantity"))) {
            Number quantidade = props.containsKey("quantidade") ? (Number) props.get("quantidade") : (Number) props.get("quantity");
            if (quantidade != null) item.quantidade = quantidade.intValue();
        }

        if (props != null) {
            Iterator<String> keys = props.getKeys();
            while (keys.hasNext()) {
                String key = keys.next();
                item.propriedades.put(key, props.get(key));
            }
        }

        data.itens.add(item);
        Gdx.app.log("MapLoader", "Item encontrado: " + nome + " (" + tipo + ") em " + rect);
    }

    private static void processarZona(Rectangle rect, MapProperties props, MapData data) {
        if (rect == null || data == null) return;

        String nome = "Zona Desconhecida";
        if (props != null) {
            if (props.containsKey("nome")) nome = String.valueOf(props.get("nome"));
            else if (props.containsKey("name")) nome = String.valueOf(props.get("name"));
        }

        String tipo = "geral";
        if (props != null) {
            if (props.containsKey("tipo")) tipo = String.valueOf(props.get("tipo"));
            else if (props.containsKey("type")) tipo = String.valueOf(props.get("type"));
        }

        ZoneData zona = new ZoneData(nome, rect, tipo);

        if (props != null) {
            Iterator<String> keys = props.getKeys();
            while (keys.hasNext()) {
                String key = keys.next();
                zona.propriedades.put(key, props.get(key));
            }
        }

        data.zonas.add(zona);
        Gdx.app.log("MapLoader", "Zona encontrada: " + nome + " (" + tipo + ") em " + rect);
    }

    private static void processarSpawn(Rectangle rect, MapProperties props, MapData data) {
        if (rect == null || data == null) return;
        float spawnX = rect.x + rect.width / 2f;
        float spawnY = rect.y + rect.height / 2f;
        data.spawn = new Vector2(spawnX, spawnY);
        Gdx.app.log("MapLoader", "Spawn point definido: " + data.spawn);
    }

    /**
     * encontrarEscadasProximas (nome correto)
     */
    public static List<Rectangle> encontrarEscadasProximas(MapData data, float x, float y, float distanciaMaxima) {
        List<Rectangle> proximas = new ArrayList<>();
        if (data == null || data.escadas == null) return proximas;
        for (Rectangle escada : data.escadas) {
            float distancia = Vector2.dst(x, y, escada.x + escada.width / 2f, escada.y + escada.height / 2f);
            if (distancia <= distanciaMaxima) {
                proximas.add(escada);
            }
        }
        return proximas;
    }

    /**
     * Encontra NPCs próximos a uma posição
     */
    public static List<NPCData> encontrarNPCsProximos(MapData data, float x, float y, float distanciaMaxima) {
        List<NPCData> proximos = new ArrayList<>();
        if (data == null || data.npcs == null) return proximos;
        for (NPCData npc : data.npcs) {
            float distancia = Vector2.dst(x, y, npc.rect.x + npc.rect.width / 2f, npc.rect.y + npc.rect.height / 2f);
            if (distancia <= distanciaMaxima) {
                proximos.add(npc);
            }
        }
        return proximos;
    }

    /**
     * Encontra itens próximos a uma posição
     */
    public static List<ItemData> encontrarItensProximos(MapData data, float x, float y, float distanciaMaxima) {
        List<ItemData> proximos = new ArrayList<>();
        if (data == null || data.itens == null) return proximos;
        for (ItemData item : data.itens) {
            float distancia = Vector2.dst(x, y, item.rect.x + item.rect.width / 2f, item.rect.y + item.rect.height / 2f);
            if (distancia <= distanciaMaxima) {
                proximos.add(item);
            }
        }
        return proximos;
    }

    /**
     * Libera recursos do mapa
     */
    public static void liberarMapa(MapData data) {
        if (data != null && data.mapa != null) {
            try {
                data.mapa.dispose();
            } catch (Exception e) {
                Gdx.app.error("MapLoader", "Erro ao liberar mapa", e);
            }
            data.mapa = null;
        }
    }

    // ----- Helpers -----

    private static float toFloat(Object o) {
        if (o == null) throw new IllegalArgumentException("null");
        if (o instanceof Number) return ((Number) o).floatValue();
        try {
            return Float.parseFloat(String.valueOf(o));
        } catch (Exception e) {
            throw new IllegalArgumentException("Não foi possível converter para float: " + o);
        }
    }

    private static boolean toBoolean(Object o) {
        if (o == null) return false;
        if (o instanceof Boolean) return (Boolean) o;
        String s = String.valueOf(o).toLowerCase().trim();
        return s.equals("true") || s.equals("1") || s.equals("yes") || s.equals("y");
    }
}