package com.underworld.utils;

import com.underworld.db.DatabaseManager;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.HashMap;
import java.util.Map;

/**
 * Utilitário para salvar e carregar posição do personagem.
 * Equivalente ao utils.py.
 */
public class PosicaoUtils {

    /**
     * Salva a posição do personagem no banco.
     */
    public static void salvarPosicao(int personagemId, int posX, int posY, int posZ, String mapa) {
        // Validações básicas
        if (personagemId <= 0) {
            System.out.println("[WARN] Tentativa de salvar posição com personagemId inválido: " + personagemId);
            return;
        }
        if (mapa == null || mapa.isBlank()) {
            System.out.println("[WARN] Tentativa de salvar posição com mapa inválido para personagem " + personagemId);
            return;
        }

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "UPDATE personagens SET pos_x = ?, pos_y = ?, pos_z = ?, mapa = ? WHERE id = ?"
             )) {

            ps.setInt(1, posX);
            ps.setInt(2, posY);
            ps.setInt(3, posZ);
            ps.setString(4, mapa);
            ps.setInt(5, personagemId);

            int rows = ps.executeUpdate();

            if (rows > 0) {
                System.out.printf("[INFO] Posição do personagem %d salva: (%d, %d, %d) no mapa '%s'%n",
                        personagemId, posX, posY, posZ, mapa);
            } else {
                System.out.printf("[WARN] Nenhum registro atualizado para personagem %d%n", personagemId);
            }
        } catch (Exception e) {
            System.err.printf("[ERRO] Falha ao salvar posição do personagem %d: %s%n",
                    personagemId, e.getMessage());
        }
    }

    /**
     * Carrega a posição salva do personagem.
     * Retorna mapa com x, y, z, mapa. Se não existir, retorna valores padrão.
     */
    public static Map<String, Object> carregarPosicao(int personagemId) {
        Map<String, Object> pos = new HashMap<>();

        if (personagemId <= 0) {
            System.out.println("[WARN] Tentativa de carregar posição com personagemId inválido: " + personagemId);
            // valores padrão
            pos.put("x", 100);
            pos.put("y", 100);
            pos.put("z", 0);
            pos.put("mapa", "Nexus.tmx");
            return pos;
        }

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "SELECT pos_x, pos_y, pos_z, mapa FROM personagens WHERE id = ?"
             )) {

            ps.setInt(1, personagemId);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                pos.put("x", rs.getInt("pos_x"));
                pos.put("y", rs.getInt("pos_y"));
                pos.put("z", rs.getInt("pos_z"));
                pos.put("mapa", rs.getString("mapa"));
                System.out.printf("[INFO] Posição carregada para personagem %d: %s%n", personagemId, pos);
            } else {
                System.out.printf("[WARN] Nenhuma posição encontrada para personagem %d, usando padrão.%n", personagemId);
                pos.put("x", 100);
                pos.put("y", 100);
                pos.put("z", 0);
                pos.put("mapa", "Nexus.tmx");
            }
        } catch (Exception e) {
            System.err.printf("[ERRO] Falha ao carregar posição do personagem %d: %s%n", personagemId, e.getMessage());
            pos.put("x", 100);
            pos.put("y", 100);
            pos.put("z", 0);
            pos.put("mapa", "Nexus.tmx");
        }
        return pos;
    }
}
