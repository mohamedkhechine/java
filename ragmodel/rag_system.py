import json
import math
import os
import re
import unicodedata
from rank_bm25 import BM25Okapi

# the app's own bins file (base/poubelles.json), so bins edited on the map are seen here
FICHIER = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "base", "poubelles.json")
POIDS_BM25 = 2.0      # keywords and distance count double in RRF
POIDS_UTILE = 1.0
K = 60                # standard RRF constant

# words that say nothing about the place or the bin type
MOTS_VIDES = {
    "je", "suis", "tu", "il", "on", "nous", "vous", "le", "la", "les", "un", "une", "des",
    "de", "du", "d", "l", "a", "au", "aux", "et", "ou", "en", "dans", "pour", "par", "sur",
    "avec", "pres", "proche", "cote", "vers", "ici", "est", "sont", "ce", "cette", "ces",
    "mon", "ma", "mes", "que", "qui", "quoi", "quel", "quelle", "comment", "dois", "doit",
    "faut", "peux", "veux", "jeter", "mettre", "poubelle", "poubelles", "trouver", "rue",
    "avenue", "carthage", "sidi", "bou", "said",
    "any", "bins", "bin", "near", "me", "im", "i", "am", "in", "the", "where", "can", "is",
}

# which bin type each kind of waste goes in (words without accents)
TYPES = {
    "VERRE": {"verre", "bocal", "bocaux", "pot", "vin", "glass"},
    "PLASTIQUE": {"plastique", "plastiques", "bouteille", "bouteilles", "canette", "canettes",
                  "emballage", "emballages", "sac", "sachet", "aluminium", "conserve", "plastic"},
    "PAPIER": {"papier", "papiers", "carton", "cartons", "journal", "journaux", "magazine", "livre", "paper"},
    "ORGANIQUE": {"organique", "epluchures", "epluchure", "restes", "nourriture", "fruit", "fruits",
                  "legumes", "compost", "marc", "cafe", "pain", "coquilles", "food"},
    "DANGEREUX": {"dangereux", "pile", "piles", "batterie", "batteries", "medicament",
                  "medicaments", "ampoule", "ampoules", "peinture", "huile", "produits", "chimique",
                  "battery"},
    "RESIDUEL": {"residuel", "residuels", "couche", "couches", "mouchoir", "mouchoirs",
                 "megot", "megots", "poussiere", "vaisselle", "cassee"},
}


def normaliser(texte):
    """lowercase, no accents, no stop words: 'Saïd' -> 'said'"""
    texte = unicodedata.normalize("NFD", texte.lower())
    texte = "".join(c for c in texte if unicodedata.category(c) != "Mn")
    return [m for m in re.findall(r"[a-z0-9]+", texte) if m not in MOTS_VIDES]


def types_demandes(question):
    """bin types the question talks about: 'une pile' -> {'DANGEREUX'}"""
    mots = set(normaliser(question))
    return {t for t, mots_type in TYPES.items() if mots & mots_type}


def ville_demandee(question):
    """'CAR' if the question names Carthage, 'SBS' for Sidi Bou Saïd, None otherwise
    (read before stop words are removed, since 'carthage' is one of them)"""
    texte = unicodedata.normalize("NFD", question.lower())
    texte = "".join(c for c in texte if unicodedata.category(c) != "Mn")
    if "sidi bou" in texte or "sbs" in texte:
        return "SBS"
    if "carthage" in texte or "carthag" in texte:
        return "CAR"
    return None


def charger_poubelles():
    """re-read the file each call, so new bins are always included"""
    with open(FICHIER, encoding="utf-8") as f:
        return json.load(f)


def decrire(p):
    """one bin as text for the LLM"""
    if p["horsService"]:
        etat = "HORS SERVICE"
    elif p["tauxRemplissage"] >= 100:
        etat = "PLEINE"
    elif p["tauxRemplissage"] >= 80:
        etat = "presque pleine"
    else:
        etat = "disponible"
    return (f"{p['code']} | {p['type']} | {p['adresse']} | "
            f"rempli à {p['tauxRemplissage']}% ({etat}) | vidage à {p['heureVidage']}")


