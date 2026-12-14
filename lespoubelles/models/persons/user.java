package models.persons;

import java.security.MessageDigest;
import java.security.SecureRandom;
import java.security.spec.KeySpec;
import java.time.LocalDate;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

import models.signalements.signalement;
import models.signalements.signalements;

public class user {
    private final String id;
    private String nom;
    private String prenom;
    private String email;
    private String motDePasse;   // never the real password: "pbkdf2$salt$hash" (design §2.3)
    private final LocalDate dateInscription;

    /** new user: sign-up date = today */
    public user(String id, String nom, String prenom, String email, String motDePasse) {
        this(id, nom, prenom, email, motDePasse, LocalDate.now());
    }

    /** user loaded from a file: keeps the saved date */
    public user(String id, String nom, String prenom, String email, String motDePasse, LocalDate dateInscription) {
        if (id == null || id.isBlank()) throw new IllegalArgumentException("L'identifiant est obligatoire.");
        this.id = id;
        setNom(nom);
        setPrenom(prenom);
        setEmail(email);
        if (motDePasse != null && motDePasse.startsWith(PREFIXE)) {
            this.motDePasse = motDePasse;   // loaded from users.json: already hashed
        } else {
            setMotDePasse(motDePasse);      // new account: hash it
        }
        this.dateInscription = dateInscription;
    }

    /** hashes what was typed with the same salt and compares */
    public boolean seConnecter(String mdp) {
        if (mdp == null) return false;
        String[] parties = motDePasse.split("\\$");   // pbkdf2 | salt | hash
        byte[] sel = Base64.getDecoder().decode(parties[1]);
        byte[] attendu = Base64.getDecoder().decode(parties[2]);
        return MessageDigest.isEqual(attendu, pbkdf2(mdp, sel));   // constant-time comparison
    }

    public String getId() { return id; }
    public String getNom() { return nom; }
    public String getPrenom() { return prenom; }
    public String getEmail() { return email; }
    public LocalDate getDateInscription() { return dateInscription; }

    public void setNom(String nom) {
        if (nom == null || nom.isBlank()) throw new IllegalArgumentException("Le nom est obligatoire.");
        this.nom = nom;
    }

    public void setPrenom(String prenom) {
        if (prenom == null || prenom.isBlank()) throw new IllegalArgumentException("Le prénom est obligatoire.");
        this.prenom = prenom;
    }

    public void setEmail(String email) {
        if (email == null || !email.contains("@")) throw new IllegalArgumentException("Email invalide.");
        this.email = email;
    }

    public void setMotDePasse(String motDePasse) {
        if (motDePasse == null || motDePasse.length() < 8)
            throw new IllegalArgumentException("Le mot de passe doit faire au moins 8 caractères.");
        byte[] sel = new byte[16];
        new SecureRandom().nextBytes(sel);   // a new random salt for every password
        this.motDePasse = PREFIXE
                + Base64.getEncoder().encodeToString(sel) + "$"
                + Base64.getEncoder().encodeToString(pbkdf2(motDePasse, sel));
    }
    String getMotDePasse() { return motDePasse; }   // the hash, only for users.java to save

    // ---------- hashing (PBKDF2, design §2.3) ----------

    private static final String PREFIXE = "pbkdf2$";
    private static final int ITERATIONS = 100_000;

    private static byte[] pbkdf2(String mdp, byte[] sel) {
        try {
            KeySpec spec = new PBEKeySpec(mdp.toCharArray(), sel, ITERATIONS, 256);
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
        } catch (Exception e) {
            throw new IllegalStateException("Hachage impossible", e);
        }
    }

    public signalement signaler(signalements liste, String codePoubelle, String description) {
        return liste.ajouter(getId(), codePoubelle, description);
    }
}
