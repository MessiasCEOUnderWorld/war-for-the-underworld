package com.underworld.game.ui;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.graphics.Texture;

/**
 * Utilitário para carregar imagens e músicas.
 * Equivalente ao assets_loader.py.
 */
public class AssetLoader {

    /**
     * Carrega uma imagem (Texture).
     *
     * @param path caminho do arquivo
     * @return Texture ou null se falhar
     */
    public static Texture loadImage(String path) {
        try {
            return new Texture(Gdx.files.internal(path));
        } catch (Exception e) {
            Gdx.app.error("AssetLoader", "Falha ao carregar imagem: " + path, e);
            return null;
        }
    }

    /**
     * Carrega e inicia música de fundo.
     *
     * @param path   caminho do arquivo
     * @param volume volume inicial (0.0 a 1.0)
     * @return Music ou null se falhar
     */
    public static Music loadMusic(String path, float volume) {
        try {
            Music music = Gdx.audio.newMusic(Gdx.files.internal(path));
            music.setLooping(true);
            music.setVolume(volume);
            music.play();
            return music;
        } catch (Exception e) {
            Gdx.app.error("AssetLoader", "Falha ao carregar música: " + path, e);
            return null;
        }
    }
}
