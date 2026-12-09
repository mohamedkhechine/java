package com.ecotri;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.web.WebView;
import javafx.stage.Stage;
import javafx.scene.web.WebEngine;
import javafx.concurrent.Worker;
import javafx.animation.PauseTransition;
import javafx.util.Duration;

public class Main extends Application {

    @Override
    public void start(Stage stage) {

        WebView webView = new WebView();

        webView.setContextMenuEnabled(true);

        WebEngine engine = webView.getEngine();

        // OpenStreetMap's tile policy blocks clients without a real User-Agent
        engine.setUserAgent("EcoTri/1.0 (JavaFX student project)");

        // Tell Leaflet to re-measure the map once loaded and after every resize;
        // otherwise grey areas / misplaced tiles appear when the window changes size.
        PauseTransition resizeDelay = new PauseTransition(Duration.millis(150));
        resizeDelay.setOnFinished(e -> resizeMap(engine));
        webView.widthProperty().addListener((o, a, b) -> resizeDelay.playFromStart());
        webView.heightProperty().addListener((o, a, b) -> resizeDelay.playFromStart());
        engine.getLoadWorker().stateProperty().addListener((o, a, state) -> {
            if (state == Worker.State.SUCCEEDED) resizeMap(engine);
        });

        // loaded from the classpath, so it works from Maven and from a packaged jar
        engine.load(Main.class.getResource("carte/map.html").toExternalForm());

        Scene scene = new Scene(webView, 1100, 750);

        stage.setTitle("Carthage Interactive Map");
        stage.setScene(scene);
        stage.setMinWidth(800);
        stage.setMinHeight(600);

        stage.show();
    }

    private static void resizeMap(WebEngine engine) {
        if (engine.getLoadWorker().getState() == Worker.State.SUCCEEDED) {
            engine.executeScript("resizeMap()");
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}