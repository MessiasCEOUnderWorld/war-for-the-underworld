package com.underworld.data;

import java.util.HashMap;
import java.util.Map;

/**
 * Dados das raças do jogo.
 * Versão blindada: retorna cópias imutáveis para evitar alterações no cliente.
 */
public class RacesData {

    private static final Map<String, Map<String, Object>> RACES = new HashMap<>();

    static {
        Map<String, Object> orc = new HashMap<>();
        orc.put("bonus", Map.of("hp", 20, "resistencia", 10));
        orc.put("facção_preferencial", "Legião Abissal");
        orc.put("descricao", "Brutais e resistentes, os Orcs Abissais foram moldados pela guerra e pelas trevas do submundo.");
        RACES.put("Orc Abissal", Map.copyOf(orc));

        Map<String, Object> elfoNegro = new HashMap<>();
        elfoNegro.put("bonus", Map.of("magia_negra", 15, "velocidade", 5));
        elfoNegro.put("facção_preferencial", "Legião Abissal");
        elfoNegro.put("descricao", "Mestres da magia sombria e da furtividade, os Elfos Negros dominam os corredores ocultos das cavernas.");
        RACES.put("Elfo Negro", Map.copyOf(elfoNegro));

        Map<String, Object> goblin = new HashMap<>();
        goblin.put("bonus", Map.of("esquiva", 10, "critico", 5));
        goblin.put("facção_preferencial", "Legião Abissal");
        goblin.put("descricao", "Pequenos, astutos e imprevisíveis, os Goblins da Profundeza são especialistas em emboscadas e sabotagem.");
        RACES.put("Goblin da Profundeza", Map.copyOf(goblin));

        Map<String, Object> troll = new HashMap<>();
        troll.put("bonus", Map.of("regeneracao", 15, "forca", 10));
        troll.put("facção_preferencial", "Legião Abissal");
        troll.put("descricao", "Gigantes primitivos com força descomunal e regeneração natural, dominam os níveis mais profundos.");
        RACES.put("Troll da Caverna", Map.copyOf(troll));

        Map<String, Object> demonio = new HashMap<>();
        demonio.put("bonus", Map.of("magia_negra", 20, "dano_area", 10));
        demonio.put("facção_preferencial", "Legião Abissal");
        demonio.put("descricao", "Seres infernais invocados durante a explosão arcana, possuem poder devastador e sede de dominação.");
        RACES.put("Demônio Abissal", Map.copyOf(demonio));

        Map<String, Object> mortoVivo = new HashMap<>();
        mortoVivo.put("bonus", Map.of("imunidade_veneno", true, "resistencia_magica", 10));
        mortoVivo.put("facção_preferencial", "Neutro");
        mortoVivo.put("descricao", "Reanimados pela energia arcana, os Mortos-Vivos vagam entre facções, guiados por memórias fragmentadas.");
        RACES.put("Morto-Vivo", Map.copyOf(mortoVivo));

        Map<String, Object> humano = new HashMap<>();
        humano.put("bonus", Map.of("equilibrio", 10));
        humano.put("facção_preferencial", "Neutro");
        humano.put("descricao", "Versáteis e adaptáveis, os Humanos mantêm o legado das civilizações antigas e buscam reconstrução.");
        RACES.put("Humano", Map.copyOf(humano));

        Map<String, Object> anao = new HashMap<>();
        anao.put("bonus", Map.of("mineração", 15, "defesa", 10));
        anao.put("facção_preferencial", "Aliança da Aurora");
        anao.put("descricao", "Mestres da pedra e do metal, os Anões constroem fortalezas e armamentos com precisão lendária.");
        RACES.put("Anão da Rocha", Map.copyOf(anao));

        Map<String, Object> elfoLuz = new HashMap<>();
        elfoLuz.put("bonus", Map.of("distance_fighting", 15, "velocidade", 5));
        elfoLuz.put("facção_preferencial", "Aliança da Aurora");
        elfoLuz.put("descricao", "Ageis e precisos, os Elfos da Luz são guardiões da esperança e da magia pura.");
        RACES.put("Elfo da Luz", Map.copyOf(elfoLuz));

        Map<String, Object> halfling = new HashMap<>();
        halfling.put("bonus", Map.of("cozinha", 10, "esquiva", 10));
        halfling.put("facção_preferencial", "Aliança da Aurora");
        halfling.put("descricao", "Pequenos e sorrateiros, os Halflings são mestres da sobrevivência e da arte culinária subterrânea.");
        RACES.put("Halfling", Map.copyOf(halfling));

        Map<String, Object> gnomo = new HashMap<>();
        gnomo.put("bonus", Map.of("tecnologia", 15, "magia_elemental", 10));
        gnomo.put("facção_preferencial", "Aliança da Aurora");
        gnomo.put("descricao", "Inventivos e curiosos, os Gnomos Luminares manipulam cristais arcanos e engenhocas mágicas.");
        RACES.put("Gnomo Luminar", Map.copyOf(gnomo));

        Map<String, Object> centauro = new HashMap<>();
        centauro.put("bonus", Map.of("velocidade", 20, "combate_fisico", 10));
        centauro.put("facção_preferencial", "Neutro");
        centauro.put("descricao", "Criaturas híbridas que dominam os corredores vastos do submundo com velocidade e força bruta.");
        RACES.put("Centauro da Penumbra", Map.copyOf(centauro));
    }

    // Métodos retornam cópias imutáveis
    public static Map<String, Object> getRaceBonus(String nome) {
        Map<String, Object> bonus = (Map<String, Object>) RACES.getOrDefault(nome, Map.of()).getOrDefault("bonus", Map.of());
        return Map.copyOf(bonus);
    }

    public static String getRaceFaction(String nome) {
        return (String) RACES.getOrDefault(nome, Map.of()).getOrDefault("facção_preferencial", "Neutro");
    }

    public static String getRaceDescription(String nome) {
        return (String) RACES.getOrDefault(nome, Map.of()).getOrDefault("descricao", "Descrição não disponível.");
    }
}
