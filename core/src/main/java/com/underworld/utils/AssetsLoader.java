package com.underworld.game.utils;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.graphics.Texture;

/**
 * Loader centralizado e seguro para assets do jogo.
 * Mantém consistência, logs adequados e tratamento robusto de erros.
 */
public final class AssetsLoader {

    private AssetsLoader() {
        // Impede instanciação desta classe utilitária
    }

    /**
     * Carrega uma imagem com segurança.
     */
    public static Texture loadImage(String path) {
        try {
            return new Texture(Gdx.files.internal(path));

        } catch (Exception e) {
            Gdx.app.error("AssetsLoader", "Falha ao carregar imagem: " + path, e);
            return null;
        }
    }

    /**
     * Carrega música, configura e retorna sem tocar automaticamente.
     * O código chamador decide quando iniciar.
     */
    public static Music loadMusic(String path, float volume, boolean loop) {
        try {
            Music music = Gdx.audio.newMusic(Gdx.files.internal(path));

            music.setLooping(loop);
            music.setVolume(volume);

            return music;

        } catch (Exception e) {
            Gdx.app.error("AssetsLoader", "Falha ao carregar música: " + path, e);
            return null;
        }
    }
}
