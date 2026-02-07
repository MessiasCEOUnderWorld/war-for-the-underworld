package com.underworld.game.hud.windows;

import com.underworld.game.hud.AbstractWindow;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.BitmapFont;

public class MapWindow extends AbstractWindow {

    private BitmapFont font = new BitmapFont();

    public MapWindow() {
        super(80, 60, 520, 380);
    }

    @Override
    public void render(Batch batch) {
        if (!visible) return;
        font.draw(batch, "Map Window (Mundi) (stubs) - integração com skill cartografia", x + 10, y + height - 10);
    }
}
