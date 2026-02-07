package com.underworld.game.character;

import com.underworld.services.ApiClient;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Carrega personagens da conta via API.
 * Equivalente ao carregamento.py.
 */
public class CharacterLoader {

    private static final String API_URL = "personagens"; // endpoint base

    /**
     * Carrega os personagens de uma conta.
     *
     * @param contaId ID da conta do jogador
     * @return lista de personagens (cada um como Map<String,Object>)
     */
    public static List<Map<String, Object>> carregarPersonagens(int contaId) {
        try {
            Map<String, Object> resp = ApiClient.get(API_URL + "/" + contaId);

            if (resp == null) {
                System.err.println("[ERRO] Resposta nula da API ao carregar personagens.");
                return new ArrayList<>();
            }

            Object data = resp.get("data");
            return safeCastToList(data);

        } catch (Exception e) {
            System.err.println("[ERRO] Falha ao carregar personagens da conta " + contaId + ": " + e.getMessage());
            return new ArrayList<>();
        }
    }

    /**
     * Faz cast seguro de Object para List<Map<String,Object>>
     * Evita que respostas malformadas quebrem o cliente.
     */
    @SuppressWarnings("unchecked")
    private static List<Map<String, Object>> safeCastToList(Object obj) {
        List<Map<String, Object>> safeList = new ArrayList<>();
        if (obj instanceof List<?>) {
            for (Object item : (List<?>) obj) {
                if (item instanceof Map<?, ?>) {
                    try {
                        safeList.add((Map<String, Object>) item);
                    } catch (ClassCastException e) {
                        System.err.println("[WARN] Item ignorado, cast inválido: " + item);
                    }
                } else {
                    System.err.println("[WARN] Item ignorado, não é Map: " + item);
                }
            }
        } else {
            System.err.println("[WARN] Resposta inesperada da API, não é lista: " + obj);
        }
        return safeList;
    }
}
