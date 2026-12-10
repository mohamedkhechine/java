package com.ecotri.modele;

public class PoubelleResiduelle extends Poubelle {

    public PoubelleResiduelle(String code, double latitude, double longitude, String adresse, int capaciteLitres) {
        super(code, latitude, longitude, adresse, capaciteLitres);
    }

    @Override
    public CategorieDechet getCategorie() {
        return CategorieDechet.RESIDUEL;
    }

    @Override
    public String getCodeType() {
        return "RESIDUEL";
    }

    @Override
    public String getType() {
        return "Déchets résiduels";
    }

    @Override
    public String getConseilTri() {
        return "Tout ce qui ne va dans aucune autre poubelle : couches, mégots, vaisselle cassée.";
    }
}
