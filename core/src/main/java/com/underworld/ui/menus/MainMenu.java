package com.underworld.game.ui.menus;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.math.Rectangle;
import com.underworld.game.ui.core.GameMenu;

public class MainMenu implements GameMenu {

    private boolean visible = false;

    private final Texture background;
    private final BitmapFont font;
    private final BitmapFont titleFont;

    private final String[] options = {
            "Personagem",
            "Inventário",
            "Opções",
            "Logout",
            "Sair do Jogo"
    };

    private Rectangle[] hitboxes;

    private MainMenuListener listener;

    private int selected = 0;
    private float alpha = 0f;
    private final float ANIM_SPEED = 3.2f;

    // Layout calculado em runtime
    private float boxX, boxY, boxW, boxH;

    public MainMenu() {
        background = new Texture(Gdx.files.internal("ui/main_menu_bg.png"));

        font = new BitmapFont();
        font.getData().setScale(1.25f);

        titleFont = new BitmapFont();
        titleFont.getData().setScale(1.8f);
        titleFont.setColor(new Color(0.92f, 0.78f, 0.56f, 1f));

        hitboxes = new Rectangle[options.length];
        for (int i = 0; i < hitboxes.length; i++) hitboxes[i] = new Rectangle();
    }

    @Override
    public void render(Batch batch, OrthographicCamera camera) {
        if (!visible && alpha <= 0f) return;

        float w = Gdx.graphics.getWidth();
        float h = Gdx.graphics.getHeight();

        // Fade-in do background escurecido
        batch.setColor(0f, 0f, 0f, 0.55f * alpha);
        batch.draw(getWhitePixel(), 0, 0, w, h);
        batch.setColor(Color.WHITE);

        // Painel central responsivo
        boxW = Math.min(760, w * 0.75f);
        boxH = Math.min(560, h * 0.68f);
        boxX = (w - boxW) / 2f;
        boxY = (h - boxH) / 2f;

        // Desenhar background principal
        batch.setColor(1f, 1f, 1f, alpha);
        batch.draw(background, boxX, boxY, boxW, boxH);

        // Título
        GlyphLayout title = new GlyphLayout(titleFont, "UNDERWORLD ONLINE");
        float titleX = boxX + (boxW - title.width) / 2f;
        float titleY = boxY + boxH - 40;
        titleFont.draw(batch, title, titleX, titleY);

        // Opções
        float startY = titleY - 80;
        float gap = 64f;

        font.getData().setScale(1.35f);

        for (int i = 0; i < options.length; i++) {
            boolean sel = (i == selected);

            font.setColor(sel ? new Color(0.6f, 0.85f, 1f, alpha)
                              : new Color(0.88f, 0.88f, 0.88f, alpha));

            GlyphLayout g = new GlyphLayout(font, (sel ? "> " : "") + options[i]);

            float optX = boxX + 100;
            float optY = startY - (i * gap);

            font.draw(batch, g, optX, optY);

            // hitbox
            hitboxes[i].set(optX - 10, optY - g.height,
                    g.width + 20, g.height + 10);
        }

        batch.setColor(Color.WHITE);
    }

    @Override
    public void update(float delta) {
        if (!visible) {
            // Fade-out (se quiser suportar futuramente)
            if (alpha > 0f) {
                alpha -= ANIM_SPEED * delta;
                if (alpha < 0f) alpha = 0f;
            }
            return;
        }

        // Fade-in
        if (alpha < 1f) {
            alpha += ANIM_SPEED * delta;
            if (alpha > 1f) alpha = 1f;
        }

        // Teclado
        if (Gdx.input.isKeyJustPressed(Input.Keys.UP)) {
            selected = (selected - 1 + options.length) % options.length;
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.DOWN)) {
            selected = (selected + 1) % options.length;
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.ENTER)) {
            triggerSelection();
        }

        // Mouse
        float mx = Gdx.input.getX();
        float my = Gdx.graphics.getHeight() - Gdx.input.getY();

        for (int i = 0; i < hitboxes.length; i++) {
            if (hitboxes[i].contains(mx, my)) {
                selected = i;
                if (Gdx.input.isTouched()) {
                    triggerSelection();
                }
            }
        }
    }

    private void triggerSelection() {
        if (listener == null) return;

        switch (selected) {
            case 0: listener.onCharacter(); break;
            case 1: listener.onInventory(); break;
            case 2: listener.onOptions(); break;
            case 3: listener.onLogout(); break;
            case 4: listener.onQuit(); break;
        }
    }

    @Override
    public void dispose() {
        background.dispose();
        font.dispose();
        titleFont.dispose();
    }

    @Override
    public boolean isVisible() {
        return visible;
    }

    @Override
    public void setVisible(boolean visible) {
        this.visible = visible;
        if (visible) alpha = 0;
    }

    public void setListener(MainMenuListener listener) {
        this.listener = listener;
    }

    // == Listener ==
    public interface MainMenuListener {
        void onCharacter();
        void onInventory();
        void onOptions();
        void onLogout();
        void onQuit();
    }

    // == util: white pixel ==
    private Texture whitePixel;
    private Texture getWhitePixel() {
        if (whitePixel == null) {
            com.badlogic.gdx.graphics.Pixmap pm =
                    new com.badlogic.gdx.graphics.Pixmap(1, 1, com.badlogic.gdx.graphics.Pixmap.Format.RGBA8888);
            pm.setColor(1, 1, 1, 1);
            pm.fill();
            whitePixel = new Texture(pm);
            pm.dispose();
        }
        return whitePixel;
    }
}
