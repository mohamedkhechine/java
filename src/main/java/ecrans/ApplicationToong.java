package ecrans; // le code JavaFX de Toong est rangé dans le package « ecrans »

import javafx.application.Application; // la classe mère de toute application JavaFX
import javafx.scene.Scene;             // le contenu d'une fenêtre
import javafx.scene.image.Image;       // une image (ici, l'icône de la fenêtre)
import javafx.stage.Stage;             // la fenêtre

import models.poubelles;                  // la liste des poubelles, enregistrée dans poubelles.json
import models.persons.users;              // la liste des comptes, enregistrée dans users.json
import models.signalements.signalements;  // la liste des signalements, enregistrée dans signalements.json

// L'application Toong. Elle hérite de Application : JavaFX appelle start() pour ouvrir la fenêtre.
public class ApplicationToong extends Application {

    @Override
    public void start(Stage fenetre) {
        // Réglage pour la carte (SectionCarte) : sur certains ordinateurs Windows, le chargeur web récent
        // de JavaFX ne démarre pas (erreur « Unable to establish loopback connection ») et la carte plante.
        // Cette ligne demande au navigateur d'utiliser son ancien chargeur, qui fonctionne partout.
        // Elle doit être lue avant l'ouverture de la carte : on la place donc au tout début de l'application.
        System.setProperty("com.sun.webkit.useHTTP2Loader", "false");

        // Les trois listes sont créées une seule fois ici, puis données de page en page :
        // ainsi toutes les pages travaillent sur les mêmes données.
        users lesUsers = new users();                      // relit les comptes enregistrés dans users.json
        poubelles lesPoubelles = new poubelles();          // relit les poubelles enregistrées dans poubelles.json
        signalements lesSignalements = new signalements(); // relit les signalements enregistrés dans signalements.json

        if (lesUsers.taille() == 0) { // aucun compte encore : on crée deux comptes de démonstration
            lesUsers.creer("ADMIN", "A1", "Ben Salah", "Sami", "admin@toong.tn", "toong-admin-2026");
            lesUsers.creer("USER", "U1", "Trabelsi", "Leila", "citoyen@toong.tn", "toong-citoyen-2026");
        }
        if (lesPoubelles.taille() == 0) {           // aucune poubelle encore : on en crée quelques-unes
            creerPoubellesDemo(lesPoubelles);
        }
        if (lesSignalements.getListe().isEmpty()) { // aucun signalement encore : on en crée trois
            lesSignalements.ajouter("U1", "CAR-005", "La poubelle déborde, des piles sont tombées par terre.", lesPoubelles);
            lesSignalements.ajouter("U1", "CAR-006", "Le couvercle est cassé, la poubelle ne ferme plus.", lesPoubelles);
            lesSignalements.ajouter("U1", null, "Il manque une poubelle à verre près de la plage.", lesPoubelles); // null : aucune poubelle précise
        }

        Scene scene = new Scene(new PageConnexion(lesUsers, lesPoubelles, lesSignalements), 1200, 760); // la page de connexion, dans 1200 x 760 pixels
        scene.getStylesheets().add(getClass().getResource("style.css").toExternalForm()); // l'apparence, écrite dans style.css

        fenetre.setTitle("Toong");                                        // le titre de la fenêtre
        fenetre.getIcons().add(new Image(getClass().getResource("logo.png").toExternalForm())); // l'icône dans la barre des tâches
        fenetre.setScene(scene);                                          // on met le contenu dans la fenêtre
        fenetre.setMinWidth(1100);                                        // largeur minimale
        fenetre.setMinHeight(700);                                        // hauteur minimale
        fenetre.show();                                                   // on affiche la fenêtre
    }

    // Quelques poubelles de Carthage et de Sidi Bou Saïd, pour que l'application ne soit pas vide au premier lancement.
    // creer() renvoie la poubelle créée : on peut donc régler son remplissage directement à la suite.
    private void creerPoubellesDemo(poubelles liste) {
        //          type          litres  code       longitude  latitude
        liste.creer("PLASTIQUE",   240,   "SBS-001", 10.3472,   36.8705).setTauxRemplissage(45);
        liste.creer("VERRE",       360,   "SBS-002", 10.3514,   36.8702).setTauxRemplissage(30);
        liste.creer("ORGANIQUE",   240,   "SBS-003", 10.3444,   36.8693).setTauxRemplissage(85);
        liste.creer("RESIDUELLE",  660,   "SBS-004", 10.3424,   36.8703).setTauxRemplissage(60);
        liste.creer("PAPIER",      360,   "SBS-005", 10.3472,   36.8658).setTauxRemplissage(20);
        liste.creer("PAPIER",      240,   "CAR-002", 10.3351,   36.8625).setTauxRemplissage(92);
        liste.creer("DANGEREUX",   120,   "CAR-005", 10.3218,   36.8471).setTauxRemplissage(100);
        liste.creer("RESIDUELLE", 1100,   "CAR-006", 10.3235,   36.8425).setTauxRemplissage(15);

        liste.trouverParCode("SBS-003").planifierVidage(45); // le camion passera dans 45 minutes
        liste.trouverParCode("CAR-002").planifierVidage(90); // et dans 1 h 30 pour celle-ci
        liste.trouverParCode("CAR-006").setHorsService(true); // celle-ci est cassée
        liste.enregistrer();                                  // on enregistre ces réglages dans poubelles.json
    }

    public static void main(String[] args) {
        launch(args); // démarre JavaFX, qui ouvre la fenêtre puis appelle start()
    }
}
