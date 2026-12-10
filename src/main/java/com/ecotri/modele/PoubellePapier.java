package com.ecotri.modele;

public class PoubellePapier extends PoubelleRecyclable {

    public PoubellePapier(String code, double latitude, double longitude, String adresse, int capaciteLitres) {
        super(code, latitude, longitude, adresse, capaciteLitres);
    }

    @Override
    public String getCodeType() {
        return "PAPIER";
    }

    @Override
    public String getType() {
        return "Papier et carton";
    }

    @Override
    public String getConseilTri() {
        return "Journaux, cartons pliés et emballages en papier, propres et secs.";
    }
}
