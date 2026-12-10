package com.ecotri.vue;

import com.ecotri.dao.UtilisateurDao;
import com.ecotri.modele.Utilisateur;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

public class DialogueConnexion extends Dialog<Utilisateur> {
    private Utilisateur connecte;

    public DialogueConnexion(UtilisateurDao utilisateurDao) {
        setTitle("EcoTri · Connexion");
        setHeaderText("Espace administrateur");

        TextField identifiant = new TextField();
        identifiant.setPromptText("Identifiant");
        identifiant.getStyleClass().add("champ");
        PasswordField motDePasse = new PasswordField();
        motDePasse.setPromptText("Mot de passe");
        motDePasse.getStyleClass().add("champ");
        Label erreur = new Label();
        erreur.getStyleClass().add("message-erreur");

        VBox contenu = new VBox(10, identifiant, motDePasse, erreur);
        contenu.setPrefWidth(320);
        getDialogPane().setContent(contenu);
        getDialogPane().getStylesheets().add(DialogueConnexion.class.getResource("/com/ecotri/style.css").toExternalForm());

        ButtonType seConnecter = new ButtonType("Se connecter", ButtonBar.ButtonData.OK_DONE);
        getDialogPane().getButtonTypes().addAll(seConnecter, new ButtonType("Annuler", ButtonBar.ButtonData.CANCEL_CLOSE));
        Button bouton = (Button) getDialogPane().lookupButton(seConnecter);
        bouton.getStyleClass().add("bouton-principal");
        // Le dialogue reste ouvert tant que les identifiants d'un administrateur ne sont pas valides
        bouton.addEventFilter(ActionEvent.ACTION, e -> {
            connecte = utilisateurDao.authentifier(identifiant.getText().trim(), motDePasse.getText())
                    .filter(Utilisateur::estAdministrateur)
                    .orElse(null);
            if (connecte == null) {
                erreur.setText("Identifiant ou mot de passe incorrect.");
                e.consume();
            }
        });
        setResultConverter(type -> type == seConnecter ? connecte : null);
        Platform.runLater(identifiant::requestFocus);
    }
}
