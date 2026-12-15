package ecrans; // le code JavaFX de Toong est rangé dans le package « ecrans »

import javafx.concurrent.Worker;          // Worker.State : l'état du chargement d'une page (en cours, réussi, échoué...)
import javafx.scene.control.Label;        // un texte affiché à l'écran
import javafx.scene.layout.StackPane;     // pose ses éléments les uns sur les autres, au centre
import javafx.scene.web.WebEngine;        // le « moteur » du navigateur : il charge la page et exécute son JavaScript
import javafx.scene.web.WebView;          // un petit navigateur web affiché dans la fenêtre

import models.poubelle;                              // une poubelle
import models.poubelles;                             // la liste des poubelles
import models.poubelleRecyclable.poubelleRecyclable; // une poubelle recyclable (papier, plastique ou verre)

// L'écran « Carte des poubelles » du citoyen.
//
// Comment ça marche :
// 1. JavaFX ne sait pas dessiner une carte. On place donc dans l'écran un petit navigateur web (WebView).
// 2. Ce navigateur ouvre la page carte.html (dans resources/ecrans). Cette page utilise Leaflet,
//    une bibliothèque écrite en JavaScript qui dessine la carte et permet de zoomer et de se déplacer.
// 3. Quand la page a fini de charger, Java appelle la fonction JavaScript ajouterPoubelle(...)
//    de la page, une fois pour chaque poubelle. Chaque poubelle devient un rond sur la carte.
// Les informations vont donc dans un seul sens : de Java vers la carte.
//
// L'écran est un StackPane : le navigateur le remplit entièrement, donc la carte prend toute la place.
// Si la carte ne peut pas se charger, un message est posé par-dessus, au centre.
public class SectionCarte extends StackPane {

    private poubelles lesPoubelles;   // la liste des poubelles à placer sur la carte
    private WebEngine moteur;         // le moteur du navigateur, gardé ici pour l'utiliser dans envoyerPoubelles()

    public SectionCarte(poubelles lesPoubelles) {
        this.lesPoubelles = lesPoubelles;

        // Le navigateur et son moteur
        WebView navigateur = new WebView();   // le navigateur : c'est lui qui s'affiche à l'écran
        moteur = navigateur.getEngine();      // son moteur : c'est lui qui charge la page et exécute le JavaScript

        // Étape 1 : dire à l'avance ce qu'il faudra faire quand la page sera chargée.
        // Charger une page prend du temps (il faut télécharger Leaflet et la carte sur internet),
        // et Java n'attend pas : il continue tout de suite à la ligne suivante.
        // Si on appelait ajouterPoubelle(...) maintenant, la fonction n'existerait pas encore.
        // On « écoute » donc l'état du chargement : à chaque fois que cet état change,
        // le code entre { } est exécuté. Les trois noms entre parenthèses sont :
        //   observable : ce qu'on écoute (l'état du chargement), on ne s'en sert pas ici
        //   ancienEtat : l'état d'avant
        //   nouvelEtat : l'état qui vient d'arriver
        moteur.getLoadWorker().stateProperty().addListener((observable, ancienEtat, nouvelEtat) -> {
            if (nouvelEtat == Worker.State.SUCCEEDED) { // SUCCEEDED : la page est complètement chargée
                envoyerPoubelles();                     // on peut maintenant placer les poubelles
            }
        });

        // Étape 2 : ouvrir la page carte.html, rangée à côté de cette classe dans resources/ecrans.
        // Cette ligne vient APRÈS l'étape 1 : ainsi, même si la page se charge très vite,
        // l'écoute est déjà en place et on ne rate pas la fin du chargement.
        moteur.load(getClass().getResource("carte.html").toExternalForm());

        getChildren().add(navigateur);  // le navigateur remplit tout l'écran : la carte prend toute la place
    }

