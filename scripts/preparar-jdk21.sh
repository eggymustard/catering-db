#!/usr/bin/env bash
#
# Declara un JDK 21 local en ~/.m2/toolchains.xml para que Maven compile
# este proyecto aunque "mvn" corra sobre otro Java del sistema.
# Uso: ./scripts/preparar-jdk21.sh
#
set -euo pipefail

TOOLCHAINS="${HOME}/.m2/toolchains.xml"

verificar() {
  [ -x "$1/bin/javac" ] || return 1
  # El archivo "release" trae JAVA_VERSION="21.x" en JDK 9+
  grep -q '^JAVA_VERSION="21' "$1/release" 2>/dev/null
}

buscar_jdk21() {
  local candidatos=(
    "${JAVA_HOME_21:-}"
    /usr/lib/jvm/java-21-openjdk
    /usr/lib/jvm/java-21-openjdk-*
    /usr/lib/jvm/temurin-21-jdk-*
    /usr/lib/jvm/jdk-21*
    /opt/java/openjdk
    /opt/homebrew/opt/openjdk@21
    "${HOME}"/.sdkman/candidates/java/*21*
    /Library/Java/JavaVirtualMachines/*21*/Contents/Home
  )
  local c
  for c in "${candidatos[@]}"; do
    if [ -n "$c" ] && verificar "$c"; then
      printf '%s\n' "$c"
      return 0
    fi
  done
  return 1
}

echo "Buscando un JDK 21..."
if ! JDK_HOME="$(buscar_jdk21)"; then
  cat >&2 <<'MSG'
ERROR: no se encontro un JDK 21 en este equipo.

Instalalo primero:
  Arch/CachyOS : sudo pacman -S jdk21-openjdk
  Ubuntu/Debian: sudo apt install openjdk-21-jdk
  macOS        : brew install openjdk@21

Si ya lo tienes en una ruta propia, vuelve a ejecutar asi:
  JAVA_HOME_21=/ruta/al/jdk-21 ./scripts/preparar-jdk21.sh
MSG
  exit 1
fi
echo "JDK 21 encontrado en: $JDK_HOME"

mkdir -p "${HOME}/.m2"
cat > "$TOOLCHAINS" <<EOF
<?xml version="1.0" encoding="UTF-8"?>
<toolchains>
  <toolchain>
    <type>jdk</type>
    <provides>
      <version>21</version>
      <vendor>openjdk</vendor>
    </provides>
    <configuration>
      <jdkHome>${JDK_HOME}</jdkHome>
    </configuration>
  </toolchain>
</toolchains>
EOF

echo "Escrito: $TOOLCHAINS"
echo "Comprobando el build..."
cd "$(dirname "$0")/.."
mvn -q -B compile && echo "OK: el proyecto compila con JDK 21."
