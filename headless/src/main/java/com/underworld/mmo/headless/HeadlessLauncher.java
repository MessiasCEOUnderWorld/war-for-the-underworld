package com.underworld.mmo.headless;

import com.badlogic.gdx.Application;
import com.badlogic.gdx.backends.headless.HeadlessApplication;
import com.badlogic.gdx.backends.headless.HeadlessApplicationConfiguration;
import com.underworld.game.UnderWorldGame; // ✅ Corrigido: pacote correto

/** Launches the headless application. Can be converted into a utilities project or a server application. */
public class HeadlessLauncher {
    public static void main(String[] args) {
        createApplication();
    }

    private static Application createApplication() {
        // Note: you can use a custom ApplicationListener implementation for the headless project instead of UnderWorldGame.
        return new HeadlessApplication(new UnderWorldGame(), getDefaultConfiguration());
    }

    private static HeadlessApplicationConfiguration getDefaultConfiguration() {
        HeadlessApplicationConfiguration configuration = new HeadlessApplicationConfiguration();
        configuration.updatesPerSecond = -1; // UnderWorldGame#render() is never called in headless mode.
        //// Se usar uma versão mais antiga do libGDX:
        //configuration.renderInterval = -1f;
        return configuration;
    }
}