    // Place toutes les poubelles sur la carte. Appelée une seule fois, quand la page est chargée.
    private void envoyerPoubelles() {
        try {
            for (poubelle p : lesPoubelles.getListe()) {  // pour chaque poubelle...
                // ...on écrit sous forme de texte l'appel à la fonction JavaScript, par exemple :
                // ajouterPoubelle(36.8705, 10.3472, '#e3b23c', true, '<b>SBS-001</b> · PLASTIQUE<br>...')
                // Les nombres à virgule s'écrivent avec un point (36.8705), comme l'attend JavaScript.
                // Les textes JavaScript sont entourés d'apostrophes ' '.
                String appel = "ajouterPoubelle("
                        + p.getLatitude() + ", "
                        + p.getLongitude() + ", "
                        + "'" + couleurWeb(p) + "', "
                        + p.estUtilisable() + ", "        // un boolean devient le texte true ou false
                        + "'" + texteBulle(p) + "')";
                moteur.executeScript(appel);              // le moteur exécute ce texte comme du JavaScript, dans la page
            }
            moteur.executeScript("toutMontrer()");        // enfin, la carte se cadre sur toutes les poubelles
        } catch (RuntimeException e) {
            // executeScript lance une erreur si le JavaScript échoue. Le cas le plus courant :
            // pas de connexion internet, donc Leaflet n'a pas pu être téléchargé et la carte n'existe pas.
            Label erreur = new Label("La carte n'a pas pu se charger : vérifiez la connexion internet, puis reconnectez-vous.");
            erreur.getStyleClass().add("message-erreur"); // encadré rouge
            getChildren().add(erreur);                    // posé par-dessus le navigateur, au centre de l'écran
        }
    }

    // Le contenu de la bulle d'une poubelle. Il est écrit en HTML : <b>...</b> met en gras, <br> passe à la ligne.
    private String texteBulle(poubelle p) {
        String utilisable;
        if (p.estUtilisable()) {
            utilisable = "Vous pouvez y jeter vos déchets.";
        } else {
            utilisable = "Pleine ou hors service pour le moment.";
        }

        String texte = "<b>" + p.getCode() + "</b> · " + p.getType()
                + "<br>Accepte : " + dechetsAcceptes(p)
                + "<br>Remplissage : " + p.getTauxRemplissage() + " %"
                + "<br>Camion : " + p.getDelaiAvantVidage()
                + "<br><i>" + utilisable + "</i>";       // <i>...</i> : en italique

        // Le texte sera placé entre apostrophes dans le JavaScript (voir envoyerPoubelles).
        // Une apostrophe à l'intérieur du texte (ex. dans un code « P'1 ») fermerait ce texte trop tôt
        // et casserait l'appel. On la remplace donc par \' , qui veut dire en JavaScript :
        // « une apostrophe qui fait partie du texte ». En Java, on doit écrire "\\'" pour obtenir \'
        return texte.replace("'", "\\'");
    }

    // Ce que la poubelle accepte, en texte.
    private String dechetsAcceptes(poubelle p) {
        if (p instanceof poubelleRecyclable) {             // papier, plastique et verre sont des poubelles recyclables...
            return ((poubelleRecyclable) p).getMatiere();  // ...qui savent dire leur matière : on « convertit » p pour appeler getMatiere()
        }
        return switch (p.getType()) {                      // pour les autres, on choisit le texte selon le type
            case "ORGANIQUE" -> "restes de repas, épluchures, déchets verts";
            case "DANGEREUX" -> "piles, médicaments, peintures, produits chimiques";
            default -> "déchets non recyclables";          // le seul type restant : RESIDUELLE
        };
    }

    // La couleur du rond, écrite comme sur le web : # suivi de 6 chiffres (rouge, vert, bleu).
    // Ce sont les mêmes couleurs que les classes « couleur-... » de style.css.
    private String couleurWeb(poubelle p) {
        return switch (p.getCouleur()) {   // getCouleur() renvoie "bleu", "jaune", "vert"...
            case "bleu" -> "#2f6fa3";
            case "jaune" -> "#e3b23c";
            case "vert" -> "#44854f";
            case "marron" -> "#8a5a3b";
            case "rouge" -> "#c0392b";
            default -> "#8c8c8c";          // la seule couleur restante : "grise"
        };
    }
}
