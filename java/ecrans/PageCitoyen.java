package ecrans; // le code JavaFX de Toong est rangé dans le package « ecrans »

import javafx.scene.control.Button;       // un bouton
import javafx.scene.control.Label;        // un texte affiché à l'écran
import javafx.scene.image.ImageView;      // affiche une image
import javafx.scene.layout.BorderPane;    // découpe la page en zones : gauche, centre, haut, bas, droite
import javafx.scene.layout.Priority;      // dit quel élément prend la place libre
import javafx.scene.layout.Region;        // une zone vide
import javafx.scene.layout.StackPane;     // pose ses éléments les uns sur les autres
import javafx.scene.layout.VBox;          // range ses éléments de haut en bas
import javafx.scene.shape.Circle;         // un rond

import models.chatbot.Assistant;           // l'assistant, qui répond aux questions sur le tri
import models.poubelles;                   // la liste des poubelles
import models.persons.user;                // le citoyen connecté
import models.persons.users;               // la liste des comptes
import models.signalements.signalements;   // la liste des signalements

// La page du citoyen.
// À gauche : le menu vert. Au centre : l'écran choisi dans le menu (la carte, les signalements ou l'assistant).
public class PageCitoyen extends BorderPane {

    private user compte;                     // le citoyen connecté
    private users lesUsers;                  // la liste des comptes
    private poubelles lesPoubelles;          // la liste des poubelles
    private signalements lesSignalements;    // la liste des signalements

    private Assistant assistant = new Assistant(); // l'assistant de ce citoyen, avec sa conversation
    private EcranAssistant ecranAssistant;   // son écran (null tant que le citoyen ne l'a pas ouvert)

    private Button boutonCarte = new Button("Carte");               // le bouton du menu qui ouvre la carte
    private Button boutonSignalements = new Button("Signalements"); // le bouton du menu qui ouvre l'écran des signalements
    private Button boutonAssistant = new Button("Assistant");       // le bouton du menu qui ouvre l'assistant
    private VBox legende = new VBox(8);      // la légende des couleurs, à 8 pixels d'écart

    public PageCitoyen(user compte, users lesUsers, poubelles lesPoubelles, signalements lesSignalements) {
        this.compte = compte;                // on garde tout ce dont les écrans auront besoin
        this.lesUsers = lesUsers;
        this.lesPoubelles = lesPoubelles;
        this.lesSignalements = lesSignalements;

        setLeft(creerMenu());   // le menu dans la zone de gauche
        afficherCarte();        // au départ, on affiche la carte
    }

    // Le menu vert à gauche : le logo, les boutons des écrans, la légende, puis le citoyen et la déconnexion.
    private VBox creerMenu() {
        ImageView logo = new ImageView(getClass().getResource("logo.png").toExternalForm()); // le logo de Toong
        logo.setFitWidth(30);                         // affiché en 30 x 30 pixels
        logo.setFitHeight(30);
        StackPane boiteLogo = new StackPane(logo);    // le logo posé dans un carré blanc
        boiteLogo.getStyleClass().add("logo-boite");
        boiteLogo.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE); // le carré garde sa taille

        Label nom = new Label("T O O N G");           // le nom de l'application
        nom.getStyleClass().add("menu-nom");
        Label espace = new Label("ESPACE CITOYEN");
        espace.getStyleClass().add("menu-sourcil");

        boutonCarte.getStyleClass().add("menu-bouton");
        boutonCarte.setMaxWidth(Double.MAX_VALUE);               // le bouton prend toute la largeur du menu
        boutonCarte.setOnAction(e -> afficherCarte());           // au clic : la carte

        boutonSignalements.getStyleClass().add("menu-bouton");
        boutonSignalements.setMaxWidth(Double.MAX_VALUE);
        boutonSignalements.setOnAction(e -> afficherSignalements()); // au clic : l'écran des signalements

        boutonAssistant.getStyleClass().add("menu-bouton");
        boutonAssistant.setMaxWidth(Double.MAX_VALUE);
        boutonAssistant.setOnAction(e -> afficherAssistant());       // au clic : l'assistant

        // La légende : la couleur de chaque type de poubelle.
        // Deux tableaux de même taille : la case i du premier va avec la case i du second.
        String[] types = {"Papier et carton", "Plastique et métal", "Verre", "Organique", "Dangereux", "Résiduel"};
        String[] couleurs = {"couleur-bleu", "couleur-jaune", "couleur-vert", "couleur-marron", "couleur-rouge", "couleur-grise"};

