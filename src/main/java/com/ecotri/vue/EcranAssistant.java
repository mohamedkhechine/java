package com.ecotri.vue;

import com.ecotri.chatbot.Assistant;
import javafx.concurrent.Task;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

/** Chat panel: the user types a question, the Assistant answers in a background thread. */
public class EcranAssistant extends VBox {
    private final Assistant assistant;
    private final VBox messages = new VBox(8);
    private final ScrollPane defilement = new ScrollPane(messages);
    private final TextField saisie = new TextField();
    private final Button envoyer = new Button("Envoyer");

    public EcranAssistant(Assistant assistant) {
        this.assistant = assistant;

        Label titre = new Label("Assistant EcoTri");
        titre.getStyleClass().add("titre");
        Label aide = new Label("Ex. : « Je suis près de Byrsa, où jeter du verre ? »");
        aide.getStyleClass().add("texte-discret");
        aide.setWrapText(true);

        messages.getStyleClass().add("chat-messages");
        defilement.setFitToWidth(true);
        defilement.getStyleClass().add("chat-defilement");
        VBox.setVgrow(defilement, Priority.ALWAYS);
        // always show the latest message
        messages.heightProperty().addListener((o, a, b) -> defilement.setVvalue(1.0));

        saisie.setPromptText("Votre question sur le tri…");
        saisie.getStyleClass().add("champ");
        HBox.setHgrow(saisie, Priority.ALWAYS);
        envoyer.getStyleClass().add("bouton-principal");
        envoyer.setOnAction(e -> envoyer());
        saisie.setOnAction(e -> envoyer());
        HBox barre = new HBox(8, saisie, envoyer);
        barre.setAlignment(Pos.CENTER);

        setSpacing(10);
        setPrefWidth(340);
        getStyleClass().add("panneau-chat");
        getChildren().addAll(titre, aide, defilement, barre);
        ajouter("Bonjour ! Dites-moi ce que vous voulez jeter et où vous êtes, "
                + "je vous indique la bonne poubelle.", false);
    }

    private void envoyer() {
        String question = saisie.getText().strip();
        if (question.isEmpty()) return;
        saisie.clear();
        ajouter(question, true);
        Label attente = ajouter("…", false);
        envoyer.setDisable(true);

        Task<String> tache = new Task<>() {
            @Override
            protected String call() {
                return assistant.repondre(question);   // network: off the JavaFX thread
            }
        };
        tache.setOnSucceeded(e -> {
            attente.setText(nettoyer(tache.getValue()));
            envoyer.setDisable(false);
        });
        tache.setOnFailed(e -> {
            attente.setText("Désolé, une erreur est survenue.");
            envoyer.setDisable(false);
        });
        Thread fil = new Thread(tache, "assistant");
        fil.setDaemon(true);
        fil.start();
    }

    /** Removes Markdown the model may still send (**, ###, >, tables) so the bubble reads cleanly. */
    static String nettoyer(String texte) {
        StringBuilder propre = new StringBuilder();
        for (String ligne : texte.strip().split("\\R")) {
            String l = ligne.strip();
            if (l.matches("^\\|?\\s*:?-{3,}.*")) continue;           // table separator |---|---|
            if (l.startsWith("|")) {                                  // table row -> "a · b · c"
                l = "• " + String.join(" · ", java.util.Arrays.stream(l.split("\\|"))
                        .map(String::strip).filter(c -> !c.isEmpty()).toList());
            }
            l = l.replaceAll("^#{1,6}\\s*", "")                       // titles
                 .replaceAll("^>\\s*", "")                            // quotes
                 .replaceAll("^[-*]\\s+", "• ")                       // bullets
                 .replace("**", "").replace("__", "").replace("`", "");
            propre.append(l).append('\n');
        }
        return propre.toString().replaceAll("\n{3,}", "\n\n").strip();
    }

    private Label ajouter(String texte, boolean utilisateur) {
        Label bulle = new Label(texte);
        bulle.setWrapText(true);
        bulle.setMaxWidth(270);
        bulle.getStyleClass().add(utilisateur ? "bulle-utilisateur" : "bulle-assistant");
        HBox ligne = new HBox(bulle);
        ligne.setAlignment(utilisateur ? Pos.CENTER_RIGHT : Pos.CENTER_LEFT);
        messages.getChildren().add(ligne);
        return bulle;
    }
}
