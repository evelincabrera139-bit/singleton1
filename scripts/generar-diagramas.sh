#!/usr/bin/env bash
# ---------------------------------------------------------------------------
# generar-diagramas.sh — Exporta los diagramas UML a SVG en docs/uml/.
#
# docs/uml/ contiene ÚNICAMENTE los entregables en SVG:
#   docs/uml/diagrama-clases.svg  y  docs/uml/diagrama-secuencia.svg
# Las fuentes editables están en uml-fuentes/:
#   uml-fuentes/*.puml          (PlantUML, fuentes oficiales)
#   uml-fuentes/exportacion/    (equivalentes en Graphviz y Python)
#
#   1) Si PlantUML está instalado (comando "plantuml" o variable PLANTUML_JAR),
#      se exporta directamente desde los .puml.
#   2) Si no, se usan las fuentes equivalentes de uml-fuentes/exportacion/.
#
# Uso:  ./scripts/generar-diagramas.sh
#       PLANTUML_JAR=/ruta/plantuml.jar ./scripts/generar-diagramas.sh
# ---------------------------------------------------------------------------
set -euo pipefail
source "$(dirname "$0")/comun.sh"

FUENTES="$RAIZ/uml-fuentes"
EXPORTACION="$FUENTES/exportacion"
DESTINO="$RAIZ/docs/uml"
mkdir -p "$DESTINO"

titulo "Generando diagramas UML (solo SVG)"

# --- Opción 1: PlantUML -------------------------------------------------------
if command -v plantuml >/dev/null 2>&1 || [ -n "${PLANTUML_JAR:-}" ]; then
  if command -v plantuml >/dev/null 2>&1; then
    PLANTUML=(plantuml)
  else
    PLANTUML=(java -Djava.awt.headless=true -jar "$PLANTUML_JAR")
  fi
  "${PLANTUML[@]}" -charset UTF-8 -tsvg -o "$DESTINO" "$FUENTES"/*.puml
  echo "  ✔ Exportados con PlantUML desde uml-fuentes/*.puml"
  exit 0
fi

# --- Opción 2: Graphviz + Python (sin PlantUML) -------------------------------
echo "  (PlantUML no está instalado: se usan las fuentes equivalentes de uml-fuentes/exportacion)"
if command -v dot >/dev/null 2>&1; then
  dot -Tsvg "$EXPORTACION/diagrama-clases.dot" -o "$DESTINO/diagrama-clases.svg"
  echo "  ✔ diagrama-clases.svg"
else
  echo "  Graphviz no está instalado; se conserva el diagrama de clases ya generado."
fi
python3 "$EXPORTACION/diagrama-secuencia.py" "$DESTINO"
