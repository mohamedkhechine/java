package models.chatbot;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

// Le rapport des signalements, écrit par l'IA pour l'administrateur.
// Java lance makerapport.py, qui lit signalements.json, puis récupère le texte affiché.
public class Rapport {

    // Prend quelques secondes : à appeler dans un fil à part, pour ne pas bloquer l'écran.
    public String generer() {
        try {
            Process python = new ProcessBuilder("python", "makerapport.py")
                    .directory(new File("ragmodel"))                     // lancé depuis le dossier ragmodel
                    .redirectError(ProcessBuilder.Redirect.DISCARD)      // on ignore les messages d'erreur
                    .start();
            String texte = new String(python.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
            if (!texte.isBlank()) return texte;                          // le rapport est arrivé
        } catch (IOException e) {
            System.err.println("Rapport impossible : " + e.getMessage()); // Python n'est pas installé
        }
        return "Le rapport n'a pas pu être créé. Vérifiez internet, Python et la clé dans ragmodel/.env.";
    }

    // Pour tester sans l'interface. À supprimer ensuite.
    public static void main(String[] args) {
        System.out.println(new Rapport().generer());
    }
}