package com.underworld.game;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;

import java.util.List;
import java.util.Map;

/**
 * Utilitário para aplicar efeitos de iluminação no mapa.
 * Equivalente ao luz.py em Pygame.
 */
public class LightUtils {

    private static Texture lightTexture;

    private static Texture getLightTexture(int raio, Color cor, float intensidade) {
        if (lightTexture != null) lightTexture.dispose();

        int size = raio * 2;
        Pixmap pm = new Pixmap(size, size, Pixmap.Format.RGBA8888);

        for (int y = 0; y < size; y++) {
            for (int x = 0; x < size; x++) {
                float dx = x - raio;
                float dy = y - raio;
                float dist = (float) Math.sqrt(dx * dx + dy * dy) / raio;
                float alpha = Math.max(0, 1 - dist) * intensidade;
                pm.setColor(cor.r, cor.g, cor.b, alpha);
                pm.drawPixel(x, y);
            }
        }

        lightTexture = new Texture(pm);
        pm.dispose();
        return lightTexture;
    }

    /**
     * Aplica fontes de luz na tela.
     * Cada fonte deve ter: x, y, raio, cor (Color), intensidade (float).
     */
    public static void aplicarLuz(SpriteBatch batch, List<Map<String, Object>> fontes) {
        if (fontes == null) return;

        batch.begin();
        for (Map<String, Object> fonte : fontes) {
            float x = ((Number) fonte.getOrDefault("x", 0)).floatValue();
            float y = ((Number) fonte.getOrDefault("y", 0)).floatValue();
            int raio = ((Number) fonte.getOrDefault("raio", 128)).intValue();
            Color cor = (Color) fonte.getOrDefault("cor", Color.WHITE);
            float intensidade = ((Number) fonte.getOrDefault("intensidade", 1.0f)).floatValue();

            Texture tex = getLightTexture(raio, cor, intensidade);
            batch.setColor(1, 1, 1, 1);
            batch.draw(tex, x - raio, y - raio, raio * 2, raio * 2);
        }
        batch.end();
    }

    public static void dispose() {
        if (lightTexture != null) {
            lightTexture.dispose();
            lightTexture = null;
        }
    }
}
