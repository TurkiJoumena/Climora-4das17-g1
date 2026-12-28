#!/usr/bin/env python3
# donnees de test de toute l'application, creees par la gateway comme le ferait le front
# a lancer dans wsl, a la racine de la branche infra, compose demarre et comptes crees :
#   python3 scripts/donnees-test.py admin ala mariem yosr malek hanin joumena
# le premier nom est le compte admin, les suivants des comptes utilisateur
# un seul mot de passe demande (celui de creer-comptes.sh)
# relancer le script ne cree pas de doublons : ce qui existe deja est garde
import base64
import getpass
import json
import sys
import time
import urllib.error
import urllib.parse
import urllib.request
from datetime import date, timedelta
from pathlib import Path

JETON_URL = "http://localhost:8180/realms/climora/protocol/openid-connect/token"

# villes proches des stations de ms2 (tunis-carthage, monastir, enfidha, sfax), djerba n'en a aucune
VILLES = [
    ("Tunis", 36.8065, 10.1815),
    ("Sousse", 35.8256, 10.6360),
    ("Monastir", 35.7643, 10.8113),
    ("Sfax", 34.7406, 10.7603),
    ("Hammamet", 36.4000, 10.6167),
    ("Bizerte", 37.2744, 9.8739),
    ("Kairouan", 35.6781, 10.0963),
    ("Djerba", 33.8076, 10.8451),
]

# nom, temperature min, temperature max, probabilite de pluie max
TYPES_ACTIVITES = [
    ("Randonnée", 12.0, 28.0, 30),
    ("Plage", 24.0, 38.0, 10),
    ("Vélo", 10.0, 30.0, 20),
    ("Pique-nique", 16.0, 32.0, 15),
    ("Footing", 5.0, 25.0, 40),
]

# rang de l'utilisateur, ville, phenomene
SIGNALEMENTS = [
    (0, "Tunis", "PLUIE_FORTE"),
    (1, "Sousse", "VENT_VIOLENT"),
    (2, "Sfax", "GRELE"),
    (3, "Bizerte", "AUTRE"),
]


class ErreurApi(Exception):
    def __init__(self, methode, url, code, texte):
        # le message lisible quand la reponse est du json (les accents y sont souvent echappes)
        try:
            contenu = json.loads(texte)
            if isinstance(contenu, dict):
                texte = str(contenu.get("message") or contenu.get("error_description")
                            or contenu.get("error") or contenu.get("detail") or texte)
        except ValueError:
            pass
        chemin = urllib.parse.urlsplit(url).path
        super().__init__(f"{methode} {chemin} -> {code or 'injoignable'} {texte.strip()[:300]}")
        self.code = code
        self.texte = texte


def appel(methode, url, jeton=None, corps=None, formulaire=None):
    entetes = {"Accept": "application/json"}
    donnees = None
    if corps is not None:
        donnees = json.dumps(corps).encode()
        entetes["Content-Type"] = "application/json"
    elif formulaire is not None:
        donnees = urllib.parse.urlencode(formulaire).encode()
        entetes["Content-Type"] = "application/x-www-form-urlencoded"
    if jeton:
        entetes["Authorization"] = "Bearer " + jeton
    requete = urllib.request.Request(url, data=donnees, headers=entetes, method=methode)
    try:
        with urllib.request.urlopen(requete, timeout=60) as reponse:
            texte = reponse.read().decode("utf-8", errors="replace")
    except urllib.error.HTTPError as e:
        raise ErreurApi(methode, url, e.code, e.read().decode("utf-8", errors="replace")) from None
    except urllib.error.URLError as e:
        raise ErreurApi(methode, url, 0, str(e.reason)) from None
    if not texte.strip():
        return None
    try:
        return json.loads(texte)
    except ValueError:
        return texte


def lire_env(cle, defaut):
    fichier = Path(".env")
    if fichier.exists():
        for ligne in fichier.read_text(encoding="utf-8").splitlines():
            ligne = ligne.strip()
            if ligne.startswith(cle + "="):
                return ligne.split("=", 1)[1].strip() or defaut
    return defaut


