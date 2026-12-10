package com.ecotri.modele;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

public class Utilisateur {
    private String identifiant;
    private String nom;
    private Role role;
    // Le mot de passe n'est jamais stocké en clair, seulement son empreinte SHA-256
    private String motDePasseHash;

    public Utilisateur(String identifiant, String nom, Role role, String motDePasse) {
        this.identifiant = identifiant;
        this.nom = nom;
        this.role = role;
        this.motDePasseHash = hacher(identifiant, motDePasse);
    }

    public boolean verifierMotDePasse(String motDePasse) {
        return hacher(identifiant, motDePasse).equals(motDePasseHash);
    }

    public boolean estAdministrateur() {
        return role == Role.ADMINISTRATEUR;
    }

    public String getIdentifiant() {
        return identifiant;
    }

    public String getNom() {
        return nom;
    }

    public Role getRole() {
        return role;
    }

    private static String hacher(String identifiant, String motDePasse) {
        try {
            byte[] empreinte = MessageDigest.getInstance("SHA-256")
                    .digest((identifiant + ":" + motDePasse).getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(empreinte);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
