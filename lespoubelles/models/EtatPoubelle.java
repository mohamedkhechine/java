package models;

/** state of a bin, worked out from its fill level and service flag (RG03, RG06) */
public enum EtatPoubelle { DISPONIBLE, PRESQUE_PLEINE, PLEINE, HORS_SERVICE }
