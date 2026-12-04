#!/usr/bin/env bash
# ---------------------------------------------------------------------------
# compilar.sh — Compila el código principal y el de pruebas con javac.
# Uso:  ./scripts/compilar.sh
# ---------------------------------------------------------------------------
set -euo pipefail
source "$(dirname "$0")/comun.sh"

titulo "Compilando código principal"
rm -rf "$SALIDA"
mkdir -p "$CLASES_MAIN" "$CLASES_TEST"
# -Xlint:all muestra todas las advertencias; -Werror las convierte en errores.
javac -encoding UTF-8 -Xlint:all -Werror -d "$CLASES_MAIN" \
  $(find "$FUENTES_MAIN" -name "*.java") 2>&1 | sin_ruido_jvm

titulo "Compilando pruebas"
javac -encoding UTF-8 -Xlint:all -d "$CLASES_TEST" \
  -cp "$CLASES_MAIN:$CLASSPATH_PRUEBAS" \
  $(find "$FUENTES_TEST" -name "*.java") 2>&1 | sin_ruido_jvm

echo "Compilación correcta: $(find "$CLASES_MAIN" -name '*.class' | wc -l) clases principales, \
$(find "$CLASES_TEST" -name '*.class' | wc -l) clases de prueba."
