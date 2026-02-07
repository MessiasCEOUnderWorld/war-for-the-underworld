package com.underworld.game;

import com.underworld.screens.FirstScreen;
import com.badlogic.gdx.Game;

/** {@link com.badlogic.gdx.ApplicationListener} implementation shared by all platforms. */
public class UnderWorldGame extends Game {
    @Override
    public void create() {
        setScreen(new FirstScreen());
    }
}