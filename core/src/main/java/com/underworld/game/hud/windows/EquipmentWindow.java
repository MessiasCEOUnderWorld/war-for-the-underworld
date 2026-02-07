package com.underworld.game.hud.windows;

import com.underworld.game.hud.AbstractWindow;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.BitmapFont;

public class EquipmentWindow extends AbstractWindow {

    private BitmapFont font = new BitmapFont();

    public EquipmentWindow() {
        super(150, 120, 300, 240);
    }

    @Override
    public void render(Batch batch) {
        if (!visible) return;
        font.draw(batch, "Equipment Window (stubs) - mostra itens equipados", x + 10, y + height - 10);
    }
}
