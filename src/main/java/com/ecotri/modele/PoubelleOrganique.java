package com.ecotri.modele;

public class PoubelleOrganique extends Poubelle {

    public PoubelleOrganique(String code, double latitude, double longitude, String adresse, int capaciteLitres) {
        super(code, latitude, longitude, adresse, capaciteLitres);
    }

    @Override
    public CategorieDechet getCategorie() {
        return CategorieDechet.ORGANIQUE;
    }

    @Override
    public String getCodeType() {
        return "ORGANIQUE";
    }

    @Override
    public String getType() {
        return "Organique (compost)";
    }

    @Override
    public String getConseilTri() {
        return "Épluchures, restes de repas, marc de café et fleurs fanées, sans emballage.";
    }
}