        Label titreLegende = new Label("LÉGENDE");
        titreLegende.getStyleClass().add("menu-sourcil");
        legende.getStyleClass().add("legende-boite");
        legende.getChildren().add(titreLegende);      // la légende commence par son titre
        for (int i = 0; i < types.length; i++) {      // pour chaque type (i = 0, 1, 2... jusqu'à 5)
            Circle rond = new Circle(6);              // un rond...
            rond.getStyleClass().add(couleurs[i]);    // ...de la couleur du type (définie dans style.css)
            Label ligne = new Label(types[i], rond);  // le rond devant le nom du type
            ligne.getStyleClass().add("legende");
            legende.getChildren().add(ligne);
        }
        Label aide = new Label("Un rond pâle : poubelle pleine ou hors service. Cliquez sur un rond pour la voir.");
        aide.setWrapText(true);                       // le texte revient à la ligne dans la largeur du menu
        aide.getStyleClass().add("legende-aide");
        legende.getChildren().add(aide);              // la phrase d'aide, sous les couleurs

        Region vide = new Region();                   // une zone vide qui pousse la suite tout en bas du menu
        VBox.setVgrow(vide, Priority.ALWAYS);         // elle prend toute la hauteur libre

        Label nomCitoyen = new Label(compte.getPrenom() + " " + compte.getNom()); // le nom du citoyen connecté
        nomCitoyen.getStyleClass().add("menu-admin");
        Label email = new Label(compte.getEmail());   // et son adresse email
        email.getStyleClass().add("menu-email");

        Button deconnexion = new Button("Se déconnecter");
        deconnexion.getStyleClass().add("menu-deconnexion");
        deconnexion.setMaxWidth(Double.MAX_VALUE);
        deconnexion.setOnAction(e -> seDeconnecter()); // au clic : retour à la page de connexion

        VBox menu = new VBox(6, boiteLogo, nom, espace, boutonCarte, boutonSignalements, boutonAssistant,
                legende, vide, nomCitoyen, email, deconnexion); // tous les éléments du menu, de haut en bas
        menu.getStyleClass().add("menu");             // fond vert forêt
        return menu;
    }

    // Affiche la carte au centre de la page.
    private void afficherCarte() {
        setCenter(new SectionCarte(lesPoubelles)); // une nouvelle carte, construite avec les données à jour
        legende.setVisible(true);                  // la légende explique les couleurs de la carte
        choisirMenu(boutonCarte);                  // on colore le bouton de cet écran dans le menu
    }

    // Affiche l'écran des signalements au centre de la page.
    private void afficherSignalements() {
        setCenter(new SectionSignaler(compte, lesPoubelles, lesSignalements));
        legende.setVisible(false);                 // sans la carte, la légende ne sert pas : on la cache
        choisirMenu(boutonSignalements);
    }

    // Affiche l'assistant au centre de la page.
    private void afficherAssistant() {
        if (ecranAssistant == null) {              // première ouverture : on prépare l'assistant
            assistant.demarrer();                  // démarre le programme Python
            getScene().getWindow().setOnHidden(e -> assistant.arreter()); // il s'arrêtera quand la fenêtre sera fermée
            ecranAssistant = new EcranAssistant(assistant);
        }
        setCenter(ecranAssistant);                 // toujours le même écran : la conversation est gardée
        legende.setVisible(false);
        choisirMenu(boutonAssistant);
    }

    // Colore en menthe le bouton de l'écran affiché, et remet les autres boutons normaux.
    private void choisirMenu(Button actif) {
        boutonCarte.getStyleClass().remove("menu-actif");        // on enlève la couleur aux trois boutons...
        boutonSignalements.getStyleClass().remove("menu-actif");
        boutonAssistant.getStyleClass().remove("menu-actif");
        actif.getStyleClass().add("menu-actif");                 // ...puis on la donne au bouton choisi
    }

    // Retour à la page de connexion.
    private void seDeconnecter() {
        assistant.arreter(); // la conversation est finie : on arrête le programme Python
        getScene().setRoot(new PageConnexion(lesUsers, lesPoubelles, lesSignalements)); // remplace la page affichée
    }
}
