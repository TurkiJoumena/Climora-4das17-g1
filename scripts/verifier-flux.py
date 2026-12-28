#!/usr/bin/env python3
# verifie les echanges entre services : ms5 -> ms4 (previsions), ms6 -> ms4 (activites), ms3 -> ms1 (villes suivies),
# ms2 -> ms4 (stations), le config server (7 services), la securite de ms3, ms2 -> ms1 -> ms2 (ville d'une nouvelle station)
# et ms2 -> ms3 (source d'observation active)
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
# la gateway repond 502, 503 ou 504 tant qu'un service demarre ou n'est pas encore dans eureka
PAS_PRET = (502, 503, 504)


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


def logs(service, motifs, depuis="2m"):
    commande = ["docker", "compose", "logs", "--no-log-prefix"] + (["--since", depuis] if depuis else []) + [service]
    try:
        sortie = subprocess.run(commande, capture_output=True, text=True).stdout
    except FileNotFoundError:
        return []
    return [ligne.strip() for ligne in sortie.splitlines() if any(m in ligne for m in motifs)]


def depuis(debut):
    # fenetre des logs : depuis le debut de la verification en cours
    return f"{int(time.time() - debut) + 5}s"


def attendre_logs(service, motifs, debut, essais=5):
    for _ in range(essais):
        time.sleep(3)
        lignes = logs(service, motifs, depuis(debut))
        if lignes:
            return lignes
    return []


