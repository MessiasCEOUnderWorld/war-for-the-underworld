package com.underworld;

public class MesaLauncher {
    public static void main(String[] args) {
        try {
            // Caminho absoluto para o opengl32.dll do Mesa3D
            System.load("C:/Mesa3D/x64/opengl32.dll");

            // Chama o launcher original
            DesktopLauncher.main(args);
        } catch (UnsatisfiedLinkError e) {
            System.err.println("Erro ao carregar Mesa3D: " + e.getMessage());
        }
    }
}
