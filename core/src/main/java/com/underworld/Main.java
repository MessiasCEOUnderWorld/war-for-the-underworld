package com.underworld;

import com.underworld.data.Usuario;
import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.underworld.screens.LoginScreen;
import com.underworld.screens.MenuPrincipalScreen;
import com.underworld.screens.EdicaoPersonagemScreen;
import com.underworld.screens.RegisterScreen;
import com.underworld.utils.MapLoader;
import com.underworld.model.Personagem;
import com.underworld.game.MapScreen;

import java.util.HashMap;
import java.util.Map;

public class Main extends Game {

    public BitmapFont font;
    public Color WHITE = Color.WHITE;
    public Color DARKER_RED = new Color(0.5f, 0f, 0f, 1f);
    public static String API_URL = "http://192.168.15.2:3000/api";

    private static Usuario usuarioLogado;
    private static Personagem personagemSelecionado;
    public static MapLoader.MapData mapaAtual;

    public Configuracoes config;

    @Override
    public void create() {
        font = new BitmapFont();
        config = new Configuracoes();
        config.carregar();
        setScreen(new LoginScreen(this));
        Gdx.app.log("Main", "Jogo inicializado com sucesso!");
    }

    // ========================
    // FLUXO DE TELAS
    // ========================

    public void loginBemSucedido(Usuario usuario) {
        if (usuario == null) {
            Gdx.app.error("Main", "loginBemSucedido chamado com usuario nulo.");
            setScreen(new LoginScreen(this));
            return;
        }

        setUsuarioLogado(usuario);

        // ========================
        // NOVO AJUSTE: Chamar edição de personagens protegida
        // ========================
        try {
            EdicaoPersonagemScreen.exibir(this, null, usuario.getId());
        } catch (Exception e) {
            Gdx.app.error("Main", "Falha ao carregar personagens. Abrindo tela de edição vazia.", e);
            EdicaoPersonagemScreen.exibirSemPersonagens(this, usuario.getId());
        }
    }

    public void abrirMenuPrincipal() {
        setScreen(new MenuPrincipalScreen(this));
    }

    public void abrirCriacaoConta() {
        try {
            setScreen(new RegisterScreen(this));
        } catch (Exception e) {
            Gdx.app.error("Main", "Erro ao abrir tela de criação", e);
        }
    }

    public void irParaSelecaoPersonagens() {
        if (usuarioLogado == null) {
            Gdx.app.error("Main", "Tentativa de abrir selecao sem usuario logado.");
            setScreen(new LoginScreen(this));
            return;
        }

        try {
            EdicaoPersonagemScreen.exibir(this, null, usuarioLogado.getId());
        } catch (Exception e) {
            Gdx.app.error("Main", "Falha ao abrir seleção de personagens. Abrindo tela vazia.", e);
            EdicaoPersonagemScreen.exibirSemPersonagens(this, usuarioLogado.getId());
        }
    }

    // ========================
    // INICIAR MAPA
    // ========================

