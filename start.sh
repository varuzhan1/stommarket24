#!/usr/bin/env bash
# One-command start for Git Bash (Windows), macOS and Linux: ./start.sh
# Finds a JDK 21+ (JAVA_HOME, PATH or IntelliJ's ~/.jdks), then builds and runs the app.
# The database (PostgreSQL) is started by the app itself - nothing else to install.
set -e
cd "$(dirname "$0")"

major() { "$1/bin/java" -XshowSettings:properties -version 2>&1 | sed -n 's/.*java.specification.version = \([0-9]*\).*/\1/p' | head -1; }

pick_jdk() {
  for c in "$JAVA_HOME" $(ls -d "$HOME"/.jdks/* "$USERPROFILE"/.jdks/* 2>/dev/null | sort -rV); do
    [ -n "$c" ] && [ -x "$c/bin/java" -o -x "$c/bin/java.exe" ] || continue
    v=$(major "$c"); [ -n "$v" ] && [ "$v" -ge 21 ] && { echo "$c"; return; }
  done
  if command -v java >/dev/null; then
    j=$(dirname "$(dirname "$(readlink -f "$(command -v java)")")")
    v=$(major "$j"); [ -n "$v" ] && [ "$v" -ge 21 ] && { echo "$j"; return; }
  fi
}

JDK=$(pick_jdk)
if [ -z "$JDK" ]; then
  echo "JDK 21 or newer not found. Install one in IntelliJ: File > Project Structure > SDKs > + > Download JDK." >&2
  exit 1
fi
export JAVA_HOME="$JDK"
export PATH="$JAVA_HOME/bin:$PATH"
echo "Using JDK: $JAVA_HOME"
chmod +x mvnw 2>/dev/null || true
exec ./mvnw -q spring-boot:run
