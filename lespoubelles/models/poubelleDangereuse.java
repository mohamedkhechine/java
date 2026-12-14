package models;

public class poubelleDangereuse extends poubelle {

    public poubelleDangereuse(int capaciteLitres, String code, double longitude, double latitude) {
        super(capaciteLitres, code, longitude, latitude);
    }

    @Override
    public String getType() {
        return "DANGEREUX";
    }

    @Override
    public String getCouleur() {
        return "rouge";
    }
}