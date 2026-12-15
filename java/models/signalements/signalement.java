package models.signalements; // la classe appartient au sous-package « models.signalements »

import java.time.LocalDateTime; // une date avec une heure

// Un signalement : un citoyen prévient l'administrateur d'un problème (poubelle cassée, débordée...).
public class signalement {
    private final int id;                 // numéro du signalement (1, 2, 3...)
    private final String idUser;          // identifiant du citoyen qui a signalé
    private final String codePoubelle;    // code de la poubelle concernée (null pour un signalement général)
    private final String description;     // le texte écrit par le citoyen
    private final LocalDateTime date;     // date et heure du signalement
    private String statut;                // "EN_ATTENTE", "VALIDE" ou "REJETE"
    private String reponse;               // la réponse de l'administrateur (null tant qu'il n'a pas répondu)

    // Constructeur pour un nouveau signalement : daté de maintenant, en attente de l'administrateur.
    public signalement(int id, String idUser, String codePoubelle, String description) {
        this(id, idUser, codePoubelle, description, LocalDateTime.now(), "EN_ATTENTE", null); // appelle le constructeur complet ci-dessous
    }

    // Constructeur complet, utilisé aussi pour un signalement relu dans le fichier.
    public signalement(int id, String idUser, String codePoubelle, String description,
                       LocalDateTime date, String statut, String reponse) {
        if (description == null || description.isBlank())                       // une description vide...
            throw new IllegalArgumentException("La description est obligatoire."); // ...est refusée
        this.id = id;                     // on enregistre chaque information reçue
        this.idUser = idUser;
        this.codePoubelle = codePoubelle;
        this.description = description;
        this.date = date;
        this.statut = statut;
        this.reponse = reponse;
    }

    public void valider(String reponse) { traiter("VALIDE", reponse); } // l'administrateur accepte le signalement
    public void rejeter(String reponse) { traiter("REJETE", reponse); } // l'administrateur rejette le signalement

    // Change le statut et enregistre la réponse. « private » : utilisable seulement dans cette classe.
    private void traiter(String nouveauStatut, String reponse) {
        if (!statut.equals("EN_ATTENTE"))                                   // un signalement déjà traité...
            throw new IllegalStateException("Ce signalement a déjà été traité."); // ...ne peut pas l'être une 2e fois
        this.statut = nouveauStatut; // nouveau statut : VALIDE ou REJETE
        this.reponse = reponse;      // la réponse de l'administrateur
    }

    public int getId() { return id; }                          // renvoie le numéro
    public String getIdUser() { return idUser; }               // renvoie l'identifiant du citoyen
    public String getCodePoubelle() { return codePoubelle; }   // renvoie le code de la poubelle
    public String getDescription() { return description; }     // renvoie la description
    public LocalDateTime getDate() { return date; }            // renvoie la date
    public String getStatut() { return statut; }               // renvoie le statut
    public String getReponse() { return reponse; }             // renvoie la réponse
}
