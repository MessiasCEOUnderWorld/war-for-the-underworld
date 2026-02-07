package com.underworld.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;

/**
 * Gerencia conexões com PostgreSQL usando um pool simples.
 * Blindado e pronto para hash de senha e configuração externa.
 */
public class DatabaseManager {

    // Configurações do banco (ideal: mover para config.properties ou variáveis de ambiente)
    private static final String URL = System.getenv().getOrDefault("DB_URL", "jdbc:postgresql://localhost:5432/dbunder");
    private static final String USER = System.getenv().getOrDefault("DB_USER", "postgres");
    private static final String PASSWORD = System.getenv().getOrDefault("DB_PASSWORD", "r4f43lM");

    // Pool de conexões
    private static final int MIN_CONN = 1;
    private static final int MAX_CONN = 10;
    private static final BlockingQueue<Connection> pool = new ArrayBlockingQueue<>(MAX_CONN);

    static {
        try {
            Class.forName("org.postgresql.Driver");

            for (int i = 0; i < MIN_CONN; i++) {
                pool.add(criarConexao());
            }
            System.out.println("[INFO] Pool de conexões PostgreSQL criado com sucesso.");
        } catch (Exception e) {
            System.err.println("[ERRO] Falha ao criar pool de conexões: " + safeError(e));
        }
    }

    private static Connection criarConexao() throws SQLException {
        Properties props = new Properties();
        props.setProperty("user", USER);
        props.setProperty("password", PASSWORD);
        return DriverManager.getConnection(URL, props);
    }

    /**
     * Obtém uma conexão do pool.
     */
    public static Connection getConnection() throws SQLException {
        Connection conn = pool.poll();
        if (conn == null || conn.isClosed() || !conn.isValid(2)) {
            conn = criarConexao();
        }
        return conn;
    }

    /**
     * Devolve a conexão ao pool.
     */
    public static void releaseConnection(Connection conn) {
        if (conn != null) {
            try {
                if (!conn.isClosed() && conn.isValid(2) && pool.size() < MAX_CONN) {
                    pool.offer(conn);
                } else {
                    conn.close();
                }
            } catch (SQLException e) {
                System.err.println("[ERRO] Falha ao devolver conexão: " + safeError(e));
            }
        }
    }

    /**
     * Converte erro para string segura.
     */
    public static String safeError(Exception e) {
        try {
            return e.getMessage() != null ? e.getMessage() : e.toString();
        } catch (Exception ex) {
            return ex.toString();
        }
    }

    /**
     * Verifica se usuário existe.
     */
    public static boolean checkUserExists(String username) {
        String sql = "SELECT id FROM usuarios WHERE username = ?";
        try (Connection conn = getConnection();
             var ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            try (var rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            System.err.println("[ERRO] checkUserExists: " + safeError(e));
            return false;
        }
    }

    /**
     * Valida login do usuário.
     * Placeholder para hash de senha (BCrypt recomendado no futuro).
     */
    public static boolean validateLogin(String username, String password) {
        String sql = "SELECT id, password FROM usuarios WHERE username = ?";
        try (Connection conn = getConnection();
             var ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            try (var rs = ps.executeQuery()) {
                if (rs.next()) {
                    String storedHash = rs.getString("password");
                    // TODO: substituir comparação simples pelo BCrypt:
                    // return BCrypt.checkpw(password, storedHash);
                    return password.equals(storedHash); // apenas para testes
                }
                return false;
            }
        } catch (SQLException e) {
            System.err.println("[ERRO] validateLogin: " + safeError(e));
            return false;
        }
    }
}
