package models.poubelleRecyclable;

import models.poubelle;

// middle level: Poubelle -> PoubelleRecyclable -> PoubelleVerre (3 levels)
public abstract class poubelleRecyclable extends poubelle {

    public poubelleRecyclable(int capaciteLitres, String code, double longitude, double latitude) {
        super(capaciteLitres, code, longitude, latitude);
    }

    // every recyclable bin must say which material it takes
    public abstract String getMatiere();
}