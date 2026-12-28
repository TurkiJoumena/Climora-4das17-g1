#!/usr/bin/env python3
# verifie trois echanges entre services : ms5 -> ms4 (previsions), ms6 -> ms4 (activites), ms3 -> ms1 (villes suivies)
# a lancer dans wsl, a la racine de la branche infra, compose demarre et donnees de test creees :
#   python3 scripts/verifier-flux.py admin ala
# le premier nom est le compte admin, le second un utilisateur qui a deja une activite (donnees-test.py)
import base64
import getpass
import json
import subprocess
import sys
import time
import urllib.error
import urllib.parse
import urllib.request
from pathlib import Path

JETON_URL = "http://localhost:8180/realms/climora/protocol/openid-connect/token"


def port_gateway():
    fichier = Path(".env")
    if fichier.exists():
        for ligne in fichier.read_text(encoding="utf-8").splitlines():
            if ligne.strip().startswith("GATEWAY_PORT="):
                return ligne.split("=", 1)[1].strip() or "8080"
    return "8080"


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
            code = reponse.status
    except urllib.error.HTTPError as e:
        texte = e.read().decode("utf-8", errors="replace")
        code = e.code
    try:
        return code, json.loads(texte) if texte.strip() else None
    except ValueError:
        return code, texte


def connexion(nom, mot_de_passe):
    code, reponse = appel("POST", JETON_URL, formulaire={
        "grant_type": "password", "client_id": "climora-front", "username": nom, "password": mot_de_passe})
    if code != 200:
        sys.exit(f"connexion impossible pour {nom} ({code})")
    jeton = reponse["access_token"]
    partie = jeton.split(".")[1]
    return jeton, json.loads(base64.urlsafe_b64decode(partie + "=" * (-len(partie) % 4)))["sub"]


def logs(service, motifs):
    try:
        sortie = subprocess.run(["docker", "compose", "logs", "--no-log-prefix", "--since", "2m", service],
                                capture_output=True, text=True).stdout
    except FileNotFoundError:
        return []
    return [ligne.strip() for ligne in sortie.splitlines() if any(m in ligne for m in motifs)]


def nombre_notifications(base, jeton, user_id):
    code, liste = appel("GET", f"{base}/api/notifications?userId={urllib.parse.quote(user_id)}", jeton)
    return len(liste) if code == 200 and isinstance(liste, list) else None


def main():
    if len(sys.argv) != 3:
        sys.exit("usage : python3 scripts/verifier-flux.py <admin> <utilisateur>")
    base = "http://localhost:" + port_gateway()
    mot_de_passe = getpass.getpass("Mot de passe des comptes : ")
    jeton_admin, _ = connexion(sys.argv[1].lower(), mot_de_passe)
    nom = sys.argv[2].lower()
    jeton_user, sub = connexion(nom, mot_de_passe)
    bilan = []

    print("\n== 1. MS5 previsions -> MS4 alertes")
    code, villes = appel("GET", f"{base}/api/villes?nom=")
    ville_id = villes[0]["id"] if code == 200 and villes else 1
    appel("POST", f"{base}/api/previsions/actualisations?villeId={ville_id}", jeton_admin)
    time.sleep(3)
    lignes = logs("ms4-alertes-notifications", ["ForecastUpdated", "vision ignor"])
    for ligne in lignes[-2:]:
        print("   ms4 :", ligne)
    if any("ignor" in ligne for ligne in lignes):
        bilan.append(("1. MS5 -> MS4", "PROBLEME : ms4 recoit le message de ms5 mais l'ignore (format)"))
    elif lignes:
        bilan.append(("1. MS5 -> MS4", "ok : ms4 comprend le message"))
    else:
        bilan.append(("1. MS5 -> MS4", "PROBLEME : aucun message de ms5 recu par ms4"))

    print(f"\n== 2. MS6 activites -> MS4 alertes (activite de {nom} reevaluee)")
    code, activites = appel("GET", f"{base}/api/activites/me", jeton_user)
    if code != 200 or not activites:
        bilan.append(("2. MS6 -> MS4", f"non verifie : {nom} n'a pas d'activite (lancer donnees-test.py)"))
    else:
        activite = activites[0]
        avant_inconnu = nombre_notifications(base, jeton_user, "inconnu")
        avant_user = nombre_notifications(base, jeton_user, sub)
        appel("PUT", f"{base}/api/activites/{activite['id']}", jeton_user, {
            "villeId": activite["villeId"], "date": activite["date"], "typeActiviteId": activite["typeActiviteId"]})
        time.sleep(3)
        apres_inconnu = nombre_notifications(base, jeton_user, "inconnu")
        apres_user = nombre_notifications(base, jeton_user, sub)
        print(f"   notifications de {nom} : {avant_user} -> {apres_user}, de \"inconnu\" : {avant_inconnu} -> {apres_inconnu}")
        if None not in (apres_user, avant_user) and apres_user > avant_user:
            bilan.append(("2. MS6 -> MS4", f"ok : la notification arrive chez {nom}"))
        elif None not in (apres_inconnu, avant_inconnu) and apres_inconnu > avant_inconnu:
            bilan.append(("2. MS6 -> MS4", "PROBLEME : la notification part chez l'utilisateur \"inconnu\""))
        else:
            bilan.append(("2. MS6 -> MS4", "PROBLEME : aucune notification creee"))

    print(f"\n== 3. MS3 meteo -> MS1 villes suivies (collecte pour {nom})")
    code, reponse = appel("POST", f"{base}/api/meteo/collectes/suivies", jeton_user)
    print(f"   reponse de ms3 : {code}")
    if 200 <= code < 300:
        bilan.append(("3. MS3 -> MS1", "ok : ms3 recupere les villes suivies"))
    else:
        for ligne in logs("ms3-meteo-actuelle", ["401", "FeignException"])[-2:]:
            print("   ms3 :", ligne[:200])
        bilan.append(("3. MS3 -> MS1", f"PROBLEME : erreur {code} (ms1 refuse l'appel sans le jeton de l'utilisateur)"))

    print("\n== bilan")
    for titre, verdict in bilan:
        print(f"   {titre} : {verdict}")


if __name__ == "__main__":
    main()
