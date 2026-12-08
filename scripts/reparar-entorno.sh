#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."

echo "1/3 configurando el JDK 21..."
./scripts/preparar-jdk21.sh

echo "2/3 revisando el vínculo de IntelliJ con Git..."
if [ ! -f .idea/vcs.xml ]; then
  mkdir -p .idea
  cat > .idea/vcs.xml <<'XML'
<?xml version="1.0" encoding="UTF-8"?>
<project version="4">
  <component name="VcsDirectoryMappings">
    <mapping directory="$PROJECT_DIR$" vcs="Git" />
  </component>
</project>
XML
  echo "   .idea/vcs.xml faltaba y fue recreado. Cierra y reabre IntelliJ para que lo tome."
else
  echo "   ya estaba en su lugar."
fi

echo "3/3 comprobando el proyecto..."
./scripts/verificar.sh

echo
echo "Entorno listo."
