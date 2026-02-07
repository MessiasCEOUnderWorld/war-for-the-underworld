package com.underworld.data;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ClassesData {

    private static final Map<String, Map<String, Object>> CLASSES = new HashMap<>();

    static {
        // === AQUI permanecem APENAS dados NAO-CRITICOS ===

        addClasse("Arqueiro",
                "Arco de Madeira",
                "Agil e preciso, domina o combate A distancia com flechas encantadas e armadilhas.",
                List.of("Tiro Preciso", "Flecha Explosiva", "Camuflagem", "Armadilha de Espinhos"),
                List.of("Agilidade Natural", "Olhos de Aguia", "Chance de Critico Aprimorada"),
                List.of("Cacador", "Herbalista", "Cartografo")
        );

        addClasse("Guerreiro",
                "Espada Curta",
                "Corajoso e resistente, enfrenta os inimigos cara a cara com força bruta e armadura pesada.",
                List.of("Investida", "Grito de Guerra", "Corte Giratório", "Postura Defensiva"),
                List.of("Pele de Ferro", "Resistência Brutal", "Bloqueio Aprimorado"),
                List.of("Ferreiro", "Minerador", "Construtor")
        );

        addClasse("Mago",
                "Cajado de Madeira",
                "Especialista em feitiços e magias elementais. Frágil fisicamente, mas poderoso à distância.",
                List.of("Bola de Fogo", "Escudo Arcano", "Tempestade de Gelo", "Explosão de Mana"),
                List.of("Regeneração de Mana", "Amplificação Mágica", "Resistência Elemental"),
                List.of("Alquimista", "Encantador", "Escriba")
        );
    }

    private static void addClasse(
            String nome,
            String armaInicial,
            String descricao,
            List<String> skillsClasse,
            List<String> skillsPassivas,
            List<String> profissoes
    ) {
        Map<String, Object> classe = new HashMap<>();
        classe.put("arma_inicial", armaInicial);
        classe.put("descricao", descricao);
        classe.put("skills_classe", skillsClasse);
        classe.put("skills_passivas", skillsPassivas);
        classe.put("profissoes", profissoes);

        // atributo crítico removido do cliente (agora calculado apenas no servidor)
        classe.put("servidor_controla_atributos", true);

        CLASSES.put(nome, classe);
    }

    // Métodos visuais (seguros)
    public static String getClassDescription(String nome) {
        return (String) CLASSES.getOrDefault(nome, Map.of())
                .getOrDefault("descricao", "Descrição não disponível.");
    }

    public static String getClassWeapon(String nome) {
        return (String) CLASSES.getOrDefault(nome, Map.of())
                .getOrDefault("arma_inicial", "Arma desconhecida");
    }

    public static List<String> getClassSkills(String nome) {
        return (List<String>) CLASSES.getOrDefault(nome, Map.of())
                .getOrDefault("skills_classe", List.of());
    }

    public static List<String> getClassPassiveSkills(String nome) {
        return (List<String>) CLASSES.getOrDefault(nome, Map.of())
                .getOrDefault("skills_passivas", List.of());
    }

    public static List<String> getClassProfessions(String nome) {
        return (List<String>) CLASSES.getOrDefault(nome, Map.of())
                .getOrDefault("profissoes", List.of());
    }

    // === BLOQUEIO ABSOLUTO ===
    // Nunca mais cálculo no cliente.
    // Cliente pedindo cálculo? Envia erro controlado.
    public static Map<String, Object> getClassAttributes(String nome) {
        throw new UnsupportedOperationException(
                "Atributos são calculados exclusivamente no servidor.");
    }

    public static Map<String, Object> getClassProgression(String nome) {
        throw new UnsupportedOperationException(
                "Progressão é controlada pelo servidor.");
    }

    public static Map<String, Object> getClassBonusPerLevel(String nome) {
        throw new UnsupportedOperationException(
                "Bônus são controlados pelo servidor.");
    }

    public static Map<String, Object> getClassMultipliers(String nome) {
        throw new UnsupportedOperationException(
                "Multiplicadores são controlados pelo servidor.");
    }
}
