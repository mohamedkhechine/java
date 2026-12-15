package ecrans; // le code JavaFX de Toong est rangé dans le package « ecrans »

import java.util.List;                       // le type « liste »

import javafx.geometry.Pos;                  // les positions : à gauche, au centre...
import javafx.scene.Node;                    // n'importe quel élément affichable (champ, bouton, boîte...)
import javafx.scene.control.Alert;           // une petite fenêtre de question ou d'avertissement
import javafx.scene.control.Button;          // un bouton
import javafx.scene.control.ButtonType;      // les boutons d'une Alert (OK, Annuler...)
import javafx.scene.control.ComboBox;        // une liste déroulante
import javafx.scene.control.Label;           // un texte affiché à l'écran
import javafx.scene.control.ProgressBar;     // une barre qui se remplit : la jauge de remplissage
import javafx.scene.control.ScrollPane;      // une zone qu'on peut faire défiler
import javafx.scene.control.TextField;       // un champ de saisie
import javafx.scene.layout.HBox;             // range ses éléments de gauche à droite
import javafx.scene.layout.Priority;         // dit quel élément prend la place libre
import javafx.scene.layout.Region;           // une zone vide
import javafx.scene.layout.VBox;             // range ses éléments de haut en bas
import javafx.scene.shape.Circle;            // un rond

import models.poubelle;                      // une poubelle
import models.poubelles;                     // la liste des poubelles
import models.persons.admin;                 // l'administrateur, qui fait les actions

// L'écran « Poubelles » de l'administrateur.
// À gauche : la liste des poubelles. À droite : la fiche de la poubelle choisie,
// avec les actions (planifier le passage du camion, vider, mettre hors service...).
public class SectionPoubelles extends VBox {

    private admin lAdmin;                    // l'administrateur connecté
    private poubelles lesPoubelles;          // la liste de toutes les poubelles
    private poubelle choisie;                // la poubelle affichée dans la fiche (null = aucune)

    private ComboBox<String> filtre = new ComboBox<>(); // la liste déroulante pour n'afficher qu'un type
    private Label resume = new Label();      // le texte sous le titre : nombre de poubelles, pleines...
    private VBox lignes = new VBox(8);       // la liste : une ligne par poubelle, à 8 pixels d'écart
    private VBox fiche = new VBox(14);       // la fiche à droite
    private Label message = new Label();     // le message de réussite ou d'erreur, en bas de la fiche

    public SectionPoubelles(admin lAdmin, poubelles lesPoubelles) {
        super(20);                           // appelle le constructeur de VBox : 20 pixels entre l'en-tête et le reste
        this.lAdmin = lAdmin;
        this.lesPoubelles = lesPoubelles;

        // En-tête : le titre et le résumé à gauche, le filtre et le bouton « Ajouter » à droite
        Circle puce = new Circle(7);         // le petit rond menthe devant le titre
        puce.getStyleClass().add("puce");
        Label titre = new Label("Poubelles", puce);
        titre.getStyleClass().add("titre");
        resume.getStyleClass().add("chapeau");

        filtre.getItems().addAll("TOUS", "PAPIER", "PLASTIQUE", "VERRE", "ORGANIQUE", "DANGEREUX", "RESIDUELLE"); // les choix possibles
        filtre.setValue("TOUS");                   // au départ, on affiche tous les types
        filtre.setOnAction(e -> afficherListe());  // quand on choisit un type, on refait la liste

        Button ajouter = new Button("+ Ajouter une poubelle");
        ajouter.getStyleClass().add("bouton");
        ajouter.setOnAction(e -> afficherFormulaireAjout()); // au clic : le formulaire d'ajout dans la fiche

        Region espace = new Region();              // zone vide qui pousse le filtre et le bouton à droite
        HBox.setHgrow(espace, Priority.ALWAYS);
        HBox entete = new HBox(12, new VBox(4, titre, resume), espace, filtre, ajouter);
        entete.setAlignment(Pos.CENTER_LEFT);

        // Corps : la liste à gauche (avec une barre de défilement), la fiche à droite
        ScrollPane defilement = new ScrollPane(lignes); // si la liste est plus haute que l'écran, on peut la faire défiler
        defilement.setFitToWidth(true);                 // les lignes prennent toute la largeur
        HBox.setHgrow(defilement, Priority.ALWAYS);     // la liste prend toute la largeur libre

        fiche.getStyleClass().add("panneau");           // fond blanc et bordure, comme une carte
        fiche.setMinWidth(340);                         // la fiche fait toujours 340 pixels de large
        fiche.setMaxWidth(340);
        fiche.setMaxHeight(Region.USE_PREF_SIZE);       // et la hauteur de son contenu

        HBox corps = new HBox(20, defilement, fiche);
        VBox.setVgrow(corps, Priority.ALWAYS);          // le corps prend toute la hauteur sous l'en-tête

        getChildren().addAll(entete, corps);            // on place l'en-tête puis le corps
        getStyleClass().add("papier");                  // fond de papier, comme le cahier

        afficherListe();  // on remplit la liste
        afficherAide();   // aucune poubelle choisie : la fiche explique quoi faire
    }

