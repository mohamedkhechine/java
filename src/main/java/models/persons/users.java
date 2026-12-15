package models.persons; // la classe appartient au sous-package « models.persons »

import java.util.ArrayList;     // une liste dont la taille s'adapte toute seule
import java.util.List;          // le type général « liste »

import java.io.IOException;     // l'erreur lancée quand un fichier ne peut pas être lu ou écrit
import java.io.Reader;          // un objet qui lit un fichier texte
import java.io.Writer;          // un objet qui écrit dans un fichier texte
import java.nio.file.Files;     // des méthodes toutes prêtes pour manipuler les fichiers
import java.nio.file.Path;      // le chemin (l'emplacement) d'un fichier
import java.time.LocalDate;     // une date sans heure
import com.google.gson.*;       // Gson : lit et écrit le format JSON

// Le gestionnaire des comptes : il garde la liste des utilisateurs et des administrateurs,
// gère l'inscription, la connexion et la suppression, et enregistre tout dans users.json.
public class users {
    private final ArrayList<user> liste = new ArrayList<>();                  // tous les comptes (user et admin)
    private static final Path FICHIER = Path.of("users.json");                // le fichier où les comptes sont enregistrés
    private final Gson gson = new GsonBuilder().setPrettyPrinting().create(); // l'outil Gson, réglé pour écrire un JSON bien présenté
    private boolean chargement = false; // vaut true pendant la lecture du fichier, pour ne pas le réécrire à chaque compte lu

    public users() {
        charger(); // dès que le gestionnaire est créé, il relit les comptes déjà enregistrés
    }

    // Crée un user ou un admin selon le rôle donné, puis l'ajoute à la liste.
    public user creer(String role, String id, String nom, String prenom, String email,
                      String motDePasse, LocalDate dateInscription) {
        user u = switch (role) { // le switch choisit selon la valeur du rôle
            case "USER"  -> new user(id, nom, prenom, email, motDePasse, dateInscription);  // un citoyen
            case "ADMIN" -> new admin(id, nom, prenom, email, motDePasse, dateInscription); // un administrateur (c'est aussi un user)
            default -> throw new IllegalArgumentException("Rôle inconnu : " + role);        // aucun rôle ne correspond : erreur
        };
        ajouter(u); // on range le nouveau compte dans la liste
        return u;   // on le renvoie
    }

    // Même chose pour un compte qui s'inscrit aujourd'hui.
    public user creer(String role, String id, String nom, String prenom, String email, String motDePasse) {
        return creer(role, id, nom, prenom, email, motDePasse, LocalDate.now()); // appelle la méthode ci-dessus avec la date du jour
    }

    // Le prochain identifiant libre pour un citoyen : U1, U2, U3...
    public String prochainId() {
        int numero = 1;
        while (trouverParId("U" + numero) != null) { // tant que cet identifiant est pris, on essaie le suivant
            numero++;
        }
        return "U" + numero;
    }

    // Ajoute un compte. L'identifiant et l'email doivent être uniques.
    public void ajouter(user u) {
        if (trouverParId(u.getId()) != null) {       // un compte a déjà cet identifiant ?
            throw new IllegalArgumentException("L'identifiant " + u.getId() + " existe déjà."); // oui : refusé
        }
        if (trouverParEmail(u.getEmail()) != null) { // un compte a déjà cet email ?
            throw new IllegalArgumentException("L'email " + u.getEmail() + " est déjà utilisé."); // oui : refusé
        }
        liste.add(u);                   // on ajoute le compte à la liste
        if (!chargement) sauvegarder(); // on enregistre le fichier, sauf pendant sa lecture
    }

    // Supprime un compte. Le dernier administrateur ne peut pas être supprimé.
    public boolean supprimer(String id) {
        user u = trouverParId(id);  // on cherche le compte
        if (u == null) return false; // il n'existe pas : rien à supprimer
        if (u instanceof admin && nombreAdmins() == 1) { // instanceof : vrai si u est un admin ; et c'est le seul ?
            throw new IllegalStateException("Impossible de supprimer le dernier administrateur."); // alors on refuse
        }
        liste.remove(u); // on retire le compte de la liste
        sauvegarder();   // on enregistre la nouvelle liste
        return true;     // la suppression a eu lieu
    }

    // Connexion : renvoie le compte si l'email et le mot de passe sont bons, sinon null.
    public user connexion(String email, String motDePasse) {
        user u = trouverParEmail(email);                     // on cherche le compte par son email
        if (u != null && u.seConnecter(motDePasse)) return u; // compte trouvé ET bon mot de passe : connexion réussie
        return null;                                          // sinon : connexion refusée
    }

