package com.underworld.game.hud.windows;

import com.underworld.game.hud.AbstractWindow;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.BitmapFont;

public class RaceSkillsWindow extends AbstractWindow {
    private BitmapFont font = new BitmapFont();

    public RaceSkillsWindow() {
        super(160, 110, 340, 280);
    }

    @Override
    public void render(Batch batch) {
        if (!visible) return;
        font.draw(batch, "Race Skills (stubs) - habilidades raciais", x + 10, y + height - 10);
    }
}