class Comptes:
    def __init__(self, mot_de_passe):
        self.mot_de_passe = mot_de_passe
        self.cache = {}

    def jeton(self, nom):
        connu = self.cache.get(nom)
        if connu and connu["exp"] - time.time() > 30:
            return connu["jeton"]
        reponse = appel("POST", JETON_URL, formulaire={
            "grant_type": "password", "client_id": "climora-front",
            "username": nom, "password": self.mot_de_passe})
        jeton = reponse["access_token"]
        partie = jeton.split(".")[1]
        charge = json.loads(base64.urlsafe_b64decode(partie + "=" * (-len(partie) % 4)))
        self.cache[nom] = {"jeton": jeton, "exp": charge["exp"], "sub": charge.get("sub"),
                           "roles": charge.get("realm_access", {}).get("roles", [])}
        return jeton

    def sub(self, nom):
        self.jeton(nom)
        return self.cache[nom]["sub"]

    def roles(self, nom):
        self.jeton(nom)
        return self.cache[nom]["roles"]


def condition_depuis_code(code):
    # codes meteo wmo d'open-meteo vers les conditions de ms3
    if code in (0, 1):
        return "ENSOLEILLE"
    if code in (2, 3):
        return "NUAGEUX"
    if code in (45, 48):
        return "BROUILLARD"
    if 71 <= code <= 77 or code in (85, 86):
        return "NEIGEUX"
    if code >= 95:
        return "ORAGEUX"
    if 51 <= code <= 82:
        return "PLUVIEUX"
    return "INCONNU"


