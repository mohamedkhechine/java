package models; // la classe appartient au package « models »

import com.google.gson.*;       // Gson : bibliothèque (fichier lib/gson-2.11.0.jar) qui lit et écrit le format JSON

import java.io.IOException;     // l'erreur lancée quand un fichier ne peut pas être lu ou écrit
import java.io.Reader;          // un objet qui lit un fichier texte
import java.io.Writer;          // un objet qui écrit dans un fichier texte
import java.nio.file.Files;     // des méthodes toutes prêtes pour manipuler les fichiers
import java.nio.file.Path;      // le chemin (l'emplacement) d'un fichier
import java.time.LocalDateTime; // une date avec une heure
import java.util.ArrayList;     // une liste dont la taille s'adapte toute seule
import java.util.List;          // le type général « liste »

import models.poubelleRecyclable.poubellePapier;  // les poubelles recyclables sont dans un sous-package,
import models.poubelleRecyclable.poubellePlastic; // il faut donc les importer une par une
import models.poubelleRecyclable.poubelleVerre;

// Le gestionnaire des poubelles : il garde la liste de toutes les poubelles,
// permet d'en créer, d'en chercher, d'en supprimer, de les filtrer,
// et enregistre la liste dans le fichier poubelles.json.
public class poubelles {
    private final ArrayList<poubelle> liste = new ArrayList<>();              // toutes les poubelles de la ville
    private static final Path FICHIER = Path.of("poubelles.json");            // le fichier où la liste est enregistrée
    private final Gson gson = new GsonBuilder().setPrettyPrinting().create(); // l'outil Gson, réglé pour écrire un JSON bien présenté
    private boolean chargement = false; // vaut true pendant la lecture du fichier, pour ne pas le réécrire à chaque poubelle lue

    public poubelles() {
        charger(); // dès que le gestionnaire est créé, il relit les poubelles déjà enregistrées
    }

    // Crée la bonne sorte de poubelle à partir de son type, puis l'ajoute à la liste.
    public poubelle creer(String type, int capaciteLitres, String code, double longitude, double latitude) {
        poubelle p = switch (type.toUpperCase()) { // toUpperCase() met le texte en majuscules ; le switch choisit selon sa valeur
            case "PAPIER"     -> new poubellePapier(capaciteLitres, code, longitude, latitude);     // poubelle bleue
            case "PLASTIQUE"  -> new poubellePlastic(capaciteLitres, code, longitude, latitude);    // poubelle jaune
            case "VERRE"      -> new poubelleVerre(capaciteLitres, code, longitude, latitude);      // poubelle verte
            case "ORGANIQUE"  -> new poubelleorganique(capaciteLitres, code, longitude, latitude);  // poubelle marron
            case "DANGEREUX"  -> new poubelleDangereuse(capaciteLitres, code, longitude, latitude); // poubelle rouge
            case "RESIDUELLE" -> new poubelleResiduelle(capaciteLitres, code, longitude, latitude); // poubelle grise
            default -> throw new IllegalArgumentException("Type inconnu : " + type); // aucun type ne correspond : erreur
        }; // chaque « case » donne directement la poubelle créée, qui est rangée dans p
        ajouter(p); // on range la nouvelle poubelle dans la liste
        return p;   // on la renvoie à celui qui l'a demandée
    }

    // Ajoute une poubelle. Deux poubelles ne peuvent pas avoir le même code.
    public void ajouter(poubelle p) {
        if (trouverParCode(p.getCode()) != null) { // une poubelle porte déjà ce code ?
            throw new IllegalArgumentException("Le code " + p.getCode() + " existe déjà."); // oui : on refuse
        }
        liste.add(p);                   // on ajoute la poubelle à la fin de la liste
        if (!chargement) sauvegarder(); // on enregistre le fichier, sauf pendant sa lecture
    }

    // Supprime la poubelle qui a ce code. Renvoie false si aucune poubelle n'a ce code.
    public boolean supprimer(String code) {
        // removeIf retire de la liste chaque poubelle p pour laquelle la condition est vraie.
        // « p -> p.getCode().equals(code) » est une petite fonction écrite sur place :
        // pour une poubelle p, elle répond « est-ce que son code est celui recherché ? ».
        boolean supprimee = liste.removeIf(p -> p.getCode().equals(code));
        if (supprimee) sauvegarder(); // si une poubelle a été retirée, on enregistre la nouvelle liste
        return supprimee;             // true si la suppression a eu lieu
    }

    // Cherche la poubelle qui a ce code. Renvoie null si elle n'existe pas.
    public poubelle trouverParCode(String code) {
        for (poubelle p : liste) {                // on parcourt les poubelles une par une
            if (p.getCode().equals(code)) return p; // même code : c'est elle, on la renvoie tout de suite
        }
        return null;                              // fin de la liste sans l'avoir trouvée
    }

