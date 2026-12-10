package com.ecotri.chatbot;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.File;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Java side of the chatbot. The RAG and the LLM call stay in Python (ragmodel/):
 * this class starts ragmodel/server.py and sends it each question with the history.
 */
public class Assistant {
    private static final String URL = "http://127.0.0.1:5005/chat";
    private static final int MAX_HISTORIQUE = 10;

    private final HttpClient http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(3)).build();
    private final Gson gson = new Gson();
    private final List<Map<String, String>> historique = new ArrayList<>();
    private Process serveur;

    /** Starts the Python server (python ragmodel/server.py) in the background. */
    public void demarrer() {
        try {
            serveur = new ProcessBuilder("python", "server.py")
                    .directory(new File("ragmodel"))
                    .redirectErrorStream(true)
                    .redirectOutput(ProcessBuilder.Redirect.DISCARD)
                    .start();
        } catch (IOException e) {
            System.err.println("Impossible de lancer le chatbot Python : " + e.getMessage());
        }
    }

    /** Stops the Python server when the app closes. */
    public void arreter() {
        if (serveur != null) serveur.destroy();
    }

    /** Slow (network + LLM): call it from a background thread, never the JavaFX thread. */
    public synchronized String repondre(String question) {
        JsonObject corps = new JsonObject();
        corps.addProperty("question", question);
        corps.add("historique", gson.toJsonTree(
                historique.subList(Math.max(0, historique.size() - MAX_HISTORIQUE), historique.size())));

        String reponse;
        try {
            HttpRequest requete = HttpRequest.newBuilder(URI.create(URL))
                    .timeout(Duration.ofSeconds(90))
                    .header("Content-Type", "application/json; charset=utf-8")
                    .POST(HttpRequest.BodyPublishers.ofString(gson.toJson(corps)))
                    .build();
            String json = http.send(requete, HttpResponse.BodyHandlers.ofString()).body();
            reponse = JsonParser.parseString(json).getAsJsonObject().get("reponse").getAsString();
        } catch (Exception e) {
            return "Le chatbot Python ne répond pas. Vérifiez que Python est installé "
                    + "(pip install -r ragmodel/requirements.txt) puis relancez l'application.";
        }
        historique.add(Map.of("role", "user", "content", question));
        historique.add(Map.of("role", "assistant", "content", reponse));
        return reponse;
    }
}