def main():
    if len(sys.argv) < 3:
        print("usage : python3 scripts/donnees-test.py <admin> <utilisateur> [utilisateur ...]")
        print("exemple : python3 scripts/donnees-test.py admin ala mariem yosr malek hanin joumena")
        sys.exit(1)
    admin = sys.argv[1].lower()
    utilisateurs = [n.lower() for n in sys.argv[2:]]
    base = "http://localhost:" + lire_env("GATEWAY_PORT", "8080")
    comptes = Comptes(getpass.getpass("Mot de passe des comptes : "))
    ids = {}
    types_ids = []
    resultats = []

    def suivies(rang):
        n = len(VILLES)
        return [VILLES[rang % n][0], VILLES[(rang + 1) % n][0], VILLES[(rang + 4) % n][0]]

    def etape(titre, fonction):
        print(f"\n== {titre}")
        try:
            fonction()
            resultats.append((titre, "ok"))
        except ErreurApi as e:
            print(f"   ECHEC : {e}")
            resultats.append((titre, "ECHEC"))
        except (KeyError, TypeError, ValueError, AttributeError) as e:
            print(f"   ECHEC : reponse inattendue ({e!r})")
            resultats.append((titre, "ECHEC"))

    # connexions d'abord : un mauvais mot de passe arrete tout de suite
    print(f"gateway : {base}")
    for nom in [admin] + utilisateurs:
        try:
            comptes.jeton(nom)
        except ErreurApi as e:
            print(f"connexion impossible pour {nom} : {e}")
            sys.exit(1)
        if not comptes.sub(nom):
            print(f"le jeton de {nom} n'a pas d'identifiant (sub) : verifier le realm")
            sys.exit(1)
    if "ADMIN" not in comptes.roles(admin):
        print(f"{admin} n'a pas le role ADMIN : relancer creer-comptes.sh avec {admin}:ADMIN,USER")
        sys.exit(1)
    print(f"connexions ok : {admin} (admin), {', '.join(utilisateurs)}")

    def villes():
        existantes = appel("GET", f"{base}/api/villes?nom=") or []
        par_nom = {v["name"].lower(): v for v in existantes}
        for nom, lat, lon in VILLES:
            if nom.lower() in par_nom:
                print(f"   {nom} : existe deja (id {par_nom[nom.lower()]['id']})")
                continue
            ville = appel("POST", f"{base}/api/villes", comptes.jeton(admin), {
                "name": nom, "country": "Tunisie", "latitude": lat, "longitude": lon,
                "timezone": "Africa/Tunis"})
            par_nom[nom.lower()] = ville
            print(f"   {nom} : creee (id {ville['id']})")
        for nom, _, _ in VILLES:
            ids[nom] = par_nom[nom.lower()]["id"]

    def favoris():
        for rang, nom in enumerate(utilisateurs):
            jeton = comptes.jeton(nom)
            actuels = appel("GET", f"{base}/api/favoris", jeton) or []
            deja = {(f.get("city") or {}).get("id") or f.get("cityId") for f in actuels}
            for ville in suivies(rang):
                if ids[ville] not in deja:
                    appel("POST", f"{base}/api/favoris", jeton, {"cityId": ids[ville]})
            print(f"   {nom} suit {', '.join(suivies(rang))}")

    def regles():
        # seuils bas pour la temperature : les previsions declenchent des notifications tout de suite
        for rang, nom in enumerate(utilisateurs):
            jeton = comptes.jeton(nom)
            sub = comptes.sub(nom)
            actuelles = appel("GET", f"{base}/api/regles?userId={sub}", jeton) or []
            premiere, seconde = suivies(rang)[0], suivies(rang)[1]
            if actuelles:
                print(f"   {nom} : {len(actuelles)} regle(s) deja la")
            else:
                appel("POST", f"{base}/api/regles", jeton, {
                    "userId": sub, "villeId": ids[premiere], "typeMesure": "TEMPERATURE",
                    "seuil": 12.0, "active": True})
                appel("POST", f"{base}/api/regles", jeton, {
                    "userId": sub, "villeId": ids[seconde], "typeMesure": "VENT",
                    "seuil": 40.0, "active": True})
                print(f"   {nom} : temperature >= 12 a {premiere}, vent >= 40 a {seconde}")
            try:
                preference = appel("GET", f"{base}/api/preferences/{sub}", jeton)
            except ErreurApi:
                preference = None
            if not preference:
                appel("POST", f"{base}/api/preferences", jeton, {
                    "userId": sub, "email": f"{nom}@climora.test", "emailActif": False})
                print(f"   {nom} : preference creee (notifications dans l'application, pas d'e-mail)")

    def source_metar():
        sources = appel("GET", f"{base}/api/sources") or []
        metar = next((s for s in sources if s.get("typeDonnees") == "OBSERVATION"
                      and s.get("priorite") == 1), None)
        if metar is None:
            print("   pas de source d'observation de priorite 1 : rien a faire")
        elif metar.get("statut") == "ACTIVE":
            print(f"   {metar['nom']} : deja la source active")
        else:
            appel("PATCH", f"{base}/api/sources/{metar['id']}/activation", comptes.jeton(admin))
            print(f"   {metar['nom']} : redevenue la source active (elle etait {metar.get('statut')})")

    def mesures():
        for nom, lat, lon in VILLES:
            ville_id = str(ids[nom])
            deja = appel("GET", f"{base}/api/mesures/ville/{ville_id}") or []
            if deja:
                print(f"   {nom} : {len(deja)} mesure(s) deja la")
                continue
            try:
                courant = appel("GET", "https://api.open-meteo.com/v1/forecast?latitude="
                                f"{lat}&longitude={lon}&current=temperature_2m,relative_humidity_2m,"
                                "wind_speed_10m,surface_pressure,weather_code")["current"]
                valeurs = (courant["temperature_2m"], courant["relative_humidity_2m"],
                           courant["wind_speed_10m"], courant["surface_pressure"],
                           condition_depuis_code(int(courant["weather_code"])))
                origine = "open-meteo"
            except (ErreurApi, KeyError, TypeError, ValueError):
                valeurs = (16.0, 65.0, 18.0, 1015.0, "NUAGEUX")
                origine = "valeurs fixes, open-meteo injoignable"
            mesure = appel("POST", f"{base}/api/mesures", comptes.jeton(admin), {
                "villeId": ville_id, "nomVille": nom, "temperature": valeurs[0],
                "humidite": valeurs[1], "vitesseVent": valeurs[2], "pression": valeurs[3],
                "condition": valeurs[4]})
            print(f"   {nom} : {mesure['temperature']} C, {mesure['condition']} ({origine})")

    def previsions():
        for nom, _, _ in VILLES:
            appel("POST", f"{base}/api/previsions/actualisations?villeId={ids[nom]}", comptes.jeton(admin))
            prevision = appel("GET", f"{base}/api/previsions/villes/{ids[nom]}")
            jours = prevision.get("jours") if isinstance(prevision, dict) else None
            print(f"   {nom} : actualisee" + (f" ({len(jours)} jours)" if isinstance(jours, list) else ""))

    def types_activites():
        existants = appel("GET", f"{base}/api/types-activites") or []
        par_nom = {t["nom"].lower(): t for t in existants}
        for nom, tmin, tmax, pluie in TYPES_ACTIVITES:
            if nom.lower() not in par_nom:
                par_nom[nom.lower()] = appel("POST", f"{base}/api/types-activites", comptes.jeton(admin), {
                    "nom": nom, "tempMin": tmin, "tempMax": tmax, "probabilitePluieMax": pluie})
                print(f"   {nom} : cree ({tmin} a {tmax} C, pluie <= {pluie} %)")
            else:
                print(f"   {nom} : existe deja")
            types_ids.append(par_nom[nom.lower()]["id"])

    def activites():
        if not types_ids:
            print("   pas de types d'activites : etape precedente en echec")
            return
        for rang, nom in enumerate(utilisateurs):
            jeton = comptes.jeton(nom)
            if appel("GET", f"{base}/api/activites/me", jeton):
                print(f"   {nom} : a deja une activite")
                continue
            ville = suivies(rang)[0]
            jour = date.today() + timedelta(days=1 + rang % 2)
            activite = appel("POST", f"{base}/api/activites", jeton, {
                "villeId": ids[ville], "date": jour.isoformat(),
                "typeActiviteId": types_ids[rang % len(types_ids)]})
            evaluations = activite.get("evaluations") or [{}]
            print(f"   {nom} : {activite.get('typeActiviteNom')} a {ville} le {jour}, "
                  f"{activite.get('statut')} {evaluations[-1].get('verdict') or ''}".rstrip())

    def signalements():
        existants = appel("GET", f"{base}/api/signalements") or []
        if len(existants) >= len(SIGNALEMENTS):
            print(f"   {len(existants)} signalements deja la")
        else:
            for rang, ville, phenomene in SIGNALEMENTS:
                if rang >= len(utilisateurs):
                    continue
                cree = appel("POST", f"{base}/api/signalements", comptes.jeton(utilisateurs[rang]), {
                    "villeId": ids[ville], "type": phenomene})
                existants.append(cree)
                print(f"   {utilisateurs[rang]} signale {phenomene} a {ville} (id {cree['id']})")
        if not existants:
            return
        premier = min(existants, key=lambda s: s["id"])
        # deux confirmations et un desaccord sur le premier signalement, par les autres utilisateurs
        votants = [n for n in utilisateurs if comptes.sub(n) != premier.get("userId")][:3]
        for valeur, nom in zip(["CONFIRME", "CONFIRME", "INFIRME"], votants):
            try:
                appel("POST", f"{base}/api/signalements/{premier['id']}/votes", comptes.jeton(nom),
                      {"valeur": valeur})
                print(f"   {nom} vote {valeur} sur le signalement {premier['id']}")
            except ErreurApi as e:
                if e.code != 400 or not any(m in e.texte.lower() for m in ("déjà", "deja")):
                    raise
                print(f"   {nom} a deja vote sur le signalement {premier['id']}")
        # l'admin valide le premier : ms7 previent ms4, qui notifie ceux qui ont une regle sur cette ville
        if premier.get("statut") == "EN_ATTENTE":
            appel("POST", f"{base}/api/signalements/{premier['id']}/moderations", comptes.jeton(admin),
                  {"action": "VALIDER"})
            print(f"   {admin} valide le signalement {premier['id']} (les autres restent a moderer)")

    def notifications():
        for nom in utilisateurs:
            liste = appel("GET", f"{base}/api/notifications?userId={comptes.sub(nom)}", comptes.jeton(nom)) or []
            print(f"   {nom} : {len(liste)} notification(s)")

    etape("MS1 : villes (admin)", villes)
    if len(ids) < len(VILLES):
        print("\nles villes manquent : les autres etapes en dependent, arret")
        sys.exit(1)
    etape("MS1 : villes suivies (favoris)", favoris)
    etape("MS4 : regles d'alerte et preferences", regles)
    etape("MS2 : source d'observation principale", source_metar)
    etape("MS3 : une mesure meteo par ville", mesures)
    etape("MS5 : previsions de chaque ville (admin)", previsions)
    etape("MS6 : types d'activites (admin)", types_activites)
    etape("MS6 : une activite par utilisateur", activites)
    etape("MS7 : signalements, votes et une validation", signalements)
    time.sleep(2)
    etape("MS4 : notifications recues", notifications)

    print("\n== resume")
    for titre, statut in resultats:
        print(f"   {statut:5}  {titre}")
    if any(statut != "ok" for _, statut in resultats):
        sys.exit(2)


if __name__ == "__main__":
    main()
