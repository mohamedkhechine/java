# Toong

Application Java 21 + JavaFX 21 (projet Maven) pour trier ses déchets à Carthage et Sidi Bou Saïd. La carte utilise Leaflet et OpenStreetMap dans un `WebView` JavaFX.

- **Citoyen** : voir les poubelles sur la carte, envoyer un signalement et lire la réponse, poser une question à l'assistant.
- **Administrateur** : ajouter, modifier, vider ou supprimer une poubelle, planifier le passage du camion, répondre aux signalements.

## Lancer l'application

Il faut un **JDK 21 ou plus récent**. JavaFX n'a pas besoin d'être installé : Maven le télécharge.

**VS Code** (Extension Pack for Java installé) : ouvrir le dossier, attendre le chargement du projet Java, puis Exécuter et déboguer → **Toong**. Pas besoin d'installer Maven, VS Code a le sien.

**Terminal** (Maven installé), depuis le dossier du projet :

```
mvn javafx:run
```

Une connexion internet est nécessaire pour le fond de carte et pour l'assistant.

## Comptes de démonstration

Ils sont créés au premier lancement.

| Rôle | Email | Mot de passe |
|---|---|---|
| Administrateur | `admin@toong.tn` | `toong-admin-2026` |
| Citoyen | `citoyen@toong.tn` | `toong-citoyen-2026` |

## Assistant

L'assistant est écrit en Python (dossier `ragmodel/`). L'application le démarre toute seule quand le citoyen ouvre l'écran **Assistant**. À préparer une seule fois :

1. installer Python, puis les bibliothèques : `pip install -r ragmodel/requirements.txt`
2. créer le fichier `ragmodel/.env` avec la clé Groq : `API_KEY=...` (ce fichier n'est jamais envoyé sur Git)

Sans cela, le reste de l'application fonctionne normalement.

## Données

Les données sont enregistrées dans trois fichiers JSON, créés dans le dossier du projet au premier lancement (il faut donc lancer l'application depuis ce dossier) :

- `poubelles.json` : les poubelles. `type` vaut `PLASTIQUE`, `VERRE`, `PAPIER`, `ORGANIQUE`, `DANGEREUX` ou `RESIDUELLE`.
- `users.json` : les comptes. Les mots de passe ne sont pas enregistrés en clair.
- `signalements.json` : les signalements des citoyens et les réponses.

## Organisation

```
pom.xml                              dépendances (JavaFX, Gson) et build
src/main/java/ecrans/                les écrans JavaFX ; Lanceur est le point d'entrée
src/main/java/models/                les poubelles
src/main/java/models/persons/        les comptes : citoyen et administrateur
src/main/java/models/signalements/   les signalements
src/main/java/models/chatbot/        le lien entre l'application et l'assistant Python
src/main/resources/ecrans/           style.css, la carte Leaflet (carte.html) et les images
ragmodel/                            l'assistant : recherche des poubelles et réponses (Python)
mascot/                              la mascotte
```
