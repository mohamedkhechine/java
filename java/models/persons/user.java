package models.persons; // la classe appartient au sous-package « models.persons »

import java.security.MessageDigest;      // sert à comparer deux empreintes de mot de passe
import java.security.SecureRandom;       // un générateur de nombres aléatoires sûr
import java.security.spec.KeySpec;       // la description du calcul d'empreinte à faire
import java.time.LocalDate;              // une date sans heure (ex. 15/12/2026)
import java.util.Base64;                 // transforme des octets en texte, et inversement
import javax.crypto.SecretKeyFactory;    // l'outil Java qui calcule l'empreinte
import javax.crypto.spec.PBEKeySpec;     // les réglages du calcul (mot de passe, sel, nombre de tours)

import models.poubelles;                 // la liste des poubelles, pour vérifier un code signalé
import models.signalements.signalement;  // un signalement
import models.signalements.signalements; // la liste des signalements

// Un utilisateur (citoyen) de l'application.
public class user {
    private final String id;                // identifiant unique ; « final » : il ne change jamais après la création
    private String nom;                     // nom de famille
    private String prenom;                  // prénom
    private String email;                   // adresse email, sert à se connecter
    private String motDePasse;              // jamais le vrai mot de passe : son empreinte, sous la forme "pbkdf2$sel$empreinte"
    private final LocalDate dateInscription; // jour de création du compte

    // Constructeur pour un nouveau compte : la date d'inscription est aujourd'hui.
    public user(String id, String nom, String prenom, String email, String motDePasse) {
        this(id, nom, prenom, email, motDePasse, LocalDate.now()); // « this(...) » appelle l'autre constructeur ci-dessous
    }

    // Constructeur pour un compte relu dans le fichier : on garde la date enregistrée.
    public user(String id, String nom, String prenom, String email, String motDePasse, LocalDate dateInscription) {
        if (id == null || id.isBlank()) throw new IllegalArgumentException("L'identifiant est obligatoire."); // un identifiant vide est refusé
        this.id = id;        // on enregistre l'identifiant
        setNom(nom);         // vérifie puis enregistre le nom
        setPrenom(prenom);   // vérifie puis enregistre le prénom
        setEmail(email);     // vérifie puis enregistre l'email
        if (motDePasse != null && motDePasse.startsWith(PREFIXE)) { // le texte commence par "pbkdf2$" : c'est déjà une empreinte (compte relu du fichier)
            this.motDePasse = motDePasse;   // on la garde telle quelle
        } else {                            // sinon c'est un vrai mot de passe tapé à l'inscription
            setMotDePasse(motDePasse);      // on calcule et on garde son empreinte
        }
        this.dateInscription = dateInscription; // on enregistre la date d'inscription
    }

    // Connexion : on refait le calcul d'empreinte avec le mot de passe tapé, puis on compare.
    public boolean seConnecter(String mdp) {
        if (mdp == null) return false;                              // rien n'a été tapé : connexion refusée
        String[] parties = motDePasse.split("\\$");                 // découpe "pbkdf2$sel$empreinte" en 3 morceaux au niveau des "$"
        byte[] sel = Base64.getDecoder().decode(parties[1]);        // 2e morceau : le sel, retransformé en octets
        byte[] attendu = Base64.getDecoder().decode(parties[2]);    // 3e morceau : l'empreinte enregistrée
        return MessageDigest.isEqual(attendu, pbkdf2(mdp, sel));    // vrai si l'empreinte du mot de passe tapé est la même
    }

    public String getId() { return id; }                                 // renvoie l'identifiant
    public String getNom() { return nom; }                               // renvoie le nom
    public String getPrenom() { return prenom; }                         // renvoie le prénom
    public String getEmail() { return email; }                           // renvoie l'email
    public LocalDate getDateInscription() { return dateInscription; }    // renvoie la date d'inscription

    public void setNom(String nom) {
        if (nom == null || nom.isBlank()) throw new IllegalArgumentException("Le nom est obligatoire."); // un nom vide est refusé
        this.nom = nom; // on enregistre le nom
    }

    public void setPrenom(String prenom) {
        if (prenom == null || prenom.isBlank()) throw new IllegalArgumentException("Le prénom est obligatoire."); // un prénom vide est refusé
        this.prenom = prenom; // on enregistre le prénom
    }

    public void setEmail(String email) {
        if (email == null || !email.contains("@")) throw new IllegalArgumentException("Email invalide."); // un email doit contenir un @
        this.email = email; // on enregistre l'email
    }

    // Enregistre un nouveau mot de passe sous forme d'empreinte.
    public void setMotDePasse(String motDePasse) {
        if (motDePasse == null || motDePasse.length() < 8)          // au moins 8 caractères
            throw new IllegalArgumentException("Le mot de passe doit faire au moins 8 caractères."); // sinon refusé
        byte[] sel = new byte[16];                                  // le « sel » : 16 octets...
        new SecureRandom().nextBytes(sel);                          // ...tirés au hasard, différents pour chaque mot de passe
        this.motDePasse = PREFIXE                                   // on écrit "pbkdf2$"
                + Base64.getEncoder().encodeToString(sel) + "$"     // puis le sel en texte, puis "$"
                + Base64.getEncoder().encodeToString(pbkdf2(motDePasse, sel)); // puis l'empreinte en texte
    }

    // Renvoie l'empreinte. Pas de « public » : seules les classes du package persons (users) peuvent l'utiliser.
    String getMotDePasse() { return motDePasse; }

    // Calcul de l'empreinte d'un mot de passe
    // On ne garde jamais le vrai mot de passe dans le fichier : on garde une « empreinte »,
    // un texte calculé à partir du mot de passe et du sel, avec lequel on ne peut pas retrouver le mot de passe.

    private static final String PREFIXE = "pbkdf2$";  // début de toute empreinte enregistrée
    private static final int ITERATIONS = 100_000;    // le calcul est répété 100 000 fois pour être lent à deviner

    private static byte[] pbkdf2(String mdp, byte[] sel) {
        try {
            KeySpec spec = new PBEKeySpec(mdp.toCharArray(), sel, ITERATIONS, 256); // réglages : mot de passe, sel, nombre de tours, taille (256 bits)
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded(); // calcule l'empreinte et la renvoie en octets
        } catch (Exception e) {                                                 // le calcul est impossible sur cet ordinateur
            throw new IllegalStateException("Hachage impossible", e);           // on arrête avec un message clair
        }
    }

    // Le citoyen signale un problème sur une poubelle.
    // codePoubelle peut valoir null pour un signalement général, sans poubelle précise.
    public signalement signaler(signalements liste, poubelles lesPoubelles, String codePoubelle, String description) {
        return liste.ajouter(getId(), codePoubelle, description, lesPoubelles); // la liste des signalements vérifie le code puis crée le signalement
    }
}
