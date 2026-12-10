package com.ecotri.modele;

public abstract class PoubelleRecyclable extends Poubelle {

    protected PoubelleRecyclable(String code, double latitude, double longitude, String adresse, int capaciteLitres) {
        super(code, latitude, longitude, adresse, capaciteLitres);
    }

    @Override
    public CategorieDechet getCategorie() {
        return CategorieDechet.RECYCLABLE;
    }
}
