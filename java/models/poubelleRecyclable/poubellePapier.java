package models.poubelleRecyclable; // la classe appartient au sous-package « models.poubelleRecyclable »

// Poubelle pour le papier et le carton. Elle hérite de poubelleRecyclable (donc aussi de poubelle).
public class poubellePapier extends poubelleRecyclable {

    // Constructeur : il transmet les informations à la classe mère.
    public poubellePapier(int capaciteLitres, String code, double longitude, double latitude) {
        super(capaciteLitres, code, longitude, latitude); // appelle le constructeur de poubelleRecyclable
    }

    @Override public String getType()    { return "PAPIER"; }           // le type de cette poubelle
    @Override public String getCouleur() { return "bleu"; }             // sa couleur
    @Override public String getMatiere() { return "papier et carton"; } // la matière qu'elle accepte
}
