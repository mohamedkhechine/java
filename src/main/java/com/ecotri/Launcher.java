package com.ecotri;

// Point d'entrée qui n'hérite pas d'Application : évite l'erreur
// "JavaFX runtime components are missing" depuis VS Code ou un jar.
public class Launcher {
    public static void main(String[] args) {
        Main.main(args);
    }
}
