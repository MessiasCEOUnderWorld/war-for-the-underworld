package com.underworld.game;

import com.underworld.Main;
import com.underworld.services.ApiClient;

import java.util.HashMap;
import java.util.Map;

/**
 * Fluxo de entrada no jogo.
 * Responsável por validar personagem no backend e abrir o mapa inicial.
 */
public class GameFlow {

    @SuppressWarnings("unchecked")
    public static void entrarNoJogo(Main game, int usuarioId, Map<String, Object> personagem) {
        if (game == null) {
            System.out.println("[ERRO] Instância de Main é nula. Não é possível abrir MapScreen.");
            return;
        }

        if (personagem == null || !personagem.containsKey("id") || personagem.get("id") == null) {
            System.out.println("[ERRO] Dados do personagem inválidos para entrar no jogo (id ausente).");
            return;
        }

        try {
            int personagemId = ((Number) personagem.get("id")).intValue();
            System.out.println("[LOG] Enviando requisição para entrar no jogo com personagem ID " + personagemId + "...");

            Map<String, Object> body = new HashMap<>();
            body.put("usuario_id", usuarioId);
            body.put("personagem_id", personagemId);

            Map<String, Object> resp = ApiClient.post("entrar", body);

            if (resp == null || !(boolean) resp.getOrDefault("success", false)) {
                System.out.println("[ERRO] Falha na requisição: " + (resp != null ? resp.get("message") : "resposta nula"));
                return;
            }

            Object rawData = resp.get("data");
            if (!(rawData instanceof Map)) {
                System.out.println("[ERRO] Resposta inválida da API (data ausente ou incorreta).");
                return;
            }

            Map<String, Object> data = (Map<String, Object>) rawData;
            Map<String, Object> personagemData = null;
            Map<String, Object> posicaoInicial = null;

            Object rawPersonagem = data.get("personagem");
            if (rawPersonagem instanceof Map) {
                personagemData = (Map<String, Object>) rawPersonagem;
            }

            Object rawPos = data.get("posicao_inicial");
            if (rawPos instanceof Map) {
                posicaoInicial = (Map<String, Object>) rawPos;
            }

            if (personagemData == null || posicaoInicial == null) {
                System.out.println("[ERRO] Resposta do servidor não contém os campos esperados (personagem/posicao_inicial).");
                return;
            }

            // ============================
            // ✅ FIX: normalização do payload
            // ============================
            // O endpoint /entrar às vezes devolve "personagem" incompleto (sem id/pos_x/pos_y).
            // Então garantimos o mínimo para spawn/salvar posição funcionar.

            // 1) Garantir ID
            personagemData.putIfAbsent("id", personagemId);

            // 2) Normalizar posição: posicao_inicial usa x/y/z; jogo costuma usar pos_x/pos_y/pos_z
            Object xObj = posicaoInicial.get("x");
            Object yObj = posicaoInicial.get("y");
            Object zObj = posicaoInicial.get("z");

            if (personagemData.get("pos_x") == null && xObj instanceof Number) {
                personagemData.put("pos_x", ((Number) xObj).intValue());
            }
            if (personagemData.get("pos_y") == null && yObj instanceof Number) {
                personagemData.put("pos_y", ((Number) yObj).intValue());
            }
            if (personagemData.get("pos_z") == null && zObj instanceof Number) {
                personagemData.put("pos_z", ((Number) zObj).intValue());
            }

            // 3) Garantir mapa consistente
            if (personagemData.get("mapa") == null && posicaoInicial.get("mapa") != null) {
                personagemData.put("mapa", String.valueOf(posicaoInicial.get("mapa")));
            }

            // 4) (Opcional) compatibilidade se algum trecho do client ler x/y direto do personagemData
            personagemData.putIfAbsent("x", posicaoInicial.get("x"));
            personagemData.putIfAbsent("y", posicaoInicial.get("y"));
            personagemData.putIfAbsent("z", posicaoInicial.get("z"));

            // Debug: prova que agora vem o mínimo correto
            System.out.println("[GameFlow][DEBUG] personagemData keys: " + personagemData.keySet());
            System.out.println("[GameFlow][DEBUG] id=" + personagemData.get("id")
                    + " pos_x=" + personagemData.get("pos_x")
                    + " pos_y=" + personagemData.get("pos_y")
                    + " pos_z=" + personagemData.get("pos_z")
                    + " mapa=" + personagemData.get("mapa"));

            System.out.println("[LOG] Entrando no mapa " + posicaoInicial.get("mapa")
                    + " na posição (" + posicaoInicial.get("x") + ", " + posicaoInicial.get("y") + ")");

            // Preparar caminho do mapa
            String mapaNome = String.valueOf(posicaoInicial.get("mapa"));
            String caminhoMapa = "mapas/" + mapaNome;

            // ✅ Usar o construtor completo de MapScreen
            game.setScreen(new MapScreen(game, caminhoMapa, posicaoInicial, personagemData));

        } catch (Exception e) {
            System.out.println("[ERRO] Falha ao entrar no jogo: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Overload para compatibilidade com chamadas antigas sem o parâmetro Main.
     * ⚠ Se game for null, apenas loga o erro e nao abre tela.
     */
    public static void entrarNoJogo(int usuarioId, Map<String, Object> personagem) {
        entrarNoJogo(null, usuarioId, personagem);
    }
}