    // Cherche un compte par son identifiant. Renvoie null s'il n'existe pas.
    public user trouverParId(String id) {
        for (user u : liste) {                   // on parcourt les comptes un par un
            if (u.getId().equals(id)) return u;  // même identifiant : on le renvoie
        }
        return null;                             // pas trouvé
    }

    // Cherche un compte par son email (sans tenir compte des majuscules). Renvoie null s'il n'existe pas.
    public user trouverParEmail(String email) {
        for (user u : liste) {                               // on parcourt les comptes un par un
            if (u.getEmail().equalsIgnoreCase(email)) return u; // même email : on le renvoie
        }
        return null;                                         // pas trouvé
    }

    // Compte le nombre d'administrateurs.
    public int nombreAdmins() {
        int n = 0;                 // compteur, à 0 au départ
        for (user u : liste) {     // on parcourt les comptes
            if (u instanceof admin) n++; // c'est un admin : on ajoute 1 au compteur
        }
        return n;                  // le total
    }

    // À appeler après avoir modifié un compte (ex. setEmail) pour l'enregistrer.
    public void enregistrer() {
        sauvegarder(); // réécrit le fichier avec la liste actuelle
    }

    // Renvoie une copie de la liste qu'on ne peut pas modifier.
    public List<user> getListe() {
        return List.copyOf(liste); // List.copyOf fabrique cette copie non modifiable
    }

    public int taille() {
        return liste.size(); // le nombre de comptes
    }

    // Lecture et écriture du fichier JSON

    private void sauvegarder() {
        JsonArray tableau = new JsonArray();  // le tableau JSON [ ] qui contiendra tous les comptes
        for (user u : liste) {                // pour chaque compte :
            JsonObject o = new JsonObject();  // un objet JSON { } vide
            o.addProperty("role", u instanceof admin ? "ADMIN" : "USER"); // « condition ? a : b » vaut a si la condition est vraie, sinon b
            o.addProperty("id", u.getId());                // "id": "U1"
            o.addProperty("nom", u.getNom());              // "nom": "Trabelsi"
            o.addProperty("prenom", u.getPrenom());        // "prenom": "Leila"
            o.addProperty("email", u.getEmail());          // "email": "leila@exemple.tn"
            o.addProperty("motDePasse", u.getMotDePasse()); // l'empreinte, jamais le vrai mot de passe
            o.addProperty("dateInscription", u.getDateInscription().toString()); // la date en texte, ex. "2026-12-14"
            tableau.add(o);                   // on ajoute l'objet au tableau
        }
        try (Writer w = Files.newBufferedWriter(FICHIER)) { // ouvre le fichier en écriture ; il sera refermé tout seul
            gson.toJson(tableau, w);                        // Gson écrit tout le tableau dans le fichier
        } catch (IOException e) {                           // le fichier n'a pas pu être écrit
            throw new RuntimeException("Impossible d'écrire " + FICHIER, e); // on arrête avec un message clair
        }
    }

    private void charger() {
        if (!Files.exists(FICHIER)) return; // premier lancement : le fichier n'existe pas encore
        chargement = true;                  // on signale que la lecture commence
        try (Reader r = Files.newBufferedReader(FICHIER)) { // ouvre le fichier en lecture ; il sera refermé tout seul
            if (Files.size(FICHIER) == 0) return;           // fichier vide (0 octet) : aucun compte à lire
            for (JsonElement e : JsonParser.parseReader(r).getAsJsonArray()) { // lit le tableau JSON et parcourt chacun de ses éléments
                JsonObject o = e.getAsJsonObject();         // l'élément est un objet { } qui décrit un compte
                creer(o.get("role").getAsString(),          // on recrée le compte avec creer() : le rôle,
                      o.get("id").getAsString(),            // l'identifiant,
                      o.get("nom").getAsString(),           // le nom,
                      o.get("prenom").getAsString(),        // le prénom,
                      o.get("email").getAsString(),         // l'email,
                      o.get("motDePasse").getAsString(),    // l'empreinte du mot de passe,
                      LocalDate.parse(o.get("dateInscription").getAsString())); // et la date (parse() transforme le texte en date)
            }
        } catch (IOException e) {           // le fichier n'a pas pu être lu
            throw new RuntimeException("Impossible de lire " + FICHIER, e); // on arrête avec un message clair
        } finally {                         // s'exécute toujours, même après un return ou une erreur
            chargement = false;             // la lecture est terminée
        }
    }
}
