package com.underworld.data;

import com.badlogic.gdx.graphics.Color;

import java.util.HashMap;
import java.util.Map;

/**
 * Dados das facções do jogo.
 * Equivalente ao factions.py.
 */
public class FactionsData {

    private static final Map<String, Map<String, Object>> FACTIONS = new HashMap<>();

    static {
        Map<String, Object> alianca = new HashMap<>();
        alianca.put("descricao", "Facção que busca purificar o mundo e retornar à superfície. Guiada pela esperança e pela luz.");
        alianca.put("cor", new Color(100/255f, 200/255f, 255/255f, 1f));
        alianca.put("cidade_inicial", "Lumiar");
        alianca.put("filosofia", "Restauração, equilíbrio e reconexão com a natureza.");
        FACTIONS.put("Aliança da Aurora", alianca);

        Map<String, Object> legiao = new HashMap<>();
        legiao.put("descricao", "Facção que deseja dominar o submundo e manter o poder. Forjada nas trevas e na ambição.");
        legiao.put("cor", new Color(150/255f, 0, 0, 1f));
        legiao.put("cidade_inicial", "Umbra'Kar");
        legiao.put("filosofia", "Domínio, força e sobrevivência a qualquer custo.");
        FACTIONS.put("Legião Abissal", legiao);
    }

    public static Map<String, Object> getFactionInfo(String nome) {
        return FACTIONS.get(nome);
    }

    public static String getFactionDescription(String nome) {
        return (String) FACTIONS.getOrDefault(nome, new HashMap<>()).getOrDefault("descricao", "Descrição não disponível.");
    }

    public static Color getFactionColor(String nome) {
        return (Color) FACTIONS.getOrDefault(nome, new HashMap<>()).getOrDefault("cor", Color.WHITE);
    }

    public static String getFactionCity(String nome) {
        return (String) FACTIONS.getOrDefault(nome, new HashMap<>()).getOrDefault("cidade_inicial", "Cidade desconhecida.");
    }

    public static String getFactionPhilosophy(String nome) {
        return (String) FACTIONS.getOrDefault(nome, new HashMap<>()).getOrDefault("filosofia", "Filosofia não definida.");
    }
}
