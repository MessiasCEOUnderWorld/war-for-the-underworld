package com.underworld.game.hud;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.underworld.game.entities.jogador.Jogador;

public class MiniHudRenderer {

    private final BitmapFont font;
    private final GlyphLayout layout;

    private final Texture hpBar;
    private final Texture mpBar;

    private final float barWidth;
    private final float barHeight;
    private final float spacing = 4f;
    private final float yOffset = 12f;

    public MiniHudRenderer() {
        font = new BitmapFont();
        font.setColor(Color.WHITE);
        layout = new GlyphLayout();

        hpBar = new Texture(Gdx.files.internal("ui/hud/barras/hp_char_bar.png"));
        mpBar = new Texture(Gdx.files.internal("ui/hud/barras/mp_char_bar.png"));

        barWidth = hpBar.getWidth();
        barHeight = hpBar.getHeight();
    }

    public void render(Batch batch, Jogador jogador, OrthographicCamera worldCam) {
        if (batch == null || jogador == null || worldCam == null) return;

        float worldX = jogador.getX() + jogador.getWidth() / 2f;
        float worldY = jogador.getY() + jogador.getHeight();

        Vector3 worldPos = new Vector3(worldX, worldY, 0f);
        worldCam.project(worldPos);

        float screenX = worldPos.x;
        float screenY = worldPos.y;

        float centerX = screenX - (barWidth / 2f);
        float barsY = screenY + yOffset;

        float hpPerc = Math.max(0f, Math.min(1f, (float) jogador.getHp() / Math.max(1, jogador.getMaxHp())));
        float mpPerc = Math.max(0f, Math.min(1f, (float) jogador.getMp() / Math.max(1, jogador.getMaxMp())));

        float drawHpW = barWidth * hpPerc;
        float drawMpW = barWidth * mpPerc;

        batch.setColor(1f, 1f, 1f, 1f);

        batch.draw(hpBar, centerX, barsY, drawHpW, barHeight);
        batch.draw(mpBar, centerX, barsY - (barHeight + spacing), drawMpW, barHeight);

        batch.setColor(Color.WHITE);

        String nome = jogador.getNomeReal() != null ? jogador.getNomeReal() :
                      jogador.getNome() != null ? jogador.getNome() : "???";

        layout.setText(font, nome);
        float nomeX = screenX - (layout.width / 2f);
        float nomeY = barsY + barHeight + 14f;

        font.setColor(Color.BLACK);
        font.draw(batch, nome, nomeX + 1f, nomeY - 1f);
        font.setColor(Color.WHITE);
        font.draw(batch, nome, nomeX, nomeY);
    }

    public void dispose() {
        try { hpBar.dispose(); } catch (Throwable ignored) {}
        try { mpBar.dispose(); } catch (Throwable ignored) {}
        try { font.dispose(); } catch (Throwable ignored) {}
    }
}
