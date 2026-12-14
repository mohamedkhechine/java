package models;

import com.google.gson.*;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import models.poubelleRecyclable.poubellePapier;
import models.poubelleRecyclable.poubellePlastic;
import models.poubelleRecyclable.poubelleVerre;

public class poubelles {
    private final ArrayList<poubelle> liste = new ArrayList<>();
    private static final Path FICHIER = Path.of("poubelles.json");    
    private final Gson gson = new GsonBuilder().setPrettyPrinting().create(); 
    private boolean chargement = false;   // JSON: true while reading the file, so we don't save each lin
    public poubelles() {      // JSON: load the saved bins when the list is created
        charger();
    }

    /** creates the right kind of bin from its type name, then adds it (factory) */
    public poubelle creer(String type, int capaciteLitres, String code, double longitude, double latitude) {
        poubelle p = switch (type.toUpperCase()) {
            case "PAPIER"    -> new poubellePapier(capaciteLitres, code, longitude, latitude);
            case "PLASTIQUE" -> new poubellePlastic(capaciteLitres, code, longitude, latitude);
            case "VERRE"     -> new poubelleVerre(capaciteLitres, code, longitude, latitude);
            case "ORGANIQUE" -> new poubelleorganique(capaciteLitres, code, longitude, latitude);
            case "DANGEREUX" -> new poubelleDangereuse(capaciteLitres, code, longitude, latitude);
            case "RESIDUEL"  -> new poubelleResiduelle(capaciteLitres, code, longitude, latitude);
            default -> throw new IllegalArgumentException("Type inconnu : " + type);
        };
        ajouter(p);
        return p;
    }

    /** adds a bin; two bins can't share a code (RG02) */
    public void ajouter(poubelle p) {
        if (trouverParCode(p.getCode()) != null) {
            throw new IllegalArgumentException("Le code " + p.getCode() + " existe déjà.");
        }
        liste.add(p);
        // later: save to poubelles.json here
        if (!chargement) sauvegarder();
    }

    /** removes the bin with this code; returns false if it doesn't exist */
    public boolean supprimer(String code) {
        boolean supprimee = liste.removeIf(p -> p.getCode().equals(code));
        if (supprimee) sauvegarder();     // JSON
        return supprimee;
    }

    /** the bin with this code, or null */
    public poubelle trouverParCode(String code) {
        for (poubelle p : liste) {
            if (p.getCode().equals(code)) return p;
        }
        return null;
    }

    /** read-only copy: changes must go through creer() / ajouter() / supprimer() */
    public List<poubelle> getListe() {
        return List.copyOf(liste);
    }

    public int taille() {
        return liste.size();
    }

    /** JSON: call after changing a bin (e.g. setTauxRemplissage) to save it */
    public void enregistrer() {
        sauvegarder();
    }

       // ---------------- JSON ----------------

    private void sauvegarder() {
        JsonArray tableau = new JsonArray();
        for (poubelle p : liste) {
            JsonObject o = new JsonObject();
            o.addProperty("type", p.getType());
            o.addProperty("code", p.getCode());
            o.addProperty("capaciteLitres", p.getCapaciteLitres());
            o.addProperty("longitude", p.getLongitude());
            o.addProperty("latitude", p.getLatitude());
            o.addProperty("tauxRemplissage", p.getTauxRemplissage());
            o.addProperty("horsService", p.isHorsService());
            tableau.add(o);
        }
        try (Writer w = Files.newBufferedWriter(FICHIER)) {
            gson.toJson(tableau, w);
        } catch (IOException e) {
            throw new RuntimeException("Impossible d'écrire " + FICHIER, e);
        }
    }

    private void charger() {
        if (!Files.exists(FICHIER)) return;   // first run: no file yet
        chargement = true;
        try (Reader r = Files.newBufferedReader(FICHIER)) {
            for (JsonElement e : JsonParser.parseReader(r).getAsJsonArray()) {
                JsonObject o = e.getAsJsonObject();
                poubelle p = creer(                       // reuses your factory
                        o.get("type").getAsString(),
                        o.get("capaciteLitres").getAsInt(),
                        o.get("code").getAsString(),
                        o.get("longitude").getAsDouble(),
                        o.get("latitude").getAsDouble());
                p.setTauxRemplissage(o.get("tauxRemplissage").getAsInt());
                if (o.has("horsService")) p.setHorsService(o.get("horsService").getAsBoolean()); // older files don't have it
            }
        } catch (IOException e) {
            throw new RuntimeException("Impossible de lire " + FICHIER, e);
        } finally {
            chargement = false;
        }
    }
}