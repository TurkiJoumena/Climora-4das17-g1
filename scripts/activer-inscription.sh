#!/usr/bin/env bash
# ouvre l'inscription sur la page de keycloak (bouton S'inscrire du front)
# les nouveaux comptes recoivent le role USER, et les pages de keycloak passent en francais
# a lancer une fois dans wsl, a la racine de la branche infra, compose demarre :
#   bash scripts/activer-inscription.sh
set -euo pipefail
cd "$(dirname "$0")/.."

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

kc() {
  docker compose exec -T keycloak /opt/keycloak/bin/kcadm.sh "$@" --config /tmp/kcadm.config
}

kc config credentials --server http://localhost:8180 --realm master --user admin --password "$mdp_console" >/dev/null
kc update realms/climora -s registrationAllowed=true -s internationalizationEnabled=true \
  -s 'supportedLocales=["fr"]' -s defaultLocale=fr
# le role par defaut de keycloak, donne a chaque nouveau compte, contient maintenant USER
kc add-roles -r climora --rname default-roles-climora --rolename USER

echo "inscription ouverte : S'inscrire mene au formulaire de keycloak, chaque nouveau compte a le role USER"
