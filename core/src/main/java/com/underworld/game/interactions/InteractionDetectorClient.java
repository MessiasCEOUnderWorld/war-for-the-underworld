package com.underworld.game.interactions;

import com.badlogic.gdx.math.Vector2;
import com.underworld.game.entities.Entities;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * InteractionDetectorClient v2.0
 *
 * ⚠ Apenas para UX/HUD:
 * - Detecta a entidade mais próxima do jogador visualmente
 * - Não executa nenhuma ação real
 * - Não deve ser confiável para lógica de gameplay
 *
 * Toda validação de interação (alcance, permissões, cooldowns) será feita no servidor.
 */
public class InteractionDetectorClient {

    private final List<InteractionTargetClient> entidades = new ArrayList<>();
    private InteractionTargetClient alvoAtual;

    // --------------------------------------------------------
    // REGISTRO DE ENTIDADES (apenas visual)
    // --------------------------------------------------------

    public void registrar(InteractionTargetClient target) {
        if (target != null && !entidades.contains(target)) {
            entidades.add(target);
        }
    }

    public void limpar() {
        entidades.clear();
        alvoAtual = null;
    }

    // --------------------------------------------------------
    // DETECÇÃO PARA HUD
    // --------------------------------------------------------
    
    /**
     * Retorna a entidade mais próxima visualmente
     */
    public InteractionTargetClient detectarAlvo(Entities jogador) {
        if (jogador == null) return null;

        Vector2 posJogador = jogador.getCenter();
        InteractionTargetClient maisProximo = null;
        float menorDist = Float.MAX_VALUE;

        for (InteractionTargetClient e : entidades) {
            if (!e.isInteractable()) continue; // apenas para visual

            float dist = posJogador.dst(e.getWorldPosition());
            if (dist < menorDist) {
                menorDist = dist;
                maisProximo = e;
            }
        }

        alvoAtual = maisProximo;
        return maisProximo;
    }

    // --------------------------------------------------------
    // GETTERS IMUTAVEIS
    // --------------------------------------------------------

    public InteractionTargetClient getAlvoAtual() {
        return alvoAtual;
    }

    public List<InteractionTargetClient> getEntidades() {
        return Collections.unmodifiableList(entidades);
    }
}
