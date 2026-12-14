package models.persons;

import java.util.ArrayList;
import java.util.List;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import com.google.gson.*;

public class users {
    private final ArrayList<user> liste = new ArrayList<>();
    private static final Path FICHIER = Path.of("users.json");
    private final Gson gson = new GsonBuilder().setPrettyPrinting().create();
    private boolean chargement = false;   // true while reading the file, so we don't save each line

    public users() {
        charger();
    }

    /** creates a user or an admin from its role, then adds it (factory) */
    public user creer(String role, String id, String nom, String prenom, String email,
                      String motDePasse, LocalDate dateInscription) {
        user u = switch (role) {
            case "USER"  -> new user(id, nom, prenom, email, motDePasse, dateInscription);
            case "ADMIN" -> new admin(id, nom, prenom, email, motDePasse, dateInscription);
            default -> throw new IllegalArgumentException("Rôle inconnu : " + role);
        };
        ajouter(u);
        return u;
    }

    /** new account signing up today */
    public user creer(String role, String id, String nom, String prenom, String email, String motDePasse) {
        return creer(role, id, nom, prenom, email, motDePasse, LocalDate.now());
    }

    /** adds a user; id and email must be unique (RG23) */
    public void ajouter(user u) {
        if (trouverParId(u.getId()) != null) {
            throw new IllegalArgumentException("L'identifiant " + u.getId() + " existe déjà.");
        }
        if (trouverParEmail(u.getEmail()) != null) {
            throw new IllegalArgumentException("L'email " + u.getEmail() + " est déjà utilisé.");
        }
        liste.add(u);
        if (!chargement) sauvegarder();
    }

    /** removes a user; the last admin can't be removed (RG27) */
    public boolean supprimer(String id) {
        user u = trouverParId(id);
        if (u == null) return false;
        if (u instanceof admin && nombreAdmins() == 1) {
            throw new IllegalStateException("Impossible de supprimer le dernier administrateur.");
        }
        liste.remove(u);
        sauvegarder();
        return true;
    }

    /** login: the user if email and password match, otherwise null */
    public user connexion(String email, String motDePasse) {
        user u = trouverParEmail(email);
        if (u != null && u.seConnecter(motDePasse)) return u;
        return null;
    }

    public user trouverParId(String id) {
        for (user u : liste) {
            if (u.getId().equals(id)) return u;
        }
        return null;
    }

    public user trouverParEmail(String email) {
        for (user u : liste) {
            if (u.getEmail().equalsIgnoreCase(email)) return u;
        }
        return null;
    }

    public int nombreAdmins() {
        int n = 0;
        for (user u : liste) {
            if (u instanceof admin) n++;
        }
        return n;
    }

    /** call after changing a user (e.g. setEmail) to save it */
    public void enregistrer() {
        sauvegarder();
    }

    public List<user> getListe() {
        return List.copyOf(liste);
    }

    public int taille() {
        return liste.size();
    }

    // ---------------- JSON ----------------

    private void sauvegarder() {
        JsonArray tableau = new JsonArray();
        for (user u : liste) {
            JsonObject o = new JsonObject();
            o.addProperty("role", u instanceof admin ? "ADMIN" : "USER");
            o.addProperty("id", u.getId());
            o.addProperty("nom", u.getNom());
            o.addProperty("prenom", u.getPrenom());
            o.addProperty("email", u.getEmail());
            o.addProperty("motDePasse", u.getMotDePasse());
            o.addProperty("dateInscription", u.getDateInscription().toString());   // "2026-12-14"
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
        chargement = true;
        try (Reader r = Files.newBufferedReader(FICHIER)) {
            for (JsonElement e : JsonParser.parseReader(r).getAsJsonArray()) {
                JsonObject o = e.getAsJsonObject();
                creer(o.get("role").getAsString(),
                      o.get("id").getAsString(),
                      o.get("nom").getAsString(),
                      o.get("prenom").getAsString(),
                      o.get("email").getAsString(),
                      o.get("motDePasse").getAsString(),
                      LocalDate.parse(o.get("dateInscription").getAsString()));
            }
        } catch (IOException e) {
            throw new RuntimeException("Impossible de lire " + FICHIER, e);
        } finally {
            chargement = false;
        }
    }
}