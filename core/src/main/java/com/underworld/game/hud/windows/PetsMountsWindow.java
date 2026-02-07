package com.underworld.game.hud.windows;

import com.underworld.game.hud.AbstractWindow;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.BitmapFont;

public class PetsMountsWindow extends AbstractWindow {
    private BitmapFont font = new BitmapFont();

    public PetsMountsWindow() {
        super(160, 120, 360, 260);
    }

    @Override
    public void render(Batch batch) {
        if (!visible) return;
        font.draw(batch, "Pets & Mounts (stubs) - gerenciamento de pets e montarias", x + 10, y + height - 10);
    }
}
