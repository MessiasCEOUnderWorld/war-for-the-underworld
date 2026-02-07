package com.underworld.sound;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.audio.Sound;

import java.util.HashMap;
import java.util.Map;

public class SoundManager {

    private static Music musicaAtual;
    private static String musicaAtualPath;

    private static final Map<String, Sound> efeitos = new HashMap<>();

    private static float volumeMusica = 0.5f;
    private static float volumeEfeitos = 0.7f;

    // --------- MÚSICAS ---------
    public static void tocarMusica(String caminho) {
        tocarMusica(caminho, true);
    }

    public static void tocarMusica(String caminho, boolean loop) {
        if (caminho == null || caminho.isEmpty()) return;

        caminho = normalizar(caminho);

        // Não recarrega se já está tocando esta mesma música
        if (caminho.equals(musicaAtualPath) && musicaAtual != null) return;

        pararMusica();

        try {
            if (!Gdx.files.internal(caminho).exists()) {
                Gdx.app.error("SoundManager", "Arquivo de música não encontrado: " + caminho);
                return;
            }

            musicaAtual = Gdx.audio.newMusic(Gdx.files.internal(caminho));
            musicaAtualPath = caminho;

            musicaAtual.setVolume(volumeMusica);
            musicaAtual.setLooping(loop);
            musicaAtual.play();

        } catch (Exception e) {
            Gdx.app.error("SoundManager", "Erro ao carregar música: " + caminho, e);
        }
    }

    // --------- EFEITOS ---------
    public static void tocarEfeito(String caminho) {
        if (caminho == null || caminho.isEmpty()) return;

        caminho = normalizar(caminho);

        try {
            Sound efeito = efeitos.get(caminho);

            if (efeito == null) {
                if (!Gdx.files.internal(caminho).exists()) {
                    Gdx.app.error("SoundManager", "Arquivo de efeito não encontrado: " + caminho);
                    return;
                }

                efeito = Gdx.audio.newSound(Gdx.files.internal(caminho));
                efeitos.put(caminho, efeito);
            }

            efeito.play(volumeEfeitos);

        } catch (Exception e) {
            Gdx.app.error("SoundManager", "Erro ao carregar efeito: " + caminho, e);
        }
    }

    // --------- SUPORTE ---------
    public static void pararMusica() {
        if (musicaAtual != null) {
            try {
                musicaAtual.stop();
            } catch (Exception ignored) {}

            musicaAtual.dispose();
            musicaAtual = null;
            musicaAtualPath = null;
        }
    }

    public static void setVolumeMusica(float volume) {
        volumeMusica = Math.max(0f, Math.min(1f, volume));
        if (musicaAtual != null) musicaAtual.setVolume(volumeMusica);
    }

    public static void setVolumeEfeitos(float volume) {
        volumeEfeitos = Math.max(0f, Math.min(1f, volume));
    }

    public static void dispose() {
        pararMusica();

        for (Sound efeito : efeitos.values()) {
            try {
                efeito.dispose();
            } catch (Exception ignored) {}
        }

        efeitos.clear();
    }

    private static String normalizar(String caminho) {
        return caminho.replace("\\", "/").trim();
    }
}
