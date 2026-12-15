package models.chatbot; // la classe appartient au sous-package « models.chatbot »

import com.google.gson.*;       // Gson : lit et écrit le format JSON

import java.io.File;            // un fichier ou un dossier de l'ordinateur
import java.io.IOException;     // l'erreur lancée quand une lecture, une écriture ou une connexion échoue
import java.net.HttpURLConnection; // une connexion vers une adresse web
import java.net.URI;            // une adresse web
import java.nio.charset.StandardCharsets; // les façons d'écrire les lettres en octets (ici UTF-8, qui connaît les accents)

// L'assistant de Toong, côté Java.
// La recherche des poubelles et la rédaction des réponses sont en Python, dans le dossier ragmodel.
// Cette classe démarre le programme Python, puis lui envoie chaque question et récupère la réponse.
public class Assistant {
    private static final String ADRESSE = "http://127.0.0.1:5005/chat"; // l'adresse du programme Python ; 127.0.0.1 = cet ordinateur
    private static final int MAX_HISTORIQUE = 10;                       // on garde les 10 derniers messages de la conversation

    private JsonArray historique = new JsonArray(); // la conversation, pour que l'assistant se souvienne de ce qui a été dit
    private Process serveur;                        // le programme Python en marche (null = pas démarré)

    // Démarre le programme Python, sans attendre la fin de son chargement.
    public void demarrer() {
        try {
            serveur = new ProcessBuilder("python", "server.py")            // la commande : python server.py
                    .directory(new File("ragmodel"))                      // lancée depuis le dossier ragmodel
                    .redirectErrorStream(true)                            // ses erreurs et ses messages sont réunis...
                    .redirectOutput(ProcessBuilder.Redirect.DISCARD)      // ...et ignorés
                    .start();
        } catch (IOException e) { // Python n'est pas installé : l'application continue, sans l'assistant
            System.err.println("Impossible de lancer l'assistant Python : " + e.getMessage());
        }
    }

    // Arrête le programme Python.
    public void arreter() {
        if (serveur == null) return;                        // il n'a jamais démarré : rien à arrêter
        serveur.descendants().forEach(p -> p.destroy());    // sous Windows, « python » peut lancer un second programme : on l'arrête aussi
        serveur.destroy();
    }

    // Envoie une question et renvoie la réponse. La réponse peut prendre plusieurs secondes :
    // cette méthode est donc appelée dans un fil à part, pour ne pas bloquer l'écran.
    public String repondre(String question) {
        JsonObject demande = new JsonObject();              // ce qu'on envoie : { "question": "...", "historique": [...] }
        demande.addProperty("question", question);
        demande.add("historique", historique);

        String reponse;
        try {
            HttpURLConnection connexion = (HttpURLConnection) URI.create(ADRESSE).toURL().openConnection();
            connexion.setRequestMethod("POST");             // POST : on envoie des données
            connexion.setRequestProperty("Content-Type", "application/json; charset=utf-8"); // ces données sont du JSON
            connexion.setReadTimeout(90000);                // on attend la réponse 90 secondes au maximum
            connexion.setDoOutput(true);                    // autorise l'envoi de données
            connexion.getOutputStream().write(demande.toString().getBytes(StandardCharsets.UTF_8)); // envoie la demande

            String texte = new String(connexion.getInputStream().readAllBytes(), StandardCharsets.UTF_8); // lit la réponse : { "reponse": "..." }
            reponse = JsonParser.parseString(texte).getAsJsonObject().get("reponse").getAsString();       // garde seulement son texte
        } catch (IOException e) { // le programme Python ne tourne pas, ou n'a pas répondu à temps
            return "L'assistant ne répond pas. Vérifiez que Python est installé "
                    + "(pip install -r ragmodel/requirements.txt), puis relancez l'application.";
        }

        retenir("user", question);       // « user » : un message du citoyen
        retenir("assistant", reponse);   // « assistant » : un message de l'assistant
        return reponse;
    }

    // Ajoute un message à la conversation.
    private void retenir(String auteur, String texte) {
        JsonObject message = new JsonObject();
        message.addProperty("role", auteur);
        message.addProperty("content", texte);
        historique.add(message);
        if (historique.size() > MAX_HISTORIQUE) {
            historique.remove(0);        // trop de messages : on oublie le plus ancien
        }
    }
}
