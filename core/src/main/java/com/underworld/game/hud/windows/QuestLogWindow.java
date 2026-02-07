package com.underworld.game.hud.windows;

import com.underworld.game.hud.AbstractWindow;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.BitmapFont;

public class QuestLogWindow extends AbstractWindow {
    private BitmapFont font = new BitmapFont();

    public QuestLogWindow() {
        super(200, 140, 400, 260);
    }

    @Override
    public void render(Batch batch) {
        if (!visible) return;
        font.draw(batch, "Quest Log (stubs) - suas quests ativas", x + 10, y + height - 10);
    }
}
