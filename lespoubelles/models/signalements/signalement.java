package models.signalements;

import java.time.LocalDateTime;

public class signalement {
    private final int id;
    private final String idUser;          // who complained
    private final String codePoubelle;    // which bin (can be null for a general complaint)
    private final String description;
    private final LocalDateTime date;
    private String statut;                // EN_ATTENTE, VALIDE or REJETE
    private String reponse;               // the admin's answer

    /** new complaint: today, waiting for the admin */
    public signalement(int id, String idUser, String codePoubelle, String description) {
        this(id, idUser, codePoubelle, description, LocalDateTime.now(), "EN_ATTENTE", null);
    }

    /** complaint loaded from the file */
    public signalement(int id, String idUser, String codePoubelle, String description,
                       LocalDateTime date, String statut, String reponse) {
        if (description == null || description.isBlank())
            throw new IllegalArgumentException("La description est obligatoire.");
        this.id = id;
        this.idUser = idUser;
        this.codePoubelle = codePoubelle;
        this.description = description;
        this.date = date;
        this.statut = statut;
        this.reponse = reponse;
    }

    public void valider(String reponse) { traiter("VALIDE", reponse); }
    public void rejeter(String reponse) { traiter("REJETE", reponse); }

    private void traiter(String nouveauStatut, String reponse) {
        if (!statut.equals("EN_ATTENTE"))
            throw new IllegalStateException("Ce signalement a déjà été traité.");
        this.statut = nouveauStatut;
        this.reponse = reponse;
    }

    public int getId() { return id; }
    public String getIdUser() { return idUser; }
    public String getCodePoubelle() { return codePoubelle; }
    public String getDescription() { return description; }
    public LocalDateTime getDate() { return date; }
    public String getStatut() { return statut; }
    public String getReponse() { return reponse; }
}