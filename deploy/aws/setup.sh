#!/bin/bash
# First-boot setup of the Lightsail server (Ubuntu 24.04), passed as user data by launch.ps1.
# Installs Docker, clones the site, writes .env with random passwords, installs the auto-update job
# and starts the site. Log: /var/log/stommarket24-setup.log (and /var/log/stommarket24-update.log).
set -euxo pipefail

REPO_URL="__REPO_URL__"
BRANCH="__BRANCH__"
APP_ENV="__APP_ENV__"   # prod = the real site, test = test server
APP_DIR=/opt/stommarket24

# 2 GB swap: the Maven build in Docker and the JVM must not run out of memory on a small server
if [ ! -f /swapfile ]; then
  fallocate -l 2G /swapfile && chmod 600 /swapfile && mkswap /swapfile && swapon /swapfile
  echo '/swapfile none swap sw 0 0' >> /etc/fstab
fi

export DEBIAN_FRONTEND=noninteractive
apt-get update -y
apt-get install -y ca-certificates curl git openssl unattended-upgrades
install -m 0755 -d /etc/apt/keyrings
curl -fsSL https://download.docker.com/linux/ubuntu/gpg -o /etc/apt/keyrings/docker.asc
chmod a+r /etc/apt/keyrings/docker.asc
echo "deb [arch=$(dpkg --print-architecture) signed-by=/etc/apt/keyrings/docker.asc] https://download.docker.com/linux/ubuntu $(. /etc/os-release && echo "$VERSION_CODENAME") stable" > /etc/apt/sources.list.d/docker.list
apt-get update -y
apt-get install -y docker-ce docker-ce-cli containerd.io docker-compose-plugin
usermod -aG docker ubuntu || true

[ -d "$APP_DIR/.git" ] || git clone --branch "$BRANCH" "$REPO_URL" "$APP_DIR"
cd "$APP_DIR"

# On a 1 GB server keep the JVM smaller so PostgreSQL and the OS have room
APP_MEM_LIMIT=1g
[ "$(awk '/MemTotal/ {print $2}' /proc/meminfo)" -lt 1500000 ] && APP_MEM_LIMIT=640m

if [ ! -f .env ]; then
  cat > .env <<ENV
# Created on first boot. Passwords are random; the admin password is used only when the admin is first created.
BRANCH=$BRANCH
# Environment: prod (the real site) or test (test server); see src/main/resources/application-*.properties
APP_ENV=$APP_ENV
DB_PASSWORD=$(openssl rand -hex 24)
ADMIN_EMAIL=admin@stommarket24.local
ADMIN_PASSWORD=$(openssl rand -base64 18 | tr -d '/+=')
# Own domain: put it here (DNS A record -> the server's static IP); empty = <ip>.sslip.io
CUSTOM_DOMAIN=
SMS_PROVIDER=log
APP_MEM_LIMIT=$APP_MEM_LIMIT
SITE_DOMAIN=
ENV
  chmod 600 .env
fi

chmod +x deploy/aws/update.sh deploy/aws/backup.sh
cat > /etc/cron.d/stommarket24 <<CRON
# Check GitHub for new code (and the public IP) every 5 minutes; database dump every night
*/5 * * * * root $APP_DIR/deploy/aws/update.sh >> /var/log/stommarket24-update.log 2>&1
30 2 * * * root $APP_DIR/deploy/aws/backup.sh >> /var/log/stommarket24-backup.log 2>&1
CRON

# The static IP is attached right after the server starts; give it a moment, then start the site
sleep 60
FORCE=1 "$APP_DIR/deploy/aws/update.sh"
