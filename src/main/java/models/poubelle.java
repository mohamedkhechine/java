package models; // la classe appartient au package « models »

import java.time.Duration;      // Duration : une durée (ex. 90 minutes)
import java.time.LocalDateTime; // LocalDateTime : une date avec une heure (ex. 15/12/2026 à 14:30)

// Classe mère de toutes les poubelles.
// « abstract » : on ne peut pas faire « new poubelle(...) ». On crée seulement
// une poubelle précise (verre, papier, organique...) qui hérite de celle-ci.
public abstract class poubelle {
    private int capaciteLitres;           // volume total de la poubelle, en litres
    private String code;                  // identifiant unique de la poubelle (ex. "P1")
    private double longitude;             // position est-ouest sur la carte, en degrés
    private double latitude;              // position nord-sud sur la carte, en degrés
    private int tauxRemplissage;          // remplissage en pourcentage, de 0 à 100
    private boolean horsService;          // true si un administrateur l'a mise hors service
    private LocalDateTime prochainVidage; // date et heure prévues du passage du camion (null = aucun passage prévu)

    // Constructeur : il est appelé par les sous-classes avec super(...).
    // Il passe par les setters pour que chaque valeur soit vérifiée avant d'être enregistrée.
    public poubelle(int capaciteLitres, String code, double longitude, double latitude) {
        setCode(code);                     // vérifie puis enregistre le code
        setLatitude(latitude);             // vérifie puis enregistre la latitude
        setLongitude(longitude);           // vérifie puis enregistre la longitude
        setCapaciteLitres(capaciteLitres); // vérifie puis enregistre la capacité
    }

    // Méthodes abstraites : aucun code ici, chaque sous-classe doit écrire le sien.
    public abstract String getType();    // le type de la poubelle (ex. "VERRE")
    public abstract String getCouleur(); // la couleur de la poubelle (ex. "vert")

    // Getters : ils renvoient la valeur d'un attribut privé

    public int getCapaciteLitres() {
        return capaciteLitres; // la capacité en litres
    }

    public String getCode() {
        return code; // le code de la poubelle
    }

    public double getLongitude() {
        return longitude; // la longitude
    }

    public double getLatitude() {
        return latitude; // la latitude
    }

    public int getTauxRemplissage() {
        return tauxRemplissage; // le pourcentage de remplissage
    }

    // Setters : ils vérifient une valeur avant de l'enregistrer

    public void setTauxRemplissage(int tauxRemplissage) {
        if (tauxRemplissage < 0 || tauxRemplissage > 100) { // un pourcentage doit rester entre 0 et 100
            throw new IllegalArgumentException("Taux de remplissage doit être entre 0 et 100."); // sinon on refuse avec une erreur
        }
        this.tauxRemplissage = tauxRemplissage; // la valeur est correcte : on l'enregistre
    }

    public void setCapaciteLitres(int capaciteLitres) {
        if (capaciteLitres <= 0) { // une capacité doit être strictement positive
            throw new IllegalArgumentException("Capacité en litres doit être un nombre positif."); // sinon erreur
        }
        this.capaciteLitres = capaciteLitres; // on enregistre la capacité
    }

    public void setCode(String code) {
        if (code == null || code.isBlank()) { // null = aucune valeur ; isBlank() = texte vide ou seulement des espaces
            throw new IllegalArgumentException("Le code ne peut pas être vide."); // un code vide est refusé
        }
        this.code = code; // on enregistre le code
    }

    public void setLongitude(double longitude) {
        if (longitude < -180 || longitude > 180) { // une longitude va de -180 à 180 degrés
            throw new IllegalArgumentException("Longitude must be between -180 and 180 degrees."); // sinon erreur
        }
        this.longitude = longitude; // on enregistre la longitude
    }

    public void setLatitude(double latitude) {
        if (latitude < -90 || latitude > 90) { // une latitude va de -90 à 90 degrés
            throw new IllegalArgumentException("Latitude must be between -90 and 90 degrees."); // sinon erreur
        }
        this.latitude = latitude; // on enregistre la latitude
    }

    // État de la poubelle

    // Calcule l'état à partir du remplissage et du drapeau « hors service ».
    public EtatPoubelle getEtat() {
        if (horsService) return EtatPoubelle.HORS_SERVICE;           // hors service : cet état passe avant tout le reste
        if (tauxRemplissage >= 100) return EtatPoubelle.PLEINE;      // 100 % : pleine
        if (tauxRemplissage >= 80) return EtatPoubelle.PRESQUE_PLEINE; // de 80 à 99 % : presque pleine
        return EtatPoubelle.DISPONIBLE;                               // sinon : disponible
    }

    // Un citoyen peut y jeter ses déchets seulement si elle n'est ni pleine ni hors service.
    public boolean estUtilisable() {
        EtatPoubelle e = getEtat();                                           // on récupère l'état actuel
        return e == EtatPoubelle.DISPONIBLE || e == EtatPoubelle.PRESQUE_PLEINE; // vrai pour ces deux états seulement
    }

    public boolean estPleine() {
        return tauxRemplissage >= 100; // vrai si le remplissage atteint 100 %
    }

    // Le camion est passé : la poubelle est vide et plus aucun passage n'est prévu.
    public void vider() {
        tauxRemplissage = 0;   // remplissage remis à 0 %
        prochainVidage = null; // le passage prévu a eu lieu, il n'y en a plus
    }

    public boolean isHorsService() {
        return horsService; // true si la poubelle est hors service
    }

    public void setHorsService(boolean horsService) {
        this.horsService = horsService; // met la poubelle hors service (true) ou de nouveau en service (false)
    }

    // Délai avant vidage (saisi par l'administrateur)

    public LocalDateTime getProchainVidage() {
        return prochainVidage; // la date et l'heure du prochain passage, ou null
    }

    public void setProchainVidage(LocalDateTime prochainVidage) {
        this.prochainVidage = prochainVidage; // sert à remettre la date lue dans le fichier JSON
    }

    // L'administrateur indique dans combien de minutes le camion passera.
    // On retient l'HEURE du passage (et pas le nombre de minutes) :
    // ainsi le délai affiché diminue tout seul au fil du temps.
    public void planifierVidage(int minutes) {
        if (minutes <= 0) { // un délai nul ou négatif n'a pas de sens
            throw new IllegalArgumentException("Le délai avant vidage doit être positif."); // on refuse la valeur
        }
        prochainVidage = LocalDateTime.now().plusMinutes(minutes); // maintenant + le délai = heure du passage
    }

    // Le temps qu'il reste avant le passage du camion, sous forme de texte.
    public String getDelaiAvantVidage() {
        if (prochainVidage == null) {      // l'administrateur n'a prévu aucun passage
            return "aucun vidage prévu";
        }
        long secondes = Duration.between(LocalDateTime.now(), prochainVidage).getSeconds(); // nombre de secondes entre maintenant et le passage
        if (secondes <= 0) {               // l'heure prévue est atteinte ou dépassée
            return "vidage imminent";
        }
        long minutes = (secondes + 59) / 60; // conversion en minutes, arrondie au-dessus : 30 secondes restantes comptent pour 1 minute
        return (minutes / 60) + " h " + (minutes % 60) + " min"; // ex. 135 minutes -> 135 / 60 = 2 h et 135 % 60 = 15 min
    }
}