    // Refait la liste des poubelles (en tenant compte du filtre) et le résumé.
    private void afficherListe() {
        lignes.getChildren().clear();                  // on enlève les anciennes lignes

        List<poubelle> liste;                          // les poubelles à afficher
        if (filtre.getValue().equals("TOUS")) {
            liste = lesPoubelles.getListe();           // toutes les poubelles
        } else {
            liste = lesPoubelles.filtrerParType(filtre.getValue()); // seulement le type choisi
        }

        for (poubelle p : liste) {                     // pour chaque poubelle...
            lignes.getChildren().add(creerLigne(p));   // ...on ajoute sa ligne
        }
        if (liste.isEmpty()) {
            lignes.getChildren().add(new Label("Aucune poubelle de ce type."));
        }

        int pleines = 0;                               // on compte les poubelles pleines...
        int horsService = 0;                           // ...et celles hors service
        for (poubelle p : lesPoubelles.getListe()) {
            if (p.estPleine()) pleines++;
            if (p.isHorsService()) horsService++;
        }
        resume.setText(lesPoubelles.taille() + " poubelles · pleines : " + pleines + " · hors service : " + horsService);
    }

    // Une ligne de la liste : la couleur, le code, la jauge, le passage du camion et l'état.
    private HBox creerLigne(poubelle p) {
        Circle couleur = new Circle(8);                       // un rond de la couleur de la poubelle
        couleur.getStyleClass().add("couleur-" + p.getCouleur()); // ex. "couleur-bleu" : la vraie couleur est dans le CSS

        Label code = new Label(p.getCode());
        code.getStyleClass().add("ligne-code");
        Label type = new Label(p.getType());
        type.getStyleClass().add("texte-discret");
        VBox nom = new VBox(2, code, type);                   // le code au-dessus du type
        nom.setMinWidth(110);

        // 100.0 et pas 100 : entre deux entiers, 85 / 100 donnerait 0 (division entière)
        ProgressBar jauge = new ProgressBar(p.getTauxRemplissage() / 100.0); // une valeur entre 0 et 1
        jauge.getStyleClass().addAll("jauge", "etat-" + p.getEtat()); // la couleur de la jauge dépend de l'état
        jauge.setPrefWidth(140);
        Label pourcentage = new Label(p.getTauxRemplissage() + " %");
        Label camion = new Label("Camion : " + p.getDelaiAvantVidage()); // ex. « Camion : 1 h 30 min »
        camion.getStyleClass().add("texte-discret");
        VBox remplissage = new VBox(4, new HBox(8, jauge, pourcentage), camion); // la jauge, et le passage du camion en dessous

        Region espace = new Region();                         // pousse l'état tout à droite
        HBox.setHgrow(espace, Priority.ALWAYS);

        HBox ligne = new HBox(14, couleur, nom, remplissage, espace, badgeEtat(p));
        ligne.getStyleClass().add("ligne");
        if (p == choisie) {                                   // == : est-ce le même objet que la poubelle choisie ?
            ligne.getStyleClass().add("ligne-choisie");       // oui : la ligne est mise en valeur
        }
        ligne.setOnMouseClicked(e -> choisir(p));             // un clic sur la ligne choisit cette poubelle
        return ligne;
    }