    public void iniciarJogoComPersonagem(Personagem personagem) {
        if (personagem == null) {
            Gdx.app.error("Main", "Personagem nulo ao iniciar jogo.");
            return;
        }

        setPersonagemSelecionado(personagem);

        // ========================
        // POSIÇÃO (fonte da verdade: pos_x/pos_y/pos_z, com fallback)
        // ========================
        float posX = invokeFloatAny(personagem, "getPosX", "getPos_x", "getX");
        float posY = invokeFloatAny(personagem, "getPosY", "getPos_y", "getY");
        float posZ = invokeFloatAny(personagem, "getPosZ", "getPos_z", "getZ");

        // Se ainda vier 0,0 (dados incompletos), não inventa 215/111 aqui.
        // Mantém como 0,0 e deixa MapScreen/Jogador aplicar fallback seguro se necessário.
        // (Se você quiser um spawn fixo, faça no MapScreen com base no mapa.)
        String mapaNome = invokeStringAny(personagem, "getMapa");
        if (mapaNome == null || mapaNome.isEmpty()) mapaNome = "nexus.tmx";

        // Normaliza mapa pra evitar "mapas/mapas/..."
        String caminhoMapa = determinarCaminhoMapaParaPersonagem(personagem, mapaNome);

        Map<String, Object> posicaoInicial = new HashMap<>();
        posicaoInicial.put("x", posX);
        posicaoInicial.put("y", posY);
        posicaoInicial.put("z", posZ);
        // Mantém mapaNome como "nexus" ou "nexus.tmx" dependendo do model;
        // MapScreen usa o caminhoMapa de verdade pra carregar.
        posicaoInicial.put("mapa", mapaNome);

        int personagemId = safeGetLongOrInt(personagem);
        if (personagemId <= 0) {
            Gdx.app.error("Main", "ID de personagem inválido. Interrompendo carregamento.");
            setScreen(new MenuPrincipalScreen(this));
            return;
        }

        // ========================
        // PERSONAGEM DATA (NÃO CAPAR)
        // ========================
        Map<String, Object> personagemData = new HashMap<>();

        // Identidade base
        personagemData.put("id", personagemId);
        personagemData.put("nome", safeInvokeString(personagem, "getNome"));

        // Vida / Mana (mantém seu padrão)
        personagemData.put("vida", safeInvokeNumber(personagem, "getVidaAtual"));
        personagemData.put("vida_max", safeInvokeNumber(personagem, "getVidaMax"));
        personagemData.put("mana", safeInvokeNumber(personagem, "getManaAtual"));
        personagemData.put("mana_max", safeInvokeNumber(personagem, "getManaMax"));

        // ✅ Sprite: backend manda sprite_url — mandamos os dois por compatibilidade
        String spriteUrl = safeInvokeStringAny(personagem, "getSpriteUrl", "getSpriteURL", "getSpritePath");
        if (spriteUrl != null && !spriteUrl.trim().isEmpty()) {
            personagemData.put("sprite_url", spriteUrl);
            personagemData.put("spritePath", spriteUrl); // compat com código antigo
        } else {
            // mantém compat antiga (se algo dependia)
            personagemData.put("spritePath", safeInvokeString(personagem, "getSpriteUrl"));
        }

        // ✅ Mapa/posição: isso aqui era o que estava faltando e derrubava tudo pra 0,0
        personagemData.put("mapa", mapaNome);
        personagemData.put("pos_x", posX);
        personagemData.put("pos_y", posY);
        personagemData.put("pos_z", posZ);

        // ✅ Identidade pro HUD retrato (se existir no model)
        String raca = safeInvokeStringAny(personagem, "getRaca");
        String classe = safeInvokeStringAny(personagem, "getClasse");
        String genero = safeInvokeStringAny(personagem, "getGenero");

        if (raca != null) personagemData.put("raca", raca);
        if (classe != null) personagemData.put("classe", classe);
        if (genero != null) personagemData.put("genero", genero);

        // Atributos exportados (mantém como você já tinha)
        try {
            java.lang.reflect.Method mExport = personagem.getClass().getMethod("exportAtributosMap");
            Object attrsObj = mExport.invoke(personagem);
            if (attrsObj instanceof Map) {
                personagemData.put("atributos", attrsObj);
            }
        } catch (Exception e) {
            Gdx.app.error("Main", "Erro exportando atributos", e);
        }

        // Log rápido de diagnóstico (não afeta gameplay)
        try {
            Gdx.app.log("Main", "iniciarJogoComPersonagem -> caminhoMapa=" + caminhoMapa
                    + " pos=(" + posX + "," + posY + "," + posZ + ") mapaNome=" + mapaNome);
        } catch (Exception ignored) {}

        setScreen(new MapScreen(this, caminhoMapa, posicaoInicial, personagemData));
    }

    // ========================
    // MÉTODOS DE SUPORTE
    // ========================

    private float invokeFloat(Personagem p, String method) {
        try {
            Object result = p.getClass().getMethod(method).invoke(p);
            return result instanceof Number ? ((Number) result).floatValue() : 0f;
        } catch (Exception e) {
            Gdx.app.error("Main", "invokeFloat falhou em " + method, e);
            return 0f;
        }
    }

