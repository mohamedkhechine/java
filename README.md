# EcoTri

Java 21 + JavaFX 21 application (Maven project). The map uses Leaflet and OpenStreetMap inside a JavaFX `WebView`.

## Run it

You need **JDK 21 or newer**. JavaFX does not need to be installed: Maven downloads it.

**VS Code** (Extension Pack for Java installed): open the folder, wait for the Java project to load, then Run and Debug → **EcoTri**. No Maven install needed, VS Code has its own.

**Terminal** (Maven installed):

```
mvn javafx:run
```

An internet connection is needed for the map tiles.

## Layout

```
pom.xml                                   dependencies (JavaFX) and build
src/main/java/com/ecotri/Main.java        JavaFX application
src/main/java/com/ecotri/Launcher.java    entry point for VS Code / jar
src/main/resources/com/ecotri/carte/      map.html (Leaflet map)
```