def classement_bm25(question, poubelles):
    """indexes of bins matching the question's keywords, best first"""
    docs = [normaliser(f"{p['adresse']} {p['type']} {p['code']}") for p in poubelles]
    scores = BM25Okapi(docs).get_scores(normaliser(question))
    trouves = [i for i in range(len(poubelles)) if scores[i] > 0]
    return sorted(trouves, key=lambda i: scores[i], reverse=True)


def classement_utile(poubelles):
    """indexes, most usable first (in service, least full)"""
    return sorted(range(len(poubelles)),
                  key=lambda i: (poubelles[i]["horsService"], poubelles[i]["tauxRemplissage"]))


def position_utilisateur(question, poubelles):
    """where the user is: middle of the bins whose ADDRESS matches ('près de Byrsa').
    None if no place is named."""
    adresses = [normaliser(p["adresse"]) for p in poubelles]
    scores = BM25Okapi(adresses).get_scores(normaliser(question))
    lieux = [p for p, sc in zip(poubelles, scores) if sc > 0]
    if not lieux:
        return None
    return (sum(p["latitude"] for p in lieux) / len(lieux),
            sum(p["longitude"] for p in lieux) / len(lieux))


def distance_km(lat1, lon1, lat2, lon2):
    """Haversine distance (same formula as RG09 in the design)"""
    dlat, dlon = math.radians(lat2 - lat1), math.radians(lon2 - lon1)
    a = (math.sin(dlat / 2) ** 2
         + math.cos(math.radians(lat1)) * math.cos(math.radians(lat2)) * math.sin(dlon / 2) ** 2)
    return 2 * 6371 * math.asin(math.sqrt(a))


def rrf(classements_et_poids):
    """Reciprocal Rank Fusion: score = sum of weight / (K + rank)"""
    scores = {}
    for classement, poids in classements_et_poids:
        for rang, i in enumerate(classement, start=1):
            scores[i] = scores.get(i, 0) + poids / (K + rang)
    return sorted(scores, key=scores.get, reverse=True)


def rechercher(question, nb=5):
    """the nb bins that best fit the question, as text"""
    toutes = charger_poubelles()
    position = position_utilisateur(question, toutes)  # searched over ALL bins

    poubelles = toutes
    ville = ville_demandee(question)
    if ville:  # "im in carthage" -> only Carthage bins
        poubelles = [p for p in poubelles if p["code"].startswith(ville)]
    types = types_demandes(question)
    if types:  # only bins of the right type (a pile never goes in the glass bin)
        poubelles = [p for p in poubelles if p["type"] in types]

    tous = list(range(len(poubelles)))
    utiles = classement_utile(poubelles)
    if position:  # place named: closest first + keywords + usable
        lat, lon = position
        proches = sorted(tous, key=lambda i: distance_km(lat, lon,
                         poubelles[i]["latitude"], poubelles[i]["longitude"]))
        ordre = rrf([(proches, POIDS_BM25),
                     (classement_bm25(question, poubelles), POIDS_BM25),
                     (utiles, POIDS_UTILE)])
    else:         # no place: keywords + usable
        mots = classement_bm25(question, poubelles)
        candidats = set(mots) if mots else set(tous)
        ordre = rrf([(mots, POIDS_BM25),
                     ([i for i in utiles if i in candidats], POIDS_UTILE)])

    lignes = []
    for i in ordre[:nb]:
        ligne = decrire(poubelles[i])
        if position:
            ligne += f" | à {distance_km(*position, poubelles[i]['latitude'], poubelles[i]['longitude']):.1f} km"
        lignes.append(ligne)
    return "\n".join(lignes)


def construire_messages(question, historique, prompt_systeme):
    """system prompt + bins found + history + new question"""
    contexte = rechercher(question)
    systeme = (f"{prompt_systeme}\n\n"
               f"Poubelles utiles pour cette question (code | type | adresse | état | vidage | distance) :\n"
               f"{contexte}\n"
               f"Ne conseille jamais une poubelle PLEINE ou HORS SERVICE.")
    return [{"role": "system", "content": systeme}] + historique + [{"role": "user", "content": question}]
