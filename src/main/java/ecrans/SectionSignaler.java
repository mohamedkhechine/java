package ecrans; // le code JavaFX de Toong est rangé dans le package « ecrans »

import java.time.format.DateTimeFormatter;   // transforme une date en texte, dans le format qu'on choisit
import java.util.List;                        // le type « liste »

import javafx.geometry.Pos;                   // les positions : à gauche, au centre...
import javafx.scene.control.Button;           // un bouton
import javafx.scene.control.ComboBox;         // une liste déroulante
import javafx.scene.control.Label;            // un texte affiché à l'écran
import javafx.scene.control.ScrollPane;       // une zone qu'on peut faire défiler
import javafx.scene.control.TextArea;         // un champ de saisie de plusieurs lignes
import javafx.scene.layout.HBox;              // range ses éléments de gauche à droite
import javafx.scene.layout.Priority;          // dit quel élément prend la place libre
import javafx.scene.layout.Region;            // une zone vide
import javafx.scene.layout.VBox;              // range ses éléments de haut en bas
import javafx.scene.shape.Circle;             // un rond

import models.poubelle;                       // une poubelle
import models.poubelles;                      // la liste des poubelles
import models.persons.user;                   // le citoyen, qui envoie les signalements
import models.signalements.signalement;       // un signalement
import models.signalements.signalements;      // la liste des signalements

// L'écran « Signalements » du citoyen.
// À gauche : les signalements qu'il a envoyés, avec la réponse de l'administrateur.
// À droite : le formulaire pour en envoyer un nouveau.
public class SectionSignaler extends VBox {

    // Le premier choix de la liste déroulante, pour un problème qui ne concerne pas une poubelle précise
    private static final String AUCUNE = "Aucune en particulier";

    private user compte;                     // le citoyen connecté
    private poubelles lesPoubelles;          // la liste des poubelles, pour choisir celle qui pose problème
    private signalements lesSignalements;    // la liste de tous les signalements

    private Label resume = new Label();      // le texte sous le titre : nombre de signalements envoyés
    private VBox cartes = new VBox(12);      // les cartes des signalements, à 12 pixels d'écart

    private ComboBox<String> choix = new ComboBox<>(); // la liste déroulante des poubelles
    private TextArea description = new TextArea();     // le champ où le citoyen décrit le problème
    private Label message = new Label();               // le message de réussite ou d'erreur, en bas du formulaire

    // Le format des dates : 15/12/2026 à 14:30 (le « à » est entre apostrophes car c'est du texte, pas un code de date)
    private DateTimeFormatter format = DateTimeFormatter.ofPattern("dd/MM/yyyy 'à' HH:mm");

    public SectionSignaler(user compte, poubelles lesPoubelles, signalements lesSignalements) {
        super(20);                           // appelle le constructeur de VBox : 20 pixels entre l'en-tête et le reste
        this.compte = compte;
        this.lesPoubelles = lesPoubelles;
        this.lesSignalements = lesSignalements;

        Circle puce = new Circle(7);         // le petit rond menthe devant le titre
        puce.getStyleClass().add("puce");
        Label titre = new Label("Mes signalements", puce);
        titre.getStyleClass().add("titre");
        resume.getStyleClass().add("chapeau");

        ScrollPane defilement = new ScrollPane(cartes); // si les cartes dépassent l'écran, on peut les faire défiler
        defilement.setFitToWidth(true);                 // les cartes prennent toute la largeur
        HBox.setHgrow(defilement, Priority.ALWAYS);     // la liste prend toute la largeur libre

        HBox corps = new HBox(20, defilement, creerFormulaire()); // la liste à gauche, le formulaire à droite
        VBox.setVgrow(corps, Priority.ALWAYS);          // le corps prend toute la hauteur sous le titre

        getChildren().addAll(new VBox(4, titre, resume), corps);
        getStyleClass().add("papier");                  // fond de papier, comme le cahier

        afficher();                                     // on remplit la liste
    }

