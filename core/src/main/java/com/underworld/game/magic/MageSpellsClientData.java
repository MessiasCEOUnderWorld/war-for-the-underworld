package com.underworld.game.magic;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * Magias do Mago - versão cliente.
 * Contém apenas dados de apresentação seguros para UI.
 * Lógica de jogo (mana, dano, cooldown) deve estar no servidor.
 */
public class MageSpellsClientData {

    private static final List<Map<String, Object>> SPELLS = new ArrayList<>();

    static {
        SPELLS.add(Map.of(
                "nome", "Bola de Fogo",
                "nivel", 1,
                "tipo", "Ataque",
                "elemento", "fogo",
                "descricao", "Lança uma esfera flamejante que explode em área."
        ));
        SPELLS.add(Map.of(
                "nome", "Toque Restaurador",
                "nivel", 1,
                "tipo", "Cura",
                "elemento", "luz",
                "descricao", "Cura básica que restaura uma pequena quantidade de HP."
        ));
        SPELLS.add(Map.of(
                "nome", "Escudo Arcano",
                "nivel", 3,
                "tipo", "Defesa",
                "elemento", "arcano",
                "descricao", "Cria uma barreira mágica que reduz dano por 5 segundos."
        ));
        SPELLS.add(Map.of(
                "nome", "Raio Gélido",
                "nivel", 5,
                "tipo", "Controle",
                "elemento", "gelo",
                "descricao", "Dispara um raio de gelo que reduz a velocidade do inimigo."
        ));
        SPELLS.add(Map.of(
                "nome", "Explosão de Mana",
                "nivel", 10,
                "tipo", "Ataque em área",
                "elemento", "arcano",
                "descricao", "Gasta mana para causar dano em área baseado no total de mana atual."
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
