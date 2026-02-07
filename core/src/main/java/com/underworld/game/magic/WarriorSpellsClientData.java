package com.underworld.game.magic;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * Magias do Guerreiro - versão cliente.
 * Contém apenas dados de apresentação seguros para UI.
 * Lógica de jogo (mana, dano, cooldown) deve estar no servidor.
 */
public class WarriorSpellsClientData {

    private static final List<Map<String, Object>> SPELLS = new ArrayList<>();

    static {
        SPELLS.add(Map.of(
                "nome", "Golpe Pesado",
                "nivel", 1,
                "tipo", "Ataque",
                "elemento", "físico",
                "descricao", "Ataque físico com dano moderado e chance de atordoar."
        ));
        SPELLS.add(Map.of(
                "nome", "Fôlego de Batalha",
                "nivel", 1,
                "tipo", "Cura",
                "elemento", "vitalidade",
                "descricao", "Recupera uma pequena quantidade de HP ao ativar."
        ));
        SPELLS.add(Map.of(
                "nome", "Postura Defensiva",
                "nivel", 3,
                "tipo", "Defesa",
                "elemento", "físico",
                "descricao", "Reduz o dano recebido por 5 segundos."
        ));
        SPELLS.add(Map.of(
                "nome", "Corte Giratório",
                "nivel", 5,
                "tipo", "Ataque em área",
                "elemento", "físico",
                "descricao", "Ataque em área ao redor do guerreiro."
        ));
        SPELLS.add(Map.of(
                "nome", "Contra-Ataque",
                "nivel", 10,
                "tipo", "Controle",
                "elemento", "físico",
                "descricao", "Reflete parte do dano recebido por 3 segundos."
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
