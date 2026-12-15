package ecrans; // le code JavaFX de Toong est rangé dans le package « ecrans »

import java.time.format.DateTimeFormatter;   // transforme une date en texte, dans le format qu'on choisit
import java.util.List;                        // le type « liste »

import javafx.geometry.Pos;                   // les positions : à gauche, au centre...
import javafx.scene.control.Button;           // un bouton
import javafx.scene.control.Label;            // un texte affiché à l'écran
import javafx.scene.control.ScrollPane;       // une zone qu'on peut faire défiler
import javafx.scene.control.TextField;        // un champ de saisie
import javafx.scene.layout.HBox;              // range ses éléments de gauche à droite
import javafx.scene.layout.Priority;          // dit quel élément prend la place libre
import javafx.scene.layout.Region;            // une zone vide
import javafx.scene.layout.VBox;              // range ses éléments de haut en bas
import javafx.scene.shape.Circle;             // un rond

import javafx.application.Platform;
import models.chatbot.Rapport;
import models.persons.admin;                  // l'administrateur, qui répond aux signalements
import models.persons.user;                   // un compte
import models.persons.users;                  // la liste des comptes
import models.signalements.signalement;       // un signalement
import models.signalements.signalements;      // la liste des signalements

// L'écran « Signalements » de l'administrateur.
// Chaque signalement envoyé par un citoyen est affiché dans une carte.
// S'il est en attente, l'administrateur écrit une réponse puis le valide ou le rejette.
public class SectionSignalements extends VBox {

    private admin lAdmin;                    // l'administrateur connecté
    private users lesUsers;                  // la liste des comptes, pour retrouver le nom du citoyen
    private signalements lesSignalements;    // la liste des signalements

    private Label resume = new Label();      // le texte sous le titre : nombre en attente...
    private VBox cartes = new VBox(12);      // les cartes des signalements, à 12 pixels d'écart

    private Button boutonRapport = new Button("Générer un rapport"); // demande le rapport à l'IA
    private VBox panneauRapport = new VBox(10);   // le rapport (vide tant qu'on n'a pas cliqué)

    // Le format des dates : 15/12/2026 à 14:30 (le « à » est entre apostrophes car c'est du texte, pas un code de date)
    private DateTimeFormatter format = DateTimeFormatter.ofPattern("dd/MM/yyyy 'à' HH:mm");

    public SectionSignalements(admin lAdmin, users lesUsers, signalements lesSignalements) {
        super(20);                           // appelle le constructeur de VBox : 20 pixels entre l'en-tête et la liste
        this.lAdmin = lAdmin;
        this.lesUsers = lesUsers;
        this.lesSignalements = lesSignalements;

        Circle puce = new Circle(7);         // le petit rond menthe devant le titre
        puce.getStyleClass().add("puce");
        Label titre = new Label("Signalements", puce);
        titre.getStyleClass().add("titre");
        resume.getStyleClass().add("chapeau");

        ScrollPane defilement = new ScrollPane(cartes); // si les cartes dépassent l'écran, on peut les faire défiler
        defilement.setFitToWidth(true);                 // les cartes prennent toute la largeur
        VBox.setVgrow(defilement, Priority.ALWAYS);     // la liste prend toute la hauteur sous le titre

        boutonRapport.getStyleClass().add("bouton");
        boutonRapport.setOnAction(e -> genererRapport());
        panneauRapport.getStyleClass().add("panneau");

        Region espace = new Region();                   // pousse le bouton tout à droite
        HBox.setHgrow(espace, Priority.ALWAYS);
        HBox entete = new HBox(12, new VBox(4, titre, resume), espace, boutonRapport);
        entete.setAlignment(Pos.CENTER_LEFT);

        getChildren().addAll(entete, defilement);
        getStyleClass().add("papier");                  // fond de papier, comme le cahier

        afficher();                                     // on remplit la liste
    }

    // Refait toutes les cartes : d'abord les signalements en attente, puis ceux déjà traités.
    private void afficher() {
        cartes.getChildren().clear();                  // on enlève les anciennes cartes
        if (!panneauRapport.getChildren().isEmpty()) {
            cartes.getChildren().add(panneauRapport);  // le rapport reste en haut de la liste
        }
        List<signalement> liste = lesSignalements.getListe();

        for (signalement s : liste) {                  // 1er passage : ceux en attente
            if (s.getStatut().equals("EN_ATTENTE")) {
                cartes.getChildren().add(creerCarte(s));
            }
        }
        for (signalement s : liste) {                  // 2e passage : ceux déjà traités
            if (!s.getStatut().equals("EN_ATTENTE")) { // ! : « n'est pas »
                cartes.getChildren().add(creerCarte(s));
            }
        }
        if (liste.isEmpty()) {
            cartes.getChildren().add(new Label("Aucun signalement pour le moment."));
        }

        resume.setText(lesSignalements.enAttente().size() + " en attente · " + liste.size() + " au total");
    }

