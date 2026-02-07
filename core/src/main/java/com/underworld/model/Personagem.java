package com.underworld.model;

public class Personagem {
    // Identidade e descrição
    private int id;
    private String nome;
    private String spriteUrl;
    private String raca;
    private String classe;
    private String genero;
    private String descricaoRaca;
    private String descricaoClasse;

    // Atributos
    private int nivel;
    private int vidaAtual;
    private int vidaMax;
    private int manaAtual;
    private int manaMax;

    // Estado de jogo
    private int x;
    private int y;
    private int z;
    private String mapa;
    private String status; // ex.: "OK", "VOLTAR", "LOGOUT"

    // Construtor completo
    public Personagem(int id, String nome, String spriteUrl, String raca, String classe, String genero,
                      int nivel, int vidaMax, int manaMax) {
        this.id = id;
        this.nome = nome;
        this.spriteUrl = spriteUrl;
        this.raca = raca;
        this.classe = classe;
        this.genero = genero;
        this.nivel = nivel;
        this.vidaMax = vidaMax;
        this.manaMax = manaMax;
        this.vidaAtual = vidaMax;
        this.manaAtual = manaMax;
        this.x = 0;
        this.y = 0;
        this.z = 0;
        this.mapa = "Nexus.tmx";
        this.status = "OK";
        this.descricaoRaca = "";
        this.descricaoClasse = "";
    }

    // Construtor simples
    public Personagem(int id, String nome) {
        this(id, nome, null, null, null, null, 1, 100, 50);
    }

    // Getters/Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public String getSpriteUrl() { return spriteUrl != null ? spriteUrl : "personagens/default.png"; }
    public void setSpriteUrl(String spriteUrl) { this.spriteUrl = spriteUrl; }

    public String getRaca() { return raca != null ? raca : "default"; }
    public void setRaca(String raca) { this.raca = raca; }

    public String getClasse() { return classe != null ? classe : "default"; }
    public void setClasse(String classe) { this.classe = classe; }

    public String getGenero() { return genero != null ? genero : "male"; }
    public void setGenero(String genero) { this.genero = genero; }

    public String getDescricaoRaca() { return descricaoRaca != null ? descricaoRaca : ""; }
    public void setDescricaoRaca(String descricaoRaca) { this.descricaoRaca = descricaoRaca; }

    public String getDescricaoClasse() { return descricaoClasse != null ? descricaoClasse : ""; }
    public void setDescricaoClasse(String descricaoClasse) { this.descricaoClasse = descricaoClasse; }

    public int getNivel() { return nivel; }
    public void setNivel(int nivel) { this.nivel = nivel; }

    public int getVidaAtual() { return vidaAtual; }
    public void setVidaAtual(int vidaAtual) { this.vidaAtual = vidaAtual; }

    public int getVidaMax() { return vidaMax; }
    public void setVidaMax(int vidaMax) { this.vidaMax = vidaMax; }

    public int getManaAtual() { return manaAtual; }
    public void setManaAtual(int manaAtual) { this.manaAtual = manaAtual; }

    public int getManaMax() { return manaMax; }
    public void setManaMax(int manaMax) { this.manaMax = manaMax; }

    public int getX() { return x; }
    public void setX(int x) { this.x = x; }

    public int getY() { return y; }
    public void setY(int y) { this.y = y; }

    public int getZ() { return z; }
    public void setZ(int z) { this.z = z; }

    public String getMapa() { return mapa != null ? mapa : "Nexus.tmx"; }
    public void setMapa(String mapa) { this.mapa = mapa; }

    public String getStatus() { return status != null ? status : "OK"; }
    public void setStatus(String status) { this.status = status; }
}
