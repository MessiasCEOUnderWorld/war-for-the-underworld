package com.underworld.game;

import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.math.Vector3;

/**
 * Implementação de câmera 2D com zoom e limites de mapa.
 * Equivalente ao camera.py em Pygame.
 */
public class Camera2D {

    private OrthographicCamera camera;
    private float zoom = 1.0f;
    private final float minZoom = 0.5f;
    private final float maxZoom = 2.0f;

    private int mapWidth;
    private int mapHeight;

    public Camera2D(float viewportWidth, float viewportHeight, int mapWidth, int mapHeight) {
        this.camera = new OrthographicCamera(viewportWidth, viewportHeight);
        this.mapWidth = mapWidth;
        this.mapHeight = mapHeight;
        this.camera.zoom = zoom;
        this.camera.update();
    }

    public OrthographicCamera getCamera() {
        return camera;
    }

    public void setMapSize(int width, int height) {
        this.mapWidth = width;
        this.mapHeight = height;
    }

    public void setViewportSize(float width, float height) {
        this.camera.viewportWidth = width;
        this.camera.viewportHeight = height;
        this.camera.update();
    }

    public void centerOn(Vector2 target) {
        camera.position.set(target.x, target.y, 0);
        clampToMap();
        camera.update();
    }

    private void clampToMap() {
        float halfW = camera.viewportWidth * zoom / 2f;
        float halfH = camera.viewportHeight * zoom / 2f;

        float minX = halfW;
        float maxX = mapWidth - halfW;
        float minY = halfH;
        float maxY = mapHeight - halfH;

        camera.position.x = Math.max(minX, Math.min(camera.position.x, maxX));
        camera.position.y = Math.max(minY, Math.min(camera.position.y, maxY));
    }

    public void applyZoom(float factor) {
        zoom *= factor;
        zoom = Math.max(minZoom, Math.min(maxZoom, zoom));
        camera.zoom = zoom;
        clampToMap();
        camera.update();
    }

    public Vector2 worldToScreen(Vector2 worldCoords) {
        Vector3 tmp = new Vector3(worldCoords.x, worldCoords.y, 0);
        camera.project(tmp);
        return new Vector2(tmp.x, tmp.y);
    }

    public Vector2 screenToWorld(Vector2 screenCoords) {
        Vector3 tmp = new Vector3(screenCoords.x, screenCoords.y, 0);
        camera.unproject(tmp);
        return new Vector2(tmp.x, tmp.y);
    }

    public Rectangle getViewBounds() {
        float w = camera.viewportWidth * zoom;
        float h = camera.viewportHeight * zoom;
        return new Rectangle(camera.position.x - w / 2, camera.position.y - h / 2, w, h);
    }
}
