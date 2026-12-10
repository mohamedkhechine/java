package com.ecotri.modele;

import java.time.LocalTime;
import java.util.Objects;

public abstract class Poubelle {
    private final String code;
    private final double latitude;
    private final double longitude;
    private final String adresse;
    private int capaciteLitres;
    private int tauxRemplissage;
    private boolean horsService;
    private LocalTime heureVidage;

    protected Poubelle(String code, double latitude, double longitude, String adresse, int capaciteLitres) {
        this.code = code;
        this.latitude = latitude;
        this.longitude = longitude;
        this.adresse = adresse;
        setCapaciteLitres(capaciteLitres);
    }

    public abstract CategorieDechet getCategorie();

    public abstract String getType();

    public abstract String getConseilTri();

    // Même code que le champ "type" des fichiers JSON
    public abstract String getCodeType();

    public String getCouleur() {
        return getCategorie().getCouleur();
    }

    public EtatPoubelle getEtat() {
        return EtatPoubelle.depuis(tauxRemplissage, horsService);
    }

    public boolean estUtilisable() {
        return getEtat().estUtilisable();
    }

    public int getLitresOccupes() {
        return capaciteLitres * tauxRemplissage / 100;
    }

    public int getLitresLibres() {
        return capaciteLitres - getLitresOccupes();
    }

    public void mettreAJourRemplissage(int taux) {
        tauxRemplissage = Math.max(0, Math.min(100, taux));
    }

    public final void setCapaciteLitres(int capaciteLitres) {
        if (capaciteLitres <= 0) {
            throw new IllegalArgumentException("La capacité doit être un nombre de litres positif");
        }
        this.capaciteLitres = capaciteLitres;
    }

    public void setHeureVidage(LocalTime heureVidage) {
        this.heureVidage = Objects.requireNonNull(heureVidage);
    }

    public void setHorsService(boolean horsService) {
        this.horsService = horsService;
    }

    public String getCode() {
        return code;
    }

    public double getLatitude() {
        return latitude;
    }

    public double getLongitude() {
        return longitude;
    }

    public String getAdresse() {
        return adresse;
    }

    public int getCapaciteLitres() {
        return capaciteLitres;
    }

    public int getTauxRemplissage() {
        return tauxRemplissage;
    }

    public boolean estHorsService() {
        return horsService;
    }

    public LocalTime getHeureVidage() {
        return heureVidage;
    }
}