def sources_ms2(base):
    code, sources = appel("GET", f"{base}/api/sources")
    return sources if code == 200 and isinstance(sources, list) else []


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
    debut = time.time()
    code, villes = appel("GET", f"{base}/api/villes?nom=")
    ville_id = villes[0]["id"] if code == 200 and villes else 1
    code_ms5, _ = appel("POST", f"{base}/api/previsions/actualisations?villeId={ville_id}", jeton_admin)
    print(f"   reponse de ms5 : {code_ms5}")
    lignes = attendre_logs("ms4-alertes-notifications", ["ForecastUpdated", "vision ignor"], debut)
    for ligne in lignes[-2:]:
        print("   ms4 :", ligne)
    if any("ignor" in ligne for ligne in lignes):
        bilan.append(("1. MS5 -> MS4", "PROBLEME : ms4 recoit le message de ms5 mais l'ignore (format)"))
    elif lignes:
        bilan.append(("1. MS5 -> MS4", "ok : ms4 comprend le message"))
    elif code_ms5 in PAS_PRET:
        bilan.append(("1. MS5 -> MS4", f"PROBLEME : ms5 pas encore pret ({code_ms5}), attendre 1 minute et relancer"))
    else:
        bilan.append(("1. MS5 -> MS4", f"PROBLEME : aucun message de ms5 recu par ms4 (ms5 a repondu {code_ms5})"))

    print(f"\n== 2. MS6 activites -> MS4 alertes (activite de {nom} reevaluee)")
    code, activites = appel("GET", f"{base}/api/activites/me", jeton_user)
    print(f"   reponse de ms6 : {code}")
    if code in PAS_PRET:
        bilan.append(("2. MS6 -> MS4", f"PROBLEME : ms6 pas encore pret ({code}), attendre 1 minute et relancer"))
    elif code != 200:
        bilan.append(("2. MS6 -> MS4", f"PROBLEME : ms6 repond {code}"))
    elif not activites:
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

    print("\n== 4. MS2 stations -> MS4 (station en maintenance puis remise en service)")
    stations = [st for src in sources_ms2(base) for st in (src.get("stations") or [])]
    stations.sort(key=lambda st: st.get("statut") != "EN_SERVICE")
    if not stations:
        bilan.append(("4. MS2 -> MS4", "PROBLEME : pas de station dans ms2"))
    else:
        station = stations[0]
        appel("PATCH", f"{base}/api/stations/{station['id']}/statut", jeton_admin, {"statut": "MAINTENANCE"})
        time.sleep(3)
        appel("PATCH", f"{base}/api/stations/{station['id']}/statut", jeton_admin, {"statut": station.get("statut") or "EN_SERVICE"})
        lignes = logs("ms4-alertes-notifications", ["Station indisponible"])
        for ligne in lignes[-1:]:
            print("   ms4 :", ligne)
        bilan.append(("4. MS2 -> MS4", "ok : ms4 recoit le message de la station" if lignes
                      else "PROBLEME : ms4 n'a rien recu (file stationUnavailableQueue)"))

    print("\n== 5. Config Server")
    code, config = appel("GET", "http://localhost:8888/MS2-Stations-Sources/default")
    fichiers = [s.get("name", "") for s in config.get("propertySources", [])] if code == 200 and isinstance(config, dict) else []
    for nom_fichier in fichiers:
        print("   envoye a ms2 :", nom_fichier.split("/")[-1])
    services = ("ms1-localisation", "ms2-stations-sources", "ms3-meteo-actuelle", "ms4-alertes-notifications",
                "ms5-previsions", "ms6-planificateur", "ms7-signalements")
    # java : lignes de spring cloud config ; ms7 (c#) : ligne ecrite par son Program.cs
    motifs = ["Fetching config from server", "Located environment", "Config server : ms7", "Config server : config-server"]
    lus = [s for s in services if logs(s, motifs, depuis=None)]
    print("   services qui l'ont lu au demarrage :", ", ".join(lus) or "aucun")
    manquent = [s for s in services if s not in lus]
    bilan.append(("5. Config Server", f"ok : les {len(services)} services l'ont lu" if fichiers and not manquent
                  else f"PROBLEME : reponse {code}, pas lu par : {', '.join(manquent) or 'aucun'}"))

    print(f"\n== 6. securite de MS3 (suppression d'une mesure par {nom}, qui n'est pas admin)")
    code, _ = appel("DELETE", f"{base}/api/mesures/verification-securite", jeton_user)
    print(f"   reponse de ms3 : {code}")
    bilan.append(("6. Securite MS3", "ok : ms3 refuse (role ADMIN demande)" if code == 403
                  else f"PROBLEME : {code} au lieu de 403"))

    print("\n== 7. MS2 -> MS1 -> MS2 (nouvelle station, ms1 renvoie la ville la plus proche)")
    debut = time.time()
    sources = sources_ms2(base)
    source = next((src for src in sources if src.get("modeAcces") == "STATION"), sources[0] if sources else None)
    code, station = (None, None) if source is None else appel(
        "POST", f"{base}/api/sources/{source['id']}/stations", jeton_admin,
        {"nom": "Station de verification", "codeExterne": "TEST", "latitude": 35.83, "longitude": 10.60})
    if code != 201 or not isinstance(station, dict):
        bilan.append(("7. MS2 -> MS1 -> MS2", f"PROBLEME : station de test non creee ({code})"))
    else:
        motif = f"Station {station['id']} associ"
        recu_ms1 = attendre_logs("ms1-localisation", [motif], debut)
        recu_ms2 = attendre_logs("ms2-stations-sources", [motif], debut)
        annonce = attendre_logs("ms4-alertes-notifications", ["Nouvelle station :"], debut, essais=3)
        for service, lignes in (("ms1", recu_ms1), ("ms2", recu_ms2), ("ms4", annonce)):
            for ligne in lignes[-1:]:
                print(f"   {service} :", ligne)
        code_suppression, _ = appel("DELETE", f"{base}/api/stations/{station['id']}", jeton_admin)
        print(f"   station de test supprimee : {code_suppression}")
        if recu_ms1 and recu_ms2:
            bilan.append(("7. MS2 -> MS1 -> MS2", "ok : ms1 associe la station a une ville et ms2 recoit la reponse"
                          + (", ms4 l'annonce aux utilisateurs" if annonce else ", mais ms4 ne l'annonce pas (stationAddedQueue)")))
        elif recu_ms1:
            bilan.append(("7. MS2 -> MS1 -> MS2", "PROBLEME : ms1 associe la station mais ms2 ne recoit rien (stationAssociatedQueue)"))
        else:
            bilan.append(("7. MS2 -> MS1 -> MS2", "PROBLEME : ms1 n'a rien recu (stationCreatedQueue)"))

    print("\n== 8. MS2 -> MS3 (changement de la source d'observation active, puis retour)")
    debut = time.time()
    observations = [src for src in sources_ms2(base) if src.get("typeDonnees") == "OBSERVATION"]
    active = next((src for src in observations if src.get("statut") == "ACTIVE"), None)
    autres = sorted((src for src in observations if src is not active and src.get("statut") in ("DISPONIBLE", "DEGRADEE")),
                    key=lambda src: src.get("statut") != "DISPONIBLE")
    if active is None or not autres:
        bilan.append(("8. MS2 -> MS3", "non verifie : il faut une source d'observation active et une autre disponible"))
    else:
        code_bascule, _ = appel("PATCH", f"{base}/api/sources/{autres[0]['id']}/activation", jeton_admin)
        time.sleep(2)
        code_retour, _ = appel("PATCH", f"{base}/api/sources/{active['id']}/activation", jeton_admin)
        print(f"   {autres[0]['nom']} activee ({code_bascule}), puis {active['nom']} de nouveau ({code_retour})")
        lignes = attendre_logs("ms3-meteo-actuelle", ["SOURCE OBSERVATION CHANGEE"], debut)
        print(f"   messages recus par ms3 : {len(lignes)}")
        bilan.append(("8. MS2 -> MS3", "ok : ms3 est prevenu du changement de source" if lignes
                      else "PROBLEME : ms3 n'a rien recu (file meteo.source.queue sur source.exchange)"))

    print("\n== bilan")
    for titre, verdict in bilan:
        print(f"   {titre} : {verdict}")


if __name__ == "__main__":
    main()
