package com.underworld.data;

/**
 * Representa a conta do usuário (login) no cliente.
 * Campos críticos (id e status) são somente leitura para blindagem.
 */
public class Usuario {

    // Identidade
    private final int id;        // SOMENTE LEITURA
    private String username;     // Editável pelo cliente
    private String email;        // Editável pelo cliente

    // Estado
    private final String status; // SOMENTE LEITURA (controlado pelo servidor)

    // Construtor completo
    public Usuario(int id, String username, String email, String status) {
        this.id = id;
        this.username = username;
        this.email = email;
        this.status = status;
    }

    // Construtor simples
    public Usuario(int id, String username) {
        this(id, username, null, "ATIVO");
    }

    // Construtor vazio (não recomendado para clientes, apenas para frameworks)
    public Usuario() {
        this(0, null, null, "ATIVO");
    }

    // Getters (somente leitura para id e status)
    public int getId() { return id; }
    public String getStatus() { return status; }

    // Getters e setters seguros
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
}
