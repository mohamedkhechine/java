package com.ecotri.modele;

public class PoubelleVerre extends PoubelleRecyclable {

    public PoubelleVerre(String code, double latitude, double longitude, String adresse, int capaciteLitres) {
        super(code, latitude, longitude, adresse, capaciteLitres);
    }

    @Override
    public String getCodeType() {
        return "VERRE";
    }

    @Override
    public String getType() {
        return "Verre";
    }

    @Override
    public String getConseilTri() {
        return "Bouteilles, pots et bocaux, sans bouchon ni couvercle. Pas de vaisselle ni de miroir.";
    }
}
