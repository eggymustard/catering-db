#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."

leer_jdk() {
  sed -n 's:.*<jdkHome>\(.*\)</jdkHome>.*:\1:p' "$HOME/.m2/toolchains.xml" 2>/dev/null | head -1 || true
}

JDK=$(leer_jdk)
if [ -z "${JDK:-}" ] || [ ! -x "$JDK/bin/java" ]; then
  ./scripts/preparar-jdk21.sh
  JDK=$(leer_jdk)
fi

echo "1/2 compilando..."
mvn -q -B clean compile

echo "2/2 validando que el proyecto pueda arrancar..."
"$JDK/bin/java" --module-path target/classes --validate-modules -version >/dev/null 2>&1 \
  || { echo "FALLA: module-info declara un paquete que no existe (la app no arrancaria)."; exit 1; }

echo "OK: compila y el proyecto puede arrancar."
