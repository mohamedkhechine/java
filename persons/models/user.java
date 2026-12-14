package models;

import java.time.LocalDate;

public class user {
    private final String id;
    private String nom;
    private String prenom;
    private String email;
    private String motDePasse;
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
        setMotDePasse(motDePasse);
        this.dateInscription = dateInscription;
    }

    public boolean seConnecter(String mdp) {
        return motDePasse.equals(mdp);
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
            throw new IllegalArgumentException("Le mot de passe doit faire au moins 8 caractères."); // RG23
        this.motDePasse = motDePasse;
    }
}