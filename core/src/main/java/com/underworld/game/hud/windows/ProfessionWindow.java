package com.underworld.game.hud.windows;

import com.underworld.game.hud.AbstractWindow;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.BitmapFont;

public class ProfessionWindow extends AbstractWindow {
    private BitmapFont font = new BitmapFont();

    public ProfessionWindow() {
        super(130, 100, 380, 300);
    }

    @Override
    public void render(Batch batch) {
        if (!visible) return;
        font.draw(batch, "Profession Window (stubs) - desenho de mapas, profissões", x + 10, y + height - 10);
    }
}
