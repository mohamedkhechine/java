package com.ecotri.modele;

public class PoubelleDangereuse extends Poubelle {

    public PoubelleDangereuse(String code, double latitude, double longitude, String adresse, int capaciteLitres) {
        super(code, latitude, longitude, adresse, capaciteLitres);
    }

    @Override
    public CategorieDechet getCategorie() {
        return CategorieDechet.DANGEREUX;
    }

    @Override
    public String getCodeType() {
        return "DANGEREUX";
    }

    @Override
    public String getType() {
        return "Déchets dangereux";
    }

    @Override
    public String getConseilTri() {
        return "Piles, ampoules, médicaments et produits chimiques, dans leur emballage d'origine.";
    }
}
