#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."

JDK=$(sed -n 's:.*<jdkHome>\(.*\)</jdkHome>.*:\1:p' "$HOME/.m2/toolchains.xml" 2>/dev/null | head -1)
if [ -n "${JDK:-}" ] && [ -x "$JDK/bin/java" ]; then
  export JAVA_HOME="$JDK"
  export PATH="$JDK/bin:$PATH"
fi

exec mvn -q javafx:run
