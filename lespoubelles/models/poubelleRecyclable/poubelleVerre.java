package models.poubelleRecyclable;

public class poubelleVerre extends poubelleRecyclable {

    public poubelleVerre(int capaciteLitres, String code, double longitude, double latitude) {
        super(capaciteLitres, code, longitude, latitude);
    }

    @Override public String getType()    { return "VERRE"; }
    @Override public String getCouleur() { return "vert"; }
    @Override public String getMatiere() { return "verre"; }
    
}
