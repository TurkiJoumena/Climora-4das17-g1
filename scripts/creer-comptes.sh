#!/usr/bin/env bash
# comptes de test dans le realm climora du keycloak lance par docker compose
# a lancer dans wsl, a la racine de la branche infra, compose demarre :
#   bash scripts/creer-comptes.sh admin:ADMIN,USER ala:USER mariem:USER
# un seul mot de passe pour tous les comptes, demande au lancement : il n'est ecrit nulle part
# relance sur un compte existant : son mot de passe est remis et les roles manquants ajoutes
set -euo pipefail
cd "$(dirname "$0")/.."

if [ $# -eq 0 ]; then
  echo "usage : bash scripts/creer-comptes.sh nom:ROLE[,ROLE] ..."
  echo "exemple : bash scripts/creer-comptes.sh admin:ADMIN,USER ala:USER"
  exit 1
fi

services=$(docker compose ps --status running --services 2>/dev/null || true)
if ! grep -qx keycloak <<<"$services"; then
  echo "keycloak ne tourne pas : lancer d'abord docker compose up -d"
  exit 1
fi

# mot de passe de la console keycloak : KC_ADMIN_PASSWORD du .env, sinon admin
mdp_console="admin"
if [ -f .env ]; then
  valeur=$(grep -E '^KC_ADMIN_PASSWORD=' .env | tail -1 | cut -d= -f2- | tr -d '\r' || true)
  if [ -n "$valeur" ]; then mdp_console=$valeur; fi
fi

read -r -s -p "Mot de passe des comptes : " mdp; echo
read -r -s -p "Encore une fois : " mdp2; echo
if [ -z "$mdp" ] || [ "$mdp" != "$mdp2" ]; then
  echo "mot de passe vide ou differents : rien n'est fait"
  exit 1
fi

kc() {
  docker compose exec -T keycloak /opt/keycloak/bin/kcadm.sh "$@" --config /tmp/kcadm.config
}

kc config credentials --server http://localhost:8180 --realm master --user admin --password "$mdp_console" >/dev/null

for compte in "$@"; do
  nom=${compte%%:*}
  roles=${compte#*:}
  if [ "$nom" = "$compte" ] || [ -z "$nom" ] || [ -z "$roles" ]; then
    echo "$compte : format attendu nom:ROLE[,ROLE], ignore"
    continue
  fi
  # keycloak garde les noms d'utilisateur en minuscules
  nom=${nom,,}
  trouve=$(kc get users -r climora -q username="$nom" -q exact=true --fields id)
  if grep -q '"id"' <<<"$trouve"; then
    echo "$nom : existe deja"
  else
    # e-mail, prenom et nom remplis, sinon keycloak refuse le jeton (compte incomplet)
    kc create users -r climora -s username="$nom" -s enabled=true \
      -s email="$nom@climora.test" -s emailVerified=true \
      -s firstName="${nom^}" -s lastName=Climora >/dev/null
    echo "$nom : cree"
  fi
  kc set-password -r climora --username "$nom" --new-password "$mdp" >/dev/null
  for role in ${roles//,/ }; do
    kc add-roles -r climora --uusername "$nom" --rolename "${role^^}" >/dev/null
  done
  echo "   roles ${roles^^}, mot de passe pret"
done

echo "termine : connexion sur http://localhost:4200, bouton Se connecter"
