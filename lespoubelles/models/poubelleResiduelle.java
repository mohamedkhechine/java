package models;

public class poubelleResiduelle extends poubelle {

    public poubelleResiduelle(int capaciteLitres, String code, double longitude, double latitude) {
        super(capaciteLitres, code, longitude, latitude);
    }

    @Override
    public String getType() {
        return "RESIDUELLE";
    }

    @Override
    public String getCouleur() {
        return "grise";
    }
}
