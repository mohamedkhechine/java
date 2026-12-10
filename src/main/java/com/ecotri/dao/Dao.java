package com.ecotri.dao;

import java.util.List;

// Accès à une table de la base (un fichier JSON du dossier "base")
public interface Dao<T> {

    List<T> trouverTous();

    void sauvegarderTous(List<T> elements);
}
