package com.underworld.game.magic;

import java.util.*;

/**
 * Utilitários para manipulação de magias - versão cliente.
 * Trabalha apenas com dados de exibição seguros.
 */
public class SpellUtilsClient {

    private static final Map<String, List<Map<String, Object>>> SPELLS_BY_CLASS = new HashMap<>();

    static {
        SPELLS_BY_CLASS.put("Mago", MageSpellsClientData.getAll());
        SPELLS_BY_CLASS.put("Arqueiro", ArcherSpellsClientData.getAll());
        SPELLS_BY_CLASS.put("Guerreiro", WarriorSpellsClientData.getAll());
    }

    /**
     * Retorna magias filtradas por classe, nível máximo, tipo e elemento.
     */
    public static List<Map<String, Object>> getMagias(String classe, Integer nivelMax, String tipo, String elemento) {
        List<Map<String, Object>> magias;

        if (classe != null && SPELLS_BY_CLASS.containsKey(classe)) {
            magias = new ArrayList<>(SPELLS_BY_CLASS.get(classe));
        } else {
            magias = new ArrayList<>();
            for (List<Map<String, Object>> lista : SPELLS_BY_CLASS.values()) {
                magias.addAll(lista);
            }
        }

        if (nivelMax != null) {
            magias.removeIf(m -> (int) m.get("nivel") > nivelMax);
        }
        if (tipo != null) {
            magias.removeIf(m -> !((String) m.get("tipo")).equalsIgnoreCase(tipo));
        }
        if (elemento != null) {
            magias.removeIf(m -> !((String) m.get("elemento")).equalsIgnoreCase(elemento));
        }

        return Collections.unmodifiableList(magias);
    }

    /**
     * Retorna uma magia específica pelo nome exato dentro da classe.
     */
    public static Map<String, Object> getMagiaPorNome(String classe, String nome) {
        List<Map<String, Object>> lista = SPELLS_BY_CLASS.getOrDefault(classe, Collections.emptyList());
        for (Map<String, Object> spell : lista) {
            if (((String) spell.get("nome")).equalsIgnoreCase(nome)) {
                return Collections.unmodifiableMap(spell);
            }
        }
        return null;
    }

    /**
     * Retorna todas as magias de todas as classes.
     */
    public static List<Map<String, Object>> listarTodasMagias() {
        List<Map<String, Object>> todas = new ArrayList<>();
        for (List<Map<String, Object>> lista : SPELLS_BY_CLASS.values()) {
            todas.addAll(lista);
        }
        return Collections.unmodifiableList(todas);
    }
}
