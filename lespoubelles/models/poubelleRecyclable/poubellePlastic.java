package models.poubelleRecyclable;

public class poubellePlastic extends poubelleRecyclable {

    public poubellePlastic(int capaciteLitres, String code, double longitude, double latitude) {
        super(capaciteLitres, code, longitude, latitude);
    }

    @Override public String getType()    { return "PLASTIQUE"; }
    @Override public String getCouleur() { return "jaune"; }
    @Override public String getMatiere() { return "plastique et métal"; }
}
