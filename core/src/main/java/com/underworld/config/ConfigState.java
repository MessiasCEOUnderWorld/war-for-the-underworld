package com.underworld.config;

import java.util.Arrays;

/**
 * Estado e defaults de configuração do jogo.
 * Equivalente ao __init__.py (config + constantes).
 */
public class ConfigState {

    // Defaults
    private int[] resolution = new int[]{1280, 720};
    private boolean fullscreen = false;
    private int volume = 80;       // 0..100
    private int brightness = 100;  // 0..100
    private int fps = 60;          // 0 => ilimitado

    // Catálogos
    public static final int[][] RESOLUTIONS = new int[][]{
            {1280, 720},
            {1920, 1080},
            {2560, 1440},
            {3440, 1440}
    };

    public static final int[] FPS_OPTIONS = new int[]{30, 60, 120, 0}; // 0 = ilimitado

    // indices auxiliares (opcional)
    private int resIndex = 0;
    private int fpsIndex = 1;

    public int[] getResolution() {
        return resolution;
    }

    public void setResolution(int[] resolution) {
        if (resolution != null && resolution.length == 2) {
            this.resolution = Arrays.copyOf(resolution, 2);
        }
    }

    public boolean isFullscreen() {
        return fullscreen;
    }

    public void setFullscreen(boolean fullscreen) {
        this.fullscreen = fullscreen;
    }

    public int getVolume() {
        return volume;
    }

    public void setVolume(int volume) {
        this.volume = clamp(volume, 0, 100);
    }

    public int getBrightness() {
        return brightness;
    }

    public void setBrightness(int brightness) {
        this.brightness = clamp(brightness, 0, 100);
    }

    public int getFps() {
        return fps;
    }

    public void setFps(int fps) {
        this.fps = fps;
    }

    public int getResIndex() {
        return resIndex;
    }

    public void setResIndex(int resIndex) {
        if (resIndex >= 0 && resIndex < RESOLUTIONS.length) {
            this.resIndex = resIndex;
            setResolution(RESOLUTIONS[resIndex]);
        }
    }

    public int getFpsIndex() {
        return fpsIndex;
    }

    public void setFpsIndex(int fpsIndex) {
        if (fpsIndex >= 0 && fpsIndex < FPS_OPTIONS.length) {
            this.fpsIndex = fpsIndex;
            setFps(FPS_OPTIONS[fpsIndex]);
        }
    }

    private static int clamp(int v, int min, int max) {
        return Math.max(min, Math.min(max, v));
    }
}
