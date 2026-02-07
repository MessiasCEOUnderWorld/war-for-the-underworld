package com.underworld.services;

import com.underworld.game.entities.jogador.Jogador;

import java.lang.reflect.Method;

public class PositionAutoSaveService {

    private final Object serverAPI;
    private final int personagemId;
    private final Jogador jogador;

    private float timer = 0f;
    private static final float SAVE_INTERVAL = 10f; // segundos

    public PositionAutoSaveService(Object serverAPI, int personagemId, Jogador jogador) {
        this.serverAPI = serverAPI;
        this.personagemId = personagemId;
        this.jogador = jogador;
    }

    public void update(float delta) {
        timer += delta;
        if (timer >= SAVE_INTERVAL) {
            salvar();
            timer = 0f;
        }
    }

    public void salvar() {
        try {
            Method m = serverAPI.getClass()
                    .getMethod("salvarPosicao", int.class, float.class, float.class);
            m.invoke(serverAPI, personagemId, jogador.getX(), jogador.getY());
        } catch (Throwable ignored) {
        }
    }

    public void flush() {
        salvar(); // usado no dispose/logout
    }
}
