#!/bin/bash
# Nightly database dump on the server (kept 7 days). Lightsail daily snapshots also copy the whole disk.
set -euo pipefail
cd /opt/stommarket24
mkdir -p backups
docker compose -f compose.prod.yaml exec -T postgres pg_dump -U stommarket24 -d stommarket24 | gzip > "backups/db-$(date +%F).sql.gz"
find backups -name 'db-*.sql.gz' -mtime +7 -delete
