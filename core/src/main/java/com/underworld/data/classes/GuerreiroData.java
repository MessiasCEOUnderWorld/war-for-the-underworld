package com.underworld.data.classes;

import java.util.*;

public class GuerreiroData {
    public static Map<String, Object> getDados() {
        Map<String, Object> dados = new HashMap<>();

        Map<String, Integer> atributosIniciais = new HashMap<>();
        atributosIniciais.put("nivel_magico", 3);
        atributosIniciais.put("mana", 80);
        atributosIniciais.put("inteligencia", 5);
        atributosIniciais.put("forca", 15);
        atributosIniciais.put("defesa", 14);
        atributosIniciais.put("hp", 130);
        atributosIniciais.put("distance_fighting", 8);
        atributosIniciais.put("velocidade", 9);
        atributosIniciais.put("precisao", 12);
        atributosIniciais.put("resistencia_magica", 8);
        atributosIniciais.put("resistencia_fisica", 14);
        atributosIniciais.put("escudo", 12);
        atributosIniciais.put("destreza", 10);
        atributosIniciais.put("sabedoria", 6);
        atributosIniciais.put("vitalidade", 14);
        atributosIniciais.put("sorte", 10);

        dados.put("atributos_iniciais", atributosIniciais);
        dados.put("arma_inicial", "Espada Curta");
        dados.put("descricao", "Corajoso e resistente, enfrenta os inimigos cara a cara com força bruta e armadura pesada.");

        Map<String, Integer> progressao = new HashMap<>();
        progressao.put("hp", 10);
        progressao.put("mana", 5);
        dados.put("progressao_por_nivel", progressao);

        Map<String, Integer> bonus = new HashMap<>();
        bonus.put("forca", 1);
        bonus.put("vitalidade", 1);
        dados.put("bonus_por_nivel", bonus);

        Map<String, Double> multiplicadores = new HashMap<>();
        multiplicadores.put("forca", 1.5);
        multiplicadores.put("hp", 1.4);
        multiplicadores.put("defesa", 1.3);
        multiplicadores.put("resistencia_fisica", 1.3);
        multiplicadores.put("escudo", 1.4);
        multiplicadores.put("precisao", 1.0);
        multiplicadores.put("velocidade", 0.9);
        multiplicadores.put("distance_fighting", 0.7);
        multiplicadores.put("nivel_magico", 0.5);
        multiplicadores.put("mana", 0.6);
        multiplicadores.put("resistencia_magica", 0.7);
        dados.put("multiplicadores_evolucao", multiplicadores);

        dados.put("skills_classe", Arrays.asList("Investida", "Grito de Guerra", "Corte Giratório", "Postura Defensiva"));
        dados.put("skills_passivas", Arrays.asList("Pele de Ferro", "Resistência Brutal", "Bloqueio Aprimorado"));
        dados.put("profissoes", Arrays.asList("Ferreiro", "Minerador", "Construtor"));

        return dados;
    }
}
