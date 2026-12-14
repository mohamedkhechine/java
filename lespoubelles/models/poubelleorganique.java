package models;

public class poubelleorganique extends poubelle {

    public poubelleorganique(int capaciteLitres, String code, double longitude, double latitude) {
        super(capaciteLitres, code, longitude, latitude);
    }

    @Override
    public String getType() {
        return "ORGANIQUE";
    }

    @Override
    public String getCouleur() {
        return "marron";
    }
}