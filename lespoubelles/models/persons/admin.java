package models.persons;

import java.time.LocalDate;
import models.poubelle;
import models.poubelles;
import models.signalements.signalement;
import models.signalements.signalements;

public class admin extends user {

    /** new admin: sign-up date = today */
    public admin(String id, String nom, String prenom, String email, String motDePasse) {
        super(id, nom, prenom, email, motDePasse);
    }

    /** admin loaded from a file: keeps the saved date */
    public admin(String id, String nom, String prenom, String email, String motDePasse, LocalDate dateInscription) {
        super(id, nom, prenom, email, motDePasse, dateInscription);
    }

    /** adds a new bin (saved to poubelles.json) */
    public poubelle ajouterPoubelle(poubelles liste, String type, int capaciteLitres,
                                    String code, double longitude, double latitude) {
        return liste.creer(type, capaciteLitres, code, longitude, latitude);
    }

    /** removes a bin by its code */
    public boolean supprimerPoubelle(poubelles liste, String code) {
        return liste.supprimer(code);
    }

    /** the truck emptied it: fill level back to 0 (RG05) */
    public void viderPoubelle(poubelles liste, poubelle p) {
        p.vider();
        liste.enregistrer();
    }

    /** changes a bin's capacity */
    public void modifierCapacite(poubelles liste, poubelle p, int capaciteLitres) {
        p.setCapaciteLitres(capaciteLitres);
        liste.enregistrer();
    }

    public void traiter(signalements liste, signalement s, boolean valide, String reponse) {
        if (valide) s.valider(reponse); else s.rejeter(reponse);
            liste.enregistrer();
    }

    /** puts a bin out of service or back in service (RG06) */
    public void changerService(poubelles liste, poubelle p, boolean horsService) {
        p.setHorsService(horsService);
        liste.enregistrer();
    }
}
