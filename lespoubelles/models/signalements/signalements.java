package models.signalements;

import java.util.ArrayList;
import java.util.List;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import com.google.gson.*;

public class signalements {
    private final ArrayList<signalement> liste = new ArrayList<>();
    private static final Path FICHIER = Path.of("signalements.json");
    private final Gson gson = new GsonBuilder().setPrettyPrinting().create();

    public signalements() {
        charger();
    }

    /** a user writes a complaint: it gets the next id and is saved */
    public signalement ajouter(String idUser, String codePoubelle, String description) {
        int id = liste.isEmpty() ? 1 : liste.get(liste.size() - 1).getId() + 1;
        signalement s = new signalement(id, idUser, codePoubelle, description);
        liste.add(s);
        sauvegarder();
        return s;
    }

    /** what the admin reads: complaints not handled yet */
    public List<signalement> enAttente() {
        List<signalement> resultat = new ArrayList<>();
        for (signalement s : liste) {
            if (s.getStatut().equals("EN_ATTENTE")) resultat.add(s);
        }
        return resultat;
    }

    /** a user's own complaints, so they can see the admin's answer */
    public List<signalement> deUser(String idUser) {
        List<signalement> resultat = new ArrayList<>();
        for (signalement s : liste) {
            if (s.getIdUser().equals(idUser)) resultat.add(s);
        }
        return resultat;
    }

    public signalement trouverParId(int id) {
        for (signalement s : liste) {
            if (s.getId() == id) return s;
        }
        return null;
    }

    /** call after valider() / rejeter() to save */
    public void enregistrer() {
        sauvegarder();
    }

    public List<signalement> getListe() {
        return List.copyOf(liste);
    }

    // ---------------- JSON ----------------

    private void sauvegarder() {
        JsonArray tableau = new JsonArray();
        for (signalement s : liste) {
            JsonObject o = new JsonObject();
            o.addProperty("id", s.getId());
            o.addProperty("idUser", s.getIdUser());
            o.addProperty("codePoubelle", s.getCodePoubelle());
            o.addProperty("description", s.getDescription());
            o.addProperty("date", s.getDate().toString());
            o.addProperty("statut", s.getStatut());
            o.addProperty("reponse", s.getReponse());
            tableau.add(o);
        }
        try (Writer w = Files.newBufferedWriter(FICHIER)) {
            gson.toJson(tableau, w);
        } catch (IOException e) {
            throw new RuntimeException("Impossible d'écrire " + FICHIER, e);
        }
    }

    private void charger() {
        if (!Files.exists(FICHIER)) return;
        try (Reader r = Files.newBufferedReader(FICHIER)) {
            for (JsonElement e : JsonParser.parseReader(r).getAsJsonArray()) {
                JsonObject o = e.getAsJsonObject();
                liste.add(new signalement(
                        o.get("id").getAsInt(),
                        o.get("idUser").getAsString(),
                        texte(o, "codePoubelle"),
                        o.get("description").getAsString(),
                        LocalDateTime.parse(o.get("date").getAsString()),
                        o.get("statut").getAsString(),
                        texte(o, "reponse")));
            }
        } catch (IOException e) {
            throw new RuntimeException("Impossible de lire " + FICHIER, e);
        }
    }

    /** reads a field that can be empty (null) */
    private static String texte(JsonObject o, String cle) {
        JsonElement e = o.get(cle);
        return (e == null || e.isJsonNull()) ? null : e.getAsString();
    }
}