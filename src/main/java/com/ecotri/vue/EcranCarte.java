package com.ecotri.vue;

import com.ecotri.dao.Dao;
import com.ecotri.modele.CategorieDechet;
import com.ecotri.modele.Fait;
import com.ecotri.modele.Poubelle;
import com.google.gson.Gson;
import javafx.animation.PauseTransition;
import javafx.concurrent.Worker;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.web.WebEngine;
import javafx.scene.web.WebView;
import javafx.util.Duration;
import netscape.javascript.JSObject;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class EcranCarte extends BorderPane {
    private static final String TOUTES = "Toutes les catégories";
    private static final DateTimeFormatter FORMAT_HEURE = DateTimeFormatter.ofPattern("H:mm");

    private final Dao<Poubelle> poubelleDao;
    private final List<Poubelle> poubelles;
    private final Map<String, List<Fait>> faits;
    private final Gson gson = new Gson();
    private final WebEngine moteur;
    private final StackPane contenu = new StackPane();
    private final VBox vueListe = new VBox();
    private final VBox lignes = new VBox();
    private final TextField recherche = new TextField();
    private final ComboBox<String> filtre = new ComboBox<>();
    private final Label texteFait = new Label();
    private final Label sourceFait = new Label();
    private List<Fait> faitsAffiches = List.of();
    private int indexFait;
    private boolean administrateur;
    private Poubelle choisie;

    public EcranCarte(Dao<Poubelle> poubelleDao, Map<String, List<Fait>> faits) {
        this.poubelleDao = poubelleDao;
        this.poubelles = poubelleDao.trouverTous();
        this.faits = faits;

        WebView carte = new WebView();
        moteur = carte.getEngine();
        // la politique d'OpenStreetMap refuse les clients sans User-Agent réel
        moteur.setUserAgent("EcoTri/1.0 (projet étudiant JavaFX)");

        PauseTransition delai = new PauseTransition(Duration.millis(150));
        delai.setOnFinished(e -> executer("redimensionner()"));
        carte.widthProperty().addListener((o, a, b) -> delai.playFromStart());
        carte.heightProperty().addListener((o, a, b) -> delai.playFromStart());

        moteur.getLoadWorker().stateProperty().addListener((o, a, etat) -> {
            if (etat == Worker.State.SUCCEEDED) {
                ((JSObject) moteur.executeScript("window")).setMember("app", this);
                filtrer();
                executer("redimensionner()");
            }
        });
        moteur.load(EcranCarte.class.getResource("/com/ecotri/carte/map.html").toExternalForm());

        construireListe();
        filtrer();
        contenu.getChildren().setAll(vueListe);
        choisirFaits(null);
        VBox.setVgrow(contenu, Priority.ALWAYS);
        VBox panneau = new VBox(contenu, carteFait());
        panneau.getStyleClass().add("panneau");

        setLeft(panneau);
        setCenter(new StackPane(carte, legende()));
    }

    // Appelée par la carte (JavaScript) quand on clique sur un repère
    public void surClicCarte(String code) {
        poubelles.stream().filter(p -> p.getCode().equals(code)).findFirst().ifPresent(this::afficherFiche);
    }

    public void setAdministrateur(boolean administrateur) {
        this.administrateur = administrateur;
        if (choisie != null) afficherFiche(choisie);
    }

    private void construireListe() {
        long utilisables = poubelles.stream().filter(Poubelle::estUtilisable).count();
        Label titre = new Label("Poubelles");
        titre.getStyleClass().add("titre");
        Label resume = new Label(poubelles.size() + (poubelles.size() > 1 ? " poubelles" : " poubelle")
                + " sur la carte · " + utilisables + " utilisable" + (utilisables > 1 ? "s" : ""));
        resume.getStyleClass().add("texte-discret");

        recherche.setPromptText("Code, type ou adresse");
        recherche.getStyleClass().add("champ");
        recherche.textProperty().addListener((o, a, b) -> filtrer());

        filtre.getItems().add(TOUTES);
        for (CategorieDechet c : CategorieDechet.values()) filtre.getItems().add(c.getLibelle());
        filtre.setValue(TOUTES);
        filtre.getStyleClass().add("filtre");
        filtre.setOnAction(e -> filtrer());

        VBox tete = new VBox(titre, resume, recherche, filtre);
        tete.getStyleClass().add("panneau-tete");
        VBox.setMargin(recherche, new Insets(12, 0, 0, 0));
        VBox.setMargin(filtre, new Insets(8, 0, 0, 0));

        ScrollPane defilement = new ScrollPane(lignes);
        defilement.setFitToWidth(true);
        defilement.getStyleClass().add("liste");
        VBox.setVgrow(defilement, Priority.ALWAYS);

        vueListe.getChildren().setAll(tete, defilement);
    }

    private void filtrer() {
        String texte = recherche.getText().trim().toLowerCase();
        String categorie = filtre.getValue();
        List<Poubelle> visibles = poubelles.stream()
                .filter(p -> TOUTES.equals(categorie) || p.getCategorie().getLibelle().equals(categorie))
                .filter(p -> (p.getCode() + " " + p.getType() + " " + p.getAdresse()).toLowerCase().contains(texte))
                .toList();

        if (visibles.isEmpty()) {
            Label vide = new Label("Aucune poubelle ne correspond à la recherche.");
            vide.getStyleClass().add("vide");
            lignes.getChildren().setAll(vide);
        } else {
            lignes.getChildren().setAll(visibles.stream().map(this::ligne).toList());
        }
        executer("afficherPoubelles(" + enJson(visibles) + ")");
    }

    private VBox ligne(Poubelle p) {
        Label type = new Label(p.getType(), point(p.getCouleur(), 10));
        type.getStyleClass().add("ligne-titre");
        Label code = new Label(p.getCode());
        code.getStyleClass().add("texte-discret");
        Region espace = new Region();
        HBox.setHgrow(espace, Priority.ALWAYS);

        Label detail = new Label(p.getAdresse() + "  ·  " + p.getEtat().getLibelle(), point(p.getEtat().getCouleur(), 7));
        detail.getStyleClass().add("ligne-detail");

        VBox ligne = new VBox(new HBox(type, espace, code), detail);
        ligne.getStyleClass().add("ligne");
        ligne.setOnMouseClicked(e -> afficherFiche(p));
        return ligne;
    }

    private void afficherFiche(Poubelle p) {
        afficherFiche(p, null);
    }

    private void afficherFiche(Poubelle p, String confirmation) {
        choisie = p;
        Button retour = new Button("‹  Toutes les poubelles");
        retour.getStyleClass().add("lien");
        retour.setOnAction(e -> {
            choisie = null;
            contenu.getChildren().setAll(vueListe);
            choisirFaits(null);
            executer("deselectionner()");
        });

        Label titre = new Label(p.getType(), point(p.getCouleur(), 12));
        titre.getStyleClass().add("titre");
        titre.setGraphicTextGap(10);
        Label sousTitre = new Label(p.getCode() + "  ·  " + p.getAdresse());
        sousTitre.getStyleClass().add("texte-discret");
        sousTitre.setWrapText(true);

        String classeEtat = "etat-" + p.getEtat().name().toLowerCase();
        Label etat = new Label(p.getEtat().getLibelle());
        etat.getStyleClass().addAll("badge", classeEtat);
        Label categorie = new Label(p.getCategorie().getLibelle());
        categorie.getStyleClass().add("badge");

        ProgressBar jauge = new ProgressBar(p.getTauxRemplissage() / 100.0);
        jauge.getStyleClass().addAll("jauge", classeEtat);
        jauge.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(jauge, Priority.ALWAYS);
        Label taux = new Label(p.getTauxRemplissage() + " %  ·  " + p.getLitresOccupes() + " L");
        taux.getStyleClass().add("valeur");
        HBox ligneJauge = new HBox(12, jauge, taux);
        ligneJauge.setAlignment(Pos.CENTER_LEFT);
        Label capacite = new Label("Capacité " + p.getCapaciteLitres() + " L · encore " + p.getLitresLibres() + " L libres");
        capacite.getStyleClass().add("texte-discret");

        Label coordonnees = new Label(String.format(Locale.FRANCE, "%.4f° N  ·  %.4f° E", p.getLatitude(), p.getLongitude()));
        coordonnees.getStyleClass().add("valeur");

        Label vidage = new Label(p.getHeureVidage() + " · tous les jours");
        vidage.getStyleClass().add("valeur");

        Label conseil = new Label(p.getConseilTri());
        conseil.setWrapText(true);
        VBox carteConseil = new VBox(sourcil("Conseil de tri"), conseil);
        carteConseil.getStyleClass().add("carte-chaude");

        VBox fiche = new VBox(retour, new VBox(6, titre, sousTitre), new HBox(8, etat, categorie));
        if (administrateur) fiche.getChildren().add(reglages(p, confirmation));
        fiche.getChildren().addAll(
                section("Remplissage", ligneJauge, capacite),
                section("Coordonnées GPS", coordonnees),
                section("Heure de vidage", vidage),
                carteConseil);
        fiche.getStyleClass().add("fiche");
        ScrollPane defilement = new ScrollPane(fiche);
        defilement.setFitToWidth(true);
        contenu.getChildren().setAll(defilement);
        choisirFaits(p.getCodeType());
        executer("selectionner(" + gson.toJson(p.getCode()) + ")");
    }

    // Visible seulement par l'administrateur : modifie la poubelle puis l'enregistre dans la base
    private VBox reglages(Poubelle p, String confirmation) {
        TextField capacite = new TextField(String.valueOf(p.getCapaciteLitres()));
        TextField heure = new TextField(p.getHeureVidage().toString());
        for (TextField champ : List.of(capacite, heure)) {
            champ.getStyleClass().add("champ");
            champ.setPrefColumnCount(6);
        }
        Label message = new Label(confirmation);
        message.getStyleClass().add("message-ok");
        message.setWrapText(true);
        message.managedProperty().bind(message.textProperty().isNotEmpty());

        Button enregistrer = new Button("Enregistrer");
        enregistrer.getStyleClass().add("bouton-principal");
        enregistrer.setOnAction(e -> {
            try {
                int litres = Integer.parseInt(capacite.getText().trim());
                LocalTime vidage = LocalTime.parse(heure.getText().trim(), FORMAT_HEURE);
                p.setCapaciteLitres(litres);
                p.setHeureVidage(vidage);
            } catch (RuntimeException erreur) {
                message.getStyleClass().setAll("label", "message-erreur");
                message.setText("Capacité : un nombre de litres positif. Heure : au format hh:mm.");
                return;
            }
            poubelleDao.sauvegarderTous(poubelles);
            filtrer();
            afficherFiche(p, "Modifications enregistrées dans la base.");
        });

        HBox champs = new HBox(12, section("Capacité (L)", capacite), section("Heure de vidage", heure));
        champs.getChildren().forEach(n -> HBox.setHgrow(n, Priority.ALWAYS));
        VBox carte = new VBox(10, sourcil("Réglages administrateur"), champs, enregistrer, message);
        carte.getStyleClass().add("carte-admin");
        return carte;
    }

    private VBox carteFait() {
        Button suivant = new Button("Suivant  ›");
        suivant.getStyleClass().add("lien");
        suivant.setOnAction(e -> montrerFait(indexFait + 1));
        Region espace = new Region();
        HBox.setHgrow(espace, Priority.ALWAYS);
        HBox entete = new HBox(sourcil("Le saviez-vous ?"), espace, suivant);
        entete.setAlignment(Pos.CENTER_LEFT);

        texteFait.setWrapText(true);
        texteFait.setMinHeight(Region.USE_PREF_SIZE);
        sourceFait.getStyleClass().add("source");

        VBox carte = new VBox(6, entete, texteFait, sourceFait);
        carte.getStyleClass().add("carte-fait");
        VBox.setMargin(carte, new Insets(12, 20, 20, 20));
        return carte;
    }

    // Faits du type de la poubelle choisie, ou de tous les types si aucune
    private void choisirFaits(String codeType) {
        List<Fait> tous = faits.values().stream().flatMap(List::stream).toList();
        faitsAffiches = new ArrayList<>(codeType == null ? tous : faits.getOrDefault(codeType, tous));
        Collections.shuffle(faitsAffiches);
        montrerFait(0);
    }

    private void montrerFait(int index) {
        if (faitsAffiches.isEmpty()) return;
        indexFait = index % faitsAffiches.size();
        Fait fait = faitsAffiches.get(indexFait);
        texteFait.setText(fait.texte());
        sourceFait.setText("Source : " + fait.source());
    }

    private HBox legende() {
        HBox legende = new HBox();
        for (CategorieDechet c : CategorieDechet.values()) {
            legende.getChildren().add(new Label(c.getLibelle(), point(c.getCouleur(), 10)));
        }
        legende.getStyleClass().add("legende");
        legende.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);
        legende.setMouseTransparent(true);
        StackPane.setAlignment(legende, Pos.TOP_RIGHT);
        StackPane.setMargin(legende, new Insets(12));
        return legende;
    }

    private static VBox section(String titre, Node... contenu) {
        VBox section = new VBox(6, sourcil(titre));
        section.getChildren().addAll(contenu);
        return section;
    }

    private static Label sourcil(String texte) {
        Label label = new Label(texte.toUpperCase());
        label.getStyleClass().add("sourcil");
        return label;
    }

    private static Region point(String couleur, double taille) {
        Region point = new Region();
        point.setMinSize(taille, taille);
        point.setMaxSize(taille, taille);
        point.setStyle("-fx-background-color: " + couleur + "; -fx-background-radius: " + taille + ";");
        return point;
    }

    private String enJson(List<Poubelle> liste) {
        List<Map<String, Object>> donnees = new ArrayList<>();
        for (Poubelle p : liste) {
            donnees.add(Map.of(
                    "code", p.getCode(),
                    "type", p.getType(),
                    "latitude", p.getLatitude(),
                    "longitude", p.getLongitude(),
                    "couleur", p.getCouleur(),
                    "couleurEtat", p.getEtat().getCouleur(),
                    "utilisable", p.estUtilisable()));
        }
        return gson.toJson(donnees);
    }

    private void executer(String script) {
        if (moteur.getLoadWorker().getState() == Worker.State.SUCCEEDED) {
            moteur.executeScript(script);
        }
    }
}
