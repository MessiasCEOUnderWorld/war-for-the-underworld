package com.underworld.game;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;

/**
 * Tela de transição entre mapas.
 * Equivalente ao transicao.py em Pygame.
 */
public class TransitionScreen implements Screen {

    private final Game game;
    private final Screen nextScreen;
    private final float duracao; // em segundos
    private float tempo = 0f;

    private final SpriteBatch batch;
    private final Texture overlay;

    public TransitionScreen(Game game, Screen nextScreen, float duracao) {
        this.game = game;
        this.nextScreen = nextScreen;
        this.duracao = duracao;
        this.batch = new SpriteBatch();

        // textura preta 1x1 para fade
        overlay = new Texture(Gdx.files.internal("assets/ui/black.png"));
    }

    @Override
    public void show() {}

    @Override
    public void render(float delta) {
        tempo += delta;

        float alpha = Math.min(1f, tempo / duracao);

        Gdx.gl.glClearColor(0, 0, 0, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        batch.begin();
        batch.setColor(1, 1, 1, alpha);
        batch.draw(overlay, 0, 0, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
        batch.end();

        if (tempo >= duracao) {
            game.setScreen(nextScreen);
            dispose();
        }
    }

    @Override public void resize(int width, int height) {}
    @Override public void pause() {}
    @Override public void resume() {}
    @Override public void hide() {}
    @Override
    public void dispose() {
        batch.dispose();
        overlay.dispose();
    }
}
