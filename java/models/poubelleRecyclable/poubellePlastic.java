package models.poubelleRecyclable; // la classe appartient au sous-package « models.poubelleRecyclable »

// Poubelle pour le plastique et le métal. Elle hérite de poubelleRecyclable (donc aussi de poubelle).
public class poubellePlastic extends poubelleRecyclable {

    // Constructeur : il transmet les informations à la classe mère.
    public poubellePlastic(int capaciteLitres, String code, double longitude, double latitude) {
        super(capaciteLitres, code, longitude, latitude); // appelle le constructeur de poubelleRecyclable
    }

    @Override public String getType()    { return "PLASTIQUE"; }          // le type de cette poubelle
    @Override public String getCouleur() { return "jaune"; }              // sa couleur
    @Override public String getMatiere() { return "plastique et métal"; } // la matière qu'elle accepte
}
