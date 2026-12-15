package models; // la classe appartient au package « models »

// Poubelle pour les déchets organiques (restes de repas, épluchures...).
// « extends poubelle » : elle hérite de tous les attributs et de toutes les méthodes de poubelle.
public class poubelleorganique extends poubelle {

    // Constructeur : il reçoit les mêmes informations qu'une poubelle.
    public poubelleorganique(int capaciteLitres, String code, double longitude, double latitude) {
        super(capaciteLitres, code, longitude, latitude); // « super » appelle le constructeur de la classe mère poubelle
    }

    @Override               // on écrit ici le code de la méthode abstraite getType() de poubelle
    public String getType() {
        return "ORGANIQUE"; // le type de cette poubelle
    }

    @Override               // on écrit ici le code de la méthode abstraite getCouleur() de poubelle
    public String getCouleur() {
        return "marron";    // la couleur de cette poubelle
    }
}
