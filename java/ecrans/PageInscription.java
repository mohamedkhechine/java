package ecrans; // le code JavaFX de Toong est rangé dans le package « ecrans »

import javafx.geometry.Pos;                 // les positions : en bas à droite, au centre...
import javafx.scene.control.Button;         // un bouton
import javafx.scene.control.Label;          // un texte affiché à l'écran
import javafx.scene.control.PasswordField;  // un champ de saisie qui cache ce qu'on tape
import javafx.scene.control.TextField;      // un champ de saisie
import javafx.scene.layout.HBox;            // range ses éléments de gauche à droite
import javafx.scene.layout.Priority;        // dit quel élément prend la place libre
import javafx.scene.layout.Region;          // utilisé ici pour sa constante USE_PREF_SIZE
import javafx.scene.layout.StackPane;       // pose ses éléments les uns sur les autres
import javafx.scene.layout.VBox;            // range ses éléments de haut en bas
import javafx.scene.shape.Circle;           // un rond

import models.poubelles;                  // la liste des poubelles
import models.persons.user;               // un compte
import models.persons.users;              // la liste des comptes, où le nouveau compte est ajouté
import models.signalements.signalements;  // la liste des signalements

// La page d'inscription, ouverte depuis la page de connexion.
// Elle crée seulement des comptes citoyens : un administrateur ne peut pas s'inscrire ici.
public class PageInscription extends HBox {

    private users lesUsers;                                    // la liste des comptes
    private poubelles lesPoubelles;                            // transmise à la page suivante
    private signalements lesSignalements;                      // transmise à la page suivante
    private TextField prenom = new TextField();
    private TextField nom = new TextField();
    private TextField email = new TextField();
    private PasswordField motDePasse = new PasswordField();
    private PasswordField confirmation = new PasswordField();  // le mot de passe, tapé une deuxième fois
    private Label message = new Label();                       // le message d'erreur sous les champs

    public PageInscription(users lesUsers, poubelles lesPoubelles, signalements lesSignalements) {
        this.lesUsers = lesUsers;
        this.lesPoubelles = lesPoubelles;
        this.lesSignalements = lesSignalements;
        getChildren().add(PageConnexion.creerCouverture()); // le même panneau vert que la page de connexion
        getChildren().add(creerFormulaire());
    }

    // Partie droite : la carte avec le formulaire d'inscription.
    private StackPane creerFormulaire() {
        Circle puce = new Circle(7);                        // le petit rond menthe devant le titre
        puce.getStyleClass().add("puce");
        Label titre = new Label("Créer un compte", puce);
        titre.getStyleClass().add("titre");
        Label chapeau = new Label("Pour les habitants de Carthage et Sidi Bou Saïd.");
        chapeau.getStyleClass().add("chapeau");

        VBox champPrenom = champ("PRÉNOM", prenom, "Votre prénom");
        VBox champNom = champ("NOM", nom, "Votre nom");
        HBox.setHgrow(champPrenom, Priority.ALWAYS);        // les deux champs se partagent la largeur
        HBox.setHgrow(champNom, Priority.ALWAYS);

        message.setWrapText(true);                          // un long message revient à la ligne
        message.setMaxWidth(Double.MAX_VALUE);

        Button creer = new Button("Créer mon compte");
        creer.getStyleClass().add("bouton");
        creer.setMaxWidth(Double.MAX_VALUE);
        creer.setDefaultButton(true);                       // la touche Entrée déclenche aussi le bouton
        creer.setOnAction(e -> inscrire());

        Button retour = new Button("J'ai déjà un compte");
        retour.getStyleClass().add("bouton-secondaire");
        retour.setMaxWidth(Double.MAX_VALUE);
        retour.setOnAction(e -> getScene().setRoot(new PageConnexion(lesUsers, lesPoubelles, lesSignalements)));

        VBox carte = new VBox(14,
                new VBox(6, titre, chapeau),
                new HBox(12, champPrenom, champNom),
                champ("ADRESSE EMAIL", email, "exemple@toong.tn"),
                champ("MOT DE PASSE", motDePasse, "8 caractères au minimum"),
                champ("CONFIRMER LE MOT DE PASSE", confirmation, "Le même mot de passe"),
                message,
                new VBox(8, creer, retour));
        carte.getStyleClass().add("carte");
        carte.setMaxSize(440, Region.USE_PREF_SIZE);        // 440 pixels de large au plus, et la hauteur de son contenu

        StackPane zone = new StackPane(                     // les ronds d'abord, la carte par-dessus
                PageConnexion.rond(140, "rayures-vertes", Pos.BOTTOM_RIGHT, 80, 80),
                PageConnexion.rond(55, "rond-foret", Pos.BOTTOM_RIGHT, 40, -90),
                carte);
        zone.getStyleClass().add("papier");
        HBox.setHgrow(zone, Priority.ALWAYS);               // la partie droite prend toute la largeur restante
        return zone;
    }

    // Range un champ sous son nom. PasswordField hérite de TextField : la méthode marche pour les deux.
    private VBox champ(String titre, TextField champ, String exemple) {
        Label etiquette = new Label(titre);
        etiquette.getStyleClass().add("etiquette");
        champ.setPromptText(exemple);
        champ.getStyleClass().add("champ");
        return new VBox(6, etiquette, champ);
    }

    // Vérifie les champs, crée le compte, puis ouvre la page du citoyen.
    private void inscrire() {
        String adresse = email.getText().trim();            // trim() enlève les espaces au début et à la fin
        // [^@ ]+ : au moins un caractère qui n'est ni @ ni un espace. On vérifie donc la forme : texte@texte.texte
        if (!adresse.matches("[^@ ]+@[^@ ]+\\.[^@ ]+")) {
            afficherErreur("Écrivez une adresse email complète, par exemple nom@exemple.tn.");
            return;
        }
        if (!motDePasse.getText().equals(confirmation.getText())) {
            afficherErreur("Les deux mots de passe ne sont pas identiques.");
            confirmation.clear();
            return;
        }

        try {
            // Le rôle est écrit ici, dans le code : personne ne peut choisir d'être administrateur.
            user nouveau = lesUsers.creer("USER", lesUsers.prochainId(), nom.getText().trim(),
                    prenom.getText().trim(), adresse, motDePasse.getText());
            getScene().setRoot(new PageCitoyen(nouveau, lesUsers, lesPoubelles, lesSignalements)); // connecté tout de suite
        } catch (IllegalArgumentException e) {              // nom vide, mot de passe trop court ou email déjà utilisé
            afficherErreur(e.getMessage());
        }
    }

    // Affiche une erreur dans un cadre rouge, sous les champs.
    private void afficherErreur(String texte) {
        message.setText(texte);
        message.getStyleClass().setAll("label", "message-erreur");
    }
}