    // Le badge coloré qui affiche l'état d'une poubelle.
    private Label badgeEtat(poubelle p) {
        String texte = switch (p.getEtat()) {   // getEtat() renvoie une valeur de l'enum EtatPoubelle
            case DISPONIBLE -> "Disponible";
            case PRESQUE_PLEINE -> "Presque pleine";
            case PLEINE -> "Pleine";
            case HORS_SERVICE -> "Hors service";
        };
        Label badge = new Label(texte);
        badge.getStyleClass().addAll("badge", "etat-" + p.getEtat()); // ex. "etat-PLEINE" : la couleur est dans le CSS
        badge.setMinWidth(Region.USE_PREF_SIZE);  // le badge ne rétrécit jamais : son texte reste entier
        return badge;
    }

    // L'administrateur a cliqué sur une ligne.
    private void choisir(poubelle p) {
        choisie = p;   // on retient la poubelle choisie
        actualiser();  // on refait la liste et la fiche
    }

    // Refait la liste, puis la fiche de la poubelle choisie (ou l'aide si aucune n'est choisie).
    private void actualiser() {
        afficherListe();
        if (choisie == null) {
            afficherAide();
        } else {
            afficherFiche(choisie);
        }
    }

    // La fiche quand aucune poubelle n'est choisie.
    private void afficherAide() {
        fiche.getChildren().clear();
        effacerMessage();
        Label aide = new Label("Choisissez une poubelle dans la liste pour voir sa fiche, "
                + "ou ajoutez-en une avec le bouton « Ajouter une poubelle ».");
        aide.setWrapText(true);
        aide.getStyleClass().add("chapeau");
        fiche.getChildren().addAll(aide, message);
    }

    // La fiche d'une poubelle : ses informations, puis les actions de l'administrateur.
    private void afficherFiche(poubelle p) {
        fiche.getChildren().clear();                  // on vide la fiche avant de la remplir
        effacerMessage();

        Label sourcil = new Label("POUBELLE " + p.getType());
        sourcil.getStyleClass().add("etiquette");
        Label code = new Label(p.getCode());
        code.getStyleClass().add("fiche-titre");
        HBox tete = new HBox(10, code, badgeEtat(p)); // le code et l'état sur la même ligne
        tete.setAlignment(Pos.CENTER_LEFT);

        VBox infos = new VBox(6,                      // les informations, une par ligne
                ligneInfo("Couleur", p.getCouleur()),
                ligneInfo("Capacité", p.getCapaciteLitres() + " litres"),
                ligneInfo("Remplissage", p.getTauxRemplissage() + " %"),
                ligneInfo("Position", p.getLatitude() + ", " + p.getLongitude()),
                ligneInfo("Passage camion", p.getDelaiAvantVidage()));

        // Planifier le passage du camion : un champ pour les minutes et un bouton
        TextField minutes = nouveauChamp("Dans combien de minutes ?");
        Button planifier = new Button("Planifier");
        planifier.getStyleClass().add("bouton");
        planifier.setOnAction(e -> planifier(p, minutes.getText())); // on envoie le texte tapé à planifier()
        HBox lignePlanifier = new HBox(8, minutes, planifier);
        HBox.setHgrow(minutes, Priority.ALWAYS);       // le champ prend la place qui reste à côté du bouton

        // Changer la capacité : le champ contient déjà la capacité actuelle
        TextField capacite = nouveauChamp("En litres");
        capacite.setText(String.valueOf(p.getCapaciteLitres())); // String.valueOf transforme le nombre 240 en texte "240"
        Button modifier = new Button("Modifier");
        modifier.getStyleClass().add("bouton");
        modifier.setOnAction(e -> modifierCapacite(p, capacite.getText()));
        HBox ligneCapacite = new HBox(8, capacite, modifier);
        HBox.setHgrow(capacite, Priority.ALWAYS);

        Button vider = new Button("Vider maintenant");
        vider.getStyleClass().add("bouton-secondaire");
        vider.setOnAction(e -> vider(p));

        String texteService;                           // le texte du bouton dépend de l'état actuel
        if (p.isHorsService()) {
            texteService = "Remettre en service";
        } else {
            texteService = "Mettre hors service";
        }
        Button service = new Button(texteService);
        service.getStyleClass().add("bouton-secondaire");
        service.setOnAction(e -> changerService(p));

        Button supprimer = new Button("Supprimer la poubelle");
        supprimer.getStyleClass().add("bouton-danger");
        supprimer.setMaxWidth(Double.MAX_VALUE);
        supprimer.setOnAction(e -> supprimer(p));

        fiche.getChildren().addAll(
                new VBox(4, sourcil, tete),
                infos,
                champAvecNom("PASSAGE DU CAMION", lignePlanifier),
                champAvecNom("CAPACITÉ", ligneCapacite),
                new HBox(8, vider, service),
                supprimer,
                message);
    }