    // Demande le rapport à l'IA et l'affiche au-dessus des signalements.
    private void genererRapport() {
        Label titre = new Label("Rapport de l'IA");
        titre.getStyleClass().add("fiche-titre");
        Label texte = new Label("Rédaction en cours...");
        texte.setWrapText(true);
        panneauRapport.getChildren().setAll(titre, texte);
        afficher();
        boutonRapport.setDisable(true);                // pas de deuxième clic pendant l'attente

        Thread fil = new Thread(() -> {                // un fil à part : l'écran ne se bloque pas
            String rapport = EcranAssistant.nettoyer(new Rapport().generer());
            Platform.runLater(() -> {                  // seul le fil de JavaFX peut modifier l'écran
                texte.setText(rapport);
                boutonRapport.setDisable(false);
            });
        });
        fil.setDaemon(true);                           // ce fil s'arrête avec l'application
        fil.start();
    }

    // La carte d'un signalement.
    private VBox creerCarte(signalement s) {
        Label numero = new Label("Signalement n° " + s.getId());
        numero.getStyleClass().add("ligne-code");

        Region espace = new Region();                  // pousse le statut tout à droite
        HBox.setHgrow(espace, Priority.ALWAYS);
        HBox tete = new HBox(10, numero, espace, badgeStatut(s));
        tete.setAlignment(Pos.CENTER_LEFT);

        // Qui a écrit le signalement : on cherche le compte à partir de son identifiant
        String auteur;
        user u = lesUsers.trouverParId(s.getIdUser());
        if (u == null) {                               // compte introuvable (supprimé par exemple)
            auteur = s.getIdUser();                    // on affiche seulement l'identifiant
        } else {
            auteur = u.getPrenom() + " " + u.getNom();
        }

        // Quelle poubelle est concernée (aucune pour un signalement général)
        String sujet;
        if (s.getCodePoubelle() == null) {
            sujet = "Signalement général";
        } else {
            sujet = "Poubelle " + s.getCodePoubelle();
        }

        Label details = new Label(auteur + " · " + sujet + " · " + s.getDate().format(format)); // format() : la date en texte
        details.getStyleClass().add("texte-discret");

        Label description = new Label(s.getDescription()); // le texte écrit par le citoyen
        description.setWrapText(true);

        VBox carte = new VBox(10, tete, details, description);
        carte.getStyleClass().add("panneau");          // fond blanc et bordure, comme une carte

        if (s.getStatut().equals("EN_ATTENTE")) {      // pas encore traité : on ajoute la zone de réponse
            TextField reponse = new TextField();
            reponse.setPromptText("Votre réponse au citoyen");
            reponse.getStyleClass().add("champ");
            HBox.setHgrow(reponse, Priority.ALWAYS);   // le champ prend la place qui reste à côté des boutons

            Button valider = new Button("Valider");
            valider.getStyleClass().add("bouton");
            valider.setOnAction(e -> traiter(s, true, reponse.getText()));  // true : on accepte

            Button rejeter = new Button("Rejeter");
            rejeter.getStyleClass().add("bouton-secondaire");
            rejeter.setOnAction(e -> traiter(s, false, reponse.getText())); // false : on rejette

            carte.getChildren().add(new HBox(8, reponse, valider, rejeter));
        } else {                                       // déjà traité : on affiche la réponse donnée
            Label reponse = new Label("Réponse : " + s.getReponse());
            reponse.setWrapText(true);
            reponse.setMaxWidth(Double.MAX_VALUE);
            reponse.getStyleClass().add("note");       // encadré vert, comme les notes du cahier
            carte.getChildren().add(reponse);
        }
        return carte;
    }

    // Le badge coloré qui affiche le statut d'un signalement.
    // « static » : l'écran du citoyen peut aussi l'utiliser, en écrivant SectionSignalements.badgeStatut(s).
    static Label badgeStatut(signalement s) {
        String texte = switch (s.getStatut()) {        // le switch choisit le texte selon le statut
            case "EN_ATTENTE" -> "En attente";
            case "VALIDE" -> "Validé";
            default -> "Rejeté";                       // le seul statut restant : "REJETE"
        };
        Label badge = new Label(texte);
        badge.getStyleClass().addAll("badge", "statut-" + s.getStatut()); // ex. "statut-VALIDE" : la couleur est dans le CSS
        return badge;
    }

    // L'administrateur valide (valide = true) ou rejette (valide = false) un signalement.
    private void traiter(signalement s, boolean valide, String reponse) {
        if (reponse.isBlank()) {                       // rien n'a été écrit : on met une réponse par défaut
            if (valide) {
                reponse = "Merci, nous nous en occupons.";
            } else {
                reponse = "Ce signalement n'a pas été retenu.";
            }
        }
        lAdmin.traiter(lesSignalements, s, valide, reponse.trim()); // change le statut et enregistre le fichier
        afficher();                                    // on refait les cartes : celle-ci passe dans les « traités »
    }
}
