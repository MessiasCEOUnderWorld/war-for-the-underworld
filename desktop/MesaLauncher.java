package com.underworld;

public class MesaLauncher {
    public static void main(String[] args) {
        try {
            // Caminho absoluto para o opengl32.dll do Mesa3D
            System.load("C:/UnderWorld Alpha/desktop/build/libs/opengl32.dll");

            // Agora chama o launcher padrão do LibGDX
            DesktopLauncher.main(args);
        } catch (UnsatisfiedLinkError e) {
            System.err.println("Erro ao carregar Mesa3D: " + e.getMessage());
        }
    }
}
