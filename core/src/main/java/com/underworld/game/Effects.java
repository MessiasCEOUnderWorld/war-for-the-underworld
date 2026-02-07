package com.underworld.game;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;

import java.util.Random;

/**
 * Efeitos visuais aplicados na tela.
 * Equivalente ao efeitos.py em Pygame.
 */
public class Effects {

    private static final Random random = new Random();
    private static Texture overlay;

    private static Texture getOverlay(Color color, float alpha) {
        if (overlay != null) overlay.dispose();
        Pixmap pm = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pm.setColor(color.r, color.g, color.b, alpha);
        pm.fill();
        overlay = new Texture(pm);
        pm.dispose();
        return overlay;
    }

    public static void fade(SpriteBatch batch) {
        Texture ov = getOverlay(Color.BLACK, 0.4f);
        batch.setColor(1, 1, 1, 1);
        batch.draw(ov, 0, 0, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
    }

    public static void flash(SpriteBatch batch) {
        Texture ov = getOverlay(Color.WHITE, 0.3f);
        batch.setColor(1, 1, 1, 1);
        batch.draw(ov, 0, 0, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
    }

    public static void chuva(ShapeRenderer shape) {
        shape.begin(ShapeRenderer.ShapeType.Line);
        shape.setColor(0.6f, 0.6f, 1f, 1f);
        for (int i = 0; i < 50; i++) {
            int x = random.nextInt(Gdx.graphics.getWidth());
            int y = random.nextInt(Gdx.graphics.getHeight());
            int comprimento = 10 + random.nextInt(10);
            shape.line(x, y, x, y + comprimento);
        }
        shape.end();
    }

    public static void neve(ShapeRenderer shape) {
        shape.begin(ShapeRenderer.ShapeType.Filled);
        shape.setColor(Color.WHITE);
        for (int i = 0; i < 30; i++) {
            int x = random.nextInt(Gdx.graphics.getWidth());
            int y = random.nextInt(Gdx.graphics.getHeight());
            int raio = 1 + random.nextInt(3);
            shape.circle(x, y, raio);
        }
        shape.end();
    }

    public static void particulasMagicas(ShapeRenderer shape) {
        shape.begin(ShapeRenderer.ShapeType.Filled);
        for (int i = 0; i < 20; i++) {
            int x = random.nextInt(Gdx.graphics.getWidth());
            int y = random.nextInt(Gdx.graphics.getHeight());
            Color cor = switch (random.nextInt(3)) {
                case 0 -> Color.MAGENTA;
                case 1 -> Color.CYAN;
                default -> Color.YELLOW;
            };
            shape.setColor(cor.r, cor.g, cor.b, 0.7f);
            int raio = 2 + random.nextInt(3);
            shape.circle(x, y, raio);
        }
        shape.end();
    }

    public static void tremor(SpriteBatch batch, Texture screenTexture) {
        int deslocX = random.nextInt(11) - 5; // -5 a +5
        int deslocY = random.nextInt(11) - 5;
        batch.begin();
        batch.draw(screenTexture, deslocX, deslocY);
        batch.end();
    }

    public static void dispose() {
        if (overlay != null) {
            overlay.dispose();
            overlay = null;
        }
    }
}
