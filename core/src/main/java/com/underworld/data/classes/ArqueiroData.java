package com.underworld.data.classes;

import java.util.*;

public class ArqueiroData {
    public static Map<String, Object> getDados() {
        Map<String, Object> dados = new HashMap<>();

        Map<String, Integer> atributosIniciais = new HashMap<>();
        atributosIniciais.put("nivel_magico", 5);
        atributosIniciais.put("mana", 100);
        atributosIniciais.put("inteligencia", 10);
        atributosIniciais.put("forca", 10);
        atributosIniciais.put("defesa", 10);
        atributosIniciais.put("hp", 110);
        atributosIniciais.put("distance_fighting", 15);
        atributosIniciais.put("velocidade", 12);
        atributosIniciais.put("precisao", 14);
        atributosIniciais.put("resistencia_magica", 10);
        atributosIniciais.put("resistencia_fisica", 10);
        atributosIniciais.put("escudo", 6);
        atributosIniciais.put("destreza", 14);
        atributosIniciais.put("sabedoria", 8);
        atributosIniciais.put("vitalidade", 10);
        atributosIniciais.put("sorte", 12);

        dados.put("atributos_iniciais", atributosIniciais);
        dados.put("arma_inicial", "Arco de Madeira");
        dados.put("descricao", "Agil e preciso, domina o combate a distancia com flechas encantadas e armadilhas.");

        Map<String, Integer> progressao = new HashMap<>();
        progressao.put("hp", 7);
        progressao.put("mana", 10);
        dados.put("progressao_por_nivel", progressao);

        Map<String, Integer> bonus = new HashMap<>();
        bonus.put("destreza", 1);
        bonus.put("precisao", 1);
        dados.put("bonus_por_nivel", bonus);

        Map<String, Double> multiplicadores = new HashMap<>();
        multiplicadores.put("distance_fighting", 1.5);
        multiplicadores.put("precisao", 1.4);
        multiplicadores.put("velocidade", 1.3);
        multiplicadores.put("sorte", 1.2);
        multiplicadores.put("nivel_magico", 0.9);
        multiplicadores.put("mana", 1.0);
        multiplicadores.put("resistencia_magica", 1.0);
        multiplicadores.put("resistencia_fisica", 1.1);
        multiplicadores.put("defesa", 1.0);
        multiplicadores.put("escudo", 0.8);
        multiplicadores.put("forca", 1.0);
        dados.put("multiplicadores_evolucao", multiplicadores);

        dados.put("skills_classe", Arrays.asList("Tiro Preciso", "Flecha Explosiva", "Camuflagem", "Armadilha de Espinhos"));
        dados.put("skills_passivas", Arrays.asList("Agilidade Natural", "Olhos de Aguia", "Chance de Critico Aprimorada"));
        dados.put("profissoes", Arrays.asList("Caçador", "Herbalista", "Cartógrafo"));

        return dados;
    }
}
