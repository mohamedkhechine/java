import json
import math
import os
import re
import unicodedata
from datetime import datetime
from rank_bm25 import BM25Okapi

DOSSIER = os.path.dirname(os.path.abspath(__file__))              # le dossier ragmodel
FICHIER = os.path.join(DOSSIER, "..", "poubelles.json")           # les poubelles enregistrées par Toong
with open(os.path.join(DOSSIER, "lieux.json"), encoding="utf-8") as f:
    LIEUX = json.load(f)                                          # les lieux connus : nom, ville et position
DISTANCE_MAX = 0.3    # en km : plus loin que cela, une poubelle n'est pas rattachée à un lieu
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
    "RESIDUELLE": {"residuel", "residuels", "couche", "couches", "mouchoir", "mouchoirs",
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
    """'Carthage' or 'Sidi Bou Saïd' if the question names the town, None otherwise
    (read before stop words are removed, since 'carthage' is one of them)"""
    texte = unicodedata.normalize("NFD", question.lower())
    texte = "".join(c for c in texte if unicodedata.category(c) != "Mn")
    if "sidi bou" in texte or "sbs" in texte:
        return "Sidi Bou Saïd"
    if "carthage" in texte or "carthag" in texte:
        return "Carthage"
    return None


def charger_poubelles():
    """re-read the file each call, so new bins are always included"""
    with open(FICHIER, encoding="utf-8") as f:
        poubelles = json.load(f)
    for p in poubelles:
        situer(p)
    return poubelles


def situer(p):
    """donne à la poubelle l'adresse et la ville du lieu connu le plus proche"""
    def distance(lieu):
        return distance_km(p["latitude"], p["longitude"], lieu["latitude"], lieu["longitude"])

    proche = min(LIEUX, key=distance)
    if distance(proche) <= DISTANCE_MAX:
        p["adresse"], p["ville"] = proche["nom"], proche["ville"]
    else:
        p["adresse"], p["ville"] = "lieu inconnu", None


def decrire_vidage(p):
    """le passage du camion, en texte (la date est écrite comme 2026-12-15T14:30)"""
    passage = p.get("prochainVidage")
    if passage is None:
        return "aucun vidage prévu"
    if passage <= datetime.now().isoformat():
        return "vidage imminent"
    return f"vidage le {passage[8:10]}/{passage[5:7]} à {passage[11:16]}"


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
            f"rempli à {p['tauxRemplissage']}% ({etat}) | {decrire_vidage(p)}")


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


def position_utilisateur(question):
    """where the user is: middle of the known places whose NAME matches ('près de Byrsa').
    None if no place is named."""
    noms = [normaliser(lieu["nom"]) for lieu in LIEUX]
    scores = BM25Okapi(noms).get_scores(normaliser(question))
    lieux = [lieu for lieu, sc in zip(LIEUX, scores) if sc > 0]
    if not lieux:
        return None
    return (sum(lieu["latitude"] for lieu in lieux) / len(lieux),
            sum(lieu["longitude"] for lieu in lieux) / len(lieux))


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
    poubelles = charger_poubelles()
    position = position_utilisateur(question)  # searched over ALL known places

    types = types_demandes(question)
    if types:  # only bins of the right type (a pile never goes in the glass bin)
        poubelles = [p for p in poubelles if p["type"] in types]
    if not poubelles:
        return "Aucune poubelle de ce type."
    ville = ville_demandee(question)
    if ville:  # "im in carthage" -> only Carthage bins
        dans_la_ville = [p for p in poubelles if p["ville"] == ville]
        if dans_la_ville:  # sinon, on garde les poubelles de ce type de l'autre ville
            poubelles = dans_la_ville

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


def poubelle_disponible(contexte):
    """vrai si au moins une poubelle trouvée n'est ni pleine ni hors service"""
    return any("|" in ligne and "(PLEINE)" not in ligne and "(HORS SERVICE)" not in ligne
               for ligne in contexte.split("\n"))


def construire_messages(question, historique, prompt_systeme):
    """system prompt + bins found + history + new question"""
    contexte = rechercher(question)
    systeme = (f"{prompt_systeme}\n\n"
               f"Poubelles utiles pour cette question (code | type | adresse | état | vidage | distance) :\n"
               f"{contexte}\n"
               f"Ne conseille jamais une poubelle PLEINE ou HORS SERVICE.")
    if not poubelle_disponible(contexte):  # le code vérifie, pour que l'IA n'invente pas un autre endroit
        systeme += ("\nAUCUNE de ces poubelles n'est utilisable en ce moment. Si l'utilisateur cherche où jeter ce déchet, "
                    "dis-le clairement et conseille de le garder chez lui, en sécurité, jusqu'au prochain vidage "
                    "(donne la date si elle est prévue). Ne cite aucun autre lieu : ni magasin, ni déchetterie, "
                    "ni centre de tri, car tu ne sais pas s'ils existent.")
    return [{"role": "system", "content": systeme}] + historique + [{"role": "user", "content": question}]
