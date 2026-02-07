package com.underworld.game.hud.windows;

import com.underworld.game.hud.AbstractWindow;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.BitmapFont;

public class ClassSkillsWindow extends AbstractWindow {
    private BitmapFont font = new BitmapFont();

    public ClassSkillsWindow() {
        super(140, 90, 360, 300);
    }

    @Override
    public void render(Batch batch) {
        if (!visible) return;
        font.draw(batch, "Class Skills (stubs) - mostra magias/habilidades da classe", x + 10, y + height - 10);
    }
}
