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

export JAVA_HOME="$JDK"
export PATH="$JDK/bin:$PATH"

exec mvn -q javafx:run
