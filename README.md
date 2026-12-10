# EcoTri

Application Java 21 + JavaFX 21 (projet Maven). La carte utilise Leaflet et OpenStreetMap dans un `WebView` JavaFX, limitée à Carthage et Sidi Bou Saïd.

## Lancer l'application

Il faut un **JDK 21 ou plus récent**. JavaFX n'a pas besoin d'être installé : Maven le télécharge.

**VS Code** (Extension Pack for Java installé) : ouvrir le dossier, attendre le chargement du projet Java, puis Exécuter et déboguer → **EcoTri**. Pas besoin d'installer Maven, VS Code a le sien.

**Terminal** (Maven installé), depuis le dossier du projet :

```
mvn javafx:run
```

Une connexion internet est nécessaire pour le fond de carte.

## Base de données

La base est un simple dossier de fichiers JSON, `base/`, lu et modifié par l'application (il faut donc la lancer depuis le dossier du projet) :

- `base/poubelles.json` : les poubelles. `type` vaut `PLASTIQUE`, `VERRE`, `PAPIER`, `ORGANIQUE`, `DANGEREUX` ou `RESIDUEL`, `heureVidage` est au format `hh:mm`.
- `base/utilisateurs.json` : les comptes. Les mots de passe sont stockés sous forme d'empreinte SHA-256 de `identifiant:motdepasse`.

Seul l'administrateur peut modifier la capacité et l'heure de vidage d'une poubelle : bouton **Connexion admin** en haut à droite, puis choisir une poubelle. Les changements sont enregistrés dans `base/poubelles.json`.

Compte de démonstration : identifiant `admin`, mot de passe `ecotri2026`.

## Organisation

```
pom.xml                                     dépendances (JavaFX, Gson) et build
base/                                       la base de données (fichiers JSON)
src/main/java/com/ecotri/Main.java          application JavaFX
src/main/java/com/ecotri/Launcher.java      point d'entrée pour VS Code / jar
src/main/java/com/ecotri/modele/            Poubelle et ses sous-classes, Utilisateur, rôles, états
src/main/java/com/ecotri/dao/               interface Dao et lecture/écriture de la base
src/main/java/com/ecotri/vue/               en-tête, connexion et écran Carte
src/main/resources/com/ecotri/style.css     apparence (reprise du projet Dalila)
src/main/resources/com/ecotri/carte/        map.html (carte Leaflet)
src/main/resources/com/ecotri/donnees/      faits.json (« Le saviez-vous ? »)
```
