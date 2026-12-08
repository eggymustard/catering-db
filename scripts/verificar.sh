#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."

JDK=$(sed -n 's:.*<jdkHome>\(.*\)</jdkHome>.*:\1:p' "$HOME/.m2/toolchains.xml" 2>/dev/null | head -1)
JAVA_BIN="java"
if [ -n "${JDK:-}" ] && [ -x "$JDK/bin/java" ]; then
  JAVA_BIN="$JDK/bin/java"
fi

echo "1/2 compilando..."
mvn -q -B clean compile

echo "2/2 validando que el proyecto pueda arrancar..."
"$JAVA_BIN" --module-path target/classes --validate-modules -version >/dev/null 2>&1 \
  || { echo "FALLA: module-info declara un paquete que no existe (la app no arrancaria)."; exit 1; }

echo "OK: compila y el proyecto puede arrancar."
