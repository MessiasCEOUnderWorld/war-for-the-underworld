package com.underworld;

import com.badlogic.gdx.backends.lwjgl.LwjglApplication;
import com.badlogic.gdx.backends.lwjgl.LwjglApplicationConfiguration;
import com.underworld.Main;

public class DesktopLauncher {
    public static void main(String[] arg) {
        LwjglApplicationConfiguration config = new LwjglApplicationConfiguration();
        config.title = "Underworld";

        // Não fullscreen para compatibilidade OpenGL2
        config.fullscreen = true;
        config.useGL30 = false;
        config.resizable = false;
        config.vSyncEnabled = true;

        // Resolução segura
        config.width = 1366; // ou 1920
        config.height = 768;

        new LwjglApplication(new Main(), config);
    }
}
