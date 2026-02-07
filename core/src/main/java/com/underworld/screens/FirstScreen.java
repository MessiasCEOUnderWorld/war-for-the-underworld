package com.underworld.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;

/**
 * Primeira tela do jogo. Exibida logo após a aplicação ser criada.
 */
public class FirstScreen implements Screen {

    private SpriteBatch batch;
    private Texture logo;

    @Override
    public void show() {
        batch = new SpriteBatch();
        // Você pode trocar por qualquer imagem que exista em assets/
        logo = new Texture("assets/backgrounds/firstscreen.jpg");
    }

    @Override
    public void render(float delta) {
        Gdx.gl.glClearColor(0, 0, 0, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        batch.begin();
        // Desenha a imagem centralizada
        int x = (Gdx.graphics.getWidth() - logo.getWidth()) / 2;
        int y = (Gdx.graphics.getHeight() - logo.getHeight()) / 2;
        batch.draw(logo, x, y);
        batch.end();
    }

    @Override
    public void resize(int width, int height) {
        if (width <= 0 || height <= 0) return;
    }

    @Override
    public void pause() {}

    @Override
    public void resume() {}

    @Override
    public void hide() {}

    @Override
    public void dispose() {
        if (batch != null) batch.dispose();
        if (logo != null) logo.dispose();
    }
}
