package ecrans; // le code JavaFX de Toong est rangé dans le package « ecrans »

import javafx.application.Platform;        // permet de revenir dans le fil de l'écran
import javafx.geometry.Pos;                // les positions (à gauche, au centre, à droite...)
import javafx.scene.control.Button;        // un bouton
import javafx.scene.control.Label;         // un texte affiché à l'écran
import javafx.scene.control.ScrollPane;    // une zone qui défile
import javafx.scene.control.TextField;     // un champ de texte d'une ligne
import javafx.scene.layout.HBox;           // range ses éléments de gauche à droite
import javafx.scene.layout.Priority;       // dit quel élément prend la place libre
import javafx.scene.layout.VBox;           // range ses éléments de haut en bas
import javafx.scene.shape.Circle;          // un rond

import java.util.Arrays;                   // des méthodes toutes prêtes pour les tableaux

import models.chatbot.Assistant;           // envoie les questions au programme Python

// L'écran « Assistant » du citoyen : une conversation.
// Le citoyen écrit ce qu'il veut jeter et où il est, l'assistant lui indique la bonne poubelle.
public class EcranAssistant extends VBox {

    private Assistant assistant;                           // celui qui répond aux questions

    private VBox messages = new VBox(10);                  // les bulles de la conversation, à 10 pixels d'écart
    private TextField saisie = new TextField();            // le champ où le citoyen écrit sa question
    private Button boutonEnvoyer = new Button("Envoyer");  // le bouton à droite du champ

    public EcranAssistant(Assistant assistant) {
        super(20);                                         // appelle le constructeur de VBox : 20 pixels entre les éléments
        this.assistant = assistant;

        Circle puce = new Circle(7);                       // le petit rond menthe devant le titre
        puce.getStyleClass().add("puce");
        Label titre = new Label("Assistant", puce);
        titre.getStyleClass().add("titre");
        Label aide = new Label("ex. Je suis près de Byrsa, où jeter du papier ?"); // un exemple de question
        aide.getStyleClass().add("chapeau");

        ScrollPane defilement = new ScrollPane(messages);  // si la conversation dépasse l'écran, on peut la faire défiler
        defilement.setFitToWidth(true);                    // la conversation prend toute la largeur
        messages.heightProperty().addListener((valeur, avant, apres) -> defilement.setVvalue(1)); // quand elle grandit, on descend au dernier message

        saisie.setPromptText("Votre question sur le tri");  // le texte gris affiché quand le champ est vide
        saisie.getStyleClass().add("champ");
        saisie.setOnAction(e -> envoyer());                // touche Entrée : on envoie
        HBox.setHgrow(saisie, Priority.ALWAYS);            // le champ prend toute la largeur libre
        boutonEnvoyer.getStyleClass().add("bouton");
        boutonEnvoyer.setOnAction(e -> envoyer());         // au clic : on envoie aussi

        VBox conversation = new VBox(16, defilement, new HBox(10, saisie, boutonEnvoyer)); // les bulles, puis le champ et le bouton
        conversation.getStyleClass().add("panneau");       // fond blanc et bordure, comme une carte
        VBox.setVgrow(defilement, Priority.ALWAYS);        // les bulles prennent toute la hauteur au-dessus du champ
        VBox.setVgrow(conversation, Priority.ALWAYS);      // la conversation prend toute la hauteur sous le titre

        getChildren().addAll(new VBox(4, titre, aide), conversation);
        getStyleClass().add("papier");                     // fond de papier, comme le cahier

        ajouterBulle("Bonjour ! Dites-moi ce que vous voulez jeter et où vous êtes, "
                + "je vous indique la bonne poubelle.", false); // le premier message
    }

    // Envoie la question écrite dans le champ, puis affiche la réponse.
    private void envoyer() {
        String question = saisie.getText().trim();         // trim() enlève les espaces au début et à la fin
        if (question.isEmpty() || boutonEnvoyer.isDisabled()) return; // rien à envoyer, ou une réponse est déjà attendue

        ajouterBulle(question, true);                      // la question du citoyen
        Label attente = ajouterBulle("...", false);        // une bulle qui attend la réponse
        saisie.clear();
        boutonEnvoyer.setDisable(true);                    // pas d'autre question avant la réponse

        // La réponse peut prendre plusieurs secondes. On l'attend dans un autre fil (Thread) :
        // l'écran reste utilisable pendant ce temps.
        Thread fil = new Thread(() -> {
            String reponse = nettoyer(assistant.repondre(question));
            Platform.runLater(() -> {                      // seul le fil de JavaFX a le droit de modifier l'écran : on y revient
                attente.setText(reponse);                  // la réponse remplace les points
                boutonEnvoyer.setDisable(false);
            });
        });
        fil.setDaemon(true);                               // ce fil n'empêche pas l'application de se fermer
        fil.start();
    }

    // Enlève la mise en forme que l'assistant ajoute parfois (titres #, gras **, tableaux |) pour garder un texte simple.
    private static String nettoyer(String texte) {
        StringBuilder propre = new StringBuilder();        // le texte final, construit ligne par ligne
        for (String ligne : texte.strip().split("\\R")) {  // \\R : un retour à la ligne
            String l = ligne.strip();
            if (l.matches("^\\|?\\s*:?-{3,}.*")) continue; // une ligne de tirets, sous l'en-tête d'un tableau : on la saute
            if (l.startsWith("|")) {                       // une ligne de tableau « | a | b | » devient « • a · b »
                l = "• " + String.join(" · ", Arrays.stream(l.split("\\|"))
                        .map(String::strip).filter(c -> !c.isEmpty()).toList());
            }
            l = l.replaceAll("^#{1,6}\\s*", "")            // les titres : # Titre
                 .replaceAll("^>\\s*", "")                 // les citations : > texte
                 .replaceAll("^[-*]\\s+", "• ")            // les listes : « - a » devient « • a »
                 .replace("**", "").replace("__", "").replace("`", ""); // le gras et le code
            propre.append(l).append('\n');
        }
        return propre.toString().replaceAll("\n{3,}", "\n\n").strip(); // jamais plus d'une ligne vide de suite
    }

    // Ajoute une bulle à la conversation : à droite pour le citoyen, à gauche pour l'assistant.
    private Label ajouterBulle(String texte, boolean duCitoyen) {
        Label bulle = new Label(texte);
        bulle.setWrapText(true);                           // un long texte revient à la ligne
        bulle.setMaxWidth(520);                            // une bulle fait 520 pixels de large au maximum
        HBox ligne = new HBox(bulle);                      // la ligne prend toute la largeur, la bulle se place dedans
        if (duCitoyen) {
            bulle.getStyleClass().add("bulle-utilisateur"); // fond vert
            ligne.setAlignment(Pos.CENTER_RIGHT);
        } else {
            bulle.getStyleClass().add("bulle-assistant");  // fond clair
            ligne.setAlignment(Pos.CENTER_LEFT);
        }
        messages.getChildren().add(ligne);
        return bulle;                                      // on renvoie la bulle pour pouvoir changer son texte
    }
}
