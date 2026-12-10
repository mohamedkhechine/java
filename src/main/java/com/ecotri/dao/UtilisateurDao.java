package com.ecotri.dao;

import com.ecotri.modele.Utilisateur;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;

import java.io.IOException;
import java.io.Reader;
import java.io.UncheckedIOException;
import java.io.Writer;
import java.lang.reflect.Type;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

public class UtilisateurDao implements Dao<Utilisateur> {
    private static final Path FICHIER = Path.of("base", "utilisateurs.json");
    private static final Type LISTE = new TypeToken<List<Utilisateur>>() {}.getType();
    private final Gson gson = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();

    @Override
    public List<Utilisateur> trouverTous() {
        try (Reader lecteur = Files.newBufferedReader(FICHIER)) {
            return gson.fromJson(lecteur, LISTE);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    @Override
    public void sauvegarderTous(List<Utilisateur> utilisateurs) {
        try (Writer ecrivain = Files.newBufferedWriter(FICHIER)) {
            gson.toJson(utilisateurs, LISTE, ecrivain);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    public Optional<Utilisateur> authentifier(String identifiant, String motDePasse) {
        return trouverTous().stream()
                .filter(u -> u.getIdentifiant().equals(identifiant) && u.verifierMotDePasse(motDePasse))
                .findFirst();
    }
}
