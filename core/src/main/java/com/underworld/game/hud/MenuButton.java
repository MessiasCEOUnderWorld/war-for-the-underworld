package com.underworld.game.hud;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.math.Vector2;

/**
 * MenuButton v2.1
 *
 * Recursos:
 * - Hover nativo (hoverAlpha)
 * - Totalmente compatível com TooltipManager v2.0
 * - Padrão para usar animações suaves
 * - Suporte a fade-in/out no botão
 * - Suporte a escala para animações de aparecimento
 * - Mantém API simples
 */
public class MenuButton {
    private Texture icon;
    private final Vector2 position = new Vector2();
    private float size = 48f;
    private Runnable action;
    private TooltipWindow tooltip;
    private boolean hovered = false;
    private float hoverAlpha = 0f;
    private float fadeSpeed = 6f;
    private float scale = 1f;
    private float targetScale = 1f;

    public MenuButton(Texture icon, Runnable action, TooltipWindow tooltip) {
        this.icon = icon;
        this.action = action;
        this.tooltip = tooltip;
    }

    public MenuButton(Texture icon, Runnable action) {
        this(icon, action, null);
    }

    // ----------------------------
    // Configurações
    // ----------------------------
    public void setSize(float size) {
        this.size = size;
    }

    public void setPosition(float x, float y) {
        this.position.set(x, y);
    }

    public float getX() {
        return position.x;
    }

    public float getY() {
        return position.y;
    }

    public float getSize() {
        return size;
    }

    public TooltipWindow getTooltip() {
        return tooltip;
    }

    public void setTooltip(TooltipWindow tooltip) {
        this.tooltip = tooltip;
    }

    public void setScale(float scale) {
        this.scale = scale;
        this.targetScale = scale;
    }

    public void show() {
        this.targetScale = 1f;
    }

    public void hide() {
        this.targetScale = 0f;
    }

    // ----------------------------
    // Hover / Estado
    // ----------------------------
    public void setHovered(boolean value) {
        this.hovered = value;
    }

    public void update(float delta) {
        // Animação suave: hoverAlpha → 1 ao passar o mouse, → 0 ao sair
        float hoverTarget = hovered ? 1f : 0f;
        hoverAlpha += (hoverTarget - hoverAlpha) * delta * fadeSpeed;

        // Animação suave: escala → targetScale
        scale += (targetScale - scale) * delta * fadeSpeed * 2f;

        // Clamp
        if (hoverAlpha < 0f) hoverAlpha = 0f;
        if (hoverAlpha > 1f) hoverAlpha = 1f;
        if (scale < 0f) scale = 0f;
        if (scale > 1f) scale = 1f;
    }

    // ----------------------------
    // Render
    // ----------------------------
    public void render(Batch batch) {
        if (scale <= 0.01f) return; // Não renderiza se invisível

        // Aplica alpha e escala do hover
        float baseAlpha = 1f;
        float finalAlpha = baseAlpha + hoverAlpha * 0.2f;
        batch.setColor(1f, 1f, 1f, finalAlpha);

        float drawSize = size * scale;
        float offsetX = (size - drawSize) / 2f;
        float offsetY = (size - drawSize) / 2f;

        batch.draw(icon, position.x + offsetX, position.y + offsetY, drawSize, drawSize);
        batch.setColor(1f, 1f, 1f, 1f); // Reset
    }

    // ----------------------------
    // Interações
    // ----------------------------
    public boolean contains(float px, float py) {
        return (px >= position.x && px <= position.x + size &&
                py >= position.y && py <= position.y + size);
    }

    public void trigger() {
        if (action != null) action.run();
    }
}
