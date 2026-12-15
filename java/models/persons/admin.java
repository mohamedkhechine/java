package models.persons; // la classe appartient au sous-package « models.persons »

import java.time.LocalDate;              // une date sans heure
import models.poubelle;                  // une poubelle
import models.poubelles;                 // la liste des poubelles
import models.signalements.signalement;  // un signalement
import models.signalements.signalements; // la liste des signalements

// Un administrateur : c'est un utilisateur (« extends user ») qui a en plus le droit de gérer les poubelles.
public class admin extends user {

    // Constructeur pour un nouvel administrateur : inscrit aujourd'hui.
    public admin(String id, String nom, String prenom, String email, String motDePasse) {
        super(id, nom, prenom, email, motDePasse); // « super » appelle le constructeur de user
    }

    // Constructeur pour un administrateur relu dans le fichier : on garde sa date d'inscription.
    public admin(String id, String nom, String prenom, String email, String motDePasse, LocalDate dateInscription) {
        super(id, nom, prenom, email, motDePasse, dateInscription); // appelle l'autre constructeur de user
    }

    // Ajoute une nouvelle poubelle sur la carte.
    public poubelle ajouterPoubelle(poubelles liste, String type, int capaciteLitres,
                                    String code, double longitude, double latitude) {
        return liste.creer(type, capaciteLitres, code, longitude, latitude); // la liste crée la poubelle, l'ajoute et l'enregistre
    }

    // Retire une poubelle à partir de son code.
    public boolean supprimerPoubelle(poubelles liste, String code) {
        return liste.supprimer(code); // true si la poubelle existait et a été retirée
    }

    // Le camion est passé : la poubelle est vidée.
    public void viderPoubelle(poubelles liste, poubelle p) {
        p.vider();           // remplissage à 0 % et plus de passage prévu
        liste.enregistrer(); // on enregistre la modification dans le fichier
    }

    // Change la capacité d'une poubelle.
    public void modifierCapacite(poubelles liste, poubelle p, int capaciteLitres) {
        p.setCapaciteLitres(capaciteLitres); // vérifie puis enregistre la nouvelle capacité
        liste.enregistrer();                 // on enregistre la modification dans le fichier
    }

    // L'administrateur saisit dans combien de minutes le camion passera vider la poubelle.
    public void planifierVidage(poubelles liste, poubelle p, int minutes) {
        p.planifierVidage(minutes); // calcule l'heure du passage (un délai de 0 ou moins est refusé)
        liste.enregistrer();        // on enregistre cette heure dans le fichier
    }

    // Répond à un signalement : valide = true pour l'accepter, false pour le rejeter.
    public void traiter(signalements liste, signalement s, boolean valide, String reponse) {
        if (valide) {
            s.valider(reponse); // accepte le signalement avec la réponse de l'administrateur
        } else {
            s.rejeter(reponse); // rejette le signalement avec la réponse de l'administrateur
        }
        liste.enregistrer();    // dans les deux cas, on enregistre le fichier
    }

    // Met une poubelle hors service (true) ou de nouveau en service (false).
    public void changerService(poubelles liste, poubelle p, boolean horsService) {
        p.setHorsService(horsService); // change l'état de la poubelle
        liste.enregistrer();           // on enregistre la modification dans le fichier
    }
}
