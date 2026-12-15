package models.poubelleRecyclable; // la classe appartient au sous-package « models.poubelleRecyclable »

import models.poubelle; // la classe mère est dans un autre package : il faut l'importer

// Niveau intermédiaire de l'héritage : poubelle -> poubelleRecyclable -> poubelleVerre (3 niveaux).
// Elle reste « abstract » : on crée seulement une poubelle de verre, de papier ou de plastique.
public abstract class poubelleRecyclable extends poubelle {

    // Constructeur : il transmet simplement les informations à la classe mère.
    public poubelleRecyclable(int capaciteLitres, String code, double longitude, double latitude) {
        super(capaciteLitres, code, longitude, latitude); // appelle le constructeur de poubelle
    }

    // Chaque poubelle recyclable doit dire quelle matière elle accepte.
    public abstract String getMatiere();
}
