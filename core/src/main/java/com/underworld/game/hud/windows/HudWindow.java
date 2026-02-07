package com.underworld.game.hud.windows;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.math.Rectangle;

/**
 * HudWindow — versão aprimorada
 *
 * ➤ Bounds mais precisos
 * ➤ Sistema refinado de drag
 * ➤ Ciclo de vida (onOpen/onClose/onFocus/onBlur)
 * ➤ Lazy-load seguro e centralizado
 * ➤ Padronização de renderização
 * ➤ Preparado para futuros Child-Components
 */
public abstract class HudWindow {

    protected String title;
    protected float x, y;
    protected float width, height;

    protected boolean visible = false;
    protected boolean dragging = false;
    protected float dragOffsetX, dragOffsetY;

    // Layout
    protected static final float TITLE_BAR_HEIGHT = 32f;
    protected static final float TITLE_PADDING = 8f;
    protected static final float CLOSE_SIZE = 28f;

    // Texturas
    protected Texture windowBg;
    protected Texture windowBar;
    protected Texture windowClose;
    private Texture externalBg;

    // Flags de ownership
    private boolean ownsBg = false;
    private boolean ownsBar = false;
    private boolean ownsClose = false;

    // Cache
    private boolean loaded = false;
    protected BitmapFont font;

    // Bounds (cache real, não recria Rectangle toda vez)
    private final Rectangle bounds = new Rectangle();
    private final Rectangle titleBarBounds = new Rectangle();
    private final Rectangle closeBounds = new Rectangle();

    // Ciclo de vida
    private boolean hasOpenedAtLeastOnce = false;

    public HudWindow(String title, float x, float y, float width, float height, Texture bg) {
        this.title = title;
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.externalBg = bg;

        this.font = new BitmapFont();
        this.font.setColor(Color.WHITE);

        updateBounds();
    }

    // ---------------------------------------------------------
    // LAZY LOAD
    // ---------------------------------------------------------

    private void loadTextures() {
        if (loaded) return;

        // Fundo
        if (externalBg != null) {
            this.windowBg = externalBg;
            applyClamp(windowBg);
        } else {
            this.windowBg = loadOrFallback("hud/window_bg.png", (byte) 200, (byte) 200, (byte) 200);
            ownsBg = true;
        }

        // Barra
        this.windowBar = loadOrFallback("hud/window_bar.png", (byte) 160, (byte) 160, (byte) 160);
        ownsBar = true;

        // Botão X
        this.windowClose = loadOrFallback("hud/window_close.png", (byte) 180, (byte) 60, (byte) 60);
        ownsClose = true;

        loaded = true;
    }

    private Texture loadOrFallback(String path, byte r, byte g, byte b) {
        try {
            Texture t = new Texture(path);
            applyClamp(t);
            return t;
        } catch (Throwable err) {
            Texture fallback = createPlaceholder(64, 64, r, g, b);
            applyClamp(fallback);
            Gdx.app.error("HudWindow", "[WARN] Fallback carregado em vez de: " + path);
            return fallback;
        }
    }

    private void applyClamp(Texture t) {
        t.setWrap(Texture.TextureWrap.ClampToEdge, Texture.TextureWrap.ClampToEdge);
    }

    // ---------------------------------------------------------
    // VISIBILIDADE E CICLO DE VIDA
    // ---------------------------------------------------------

    public void show() {
        if (!loaded) loadTextures();
        visible = true;

        if (!hasOpenedAtLeastOnce) {
            hasOpenedAtLeastOnce = true;
            onOpen();
        }

        onFocus();
    }

    public void hide() {
        visible = false;
        onClose();
        onBlur();
    }

    public void toggle() {
        if (!visible) show();
        else hide();
    }

    public boolean isVisible() { return visible; }

    // Hooks (sobrescrevíveis)
    protected void onOpen() {}
    protected void onClose() {}
    protected void onFocus() {}
    protected void onBlur() {}

    // ---------------------------------------------------------
    // POSICIONAMENTO E BOUNDS
    // ---------------------------------------------------------

    public void setPosition(float nx, float ny) {
        this.x = nx;
        this.y = ny;
        updateBounds();
    }

    public Rectangle getBounds() { return bounds; }
    public Rectangle getTitleBarBounds() { return titleBarBounds; }
    public Rectangle getCloseBounds() { return closeBounds; }

    private void updateBounds() {
        bounds.set(x, y, width, height);
        titleBarBounds.set(x, y + height - TITLE_BAR_HEIGHT, width, TITLE_BAR_HEIGHT);

        closeBounds.set(
                x + width - CLOSE_SIZE - 8f,
                y + height - TITLE_BAR_HEIGHT + (TITLE_BAR_HEIGHT - CLOSE_SIZE) / 2f,
                CLOSE_SIZE,
                CLOSE_SIZE
        );
    }

    // ---------------------------------------------------------
    // DRAG
    // ---------------------------------------------------------

    public void startDragging(float mouseX, float mouseY) {
        dragging = true;
        dragOffsetX = mouseX - x;
        dragOffsetY = mouseY - y;
    }

    public void dragTo(float mouseX, float mouseY) {
        if (!dragging) return;

        x = mouseX - dragOffsetX;
        y = mouseY - dragOffsetY;
        updateBounds();
    }

    public void stopDragging() {
        dragging = false;
    }

    // ---------------------------------------------------------
    // RENDER
    // ---------------------------------------------------------

    public void render(Batch batch) {
        if (!visible) return;
        if (!loaded) loadTextures();

        // Fundo
        drawTex(batch, windowBg, x, y, width, height);

        // Barra
        drawTex(batch, windowBar, x, y + height - TITLE_BAR_HEIGHT, width, TITLE_BAR_HEIGHT);

        // Título
        font.draw(batch, title, x + TITLE_PADDING, y + height - (TITLE_PADDING));

        // Botão X
        drawTex(batch, windowClose,
                closeBounds.x,
                closeBounds.y,
                closeBounds.width,
                closeBounds.height);

        // Conteúdo interno
        renderContent(batch);
    }

    protected abstract void renderContent(Batch batch);

    private void drawTex(Batch batch, Texture tex, float dx, float dy, float dw, float dh) {
        batch.draw(tex, dx, dy, dw, dh);
    }

    // ---------------------------------------------------------
    // CLIQUES
    // ---------------------------------------------------------

    public boolean handleClick(float mx, float my) {
        updateBounds();
        if (!visible) return false;

        if (closeBounds.contains(mx, my)) {
            hide();
            return true;
        }

        return bounds.contains(mx, my);
    }

    // ---------------------------------------------------------
    // UTILS
    // ---------------------------------------------------------

    private Texture createPlaceholder(int w, int h, byte r, byte g, byte b) {
        Pixmap pm = new Pixmap(w, h, Pixmap.Format.RGBA8888);
        pm.setColor((r & 0xFF) / 255f, (g & 0xFF) / 255f, (b & 0xFF) / 255f, 1f);
        pm.fill();

        Texture t = new Texture(pm);
        pm.dispose();
        return t;
    }

    public void dispose() {
        if (font != null) font.dispose();
        if (ownsBg && windowBg != null) windowBg.dispose();
        if (ownsBar && windowBar != null) windowBar.dispose();
        if (ownsClose && windowClose != null) windowClose.dispose();
    }
}
