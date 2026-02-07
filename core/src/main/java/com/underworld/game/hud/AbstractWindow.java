package com.underworld.game.hud;

import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.math.Rectangle;

public abstract class AbstractWindow {

    protected float x, y, width, height;
    protected boolean visible = false;
    protected Rectangle bounds;

    public AbstractWindow(float x, float y, float width, float height) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.bounds = new Rectangle(x, y, width, height);
    }

    public void show() {
        this.visible = true;
    }

    public void hide() {
        this.visible = false;
    }

    public boolean isVisible() {
        return visible;
    }

    public void setPosition(float x, float y) {
        this.x = x;
        this.y = y;
        this.bounds.setPosition(x, y);
    }

    /** Atualização lógica (animação, fade, etc) */
    public void update(float delta) {}

    /** Renderização gráfica */
    public abstract void render(Batch batch);

    /** Verifica se o ponto está dentro da janela */
    public boolean containsPoint(float px, float py) {
        return bounds.contains(px, py);
    }
}