    // Renvoie seulement les poubelles d'un type donné (ex. toutes les poubelles "VERRE").
    public ArrayList<poubelle> filtrerParType(String type) {
        ArrayList<poubelle> resultat = new ArrayList<>(); // nouvelle liste, vide au départ
        for (poubelle p : liste) {                        // on parcourt toutes les poubelles
            if (p.getType().equalsIgnoreCase(type)) {     // même type ? (equalsIgnoreCase ne tient pas compte des majuscules)
                resultat.add(p);                          // oui : on la garde dans le résultat
            }
        }
        return resultat;                                  // la liste est vide si aucune poubelle n'a ce type
    }

    // Renvoie une copie de la liste qu'on ne peut pas modifier :
    // pour ajouter ou retirer une poubelle, il faut passer par creer(), ajouter() ou supprimer().
    public List<poubelle> getListe() {
        return List.copyOf(liste); // List.copyOf fabrique cette copie non modifiable
    }

    public int taille() {
        return liste.size(); // le nombre de poubelles
    }

    // À appeler après avoir modifié une poubelle (ex. setTauxRemplissage) pour l'enregistrer.
    public void enregistrer() {
        sauvegarder(); // réécrit le fichier avec la liste actuelle
    }

    // Lecture et écriture du fichier JSON
    // Le fichier contient un tableau [ ... ] d'objets { ... }, un objet par poubelle, par exemple :
    // [ { "type": "VERRE", "code": "P3", "capaciteLitres": 240, ... }, { ... } ]

    private void sauvegarder() {
        JsonArray tableau = new JsonArray();     // le tableau JSON [ ] qui contiendra toutes les poubelles
        for (poubelle p : liste) {               // pour chaque poubelle de la liste :
            JsonObject o = new JsonObject();     // un objet JSON { } vide
            o.addProperty("type", p.getType());                       // "type": "VERRE"
            o.addProperty("code", p.getCode());                       // "code": "P3"
            o.addProperty("capaciteLitres", p.getCapaciteLitres());   // "capaciteLitres": 240
            o.addProperty("longitude", p.getLongitude());             // "longitude": 10.32
            o.addProperty("latitude", p.getLatitude());               // "latitude": 36.85
            o.addProperty("tauxRemplissage", p.getTauxRemplissage()); // "tauxRemplissage": 45
            o.addProperty("horsService", p.isHorsService());          // "horsService": false
            if (p.getProchainVidage() != null) {                      // la date de passage n'est écrite que si elle existe
                o.addProperty("prochainVidage", p.getProchainVidage().toString()); // toString() donne un texte comme "2026-12-15T14:30"
            }
            tableau.add(o);                      // on ajoute l'objet au tableau
        }
        // « try ( ... ) » ouvre le fichier en écriture et le referme tout seul à la fin, même en cas d'erreur.
        try (Writer w = Files.newBufferedWriter(FICHIER)) {
            gson.toJson(tableau, w);             // Gson écrit tout le tableau dans le fichier
        } catch (IOException e) {                // le fichier n'a pas pu être écrit
            throw new RuntimeException("Impossible d'écrire " + FICHIER, e); // on arrête avec un message clair
        }
    }

    private void charger() {
        if (!Files.exists(FICHIER)) return; // premier lancement : le fichier n'existe pas encore, rien à lire
        chargement = true;                  // on signale que la lecture commence
        try (Reader r = Files.newBufferedReader(FICHIER)) { // ouvre le fichier en lecture ; il sera refermé tout seul
            if (Files.size(FICHIER) == 0) return;           // fichier vide (0 octet) : aucune poubelle à lire
            for (JsonElement e : JsonParser.parseReader(r).getAsJsonArray()) { // lit le tableau JSON et parcourt chacun de ses éléments
                JsonObject o = e.getAsJsonObject();         // l'élément est un objet { } qui décrit une poubelle
                poubelle p = creer(                         // on recrée la poubelle avec la méthode creer() ci-dessus
                        o.get("type").getAsString(),        // le type, lu comme un texte
                        o.get("capaciteLitres").getAsInt(), // la capacité, lue comme un entier
                        o.get("code").getAsString(),        // le code
                        o.get("longitude").getAsDouble(),   // la longitude, lue comme un nombre à virgule
                        o.get("latitude").getAsDouble());   // la latitude
                p.setTauxRemplissage(o.get("tauxRemplissage").getAsInt()); // le remplissage
                if (o.has("horsService")) p.setHorsService(o.get("horsService").getAsBoolean()); // has() : vrai si la clé existe dans le fichier
                if (o.has("prochainVidage")) { // un passage du camion était prévu
                    p.setProchainVidage(LocalDateTime.parse(o.get("prochainVidage").getAsString())); // parse() transforme le texte en date
                }
            }
        } catch (IOException e) {           // le fichier n'a pas pu être lu
            throw new RuntimeException("Impossible de lire " + FICHIER, e); // on arrête avec un message clair
        } finally {                         // « finally » s'exécute toujours, même après un return ou une erreur
            chargement = false;             // la lecture est terminée
        }
    }
}
