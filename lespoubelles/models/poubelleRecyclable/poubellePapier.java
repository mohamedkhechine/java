package models.poubelleRecyclable;

public class poubellePapier extends poubelleRecyclable {

    public poubellePapier(int capaciteLitres, String code, double longitude, double latitude) {
        super(capaciteLitres, code, longitude, latitude);
    }

    @Override public String getType()    { return "PAPIER"; }
    @Override public String getCouleur() { return "bleu"; }
    @Override public String getMatiere() { return "papier et carton"; }
}