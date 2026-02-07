package com.underworld.data.classes;

import java.util.*;

public class Atributos {

    public static final Map<String, Map<String, String>> ATRIBUTOS_PRINCIPAIS = Map.of(
        "forca", Map.of("nome", "Força", "descricao", "Dano físico e capacidade de carga."),
        "inteligencia", Map.of("nome", "Inteligência", "descricao", "Aumenta mana e dano mágico."),
        "destreza", Map.of("nome", "Destreza", "descricao", "Precisão, esquiva e chance de crítico."),
        "sabedoria", Map.of("nome", "Sabedoria", "descricao", "Suporte e regeneração de mana."),
        "vitalidade", Map.of("nome", "Vitalidade", "descricao", "HP máximo e resistência física."),
        "sorte", Map.of("nome", "Sorte", "descricao", "Loot raro e chance de crítico.")
    );

    // idem para ATRIBUTOS_SECUNDARIOS, ATRIBUTOS_COMBATE, RESISTENCIAS_ELEMENTAIS, RESISTENCIAS_CONTROLE

    public static Map<String, Map<String, String>> todosOsAtributos() {
        Map<String, Map<String, String>> all = new HashMap<>();
        all.putAll(ATRIBUTOS_PRINCIPAIS);
        // adicionar os outros grupos aqui
        return all;
    }

    public static String buscarDescricao(String atributoNome) {
        return todosOsAtributos().getOrDefault(atributoNome, Map.of("descricao", "Atributo não encontrado.")).get("descricao");
    }
}
