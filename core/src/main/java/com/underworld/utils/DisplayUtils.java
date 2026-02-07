package com.underworld.game.utils;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Graphics.DisplayMode;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.underworld.config.ConfigState;

/**
 * Utilitários centralizados para controle gráfico:
 * - Resolução
 * - Tela cheia
 * - Overlay de brilho
 */
public final class DisplayUtils {

    private static Texture brightnessOverlay = null;

    private DisplayUtils() {
        // Classe utilitária, impedir instanciação
    }

    /**
     * Cria um overlay preto 1x1 (lazy load).
     */
    private static Texture getOverlay() {
        if (brightnessOverlay == null) {
            Pixmap pm = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
            pm.setColor(Color.BLACK);
            pm.fill();
            brightnessOverlay = new Texture(pm);
            pm.dispose();
        }
        return brightnessOverlay;
    }

    /**
     * Aplica resolução e modo de tela com base na configuração do usuário.
     */
    public static void applyDisplaySettings(ConfigState cfg) {
        int[] res = cfg.getResolution();
        boolean fullscreen = cfg.isFullscreen();

        if (fullscreen) {
            DisplayMode mode = Gdx.graphics.getDisplayMode();
            Gdx.graphics.setFullscreenMode(mode);
            return;
        }

        Gdx.graphics.setWindowedMode(res[0], res[1]);
    }

    /**
     * Renderiza um overlay preto proporcional ao brilho.
     *
     * @param brightness 0..100
     */
    public static void applyBrightnessOverlay(SpriteBatch batch, int brightness) {
        float alpha = 1f - (brightness / 100f);

        if (alpha <= 0f) {
            return;
        }

        Texture ov = getOverlay();

        batch.setColor(1f, 1f, 1f, alpha);
        batch.draw(ov, 0, 0, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
        batch.setColor(1f, 1f, 1f, 1f);
    }

    /**
     * Libera o overlay para evitar vazamento de memória em troca de telas.
     */
    public static void dispose() {
        if (brightnessOverlay != null) {
            brightnessOverlay.dispose();
            brightnessOverlay = null;
        }
    }
}
