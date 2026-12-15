package ecrans; // le code JavaFX de Toong est rangé dans le package « ecrans »

import javafx.geometry.Pos;                 // les positions : en haut à droite, au centre...
import javafx.scene.control.Button;         // un bouton
import javafx.scene.control.Label;          // un texte affiché à l'écran
import javafx.scene.control.PasswordField;  // un champ de saisie qui cache ce qu'on tape
import javafx.scene.control.TextField;      // un champ de saisie
import javafx.scene.image.ImageView;        // affiche une image
import javafx.scene.layout.HBox;            // range ses éléments de gauche à droite
import javafx.scene.layout.Priority;        // dit quel élément prend la place libre
import javafx.scene.layout.Region;          // utilisé ici pour sa constante USE_PREF_SIZE
import javafx.scene.layout.StackPane;       // pose ses éléments les uns sur les autres
import javafx.scene.layout.VBox;            // range ses éléments de haut en bas
import javafx.scene.shape.Circle;           // un rond

import models.poubelles;                  // la liste des poubelles
import models.persons.admin;              // un compte administrateur
import models.persons.user;               // un compte
import models.persons.users;              // la liste des comptes, qui vérifie l'email et le mot de passe
import models.signalements.signalements;  // la liste des signalements

// La page de connexion de Toong.
// À gauche : un panneau vert, dessiné comme la couverture du cahier de conception.
// À droite : une carte blanche avec le formulaire, posée sur un fond de papier.
public class PageConnexion extends HBox {

    private users lesUsers;                                  // la liste des comptes
    private poubelles lesPoubelles;                          // la liste des poubelles, transmise à la page suivante
    private signalements lesSignalements;                    // la liste des signalements, transmise à la page suivante
    private TextField email = new TextField();               // le champ « adresse email »
    private PasswordField motDePasse = new PasswordField();  // le champ « mot de passe »
    private Label message = new Label();                     // le message affiché sous les champs

    public PageConnexion(users lesUsers, poubelles lesPoubelles, signalements lesSignalements) {
        this.lesUsers = lesUsers;                 // on garde la liste des comptes pour la connexion
        this.lesPoubelles = lesPoubelles;         // et les deux autres listes, pour les donner à la page suivante
        this.lesSignalements = lesSignalements;
        getChildren().add(creerCouverture());     // on ajoute la partie gauche
        getChildren().add(creerFormulaire());     // puis la partie droite
    }

    // Partie gauche : le panneau vert avec le logo, le nom et le slogan.
    // « static » et sans « private » : la page d'inscription l'utilise aussi.
    static StackPane creerCouverture() {
        ImageView logo = new ImageView(PageConnexion.class.getResource("logo.png").toExternalForm()); // l'image logo.png, rangée à côté de cette classe
        logo.setFitWidth(44);                     // affichée en 44 pixels de large
        logo.setFitHeight(44);                    // et 44 pixels de haut
        StackPane boiteLogo = new StackPane(logo); // le logo posé au centre d'un carré blanc
        boiteLogo.getStyleClass().add("logo-boite");
        boiteLogo.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE); // le carré garde sa taille, sans s'étirer sur toute la largeur

        Label nom = new Label("T O O N G");            // JavaFX ne sait pas espacer les lettres : on met des espaces
        nom.getStyleClass().add("grand-titre");
        Label slogan = new Label("Nettoyer, c'est bien !\nNe pas salir, c'est encore mieux"); // \n : retour à la ligne
        slogan.setWrapText(true);                      // le texte revient aussi à la ligne s'il est trop long
        slogan.getStyleClass().add("manuscrit");       // écrit en lettres manuscrites, comme dans le cahier

        VBox titres = new VBox(10, nom, slogan);       // le nom, puis le slogan en dessous
        titres.setAlignment(Pos.CENTER_LEFT);           // centrés en hauteur
        VBox.setVgrow(titres, Priority.ALWAYS);         // ils prennent toute la hauteur sous le logo

        VBox contenu = new VBox(boiteLogo, titres);     // le logo en haut, les textes en dessous

