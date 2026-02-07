package com.underworld.game.tutorial;

import com.underworld.data.PlayerEntity;
import java.util.Arrays;
import java.util.List;
import java.util.Scanner;

/**
 * Gerencia o tutorial inicial do jogo.
 * Equivalente ao run_tutorial.py.
 */
public class TutorialManager {

    private static final List<String> RACES = Arrays.asList(
            "Orc Abissal", "Elfo da Luz", "Humano", "Goblin da Profundeza"
    );

    private static final List<String> CLASSES = Arrays.asList(
            "Mago", "Arqueiro", "Guerreiro"
    );

    private static final List<String> FACTIONS = Arrays.asList(
            "Aliança da Aurora", "Legião Abissal"
    );

    /**
     * Executa o tutorial em modo console.
     * Atualiza o PlayerEntity com as escolhas feitas.
     */
    public static void runTutorial(PlayerEntity player) {
        Scanner scanner = new Scanner(System.in);

        System.out.println("🌌 Bem-vindo ao Submundo Arcano!");

        // Nome
        System.out.print("Digite o nome do seu personagem: ");
        player.setName(scanner.nextLine().trim());

        // Raça
        System.out.println("Raças disponíveis:");
        for (int i = 0; i < RACES.size(); i++) {
            System.out.println((i + 1) + ". " + RACES.get(i));
        }
        System.out.print("Escolha sua raça: ");
        int raceChoice = scanner.nextInt();
        player.setRace(RACES.get(Math.max(0, raceChoice - 1)));

        // Classe
        System.out.println("Classes disponíveis:");
        for (int i = 0; i < CLASSES.size(); i++) {
            System.out.println((i + 1) + ". " + CLASSES.get(i));
        }
        System.out.print("Escolha sua classe: ");
        int classChoice = scanner.nextInt();
        player.setCharClass(CLASSES.get(Math.max(0, classChoice - 1)));

        // Facção
        System.out.println("Facções disponíveis:");
        for (int i = 0; i < FACTIONS.size(); i++) {
            System.out.println((i + 1) + ". " + FACTIONS.get(i));
        }
        System.out.print("Escolha sua facção: ");
        int factionChoice = scanner.nextInt();
        player.setFaction(FACTIONS.get(Math.max(0, factionChoice - 1)));

        // Resumo
        System.out.println("\n✅ Personagem criado: " +
                player.getName() + ", " +
                player.getRace() + " " +
                player.getCharClass() + " da " +
                player.getFaction());
        System.out.println("Você será enviado ao Templo da cidade inicial...");
    }
}
