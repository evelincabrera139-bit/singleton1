#!/usr/bin/env bash
# ---------------------------------------------------------------------------
# ejecutar.sh — Ejecuta la demostración de consola.
# Uso:  ./scripts/ejecutar.sh        (los 6 casos de uso)
#       ./scripts/ejecutar.sh 3      (solo el caso de uso 3)
# ---------------------------------------------------------------------------
set -euo pipefail
source "$(dirname "$0")/comun.sh"

# shellcheck disable=SC2086
java $OPCIONES_JAVA -cp "$CLASES_MAIN" com.thebear.cafeteria.AplicacionCafeteria "$@" 2>&1 | sin_ruido_jvm
