package com.underworld.game.hud;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.underworld.game.entities.jogador.Jogador;

public class HudFixaRenderer {

    private final BitmapFont font;

    private Texture portraitTexture;
    private Texture hpFrame, mpFrame, expFrame;
    private Texture hpBar, mpBar, expBar;

    private static final float PORTRAIT_SIZE = 90f;
    private static final float FRAME_WIDTH = 200f;
    private static final float FRAME_HEIGHT = 35f;
    private static final float BAR_WIDTH = 180f;
    private static final float BAR_HEIGHT = 25f;

    private static final float PADDING = 15f;
    private static final float BAR_SPACING = 6f;

    public HudFixaRenderer() {
        this.font = new BitmapFont();
        font.setColor(1f, 1f, 1f, 1f);
        font.getData().setScale(1.2f);

        hpFrame = new Texture(Gdx.files.internal("ui/hud/molduras/hp_frame.png"));
        mpFrame = new Texture(Gdx.files.internal("ui/hud/molduras/mp_frame.png"));
        expFrame = new Texture(Gdx.files.internal("ui/hud/molduras/exp_frame.png"));

        hpBar = new Texture(Gdx.files.internal("ui/hud/barras/hp_bar.png"));
        mpBar = new Texture(Gdx.files.internal("ui/hud/barras/mp_bar.png"));
        expBar = new Texture(Gdx.files.internal("ui/hud/barras/exp_bar.png"));
    }

    public void render(Batch batch, Jogador jogador) {
        if (jogador == null) return;

        float screenHeight = Gdx.graphics.getHeight();
        float hudX = PADDING;
        float hudY = screenHeight - (PORTRAIT_SIZE + PADDING);

        // Retrato
        float portraitX = hudX;
        float portraitY = hudY;
        if (portraitTexture == null && jogador.getClasse() != null) loadPortrait(jogador);
        if (portraitTexture != null)
            batch.draw(portraitTexture, portraitX, portraitY, PORTRAIT_SIZE, PORTRAIT_SIZE);

        // Barras
        float barsX = portraitX + PORTRAIT_SIZE + 15f;
        float barsStartY = portraitY + (PORTRAIT_SIZE - FRAME_HEIGHT);

        // HP
        float hpPercent = (float) jogador.getHp() / Math.max(1, jogador.getMaxHp());
        batch.draw(hpFrame, barsX, barsStartY, FRAME_WIDTH, FRAME_HEIGHT);
        batch.draw(hpBar, barsX + 10, barsStartY + 5, BAR_WIDTH * hpPercent, BAR_HEIGHT);
        drawCenteredText(batch, jogador.getHp() + "/" + jogador.getMaxHp(),
                barsX, barsStartY + 5, BAR_WIDTH, BAR_HEIGHT);

        // MP
        float mpPercent = (float) jogador.getMp() / Math.max(1, jogador.getMaxMp());
        float mpY = barsStartY - (FRAME_HEIGHT + BAR_SPACING);
        batch.draw(mpFrame, barsX, mpY, FRAME_WIDTH, FRAME_HEIGHT);
        batch.draw(mpBar, barsX + 10, mpY + 5, BAR_WIDTH * mpPercent, BAR_HEIGHT);
        drawCenteredText(batch, jogador.getMp() + "/" + jogador.getMaxMp(),
                barsX, mpY + 5, BAR_WIDTH, BAR_HEIGHT);

        // EXP
        float expPercent = (float) jogador.getExp() / Math.max(1, jogador.getMaxExp());
        float expY = mpY - (FRAME_HEIGHT + BAR_SPACING);
        batch.draw(expFrame, barsX, expY, FRAME_WIDTH, FRAME_HEIGHT);
        batch.draw(expBar, barsX + 10, expY + 5, BAR_WIDTH * expPercent, BAR_HEIGHT);
        drawCenteredText(batch,
                jogador.getExp() + "/" + jogador.getMaxExp() +
                        " (" + (int) (expPercent * 100) + "%)",
                barsX, expY + 5, BAR_WIDTH, BAR_HEIGHT);

        // Nome + nível
        String nome = jogador.getNomeReal() != null ? jogador.getNomeReal() : "Desconhecido";
        int nivel = Math.max(1, jogador.getNivel());
        String texto = "Lvl. " + nivel + " - " + nome;

        GlyphLayout layout = new GlyphLayout(font, texto);
        float textoX = barsX + (FRAME_WIDTH / 2f) - (layout.width / 2f);
        float textoY = barsStartY + FRAME_HEIGHT + 15;
        font.draw(batch, texto, textoX, textoY);
    }

    private void drawCenteredText(Batch batch, String text, float x, float y, float width, float height) {
        GlyphLayout layout = new GlyphLayout(font, text);
        float textX = x + (width - layout.width) / 2f;
        float textY = y + (height + layout.height) / 2f;
        font.draw(batch, text, textX, textY);
    }

    private void loadPortrait(Jogador jogador) {
        try {
            String portraitPath = "portrait/" +
                    jogador.getRaca().toLowerCase() + "_" +
                    jogador.getClasse().toLowerCase() + "_" +
                    jogador.getGenero().toLowerCase() + ".png";
            if (portraitTexture != null) portraitTexture.dispose();
            portraitTexture = new Texture(Gdx.files.internal(portraitPath));
        } catch (Exception e) {
            portraitTexture = null;
        }
    }

    public void dispose() {
        if (portraitTexture != null) portraitTexture.dispose();
        hpFrame.dispose();
        mpFrame.dispose();
        expFrame.dispose();
        hpBar.dispose();
        mpBar.dispose();
        expBar.dispose();
        font.dispose();
    }
}