    // La fiche devient un formulaire pour ajouter une nouvelle poubelle.
    private void afficherFormulaireAjout() {
        choisie = null;                                // plus aucune poubelle choisie
        afficherListe();                               // la ligne choisie n'est plus mise en valeur
        fiche.getChildren().clear();
        effacerMessage();

        Label titre = new Label("Nouvelle poubelle");
        titre.getStyleClass().add("fiche-titre");

        ComboBox<String> type = new ComboBox<>();      // la liste déroulante des types
        type.getItems().addAll("PAPIER", "PLASTIQUE", "VERRE", "ORGANIQUE", "DANGEREUX", "RESIDUELLE");
        type.setValue("PAPIER");                       // le type proposé au départ
        type.setMaxWidth(Double.MAX_VALUE);
        TextField code = nouveauChamp("ex. SBS-031");
        TextField capacite = nouveauChamp("ex. 240");
        TextField latitude = nouveauChamp("ex. 36.8705");
        TextField longitude = nouveauChamp("ex. 10.3472");

        Button ajouter = new Button("Ajouter la poubelle");
        ajouter.getStyleClass().add("bouton");
        ajouter.setMaxWidth(Double.MAX_VALUE);
        ajouter.setOnAction(e -> ajouter(type.getValue(), code.getText(), capacite.getText(),
                latitude.getText(), longitude.getText())); // on envoie tout ce qui a été tapé à ajouter()

        fiche.getChildren().addAll(titre,
                champAvecNom("TYPE", type),
                champAvecNom("CODE", code),
                champAvecNom("CAPACITÉ (LITRES)", capacite),
                new HBox(8, champAvecNom("LATITUDE", latitude), champAvecNom("LONGITUDE", longitude)),
                ajouter,
                message);
    }

    // Les actions de l'administrateur : chacune appelle une méthode de la classe admin

    // Le camion passera dans le nombre de minutes tapé.
    private void planifier(poubelle p, String texte) {
        try {
            int minutes = Integer.parseInt(texte.trim());      // transforme le texte "90" en nombre 90 ; erreur si ce n'est pas un nombre
            lAdmin.planifierVidage(lesPoubelles, p, minutes);  // erreur aussi si le nombre est 0 ou négatif
            actualiser();
            afficherMessage("Passage du camion prévu dans " + minutes + " minutes.", "message-ok");
        } catch (NumberFormatException e) {                    // le texte n'est pas un nombre entier
            afficherMessage("Écrivez un nombre entier de minutes, par exemple 90.", "message-erreur");
        } catch (IllegalArgumentException e) {                 // le nombre a été refusé par la poubelle
            afficherMessage(e.getMessage(), "message-erreur"); // getMessage() : le texte de l'erreur
        }
        // NumberFormatException est une sorte d'IllegalArgumentException (elle en hérite) :
        // elle doit donc être attrapée en premier, sinon le second catch la prendrait à sa place.
    }

    // Change la capacité de la poubelle.
    private void modifierCapacite(poubelle p, String texte) {
        try {
            int litres = Integer.parseInt(texte.trim());
            lAdmin.modifierCapacite(lesPoubelles, p, litres);
            actualiser();
            afficherMessage("Capacité changée : " + litres + " litres.", "message-ok");
        } catch (NumberFormatException e) {
            afficherMessage("Écrivez un nombre entier de litres, par exemple 240.", "message-erreur");
        } catch (IllegalArgumentException e) {
            afficherMessage(e.getMessage(), "message-erreur");
        }
    }