    // ✅ Novo helper: tenta vários métodos sem spam de log
    private float invokeFloatAny(Personagem p, String... methods) {
        if (p == null || methods == null) return 0f;
        for (String m : methods) {
            try {
                Object result = p.getClass().getMethod(m).invoke(p);
                if (result instanceof Number) return ((Number) result).floatValue();
                if (result != null) {
                    try { return Float.parseFloat(String.valueOf(result)); } catch (Exception ignored) {}
                }
            } catch (Exception ignored) {}
        }
        return 0f;
    }

    private String invokeString(Personagem p, String method) {
        try {
            Object result = p.getClass().getMethod(method).invoke(p);
            return result != null ? String.valueOf(result) : null;
        } catch (Exception e) {
            Gdx.app.error("Main", "invokeString falhou em " + method, e);
            return null;
        }
    }

    // ✅ Novo helper: tenta vários métodos
    private String invokeStringAny(Personagem p, String... methods) {
        if (p == null || methods == null) return null;
        for (String m : methods) {
            try {
                Object result = p.getClass().getMethod(m).invoke(p);
                if (result != null) return String.valueOf(result);
            } catch (Exception ignored) {}
        }
        return null;
    }

    public void setUsuarioLogado(Usuario usuario) { usuarioLogado = usuario; }
    public Usuario getUsuarioLogado() { return usuarioLogado; }

    public void setPersonagemSelecionado(Personagem personagem) { personagemSelecionado = personagem; }
    public Personagem getPersonagemSelecionado() { return personagemSelecionado; }

    public boolean isUsuarioLogado() { return usuarioLogado != null; }
    public boolean isPersonagemSelecionado() { return personagemSelecionado != null; }

    public void logout() {
        usuarioLogado = null;
        personagemSelecionado = null;
        mapaAtual = null;
        setScreen(new LoginScreen(this));
    }

    public void voltarParaTelaAnterior() {
        setScreen(new LoginScreen(this));
    }

    public void abrirFacebook() {
        Gdx.net.openURI("https://www.facebook.com/profile.php?id=61575033765089");
    }

    private String determinarCaminhoMapaParaPersonagem(Personagem p, String mapaNome) {
        if (mapaNome == null || mapaNome.isEmpty()) return "mapas/nexus.tmx";

        String mapa = mapaNome.trim().toLowerCase();
        if (mapa.endsWith(".tmx")) {
            return mapa.startsWith("mapas/") ? mapa : "mapas/" + mapa;
        }

        switch (mapa) {
            case "nexus":
            case "nexus de nhar'zul": return "mapas/nexus.tmx";
            case "floresta":
            case "floresta dos sussurros": return "mapas/floresta.tmx";
            case "caverna":
            case "cavernas da perdição": return "mapas/cavernas.tmx";
            default: return "mapas/nexus.tmx";
        }
    }

    private static Object safeInvoke(Personagem p, String method) {
        try { return p.getClass().getMethod(method).invoke(p); }
        catch (Exception e) { return null; }
    }

    private static String safeInvokeString(Personagem p, String methodName) {
        Object o = safeInvoke(p, methodName);
        return o != null ? String.valueOf(o) : null;
    }

    // ✅ Novo helper string com fallback
    private static String safeInvokeStringAny(Personagem p, String... methodNames) {
        if (p == null || methodNames == null) return null;
        for (String m : methodNames) {
            try {
                Object o = safeInvoke(p, m);
                if (o != null) {
                    String s = String.valueOf(o);
                    if (!s.trim().isEmpty()) return s;
                }
            } catch (Exception ignored) {}
        }
        return null;
    }

    private static Number safeInvokeNumber(Personagem p, String methodName) {
        Object o = safeInvoke(p, methodName);
        if (o instanceof Number) return (Number) o;
        try { if (o != null) return Double.parseDouble(String.valueOf(o)); }
        catch (Exception ignored) {}
        return 0;
    }

    private static int safeGetLongOrInt(Personagem p) {
        Object o = safeInvoke(p, "getId");
        if (o instanceof Number) return ((Number) o).intValue();
        try { return Integer.parseInt(String.valueOf(o)); }
        catch (Exception ignored) { return -1; }
    }
}

class Configuracoes {
    public void carregar() {
        Gdx.app.log("Configuracoes", "Configurações carregadas");
    }
}
