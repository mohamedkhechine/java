package com.ecotri;

/**
 * Plain entry point that does not extend Application.
 * Lets VS Code (and a packaged jar) start JavaFX from the classpath
 * without "JavaFX runtime components are missing".
 */
public class Launcher {
    public static void main(String[] args) {
        Main.main(args);
    }
}
