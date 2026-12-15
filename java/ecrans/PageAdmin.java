package ecrans; // le code JavaFX de Toong est rangé dans le package « ecrans »

import javafx.scene.control.Button;       // un bouton
import javafx.scene.control.Label;        // un texte affiché à l'écran
import javafx.scene.image.ImageView;      // affiche une image
import javafx.scene.layout.BorderPane;    // découpe la page en zones : gauche, centre, haut, bas, droite
import javafx.scene.layout.Priority;      // dit quel élément prend la place libre
import javafx.scene.layout.Region;        // une zone vide
import javafx.scene.layout.StackPane;     // pose ses éléments les uns sur les autres
import javafx.scene.layout.VBox;          // range ses éléments de haut en bas

import models.poubelles;                   // la liste des poubelles
import models.persons.admin;               // l'administrateur connecté
import models.persons.users;               // la liste des comptes
import models.signalements.signalements;   // la liste des signalements

// La page de l'administrateur.
// À gauche : le menu vert. Au centre : l'écran choisi dans le menu (poubelles ou signalements).
public class PageAdmin extends BorderPane {

    private admin lAdmin;                    // l'administrateur connecté
    private users lesUsers;                  // la liste des comptes
    private poubelles lesPoubelles;          // la liste des poubelles
    private signalements lesSignalements;    // la liste des signalements

    private Button boutonPoubelles = new Button("Poubelles");       // le bouton du menu qui ouvre l'écran des poubelles
    private Button boutonSignalements = new Button("Signalements"); // le bouton du menu qui ouvre l'écran des signalements

    public PageAdmin(admin lAdmin, users lesUsers, poubelles lesPoubelles, signalements lesSignalements) {
        this.lAdmin = lAdmin;                     // on garde tout ce dont les écrans auront besoin
        this.lesUsers = lesUsers;
        this.lesPoubelles = lesPoubelles;
        this.lesSignalements = lesSignalements;

        setLeft(creerMenu());   // le menu dans la zone de gauche
        afficherPoubelles();    // au départ, on affiche l'écran des poubelles
    }

    // Le menu vert à gauche : le logo, les boutons des écrans, puis l'administrateur et la déconnexion.
    private VBox creerMenu() {
        ImageView logo = new ImageView(getClass().getResource("logo.png").toExternalForm()); // le logo de Toong
        logo.setFitWidth(30);                         // affiché en 30 x 30 pixels
        logo.setFitHeight(30);
        StackPane boiteLogo = new StackPane(logo);    // le logo posé dans un carré blanc
        boiteLogo.getStyleClass().add("logo-boite");
        boiteLogo.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE); // le carré garde sa taille

        Label nom = new Label("T O O N G");           // le nom de l'application
        nom.getStyleClass().add("menu-nom");
        Label espace = new Label("ESPACE ADMINISTRATEUR");
        espace.getStyleClass().add("menu-sourcil");

        boutonPoubelles.getStyleClass().add("menu-bouton");
        boutonPoubelles.setMaxWidth(Double.MAX_VALUE);           // le bouton prend toute la largeur du menu
        boutonPoubelles.setOnAction(e -> afficherPoubelles());   // au clic : l'écran des poubelles

        boutonSignalements.getStyleClass().add("menu-bouton");
        boutonSignalements.setMaxWidth(Double.MAX_VALUE);
        boutonSignalements.setOnAction(e -> afficherSignalements()); // au clic : l'écran des signalements

        Region vide = new Region();                   // une zone vide qui pousse la suite tout en bas du menu
        VBox.setVgrow(vide, Priority.ALWAYS);         // elle prend toute la hauteur libre

        Label nomAdmin = new Label(lAdmin.getPrenom() + " " + lAdmin.getNom()); // le nom de l'administrateur connecté
        nomAdmin.getStyleClass().add("menu-admin");
        Label email = new Label(lAdmin.getEmail());   // et son adresse email
        email.getStyleClass().add("menu-email");

        Button deconnexion = new Button("Se déconnecter");
        deconnexion.getStyleClass().add("menu-deconnexion");
        deconnexion.setMaxWidth(Double.MAX_VALUE);
        deconnexion.setOnAction(e -> seDeconnecter()); // au clic : retour à la page de connexion

        VBox menu = new VBox(6, boiteLogo, nom, espace, boutonPoubelles, boutonSignalements,
                vide, nomAdmin, email, deconnexion);  // tous les éléments du menu, de haut en bas
        menu.getStyleClass().add("menu");             // fond vert forêt
        return menu;
    }

    // Affiche l'écran des poubelles au centre de la page.
    private void afficherPoubelles() {
        setCenter(new SectionPoubelles(lAdmin, lesPoubelles)); // un nouvel écran, construit avec les données à jour
        choisirMenu(boutonPoubelles);                          // on colore le bouton de cet écran dans le menu
    }

    // Affiche l'écran des signalements au centre de la page.
    private void afficherSignalements() {
        setCenter(new SectionSignalements(lAdmin, lesUsers, lesSignalements));
        choisirMenu(boutonSignalements);
    }

    // Colore en menthe le bouton de l'écran affiché, et remet l'autre bouton normal.
    private void choisirMenu(Button actif) {
        boutonPoubelles.getStyleClass().remove("menu-actif");    // on enlève la couleur aux deux boutons...
        boutonSignalements.getStyleClass().remove("menu-actif");
        actif.getStyleClass().add("menu-actif");                 // ...puis on la donne au bouton choisi
    }

    // Retour à la page de connexion.
    private void seDeconnecter() {
        // getScene() : le contenu de la fenêtre ; setRoot() remplace la page affichée par une autre
        getScene().setRoot(new PageConnexion(lesUsers, lesPoubelles, lesSignalements));
    }
}
