#!/usr/bin/env bash
# ---------------------------------------------------------------------------
# probar.sh — Ejecuta todas las pruebas JUnit (requiere compilar antes).
# Uso:  ./scripts/probar.sh
# ---------------------------------------------------------------------------
set -euo pipefail
source "$(dirname "$0")/comun.sh"

titulo "Ejecutando pruebas JUnit"
# Se obtienen los nombres de clase de prueba a partir de los archivos *Test.java.
CLASES=$(cd "$FUENTES_TEST" && find . -name "*Test.java" | sed 's|^\./||; s|\.java$||; s|/|.|g' | sort)

# shellcheck disable=SC2086
java $OPCIONES_JAVA -cp "$CLASES_MAIN:$CLASES_TEST:$CLASSPATH_PRUEBAS" \
  org.junit.runner.JUnitCore $CLASES 2>&1 | sin_ruido_jvm
