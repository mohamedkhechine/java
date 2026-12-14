package models;

public abstract class poubelle {
    private int capaciteLitres;
    private String code;
    private double longitude;
    private double latitude;
    private int tauxRemplissage;
    private boolean horsService;   // RG06: broken or blocked, set by an admin


    public poubelle(int capaciteLitres, String code, double longitude, double latitude) {
        setCode(code);                 // the setters check every value
        setLatitude(latitude);
        setLongitude(longitude);
        setCapaciteLitres(capaciteLitres);
    }

    // each subclass must say what it is (polymorphism)
    public abstract String getType();
    public abstract String getCouleur();

    public int getCapaciteLitres() {
         return capaciteLitres;
    }

    public String getCode() {
        return code;
    }

    public double getLongitude() {
        return longitude;
    }

    public double getLatitude() {
        return latitude;
    }
     
    public int getTauxRemplissage() {
        return tauxRemplissage;
    }   

    public void setTauxRemplissage(int tauxRemplissage) {
        if(tauxRemplissage < 0 || tauxRemplissage > 100) {
            throw new IllegalArgumentException("Taux de remplissage doit être entre 0 et 100.");
        }
        this.tauxRemplissage = tauxRemplissage;
    }

    public void setCapaciteLitres(int capaciteLitres) {
        if(capaciteLitres <= 0) {
            throw new IllegalArgumentException("Capacité en litres doit être un nombre positif.");
        }
        this.capaciteLitres = capaciteLitres;
    }

    public void setCode(String code) {
        if (code == null || code.isBlank()) {
            throw new IllegalArgumentException("Le code ne peut pas être vide.");
        }
        this.code = code;
    }

    public void setLongitude(double longitude) {
        if (longitude < -180 || longitude > 180) {
            throw new IllegalArgumentException("Longitude must be between -180 and 180 degrees.");
        }
        this.longitude = longitude;
    }

    public void setLatitude(double latitude) {
        if (latitude < -90 || latitude > 90) {
            throw new IllegalArgumentException("Latitude must be between -90 and 90 degrees.");
        }
        this.latitude = latitude;
    }

    // ---------- state (RG03, RG05, RG06) ----------

    /** the state follows from the fill level, unless the bin is out of service */
    public EtatPoubelle getEtat() {
        if (horsService) return EtatPoubelle.HORS_SERVICE;
        if (tauxRemplissage >= 100) return EtatPoubelle.PLEINE;
        if (tauxRemplissage >= 80) return EtatPoubelle.PRESQUE_PLEINE;
        return EtatPoubelle.DISPONIBLE;
    }

    /** a citizen can only drop waste in a bin that is not full and in service */
    public boolean estUtilisable() {
        EtatPoubelle e = getEtat();
        return e == EtatPoubelle.DISPONIBLE || e == EtatPoubelle.PRESQUE_PLEINE;
    }

    public boolean estPleine() {
        return tauxRemplissage >= 100;
    }

    /** the truck emptied it (RG05) */
    public void vider() {
        tauxRemplissage = 0;
    }

    public boolean isHorsService() {
        return horsService;
    }

    public void setHorsService(boolean horsService) {
        this.horsService = horsService;
    }
}
