package com.ecotri.modele;

public enum CategorieDechet {
    RECYCLABLE("Recyclable", "#2f6fa3"),
    ORGANIQUE("Organique", "#44854f"),
    DANGEREUX("Dangereux", "#b23b2e"),
    RESIDUEL("Résiduel", "#66584a");

    private final String libelle;
    private final String couleur;

    CategorieDechet(String libelle, String couleur) {
        this.libelle = libelle;
        this.couleur = couleur;
    }

    public String getLibelle() {
        return libelle;
    }

    public String getCouleur() {
        return couleur;
    }
}
