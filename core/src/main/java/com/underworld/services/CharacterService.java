package com.underworld.services;

import com.badlogic.gdx.Gdx;
import com.underworld.model.Personagem;
import com.underworld.data.RacesData;
import com.underworld.data.ClassesData;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class CharacterService {

    // Endpoint base do backend (Node): /api/personagens
    private static final String ENDPOINT = "personagens";

    public static Map<String, Object> saveCharacter(int contaId, Map<String, Object> characterData) {
        Map<String, Object> result = new HashMap<>();

        if (contaId <= 0 || characterData == null || characterData.isEmpty()) {
            result.put("success", false);
            result.put("message", "ID da conta e dados do personagem são obrigatórios.");
            return result;
        }

        Map<String, Object> body = new HashMap<>(characterData);
        body.put("conta_id", contaId);

        if (!body.containsKey("sprite_url")) {
            body.put("sprite_url", "personagens/default.png");
        }

        result = ApiClient.post(ENDPOINT, body);
        System.out.println("[DEBUG] Resposta da criação: " + result);
        return result;
    }

    public static Map<String, Object> getRacaById(int raceId) {
        Map<String, Object> result = new HashMap<>();

        if (raceId <= 0) {
            result.put("success", false);
            result.put("message", "ID da raça inválido.");
            return result;
        }

        System.out.println("[DEBUG] Buscando raça ID: " + raceId);
        result = ApiClient.get("racas/" + raceId);

        return result;
    }

    public static Map<String, Object> getClasseById(int classId) {
        Map<String, Object> result = new HashMap<>();

        if (classId <= 0) {
            result.put("success", false);
            result.put("message", "ID da classe inválido.");
            return result;
        }

        System.out.println("[DEBUG] Buscando classe ID: " + classId);
        result = ApiClient.get("classes/" + classId);

        return result;
    }

    /**
     * ✅ NOVO: Atualiza posição do personagem no servidor/DB.
     *
     * IMPORTANTE:
     * - Seu GET retorna pos_x/pos_y/pos_z e mapa.
     * - Então o update também deve mandar pos_x/pos_y/pos_z (não x/y),
     *   senão o backend costuma ignorar e "não salva".
     *
     * Endpoint sugerido:
     *   POST /api/personagens/{id}/posicao
     *
     * Se seu backend estiver em outro formato, ajuste abaixo.
     */
    public static Map<String, Object> atualizarPosicao(int personagemId, float x, float y, int z, String mapa) {
        Map<String, Object> result = new HashMap<>();

        if (personagemId <= 0) {
            result.put("success", false);
            result.put("message", "ID do personagem inválido.");
            return result;
        }

        Map<String, Object> body = new HashMap<>();
        body.put("pos_x", Math.round(x));
        body.put("pos_y", Math.round(y));
        body.put("pos_z", z);
        body.put("mapa", (mapa != null && !mapa.isEmpty()) ? mapa : "nexus");

        System.out.println("[DEBUG][SAVE_POS] id=" + personagemId
                + " pos_x=" + body.get("pos_x")
                + " pos_y=" + body.get("pos_y")
                + " pos_z=" + body.get("pos_z")
                + " mapa=" + body.get("mapa"));

        // ✅ Opção A (recomendada): POST personagens/{id}/posicao
        result = ApiClient.post(ENDPOINT + "/" + personagemId + "/posicao", body);

        // 🔁 Opção B (caso teu backend seja assim):
        // body.put("id", personagemId);
        // result = ApiClient.post(ENDPOINT + "/posicao", body);

        System.out.println("[DEBUG][SAVE_POS] resposta: " + result);
        return result;
    }

    @SuppressWarnings("unchecked")
    public static List<Personagem> listarPorUsuario(int usuarioId) {
        List<Personagem> lista = new ArrayList<>();

        if (usuarioId <= 0) {
            System.out.println("[WARN] usuarioId inválido para listar personagens.");
            return lista;
        }

        Map<String, Object> response = ApiClient.get(ENDPOINT + "/" + usuarioId);

        List<Map<String, Object>> personagensRaw = extrairListaPersonagens(response);

        if (personagensRaw != null) {
            for (Map<String, Object> map : personagensRaw) {
                try {
                    int id = map.get("id") != null ? ((Number) map.get("id")).intValue() : 0;
                    String nome = (String) map.get("nome");

                    String spriteUrl = map.containsKey("sprite_url") && map.get("sprite_url") != null
                            ? (String) map.get("sprite_url")
                            : "personagens/default.png";

                    String raca = (String) map.get("raca");
                    String classe = (String) map.get("classe");
                    String genero = (String) map.get("genero");

                    String status = map.containsKey("status") && map.get("status") != null
                            ? (String) map.get("status")
                            : "OK";

                    int nivel = map.get("nivel") != null ? ((Number) map.get("nivel")).intValue() : 1;

                    int vida = map.get("vida") != null ? ((Number) map.get("vida")).intValue()
                            : (map.get("vida_atual") != null ? ((Number) map.get("vida_atual")).intValue() : 100);

                    int mana = map.get("mana") != null ? ((Number) map.get("mana")).intValue()
                            : (map.get("mana_atual") != null ? ((Number) map.get("mana_atual")).intValue() : 50);

                    Personagem p = new Personagem(id, nome, spriteUrl, raca, classe, genero, nivel, vida, mana);
                    p.setStatus(status);

                    if (map.containsKey("mapa") && map.get("mapa") != null) p.setMapa((String) map.get("mapa"));

                    if (map.containsKey("pos_x") && map.get("pos_x") != null) p.setX(((Number) map.get("pos_x")).intValue());
                    if (map.containsKey("pos_y") && map.get("pos_y") != null) p.setY(((Number) map.get("pos_y")).intValue());
                    if (map.containsKey("pos_z") && map.get("pos_z") != null) p.setZ(((Number) map.get("pos_z")).intValue());

                    carregarDescricoesAutomaticamente(p, raca, classe);

                    lista.add(p);
                } catch (Exception e) {
                    System.err.println("[ERRO] Falha ao converter personagem: " + e.getMessage());
                    e.printStackTrace();
                }
            }
        }

        System.out.println("[DEBUG] Personagens carregados: " + lista.size());
        return lista;
    }

    /**
     * Async seguro: callback executa na thread do LibGDX.
     */
    public static void listarPorUsuarioAsync(int usuarioId, java.util.function.Consumer<List<Personagem>> callback) {
        new Thread(() -> {
            List<Personagem> lista;
            try {
                lista = listarPorUsuario(usuarioId);
            } catch (Exception e) {
                e.printStackTrace();
                lista = null;
            }

            if (Gdx.app != null) {
                List<Personagem> finalLista = lista;
                Gdx.app.postRunnable(() -> callback.accept(finalLista));
            } else {
                callback.accept(lista);
            }
        }).start();
    }

    @SuppressWarnings("unchecked")
    private static List<Map<String, Object>> extrairListaPersonagens(Map<String, Object> response) {
        if (response == null) return new ArrayList<>();

        if (response.containsKey("personagens") && response.get("personagens") instanceof List<?>) {
            return (List<Map<String, Object>>) response.get("personagens");
        }

        if (Boolean.TRUE.equals(response.get("success"))) {
            Object data = response.get("data");

            if (data instanceof List<?>) {
                return (List<Map<String, Object>>) data;
            }

            if (data instanceof Map<?, ?> dataMap) {
                Object personagens = ((Map<?, ?>) dataMap).get("personagens");
                if (personagens instanceof List<?>) {
                    return (List<Map<String, Object>>) personagens;
                }
            }
        }

        if (response.get("data") instanceof List<?>) {
            return (List<Map<String, Object>>) response.get("data");
        }

        return new ArrayList<>();
    }

    private static void carregarDescricoesAutomaticamente(Personagem personagem, String raca, String classe) {
        try {
            String racaNome = mapearNomeRacaParaData(raca);
            String classeNome = mapearNomeClasseParaData(classe);

            String descricaoRaca = RacesData.getRaceDescription(racaNome);
            String descricaoClasse = ClassesData.getClassDescription(classeNome);

            personagem.setDescricaoRaca(descricaoRaca != null ? descricaoRaca : getDescricaoRacaFallback(raca));
            personagem.setDescricaoClasse(descricaoClasse != null ? descricaoClasse : getDescricaoClasseFallback(classe));

        } catch (Exception e) {
            System.err.println("[ERRO] Falha ao carregar descrições automáticas: " + e.getMessage());
            personagem.setDescricaoRaca(getDescricaoRacaFallback(raca));
            personagem.setDescricaoClasse(getDescricaoClasseFallback(classe));
        }
    }

    private static String mapearNomeRacaParaData(String racaId) {
        if (racaId == null) return "Humano";
        switch (racaId.toLowerCase()) {
            case "elfo_negro": return "Elfo Negro";
            case "orc_abissal": return "Orc Abissal";
            case "anao_da_rocha": return "Anão da Rocha";
            case "morto_vivo": return "Morto-Vivo";
            default: return "Humano";
        }
    }

    private static String mapearNomeClasseParaData(String classeId) {
        if (classeId == null) return "Guerreiro";
        switch (classeId.toLowerCase()) {
            case "mage": return "Mago";
            case "archer": return "Arqueiro";
            default: return "Guerreiro";
        }
    }

    private static String getDescricaoRacaFallback(String raca) {
        if (raca == null) return "Raça desconhecida.";
        switch (raca.toLowerCase()) {
            case "humano": return "Uma raça versátil e adaptável.";
            case "elfo_negro": return "Elfos das sombras, furtivos e misteriosos.";
            default: return "Raça misteriosa das profundezas do UnderWorld.";
        }
    }

    private static String getDescricaoClasseFallback(String classe) {
        if (classe == null) return "Classe desconhecida.";
        switch (classe.toLowerCase()) {
            case "warrior": return "Combatente corpo a corpo robusto e valente.";
            case "mage": return "Mestre das artes arcanas e da magia.";
            case "archer": return "Especialista em ataques à distância.";
            default: return "Classe única com habilidades misteriosas.";
        }
    }

    public static Map<String, Object> deleteCharacter(int personagemId) {
        Map<String, Object> result = new HashMap<>();

        if (personagemId <= 0) {
            result.put("success", false);
            result.put("message", "ID do personagem inválido.");
            return result;
        }

        System.out.println("[DEBUG] Enviando DELETE para personagem ID: " + personagemId);

        result = ApiClient.delete(ENDPOINT + "/" + personagemId);

        System.out.println("[DEBUG] Resposta da exclusão: " + result);
        return result;
    }
}
