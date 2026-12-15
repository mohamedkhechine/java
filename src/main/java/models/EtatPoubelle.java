package models; // ce fichier appartient au package (dossier) « models »

// « enum » : un type qui ne peut prendre QUE les valeurs écrites entre les accolades.
// Une poubelle est donc toujours dans l'un de ces 4 états, jamais autre chose.
public enum EtatPoubelle {
    DISPONIBLE,      // on peut y jeter ses déchets
    PRESQUE_PLEINE,  // remplie à 80 % ou plus, mais encore utilisable
    PLEINE,          // remplie à 100 %
    HORS_SERVICE     // cassée ou bloquée : mise hors service par un administrateur
}