    // Le formulaire d'un nouveau signalement : la poubelle, la description et le bouton « Envoyer ».
    private VBox creerFormulaire() {
        Label titre = new Label("Nouveau signalement");
        titre.getStyleClass().add("fiche-titre");

        Label nomChoix = new Label("POUBELLE");        // le nom du premier champ
        nomChoix.getStyleClass().add("etiquette");
        choix.getItems().add(AUCUNE);                  // le premier choix : aucune poubelle précise
        for (poubelle p : lesPoubelles.getListe()) {   // puis le code de chaque poubelle
            choix.getItems().add(p.getCode());
        }
        choix.setValue(AUCUNE);                        // le choix proposé au départ
        choix.setMaxWidth(Double.MAX_VALUE);           // la liste déroulante prend toute la largeur

        Label nomDescription = new Label("DESCRIPTION DU PROBLÈME"); // le nom du second champ
        nomDescription.getStyleClass().add("etiquette");
        description.setPromptText("ex. Le couvercle est cassé."); // l'exemple affiché quand le champ est vide
        description.setWrapText(true);                 // le texte revient à la ligne tout seul
        description.setPrefRowCount(5);                // le champ fait 5 lignes de haut
        description.getStyleClass().add("champ");

        Button envoyer = new Button("Envoyer");
        envoyer.getStyleClass().add("bouton");
        envoyer.setMaxWidth(Double.MAX_VALUE);
        envoyer.setOnAction(e -> envoyer());           // au clic : on envoie le signalement

        message.setWrapText(true);                     // un long message revient à la ligne
        message.setMaxWidth(Double.MAX_VALUE);         // son encadré prend toute la largeur du formulaire

        VBox formulaire = new VBox(14, titre, new VBox(6, nomChoix, choix),
                new VBox(6, nomDescription, description), envoyer, message); // tous les éléments, de haut en bas
        formulaire.getStyleClass().add("panneau");     // fond blanc et bordure, comme une carte
        formulaire.setMinWidth(340);                   // le formulaire fait toujours 340 pixels de large
        formulaire.setMaxWidth(340);
        formulaire.setMaxHeight(Region.USE_PREF_SIZE); // et la hauteur de son contenu
        return formulaire;
    }

    // Envoie le signalement écrit dans le formulaire.
    private void envoyer() {
        String code = choix.getValue();                // la poubelle choisie
        if (code.equals(AUCUNE)) {
            code = null;                               // null : le signalement ne concerne aucune poubelle précise
        }
        try {
            signalement s = compte.signaler(lesSignalements, lesPoubelles, code, description.getText().trim()); // crée et enregistre
            choix.setValue(AUCUNE);                    // on vide le formulaire, prêt pour un autre signalement
            description.clear();
            afficher();                                // le nouveau signalement apparaît dans la liste
            afficherMessage("Le signalement n° " + s.getId() + " a été envoyé. Merci !", "message-ok");
        } catch (IllegalArgumentException e) {         // le signalement a été refusé : la description est vide
            afficherMessage(e.getMessage(), "message-erreur"); // getMessage() : le texte de l'erreur
        }
    }

    // Refait toutes les cartes du citoyen, du signalement le plus récent au plus ancien.
    private void afficher() {
        cartes.getChildren().clear();                  // on enlève les anciennes cartes
        List<signalement> liste = lesSignalements.deUser(compte.getId()); // seulement les siens

        int enAttente = 0;                             // on compte ceux qui n'ont pas encore de réponse
        for (int i = liste.size() - 1; i >= 0; i--) {  // on part du dernier, le plus récent, jusqu'au premier
            signalement s = liste.get(i);
            cartes.getChildren().add(creerCarte(s));
            if (s.getStatut().equals("EN_ATTENTE")) enAttente++;
        }
        if (liste.isEmpty()) {
            cartes.getChildren().add(new Label("Vous n'avez envoyé aucun signalement."));
        }

        resume.setText(enAttente + " en attente · " + liste.size() + " au total");
    }

    // La carte d'un signalement : son numéro, son statut, le texte du citoyen et la réponse.
    private VBox creerCarte(signalement s) {
        Label numero = new Label("Signalement n° " + s.getId());
        numero.getStyleClass().add("ligne-code");

        Region espace = new Region();                  // pousse le statut tout à droite
        HBox.setHgrow(espace, Priority.ALWAYS);
        HBox tete = new HBox(10, numero, espace, SectionSignalements.badgeStatut(s)); // le même badge que chez l'administrateur
        tete.setAlignment(Pos.CENTER_LEFT);

        String sujet;                                  // quelle poubelle est concernée
        if (s.getCodePoubelle() == null) {
            sujet = "Signalement général";
        } else {
            sujet = "Poubelle " + s.getCodePoubelle();
        }
        Label details = new Label(sujet + " · " + s.getDate().format(format)); // format() : la date en texte
        details.getStyleClass().add("texte-discret");

        Label texte = new Label(s.getDescription());   // le texte écrit par le citoyen
        texte.setWrapText(true);

        VBox carte = new VBox(10, tete, details, texte);
        carte.getStyleClass().add("panneau");

        if (s.getReponse() != null) {                  // l'administrateur a répondu : on affiche sa réponse
            Label reponse = new Label("Réponse : " + s.getReponse());
            reponse.setWrapText(true);
            reponse.setMaxWidth(Double.MAX_VALUE);
            reponse.getStyleClass().add("note");       // encadré vert, comme les notes du cahier
            carte.getChildren().add(reponse);
        }
        return carte;
    }

    // Affiche un message sous le bouton. style vaut "message-ok" (encadré vert) ou "message-erreur" (encadré rouge).
    private void afficherMessage(String texte, String style) {
        message.setText(texte);
        message.getStyleClass().setAll("label", style); // remplace l'ancien style par le nouveau
    }
}
