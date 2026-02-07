package com.underworld.data.classes;

import java.util.*;

public class MagoData {
    public static Map<String, Object> getDados() {
        Map<String, Object> dados = new HashMap<>();

        Map<String, Integer> atributosIniciais = new HashMap<>();
        atributosIniciais.put("nivel_magico", 10);
        atributosIniciais.put("mana", 150);
        atributosIniciais.put("inteligencia", 15);
        atributosIniciais.put("forca", 5);
        atributosIniciais.put("defesa", 10);
        atributosIniciais.put("hp", 100);
        atributosIniciais.put("distance_fighting", 5);
        atributosIniciais.put("velocidade", 10);
        atributosIniciais.put("precisao", 10);
        atributosIniciais.put("resistencia_magica", 12);
        atributosIniciais.put("resistencia_fisica", 8);
        atributosIniciais.put("escudo", 5);
        atributosIniciais.put("destreza", 10);
        atributosIniciais.put("sabedoria", 12);
        atributosIniciais.put("vitalidade", 10);
        atributosIniciais.put("sorte", 10);

        dados.put("atributos_iniciais", atributosIniciais);
        dados.put("arma_inicial", "Cajado de Madeira");
        dados.put("descricao", "Especialista em feitiços e magias elementais. Frágil fisicamente, mas poderoso à distância.");

        Map<String, Integer> progressao = new HashMap<>();
        progressao.put("hp", 5);
        progressao.put("mana", 20);
        dados.put("progressao_por_nivel", progressao);

        Map<String, Integer> bonus = new HashMap<>();
        bonus.put("inteligencia", 1);
        bonus.put("sabedoria", 1);
        dados.put("bonus_por_nivel", bonus);

        Map<String, Double> multiplicadores = new HashMap<>();
        multiplicadores.put("nivel_magico", 1.5);
        multiplicadores.put("mana", 1.3);
        multiplicadores.put("resistencia_magica", 1.2);
        multiplicadores.put("forca", 0.7);
        multiplicadores.put("resistencia_fisica", 0.8);
        multiplicadores.put("distance_fighting", 0.6);
        multiplicadores.put("escudo", 0.5);
        multiplicadores.put("defesa", 0.9);
        multiplicadores.put("precisao", 1.0);
        multiplicadores.put("velocidade", 1.0);
        dados.put("multiplicadores_evolucao", multiplicadores);

        dados.put("skills_classe", Arrays.asList("Bola de Fogo", "Escudo Arcano", "Tempestade de Gelo", "Explosão de Mana"));
        dados.put("skills_passivas", Arrays.asList("Regeneração de Mana", "Amplificação Mágica", "Resistência Elemental"));
        dados.put("profissoes", Arrays.asList("Alquimista", "Encantador", "Escriba"));

        return dados;
    }
}
