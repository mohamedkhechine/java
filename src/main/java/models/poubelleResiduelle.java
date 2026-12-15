package models; // la classe appartient au package « models »

// Poubelle pour tout ce qui ne se recycle pas (déchets résiduels).
// « extends poubelle » : elle hérite de tous les attributs et de toutes les méthodes de poubelle.
public class poubelleResiduelle extends poubelle {

    // Constructeur : il reçoit les mêmes informations qu'une poubelle.
    public poubelleResiduelle(int capaciteLitres, String code, double longitude, double latitude) {
        super(capaciteLitres, code, longitude, latitude); // « super » appelle le constructeur de la classe mère poubelle
    }

    @Override                // on écrit ici le code de la méthode abstraite getType() de poubelle
    public String getType() {
        return "RESIDUELLE"; // le type de cette poubelle (le même mot est attendu par poubelles.creer())
    }

    @Override                // on écrit ici le code de la méthode abstraite getCouleur() de poubelle
    public String getCouleur() {
        return "grise";      // la couleur de cette poubelle
    }
}
