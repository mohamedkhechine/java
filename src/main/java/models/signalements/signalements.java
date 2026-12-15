package models.signalements; // la classe appartient au sous-package « models.signalements »

import java.util.ArrayList;     // une liste dont la taille s'adapte toute seule
import java.util.List;          // le type général « liste »

import java.io.IOException;     // l'erreur lancée quand un fichier ne peut pas être lu ou écrit
import java.io.Reader;          // un objet qui lit un fichier texte
import java.io.Writer;          // un objet qui écrit dans un fichier texte
import java.nio.file.Files;     // des méthodes toutes prêtes pour manipuler les fichiers
import java.nio.file.Path;      // le chemin (l'emplacement) d'un fichier
import java.time.LocalDateTime; // une date avec une heure
import com.google.gson.*;       // Gson : lit et écrit le format JSON

import models.poubelles;        // la liste des poubelles, pour vérifier qu'un code existe

// Le gestionnaire des signalements : il garde la liste des signalements,
// permet d'en créer et d'en chercher, et enregistre tout dans signalements.json.
public class signalements {
    private final ArrayList<signalement> liste = new ArrayList<>();           // tous les signalements
    private static final Path FICHIER = Path.of("signalements.json");         // le fichier où ils sont enregistrés
    private final Gson gson = new GsonBuilder().setPrettyPrinting().create(); // l'outil Gson, réglé pour écrire un JSON bien présenté

    public signalements() {
        charger(); // dès que le gestionnaire est créé, il relit les signalements déjà enregistrés
    }

    // Un citoyen écrit un signalement : on vérifie la poubelle, on lui donne le numéro suivant, puis on enregistre.
    public signalement ajouter(String idUser, String codePoubelle, String description, poubelles lesPoubelles) {
        if (codePoubelle != null && lesPoubelles.trouverParCode(codePoubelle) == null) { // un code est donné ET aucune poubelle n'a ce code ?
            throw new IllegalArgumentException("Aucune poubelle n'a le code " + codePoubelle + "."); // alors le signalement est refusé
        }
        int id = liste.isEmpty() ? 1 : liste.get(liste.size() - 1).getId() + 1; // liste vide : numéro 1 ; sinon numéro du dernier + 1
        signalement s = new signalement(id, idUser, codePoubelle, description); // on crée le signalement
        liste.add(s);  // on l'ajoute à la liste
        sauvegarder(); // on enregistre le fichier
        return s;      // on renvoie le signalement créé
    }

    // Ce que l'administrateur doit lire : les signalements pas encore traités.
    public List<signalement> enAttente() {
        List<signalement> resultat = new ArrayList<>(); // nouvelle liste, vide au départ
        for (signalement s : liste) {                   // on parcourt tous les signalements
            if (s.getStatut().equals("EN_ATTENTE")) resultat.add(s); // en attente : on le garde
        }
        return resultat;                                // la liste des signalements en attente
    }

    // Les signalements d'un citoyen, pour qu'il puisse lire la réponse de l'administrateur.
    public List<signalement> deUser(String idUser) {
        List<signalement> resultat = new ArrayList<>(); // nouvelle liste, vide au départ
        for (signalement s : liste) {                   // on parcourt tous les signalements
            if (s.getIdUser().equals(idUser)) resultat.add(s); // écrit par ce citoyen : on le garde
        }
        return resultat;                                // la liste de ses signalements
    }

    // Cherche un signalement par son numéro. Renvoie null s'il n'existe pas.
    public signalement trouverParId(int id) {
        for (signalement s : liste) {         // on parcourt les signalements
            if (s.getId() == id) return s;    // même numéro : on le renvoie (pour un int, on compare avec ==)
        }
        return null;                          // pas trouvé
    }

    // À appeler après valider() ou rejeter() pour enregistrer le changement.
    public void enregistrer() {
        sauvegarder(); // réécrit le fichier avec la liste actuelle
    }

    // Renvoie une copie de la liste qu'on ne peut pas modifier.
    public List<signalement> getListe() {
        return List.copyOf(liste); // List.copyOf fabrique cette copie non modifiable
    }

    // Lecture et écriture du fichier JSON

    private void sauvegarder() {
        JsonArray tableau = new JsonArray();   // le tableau JSON [ ] qui contiendra tous les signalements
        for (signalement s : liste) {          // pour chaque signalement :
            JsonObject o = new JsonObject();   // un objet JSON { } vide
            o.addProperty("id", s.getId());                     // "id": 1
            o.addProperty("idUser", s.getIdUser());             // "idUser": "U1"
            o.addProperty("codePoubelle", s.getCodePoubelle()); // "codePoubelle": "P1" (ou null)
            o.addProperty("description", s.getDescription());   // le texte du citoyen
            o.addProperty("date", s.getDate().toString());      // la date en texte, ex. "2026-12-15T14:30"
            o.addProperty("statut", s.getStatut());             // "statut": "EN_ATTENTE"
            o.addProperty("reponse", s.getReponse());           // la réponse (ou null)
            tableau.add(o);                    // on ajoute l'objet au tableau
        }
        try (Writer w = Files.newBufferedWriter(FICHIER)) { // ouvre le fichier en écriture ; il sera refermé tout seul
            gson.toJson(tableau, w);                        // Gson écrit tout le tableau dans le fichier
        } catch (IOException e) {                           // le fichier n'a pas pu être écrit
            throw new RuntimeException("Impossible d'écrire " + FICHIER, e); // on arrête avec un message clair
        }
    }

    private void charger() {
        if (!Files.exists(FICHIER)) return; // premier lancement : le fichier n'existe pas encore
        try (Reader r = Files.newBufferedReader(FICHIER)) { // ouvre le fichier en lecture ; il sera refermé tout seul
            if (Files.size(FICHIER) == 0) return;           // fichier vide (0 octet) : aucun signalement à lire
            for (JsonElement e : JsonParser.parseReader(r).getAsJsonArray()) { // lit le tableau JSON et parcourt chacun de ses éléments
                JsonObject o = e.getAsJsonObject();         // l'élément est un objet { } qui décrit un signalement
                liste.add(new signalement(                  // on recrée le signalement et on l'ajoute à la liste :
                        o.get("id").getAsInt(),             // le numéro,
                        o.get("idUser").getAsString(),      // le citoyen,
                        texte(o, "codePoubelle"),           // la poubelle (peut être null),
                        o.get("description").getAsString(), // la description,
                        LocalDateTime.parse(o.get("date").getAsString()), // la date (parse() transforme le texte en date),
                        o.get("statut").getAsString(),      // le statut,
                        texte(o, "reponse")));              // et la réponse (peut être null)
            }
        } catch (IOException e) {           // le fichier n'a pas pu être lu
            throw new RuntimeException("Impossible de lire " + FICHIER, e); // on arrête avec un message clair
        }
    }

    // Lit une valeur qui peut être vide dans le fichier : renvoie le texte, ou null s'il n'y a rien.
    private static String texte(JsonObject o, String cle) {
        JsonElement e = o.get(cle);                                  // la valeur rangée sous cette clé
        return (e == null || e.isJsonNull()) ? null : e.getAsString(); // clé absente ou valeur null : on renvoie null ; sinon le texte
    }
}
