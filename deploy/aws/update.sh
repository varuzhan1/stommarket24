#!/bin/bash
# Keeps the site up to date: runs every 5 minutes from cron (see setup.sh).
# Rebuilds and restarts only when the branch on GitHub has new commits, the public address changed,
# or the containers are not running. Old containers keep serving while the new image builds.
set -euo pipefail
APP_DIR=/opt/stommarket24
cd "$APP_DIR"
exec 9>/var/lock/stommarket24-update.lock
flock -n 9 || exit 0

set -a; . ./.env; set +a
changed="${FORCE:-}"

# Site address: own domain, or <public-ip>.sslip.io (HTTPS works without buying a domain)
if [ -n "${CUSTOM_DOMAIN:-}" ]; then
  domain="$CUSTOM_DOMAIN"
else
  ip=$(curl -fsS --max-time 10 https://checkip.amazonaws.com | tr -d '[:space:]')
  domain="${ip//./-}.sslip.io"
fi
if [ "$domain" != "${SITE_DOMAIN:-}" ]; then
  sed -i "s|^SITE_DOMAIN=.*|SITE_DOMAIN=$domain|" .env
  export SITE_DOMAIN="$domain"   # the exported (old) value would override .env for docker compose
  echo "$(date -Is) site address: https://$domain"
  changed=1
fi

git fetch -q origin "$BRANCH"
if [ "$(git rev-parse HEAD)" != "$(git rev-parse FETCH_HEAD)" ]; then
  git reset -q --hard FETCH_HEAD
  echo "$(date -Is) new code: $(git log -1 --format='%h %s')"
  changed=1
fi

running=$(docker compose -f compose.prod.yaml ps --status running -q | wc -l)
[ "$running" -ge 3 ] || changed=1

if [ -n "$changed" ]; then
  docker compose -f compose.prod.yaml build app
  docker compose -f compose.prod.yaml up -d
  # The Caddyfile is a bind mount: apply edits to it without recreating the container
  docker compose -f compose.prod.yaml exec -T caddy caddy reload --config /etc/caddy/Caddyfile > /dev/null 2>&1 || true
  docker image prune -f > /dev/null
  echo "$(date -Is) site is up: https://$(grep '^SITE_DOMAIN=' .env | cut -d= -f2)"
fi
