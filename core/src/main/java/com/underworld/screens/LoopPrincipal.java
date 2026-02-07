package com.underworld.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Music;
import com.underworld.Main;
import com.underworld.model.Personagem;
import com.underworld.utils.PosicaoUtils;

import java.util.HashMap;
import java.util.Map;

/**
 * Loop principal do jogo após login e seleção de personagem.
 * Mantém compatibilidade com o protótipo, sem sobrescrever spawn válido.
 */
public class LoopPrincipal {

    /**
     * Executa o loop principal do jogo.
     * @param personagem personagem já escolhido (com dados básicos)
     * @return ação final: "logout", "tela_personagens", "sair" ou null
     */
    public static String executar(Personagem personagem) {
        String acaoFinal = null;

        // ----------------- SOM DE BOAS-VINDAS -----------------
        try {
            if (Gdx.audio != null) {
                Music welcome = Gdx.audio.newMusic(Gdx.files.internal("assets/sounds/welcome_voice.ogg"));
                welcome.setVolume(0.6f);
                welcome.play();
            }
        } catch (Exception e) {
            System.out.println("[INFO] Arquivo de boas-vindas não encontrado ou falha ao tocar.");
        }

        try {
            // =============================
            // POSIÇÃO INICIAL (fonte da verdade)
            // =============================
            // Regra:
            // 1) Se o personagem já tem posição válida, usa ela.
            // 2) Se não tiver (0,0), cai num spawn seguro (mas SEM hardcode de mapa errado).
            float px = personagem != null ? personagem.getX() : 0f;
            float py = personagem != null ? personagem.getY() : 0f;
            int pz = personagem != null ? personagem.getZ() : 0;

            // Spawn seguro (fallback) — só se vier 0,0
            if (px == 0f && py == 0f) {
                px = 6400f;
                py = 6200f;
            }

            // Mapa: respeita o que veio no personagem; fallback só se for null/vazio
            String mapa = (personagem != null ? personagem.getMapa() : null);
            if (mapa == null || mapa.trim().isEmpty()) {
                mapa = "nexus.tmx";
            }

            // Normalização básica: evita "Nexus.tmx" vs "nexus.tmx"
            mapa = mapa.trim();
            // Se vier sem extensão, adiciona
            if (!mapa.toLowerCase().endsWith(".tmx")) {
                mapa = mapa + ".tmx";
            }
            // (Opcional) padroniza pra lowercase no arquivo
            mapa = mapa.toLowerCase();

            Map<String, Object> posicaoInicial = new HashMap<>();
            posicaoInicial.put("x", px);
            posicaoInicial.put("y", py);
            posicaoInicial.put("z", pz);
            posicaoInicial.put("mapa", mapa);

            String caminhoMapa = "mapas/" + posicaoInicial.get("mapa");
            if (!Gdx.files.internal(caminhoMapa).exists()) {
                throw new RuntimeException("Mapa não encontrado: " + caminhoMapa);
            }

            System.out.println("[INFO] Carregando mapa: " + caminhoMapa);
            System.out.println("[INFO] Spawn inicial: x=" + px + " y=" + py + " z=" + pz);

            // TODO: Integrar com MapScreen real.
            // OBS: Aqui não fazemos setScreen para não quebrar o fluxo atual do seu projeto.
            // Se esse LoopPrincipal for usado no futuro para abrir o MapScreen, ele já estará com spawn correto.

            // Placeholder de ação final (mantive igual para não mudar comportamento)
            acaoFinal = "logout";

        } catch (Exception e) {
            System.out.println("[ERRO] Falha ao iniciar o jogo: " + e.getMessage());
            e.printStackTrace();
        } finally {
            // ----------------- SALVAR POSIÇÃO APENAS NO LOGOUT -----------------
            if ("logout".equals(acaoFinal) && personagem != null) {
                try {
                    PosicaoUtils.salvarPosicao(
                            personagem.getId(),
                            personagem.getX(),
                            personagem.getY(),
                            personagem.getZ(),
                            personagem.getMapa()
                    );
                    System.out.println("[INFO] Posição do personagem '" + personagem.getNome() + "' salva com sucesso.");
                } catch (Exception e) {
                    System.out.println("[ERRO] Falha ao salvar posição: " + e.getMessage());
                }
            }
        }

        return acaoFinal;
    }

    /**
     * Overload para compatibilidade com chamadas no Main.
     */
    public static String executar(Main game, Object config, Personagem personagem) {
        return executar(personagem);
    }
}