        StackPane couverture = new StackPane(           // les ronds d'abord, le contenu par-dessus
                rond(170, "rond-sapin", Pos.TOP_RIGHT, 130, -150),
                rond(110, "rayures-blanches", Pos.TOP_RIGHT, 80, 70),
                rond(100, "rond-sombre", Pos.BOTTOM_LEFT, -150, 40),
                contenu);
        couverture.getStyleClass().add("couverture");   // fond vert forêt
        return couverture;
    }

    // Partie droite : la carte avec le formulaire de connexion.
    private StackPane creerFormulaire() {
        Circle puce = new Circle(7);                    // le petit rond menthe placé devant le titre
        puce.getStyleClass().add("puce");
        Label titre = new Label("Connexion", puce);     // le titre, avec le rond devant
        titre.getStyleClass().add("titre");
        Label chapeau = new Label("Connectez-vous avec votre adresse email.");
        chapeau.getStyleClass().add("chapeau");         // texte gris sous le titre

        Label etiquetteEmail = new Label("ADRESSE EMAIL");
        etiquetteEmail.getStyleClass().add("etiquette");
        email.setPromptText("exemple@toong.tn");        // texte gris affiché tant que le champ est vide
        email.getStyleClass().add("champ");

        Label etiquetteMotDePasse = new Label("MOT DE PASSE");
        etiquetteMotDePasse.getStyleClass().add("etiquette");
        motDePasse.setPromptText("Votre mot de passe");
        motDePasse.getStyleClass().add("champ");

        message.setWrapText(true);                      // un long message revient à la ligne
        message.setMaxWidth(Double.MAX_VALUE);          // le cadre du message prend toute la largeur de la carte

        Button bouton = new Button("Se connecter");
        bouton.getStyleClass().add("bouton");
        bouton.setMaxWidth(Double.MAX_VALUE);           // le bouton prend toute la largeur de la carte
        bouton.setDefaultButton(true);                  // la touche Entrée déclenche aussi le bouton
        bouton.setOnAction(e -> seConnecter());         // au clic, on appelle seConnecter()

        Button inscription = new Button("Créer un compte"); // pour un citoyen qui n'a pas encore de compte
        inscription.getStyleClass().add("bouton-secondaire");
        inscription.setMaxWidth(Double.MAX_VALUE);
        inscription.setOnAction(e -> getScene().setRoot(new PageInscription(lesUsers, lesPoubelles, lesSignalements)));

        VBox carte = new VBox(16,                       // les éléments de la carte, à 16 pixels d'écart
                new VBox(6, titre, chapeau),            // chaque champ est rangé sous son nom
                new VBox(6, etiquetteEmail, email),
                new VBox(6, etiquetteMotDePasse, motDePasse),
                message,
                new VBox(8, bouton, inscription));
        carte.getStyleClass().add("carte");             // fond blanc, bordure verte claire
        carte.setMaxSize(400, Region.USE_PREF_SIZE);    // 400 pixels de large au plus, et la hauteur de son contenu

        StackPane zone = new StackPane(                 // les ronds d'abord, la carte par-dessus, au centre
                rond(140, "rayures-vertes", Pos.BOTTOM_RIGHT, 80, 80),
                rond(55, "rond-foret", Pos.BOTTOM_RIGHT, 40, -90),
                carte);
        zone.getStyleClass().add("papier");             // fond crème qui imite le papier
        HBox.setHgrow(zone, Priority.ALWAYS);           // la partie droite prend toute la largeur restante
        return zone;
    }

    // Crée un rond décoratif, comme ceux du cahier.
    // rayon : sa taille en pixels ; style : sa classe CSS (sa couleur) ;
    // coin : l'endroit du panneau où il est posé ; x et y : son décalage depuis ce coin.
    // Un rond peut dépasser du bord : la partie qui dépasse ne se voit pas.
    static Circle rond(double rayon, String style, Pos coin, double x, double y) {
        Circle c = new Circle(rayon);
        c.getStyleClass().add(style);
        StackPane.setAlignment(c, coin);
        c.setTranslateX(x);                             // positif : vers la droite
        c.setTranslateY(y);                             // positif : vers le bas
        return c;
    }

    // Appelée par le bouton « Se connecter » ou par la touche Entrée.
    private void seConnecter() {
        String adresse = email.getText().trim();        // trim() enlève les espaces au début et à la fin
        String mdp = motDePasse.getText();

        if (adresse.isEmpty() || mdp.isEmpty()) {       // un des deux champs est vide
            afficherMessage("Veuillez remplir l'adresse email et le mot de passe.", "message-erreur");
            return;                                     // on s'arrête là
        }

        user u = lesUsers.connexion(adresse, mdp);      // le compte trouvé, ou null si l'email ou le mot de passe est faux
        if (u == null) {
            afficherMessage("Adresse email ou mot de passe incorrect.", "message-erreur");
            motDePasse.clear();                         // on vide le mot de passe pour un nouvel essai
            return;
        }

        if (u instanceof admin) {                       // instanceof : vrai si le compte est un administrateur
            // (admin) u : on indique à Java que ce compte est un admin, pour pouvoir le donner à la page admin.
            // getScene().setRoot(...) remplace la page affichée dans la fenêtre par la page admin.
            getScene().setRoot(new PageAdmin((admin) u, lesUsers, lesPoubelles, lesSignalements));
        } else {                                        // sinon, c'est un citoyen : on ouvre sa page
            getScene().setRoot(new PageCitoyen(u, lesUsers, lesPoubelles, lesSignalements));
        }
    }

    // Affiche un texte sous les champs.
    // style vaut "message-erreur" (cadre rouge) ou "message-ok" (cadre vert).
    private void afficherMessage(String texte, String style) {
        message.setText(texte);
        message.getStyleClass().setAll("label", style); // on remplace l'ancien style par le nouveau
    }
}
