package com.ecotri.dao;

import com.ecotri.modele.Fait;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

public class FaitDao {
    private static final String FICHIER = "/com/ecotri/donnees/faits.json";

    // Faits classés par type de poubelle (PLASTIQUE, VERRE...)
    public Map<String, List<Fait>> trouverTous() {
        try (Reader lecteur = new InputStreamReader(FaitDao.class.getResourceAsStream(FICHIER), StandardCharsets.UTF_8)) {
            return new Gson().fromJson(lecteur, new TypeToken<Map<String, List<Fait>>>() {}.getType());
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
