package com.underworld.game.hud.windows;

import com.underworld.game.hud.AbstractWindow;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.BitmapFont;

public class InventoryWindow extends AbstractWindow {

    private BitmapFont font = new BitmapFont();

    public InventoryWindow() {
        super(120, 80, 360, 300);
    }

    @Override
    public void render(Batch batch) {
        if (!visible) return;
        font.draw(batch, "Inventory Window (stubs) - slots baseados na mochila", x + 10, y + height - 10);
    }
}
