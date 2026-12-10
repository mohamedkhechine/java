package com.ecotri.modele;

public enum EtatPoubelle {
    DISPONIBLE("Disponible", "#276a43", true),
    PRESQUE_PLEINE("Presque pleine", "#d9a441", true),
    PLEINE("Pleine", "#a6432f", false),
    HORS_SERVICE("Hors service", "#958676", false);

    private final String libelle;
    private final String couleur;
    private final boolean utilisable;

    EtatPoubelle(String libelle, String couleur, boolean utilisable) {
        this.libelle = libelle;
        this.couleur = couleur;
        this.utilisable = utilisable;
    }

    // Règle RG03 du cahier de conception
    public static EtatPoubelle depuis(int tauxRemplissage, boolean horsService) {
        if (horsService) return HORS_SERVICE;
        if (tauxRemplissage >= 100) return PLEINE;
        if (tauxRemplissage >= 80) return PRESQUE_PLEINE;
        return DISPONIBLE;
    }

    public String getLibelle() {
        return libelle;
    }

    public String getCouleur() {
        return couleur;
    }

    public boolean estUtilisable() {
        return utilisable;
    }
}
