package com.ecotri.modele;

public enum Role {
    CITOYEN("Citoyen"),
    AGENT("Agent"),
    ADMINISTRATEUR("Administrateur");

    private final String libelle;

    Role(String libelle) {
        this.libelle = libelle;
    }

    public String getLibelle() {
        return libelle;
    }
}
