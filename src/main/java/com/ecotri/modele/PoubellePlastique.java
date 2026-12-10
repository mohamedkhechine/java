package com.ecotri.modele;

public class PoubellePlastique extends PoubelleRecyclable {

    public PoubellePlastique(String code, double latitude, double longitude, String adresse, int capaciteLitres) {
        super(code, latitude, longitude, adresse, capaciteLitres);
    }

    @Override
    public String getCodeType() {
        return "PLASTIQUE";
    }

    @Override
    public String getType() {
        return "Plastique et métal";
    }

    @Override
    public String getConseilTri() {
        return "Bouteilles, flacons, canettes et conserves, bien vidés. Inutile de les laver.";
    }
}
