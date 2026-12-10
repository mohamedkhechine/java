package com.ecotri;

import com.ecotri.chatbot.Assistant;
import com.ecotri.dao.FaitDao;
import com.ecotri.dao.PoubelleDao;
import com.ecotri.vue.EcranAssistant;
import com.ecotri.vue.EcranCarte;
import com.ecotri.vue.EnTete;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;

public class Main extends Application {

    @Override
    public void start(Stage stage) {
        EcranCarte carte = new EcranCarte(new PoubelleDao(), new FaitDao().trouverTous());
        BorderPane racine = new BorderPane(carte);
        // chatbot on the right: the Python RAG (ragmodel/server.py) runs in the background
        Assistant assistant = new Assistant();
        assistant.demarrer();
        stage.setOnHidden(e -> assistant.arreter());
        racine.setRight(new EcranAssistant(assistant));
        // Seul un administrateur connecté peut modifier les poubelles
        racine.setTop(new EnTete("Carte des poubelles", utilisateur -> carte.setAdministrateur(utilisateur != null)));

        Scene scene = new Scene(racine, 1200, 760);
        scene.getStylesheets().add(Main.class.getResource("style.css").toExternalForm());

        stage.setTitle("EcoTri · Carthage – Sidi Bou Saïd");
        stage.setScene(scene);
        stage.setMinWidth(900);
        stage.setMinHeight(600);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