    // Le camion est passé : la poubelle est vide.
    private void vider(poubelle p) {
        lAdmin.viderPoubelle(lesPoubelles, p);
        actualiser();
        afficherMessage("La poubelle " + p.getCode() + " a été vidée.", "message-ok");
    }

    // Met la poubelle hors service, ou la remet en service.
    private void changerService(poubelle p) {
        lAdmin.changerService(lesPoubelles, p, !p.isHorsService()); // ! inverse : hors service devient en service, et l'inverse
        actualiser();
        if (p.isHorsService()) {
            afficherMessage("La poubelle " + p.getCode() + " est hors service.", "message-ok");
        } else {
            afficherMessage("La poubelle " + p.getCode() + " est de nouveau en service.", "message-ok");
        }
    }

    // Supprime la poubelle, après confirmation.
    private void supprimer(poubelle p) {
        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION,
                "Supprimer définitivement la poubelle " + p.getCode() + " ?"); // une petite fenêtre avec OK et Annuler
        confirmation.setHeaderText(null);     // pas de grand titre dans cette fenêtre
        confirmation.showAndWait();           // on l'affiche et on attend la réponse
        if (confirmation.getResult() == ButtonType.OK) { // l'administrateur a cliqué sur OK
            lAdmin.supprimerPoubelle(lesPoubelles, p.getCode());
            choisie = null;                   // la poubelle n'existe plus : plus rien n'est choisi
            actualiser();
            afficherMessage("La poubelle " + p.getCode() + " a été supprimée.", "message-ok");
        }
    }

    // Ajoute une nouvelle poubelle avec ce qui a été tapé dans le formulaire.
    private void ajouter(String type, String code, String capacite, String latitude, String longitude) {
        try {
            int litres = Integer.parseInt(capacite.trim());     // texte -> nombre entier
            double lat = Double.parseDouble(latitude.trim());   // texte -> nombre à virgule (écrit avec un point : 36.87)
            double lon = Double.parseDouble(longitude.trim());
            choisie = lAdmin.ajouterPoubelle(lesPoubelles, type, litres, code.trim(), lon, lat); // la nouvelle poubelle devient la poubelle choisie
            actualiser();                                       // sa fiche s'affiche
            afficherMessage("La poubelle " + choisie.getCode() + " a été ajoutée.", "message-ok");
        } catch (NumberFormatException e) {
            afficherMessage("La capacité, la latitude et la longitude doivent être des nombres (avec un point : 36.87).", "message-erreur");
        } catch (IllegalArgumentException e) {                  // ex. code vide ou code déjà utilisé
            afficherMessage(e.getMessage(), "message-erreur");
        }
    }

    // Petites méthodes qui évitent de répéter le même code

    // Un champ de saisie, avec un exemple écrit en gris tant qu'il est vide.
    private TextField nouveauChamp(String exemple) {
        TextField champ = new TextField();
        champ.setPromptText(exemple);
        champ.getStyleClass().add("champ");
        return champ;
    }

    // Un nom en petites majuscules vertes, avec le champ (ou la ligne) juste en dessous.
    private VBox champAvecNom(String nom, Node champ) {
        Label etiquette = new Label(nom);
        etiquette.getStyleClass().add("etiquette");
        return new VBox(6, etiquette, champ);
    }

    // Une ligne d'information de la fiche : le nom en gris, puis la valeur.
    private HBox ligneInfo(String nom, String valeur) {
        Label n = new Label(nom);
        n.getStyleClass().add("info-nom");
        Label v = new Label(valeur);
        v.getStyleClass().add("info-valeur");
        return new HBox(n, v);
    }

    // Affiche un message en bas de la fiche : style vaut "message-ok" (vert) ou "message-erreur" (rouge).
    private void afficherMessage(String texte, String style) {
        message.setText(texte);
        message.setWrapText(true);
        message.setMaxWidth(Double.MAX_VALUE);
        message.getStyleClass().setAll("label", style);
    }

    // Enlève le message (quand on change de fiche).
    private void effacerMessage() {
        message.setText("");
        message.getStyleClass().setAll("label");
    }
}
