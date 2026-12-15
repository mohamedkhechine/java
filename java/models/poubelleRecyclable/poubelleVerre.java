package models.poubelleRecyclable; // la classe appartient au sous-package « models.poubelleRecyclable »

// Poubelle pour le verre. Elle hérite de poubelleRecyclable (donc aussi de poubelle).
public class poubelleVerre extends poubelleRecyclable {

    // Constructeur : il transmet les informations à la classe mère.
    public poubelleVerre(int capaciteLitres, String code, double longitude, double latitude) {
        super(capaciteLitres, code, longitude, latitude); // appelle le constructeur de poubelleRecyclable
    }

    @Override public String getType()    { return "VERRE"; } // le type de cette poubelle
    @Override public String getCouleur() { return "vert"; }  // sa couleur
    @Override public String getMatiere() { return "verre"; } // la matière qu'elle accepte
}
