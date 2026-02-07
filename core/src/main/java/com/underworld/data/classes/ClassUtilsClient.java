package com.underworld.data.classes;

import java.util.*;
import com.underworld.services.ApiClient;

public class ClassUtilsClient {

    /**
     * Lista de classes disponíveis.
     * Obtida do servidor para evitar inconsistências ou manipulações locais.
     */
    @SuppressWarnings("unchecked")
    public static List<String> listarClasses() {
        try {
            Object resp = ApiClient.get("/classes/listar");
            if (resp instanceof Map<?, ?> map && map.get("data") instanceof List<?> lista) {
                return (List<String>) lista;
            } else {
                return List.of();
            }
        } catch (Exception e) {
            System.out.println("[ClassUtilsClient] Erro ao listar classes: " + e.getMessage());
            return List.of();
        }
    }

    /**
     * Retorna a descrição oficial da classe.
     */
    @SuppressWarnings("unchecked")
    public static String obterDescricao(String nomeClasse) {
        try {
            Object resp = ApiClient.get("/classes/descricao?classe=" + nomeClasse);

            if (resp instanceof Map<?, ?> map && map.get("data") instanceof Map<?, ?> rawMap) {
                Map<String, Object> dataMap = (Map<String, Object>) rawMap;
                Object desc = dataMap.get("descricao");
                return desc != null ? desc.toString() : "Descrição não disponível.";
            }

            return "Descrição não disponível.";
        } catch (Exception e) {
            System.out.println("[ClassUtilsClient] Erro ao obter descrição: " + e.getMessage());
            return "Descrição não disponível.";
        }
    }

    /**
     * Arma inicial definida pelo servidor.
     */
    @SuppressWarnings("unchecked")
    public static String obterArmaInicial(String nomeClasse) {
        try {
            Object resp = ApiClient.get("/classes/arma?classe=" + nomeClasse);

            if (resp instanceof Map<?, ?> map && map.get("data") instanceof Map<?, ?> rawMap) {
                Map<String, Object> dataMap = (Map<String, Object>) rawMap;
                Object arma = dataMap.get("arma_inicial");
                return arma != null ? arma.toString() : "Item desconhecido";
            }

            return "Item desconhecido";
        } catch (Exception e) {
            System.out.println("[ClassUtilsClient] Erro ao obter arma inicial: " + e.getMessage());
            return "Item desconhecido";
        }
    }

    /**
     * Skills ativas da classe.
     */
    @SuppressWarnings("unchecked")
    public static List<String> listarSkillsClasse(String nomeClasse) {
        try {
            Object resp = ApiClient.get("/classes/skills?classe=" + nomeClasse);
            if (resp instanceof Map<?, ?> map && map.get("data") instanceof List<?> lista) {
                return (List<String>) lista;
            }
            return List.of();
        } catch (Exception e) {
            System.out.println("[ClassUtilsClient] Erro ao listar skills: " + e.getMessage());
            return List.of();
        }
    }

    /**
     * Skills passivas da classe.
     */
    @SuppressWarnings("unchecked")
    public static List<String> listarSkillsPassivas(String nomeClasse) {
        try {
            Object resp = ApiClient.get("/classes/skills_passivas?classe=" + nomeClasse);
            if (resp instanceof Map<?, ?> map && map.get("data") instanceof List<?> lista) {
                return (List<String>) lista;
            }
            return List.of();
        } catch (Exception e) {
            System.out.println("[ClassUtilsClient] Erro ao listar skills passivas: " + e.getMessage());
            return List.of();
        }
    }

    /**
     * Profissões disponíveis para essa classe.
     */
    @SuppressWarnings("unchecked")
    public static List<String> listarProfissoes(String nomeClasse) {
        try {
            Object resp = ApiClient.get("/classes/profissoes?classe=" + nomeClasse);
            if (resp instanceof Map<?, ?> map && map.get("data") instanceof List<?> lista) {
                return (List<String>) lista;
            }
            return List.of();
        } catch (Exception e) {
            System.out.println("[ClassUtilsClient] Erro ao listar profissões: " + e.getMessage());
            return List.of();
        }
    }

    /**
     * Pede ao servidor para calcular os stats da classe com base no nível.
     * O cliente não calcula NADA.
     */
    @SuppressWarnings("unchecked")
    public static Map<String, Integer> calcularStatsPorNivel(String nomeClasse, int nivel) {
        try {
            String endpoint = "/classes/calcular_stats?classe=" + nomeClasse + "&nivel=" + nivel;
            Object resp = ApiClient.get(endpoint);

            if (resp instanceof Map<?, ?> map && map.get("data") instanceof Map<?, ?> rawMap) {

                Map<String, Object> dataMap = (Map<String, Object>) rawMap;
                Map<String, Integer> stats = new HashMap<>();

                for (Map.Entry<String, Object> entry : dataMap.entrySet()) {
                    stats.put(entry.getKey(), ((Number) entry.getValue()).intValue());
                }

                return stats;
            }

            return Map.of();
        } catch (Exception e) {
            System.out.println("[ClassUtilsClient] Erro ao calcular stats: " + e.getMessage());
            return Map.of();
        }
    }
}
