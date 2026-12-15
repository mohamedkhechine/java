package models; // la classe appartient au package « models »

// Poubelle pour les déchets dangereux (piles, produits chimiques...).
// « extends poubelle » : elle hérite de tous les attributs et de toutes les méthodes de poubelle.
public class poubelleDangereuse extends poubelle {

    // Constructeur : il reçoit les mêmes informations qu'une poubelle.
    public poubelleDangereuse(int capaciteLitres, String code, double longitude, double latitude) {
        super(capaciteLitres, code, longitude, latitude); // « super » appelle le constructeur de la classe mère poubelle
    }

    @Override               // on écrit ici le code de la méthode abstraite getType() de poubelle
    public String getType() {
        return "DANGEREUX"; // le type de cette poubelle
    }

    @Override               // on écrit ici le code de la méthode abstraite getCouleur() de poubelle
    public String getCouleur() {
        return "rouge";     // la couleur de cette poubelle
    }
}
