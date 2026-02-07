package com.underworld.game;

import java.sql.*;
import java.util.*;

/**
 * Criação de personagens no banco de dados.
 * Equivalente ao criador_personagem.py em Python.
 */
public class CharacterCreator {

    private static final Map<String, Integer> ATRIBUTOS_BASE = Map.of(
            "forca", 3,
            "destreza", 3,
            "inteligencia", 3,
            "constituicao", 3,
            "sorte", 3
    );

    private static final List<String> NOMES_PADRAO = Arrays.asList("Arthas", "Lyria", "Kael", "Thorin", "Elyra");

    public static Map<String, Object> criarPersonagem(Connection conn, int userId,
                                                      String nome, String racaNome, String classeNome) throws SQLException {
        Random random = new Random();
        if (nome == null || nome.isBlank()) {
            nome = NOMES_PADRAO.get(random.nextInt(NOMES_PADRAO.size()));
        }

        try (Statement st = conn.createStatement()) {
            if (racaNome == null) {
                ResultSet rs = st.executeQuery("SELECT nome FROM racas ORDER BY random() LIMIT 1;");
                if (rs.next()) racaNome = rs.getString("nome");
            }
            if (classeNome == null) {
                ResultSet rs = st.executeQuery("SELECT nome FROM classes ORDER BY random() LIMIT 1;");
                if (rs.next()) classeNome = rs.getString("nome");
            }
        }

        // Copia atributos base
        Map<String, Integer> atributos = new HashMap<>(ATRIBUTOS_BASE);

        // Busca bônus da raça
        Map<String, Object> raca = buscarRegistro(conn, "racas", racaNome);
        atributos.put("forca", atributos.get("forca") + (int) raca.getOrDefault("bonus_forca", 0));
        atributos.put("destreza", atributos.get("destreza") + (int) raca.getOrDefault("bonus_destreza", 0));
        atributos.put("inteligencia", atributos.get("inteligencia") + (int) raca.getOrDefault("bonus_inteligencia", 0));
        atributos.put("constituicao", atributos.get("constituicao") + (int) raca.getOrDefault("bonus_constituicao", 0));
        atributos.put("sorte", atributos.get("sorte") + (int) raca.getOrDefault("bonus_sorte", 0));
        int extras = (int) raca.getOrDefault("pontos_extras", 0);

        // Busca bônus da classe
        Map<String, Object> classe = buscarRegistro(conn, "classes", classeNome);
        atributos.put("forca", atributos.get("forca") + (int) classe.getOrDefault("bonus_forca", 0));
        atributos.put("destreza", atributos.get("destreza") + (int) classe.getOrDefault("bonus_destreza", 0));
        atributos.put("inteligencia", atributos.get("inteligencia") + (int) classe.getOrDefault("bonus_inteligencia", 0));
        atributos.put("constituicao", atributos.get("constituicao") + (int) classe.getOrDefault("bonus_constituicao", 0));
        atributos.put("sorte", atributos.get("sorte") + (int) classe.getOrDefault("bonus_sorte", 0));

        // Calcula recursos iniciais
        int vidaMax = 100 + atributos.get("constituicao") * 2;
        int manaMax = 50 + atributos.get("inteligencia") * 2;

        // Insere no banco
        int personagemId;
        String sql = """
            INSERT INTO personagens
            (users_id, nome, raca, classe, level, xp, xp_max, pontos,
             vida, vida_max, mana, mana_max,
             forca, destreza, inteligencia, constituicao, sorte)
            VALUES (?, ?, ?, ?, 1, 0, 100, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
            RETURNING id;
        """;

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setString(2, nome);
            ps.setString(3, racaNome);
            ps.setString(4, classeNome);
            ps.setInt(5, 5 + extras);
            ps.setInt(6, vidaMax);
            ps.setInt(7, vidaMax);
            ps.setInt(8, manaMax);
            ps.setInt(9, manaMax);
            ps.setInt(10, atributos.get("forca"));
            ps.setInt(11, atributos.get("destreza"));
            ps.setInt(12, atributos.get("inteligencia"));
            ps.setInt(13, atributos.get("constituicao"));
            ps.setInt(14, atributos.get("sorte"));

            ResultSet rs = ps.executeQuery();
            rs.next();
            personagemId = rs.getInt("id");
        }

        conn.commit();

        // Retorna dicionário pronto
        Map<String, Object> personagem = new HashMap<>();
        personagem.put("id", personagemId);
        personagem.put("nome", nome);
        personagem.put("raca", racaNome);
        personagem.put("classe", classeNome);
        personagem.put("level", 1);
        personagem.put("xp", 0);
        personagem.put("xp_max", 100);
        personagem.put("pontos", 5 + extras);
        personagem.put("vida", vidaMax);
        personagem.put("vida_max", vidaMax);
        personagem.put("mana", manaMax);
        personagem.put("mana_max", manaMax);
        personagem.putAll(atributos);

        return personagem;
    }

    private static Map<String, Object> buscarRegistro(Connection conn, String tabela, String nome) throws SQLException {
        Map<String, Object> registro = new HashMap<>();
        String sql = "SELECT * FROM " + tabela + " WHERE nome ILIKE ? LIMIT 1;";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nome);
            ResultSet rs = ps.executeQuery();
            ResultSetMetaData meta = rs.getMetaData();
            if (rs.next()) {
                for (int i = 1; i <= meta.getColumnCount(); i++) {
                    registro.put(meta.getColumnName(i), rs.getObject(i));
                }
            }
        }
        return registro;
    }

    /**
     * Stub para compatibilidade com chamadas da UI.
     */
    public static void abrirTelaCriacao(int contaId, Runnable onClose) {
        System.out.println("[STUB] abrirTelaCriacao chamado para contaId=" + contaId);
        if (onClose != null) onClose.run();
    }
}
