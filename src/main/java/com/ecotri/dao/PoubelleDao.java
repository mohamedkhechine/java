package com.ecotri.dao;

import com.ecotri.modele.*;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.IOException;
import java.io.Reader;
import java.io.UncheckedIOException;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public class PoubelleDao implements Dao<Poubelle> {
    private static final Path FICHIER = Path.of("base", "poubelles.json");
    private final Gson gson = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();

    @Override
    public List<Poubelle> trouverTous() {
        try (Reader lecteur = Files.newBufferedReader(FICHIER)) {
            List<Poubelle> poubelles = new ArrayList<>();
            for (JsonElement element : JsonParser.parseReader(lecteur).getAsJsonArray()) {
                poubelles.add(versPoubelle(element.getAsJsonObject()));
            }
            return poubelles;
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    @Override
    public void sauvegarderTous(List<Poubelle> poubelles) {
        JsonArray tableau = new JsonArray();
        poubelles.forEach(p -> tableau.add(versJson(p)));
        try (Writer ecrivain = Files.newBufferedWriter(FICHIER)) {
            gson.toJson(tableau, ecrivain);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private static Poubelle versPoubelle(JsonObject o) {
        String code = o.get("code").getAsString();
        double lat = o.get("latitude").getAsDouble();
        double lon = o.get("longitude").getAsDouble();
        String adresse = o.get("adresse").getAsString();
        int capacite = o.get("capaciteLitres").getAsInt();
        String type = o.get("type").getAsString();

        Poubelle p = switch (type) {
            case "PLASTIQUE" -> new PoubellePlastique(code, lat, lon, adresse, capacite);
            case "VERRE" -> new PoubelleVerre(code, lat, lon, adresse, capacite);
            case "PAPIER" -> new PoubellePapier(code, lat, lon, adresse, capacite);
            case "ORGANIQUE" -> new PoubelleOrganique(code, lat, lon, adresse, capacite);
            case "DANGEREUX" -> new PoubelleDangereuse(code, lat, lon, adresse, capacite);
            case "RESIDUEL" -> new PoubelleResiduelle(code, lat, lon, adresse, capacite);
            default -> throw new IllegalArgumentException("Type de poubelle inconnu : " + type);
        };
        p.mettreAJourRemplissage(o.get("tauxRemplissage").getAsInt());
        p.setHorsService(o.get("horsService").getAsBoolean());
        p.setHeureVidage(LocalTime.parse(o.get("heureVidage").getAsString()));
        return p;
    }

    private static JsonObject versJson(Poubelle p) {
        JsonObject o = new JsonObject();
        o.addProperty("code", p.getCode());
        o.addProperty("type", p.getCodeType());
        o.addProperty("latitude", p.getLatitude());
        o.addProperty("longitude", p.getLongitude());
        o.addProperty("adresse", p.getAdresse());
        o.addProperty("capaciteLitres", p.getCapaciteLitres());
        o.addProperty("tauxRemplissage", p.getTauxRemplissage());
        o.addProperty("horsService", p.estHorsService());
        o.addProperty("heureVidage", p.getHeureVidage().toString());
        return o;
    }
}
