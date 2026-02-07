package com.underworld.game.magic;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * Magias do Arqueiro - versão cliente.
 * Contém apenas dados de apresentação seguros para UI.
 * Lógica de jogo (mana, dano, cooldown) deve estar no servidor.
 */
public class ArcherSpellsClientData {

    private static final List<Map<String, Object>> SPELLS = new ArrayList<>();

    static {
        SPELLS.add(Map.of(
                "nome", "Tiro Preciso",
                "nivel", 1,
                "tipo", "Ataque",
                "elemento", "físico",
                "descricao", "Dispara uma flecha com precisão aumentada."
        ));
        SPELLS.add(Map.of(
                "nome", "Flecha Explosiva",
                "nivel", 3,
                "tipo", "Ataque em área",
                "elemento", "fogo",
                "descricao", "Causa dano em área com efeito explosivo."
        ));
        SPELLS.add(Map.of(
                "nome", "Armadilha de Espinhos",
                "nivel", 5,
                "tipo", "Controle",
                "elemento", "terra",
                "descricao", "Coloca armadilha que retarda e machuca inimigos."
        ));
        SPELLS.add(Map.of(
                "nome", "Disparo Rápido",
                "nivel", 7,
                "tipo", "Ataque",
                "elemento", "físico",
                "descricao", "Dispara várias flechas rapidamente em sequência."
        ));
        SPELLS.add(Map.of(
                "nome", "Chuva de Flechas",
                "nivel", 10,
                "tipo", "Ataque em área",
                "elemento", "físico",
                "descricao", "Dispara uma chuva de flechas sobre a área alvo."
        ));
    }

    /**
     * Retorna cópia imutável de todas as magias.
     */
    public static List<Map<String, Object>> getAll() {
        return List.copyOf(SPELLS);
    }

    /**
     * Retorna magias até o nível informado.
     */
    public static List<Map<String, Object>> byLevel(int nivel) {
        List<Map<String, Object>> result = new ArrayList<>();
        for (Map<String, Object> spell : SPELLS) {
            if ((int) spell.get("nivel") <= nivel) {
                result.add(spell);
            }
        }
        return Collections.unmodifiableList(result);
    }

    /**
     * Retorna magias pelo tipo.
     */
    public static List<Map<String, Object>> byType(String tipo) {
        List<Map<String, Object>> result = new ArrayList<>();
        for (Map<String, Object> spell : SPELLS) {
            if (((String) spell.get("tipo")).equalsIgnoreCase(tipo)) {
                result.add(spell);
            }
        }
        return Collections.unmodifiableList(result);
    }

    /**
     * Retorna magias pelo elemento.
     */
    public static List<Map<String, Object>> byElement(String elemento) {
        List<Map<String, Object>> result = new ArrayList<>();
        for (Map<String, Object> spell : SPELLS) {
            if (((String) spell.get("elemento")).equalsIgnoreCase(elemento)) {
                result.add(spell);
            }
        }
        return Collections.unmodifiableList(result);
    }

    /**
     * Busca magia pelo nome.
     */
    public static Map<String, Object> findByName(String nome) {
        for (Map<String, Object> spell : SPELLS) {
            if (((String) spell.get("nome")).equalsIgnoreCase(nome)) {
                return Collections.unmodifiableMap(spell);
            }
        }
        return null;
    }
}
