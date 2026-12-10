package com.ecotri.vue;

import com.ecotri.dao.UtilisateurDao;
import com.ecotri.modele.Utilisateur;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.SVGPath;

import java.util.function.Consumer;

public class EnTete extends VBox {
    private final Label statut = new Label();
    private final Button connexion = new Button();
    private final Consumer<Utilisateur> surConnexion;
    private Utilisateur utilisateur;

    public EnTete(String page, Consumer<Utilisateur> surConnexion) {
        this.surConnexion = surConnexion;

        SVGPath feuille = new SVGPath();
        feuille.setContent("M6 18C6 10 11 5 19 5c0 8-5 13-13 13zM6 18l6-6");
        feuille.getStyleClass().add("logo-dessin");
        StackPane logo = new StackPane(feuille);
        logo.getStyleClass().add("logo");

        Label nom = new Label("EcoTri");
        nom.getStyleClass().add("nom-app");
        Label sousTitre = new Label("Tri sélectif · Carthage – Sidi Bou Saïd");
        sousTitre.getStyleClass().add("sous-titre");

        Region separateur = new Region();
        separateur.getStyleClass().add("separateur");
        Label titrePage = new Label(page);
        titrePage.getStyleClass().add("page");

        Region espace = new Region();
        HBox.setHgrow(espace, Priority.ALWAYS);
        Region point = new Region();
        point.getStyleClass().add("point-statut");
        statut.setGraphic(point);

        connexion.getStyleClass().add("bouton-secondaire");
        connexion.setOnAction(e -> {
            if (utilisateur != null) {
                connecter(null);
                return;
            }
            DialogueConnexion dialogue = new DialogueConnexion(new UtilisateurDao());
            dialogue.initOwner(getScene().getWindow());
            dialogue.showAndWait().ifPresent(this::connecter);
        });

        HBox barre = new HBox(12, logo, new VBox(nom, sousTitre), separateur, titrePage, espace, statut, connexion);
        barre.getStyleClass().add("entete");
        Region bande = new Region();
        bande.getStyleClass().add("bande");
        getChildren().addAll(barre, bande);
        connecter(null);
    }

    private void connecter(Utilisateur u) {
        utilisateur = u;
        statut.setText(u == null ? "Démo · données locales" : u.getNom() + " · " + u.getRole().getLibelle());
        statut.getStyleClass().setAll("label", u == null ? "pastille-demo" : "pastille-admin");
        connexion.setText(u == null ? "Connexion admin" : "Déconnexion");
        surConnexion.accept(u);
    }
}
