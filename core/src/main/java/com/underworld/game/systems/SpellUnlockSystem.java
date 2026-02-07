package com.underworld.game.systems;

import com.underworld.game.magic.SpellUtilsClient;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Sistema de desbloqueio e gerenciamento de magias.
 * Equivalente ao desbloqueio_magias.py.
 */
public class SpellUnlockSystem {

    /**
     * Retorna todas as magias desbloqueadas para a classe até o nível atual.
     *
     * @param classe      Nome da classe (Mago, Arqueiro, Guerreiro)
     * @param nivelAtual  Nível atual do personagem
     * @return Lista de magias desbloqueadas
     */
    public static List<Map<String, Object>> desbloquearMagias(String classe, int nivelAtual) {
        if (classe == null || nivelAtual < 0) {
            return new ArrayList<>();
        }
        return SpellUtilsClient.getMagias(classe, nivelAtual, null, null);
    }

    /**
     * Retorna magias desbloqueadas que podem ser usadas com a mana atual do jogador.
     *
     * @param classe      Nome da classe
     * @param nivelAtual  Nível atual do personagem
     * @param manaAtual   Quantidade de mana disponível
     * @return Lista de magias utilizáveis
     */
    public static List<Map<String, Object>> magiasDisponiveisParaUso(String classe, int nivelAtual, int manaAtual) {
        if (manaAtual <= 0) {
            return new ArrayList<>();
        }
        List<Map<String, Object>> desbloqueadas = desbloquearMagias(classe, nivelAtual);
        return desbloqueadas.stream()
                .filter(m -> (int) m.get("custo_mana") <= manaAtual)
                .toList();
    }

    /**
     * Retorna magias que foram desbloqueadas ao subir do nível anterior para o nível novo.
     *
     * @param classe         Nome da classe
     * @param nivelAnterior  Nível anterior
     * @param nivelNovo      Nível novo
     * @return Lista de magias recém-desbloqueadas
     */
    public static List<Map<String, Object>> magiasNovasAoSubirNivel(String classe, int nivelAnterior, int nivelNovo) {
        if (nivelNovo <= nivelAnterior || nivelAnterior < 0) {
            return new ArrayList<>();
        }
        List<Map<String, Object>> todas = SpellUtilsClient.getMagias(classe, null, null, null);
        return todas.stream()
                .filter(m -> {
                    int nivelMagia = (int) m.get("nivel");
                    return nivelMagia > nivelAnterior && nivelMagia <= nivelNovo;
                })
                .toList();
    }
}
