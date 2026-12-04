#!/usr/bin/env bash
# ===========================================================================
# orquestador.sh — Flujo agéntico de construcción de casos de uso
# ---------------------------------------------------------------------------
# Ejecuta, en orden, las etapas que realiza cada agente del flujo (ver
# flujo-agentico/README.md). Cada etapa es una "compuerta de calidad": si
# falla, el flujo se detiene y el reporte indica qué agente debe corregir.
#
#   Etapa 1  Analista de dominio     → la especificación existe y cubre el patrón Singleton
#   Etapa 2  Arquitecto UML          → se generan los diagramas UML
#   Etapa 3  Desarrollador Java      → el código compila sin advertencias
#   Etapa 4  Tester QA               → todas las pruebas JUnit pasan
#   Etapa 5  Revisor de calidad      → Javadoc completo, nombres en español
#   Etapa 6  Documentador            → README, docs e infografías completos
#   Etapa 7  Integrador              → la demostración de consola se ejecuta
#
# Uso:  ./flujo-agentico/orquestador.sh
# Resultado: flujo-agentico/reportes/reporte-ejecucion.md
# ===========================================================================
set -uo pipefail
source "$(dirname "$0")/../scripts/comun.sh"

REPORTE="$RAIZ/flujo-agentico/reportes/reporte-ejecucion.md"
mkdir -p "$(dirname "$REPORTE")"
ETAPAS_OK=0
ETAPAS_TOTAL=0

# --- Funciones de apoyo ----------------------------------------------------

# Escribe el encabezado del reporte.
iniciar_reporte() {
  {
    echo "# Reporte de ejecución del flujo agéntico"
    echo ""
    echo "- **Proyecto:** Cafetería The Bear · Patrón Singleton"
    echo "- **Fecha:** $(date '+%Y-%m-%d %H:%M:%S')"
    echo "- **Java:** $(java -version 2>&1 | grep -v Picked | head -1)"
    echo ""
    echo "| # | Agente | Compuerta de calidad | Resultado | Detalle |"
    echo "|---|--------|----------------------|-----------|---------|"
  } > "$REPORTE"
}

# Registra el resultado de una etapa en consola y en el reporte.
#   $1 número, $2 agente, $3 compuerta, $4 código de salida, $5 detalle
registrar() {
  local estado="✅ Aprobada"
  ETAPAS_TOTAL=$((ETAPAS_TOTAL + 1))
  if [ "$4" -eq 0 ]; then
    ETAPAS_OK=$((ETAPAS_OK + 1))
  else
    estado="❌ Rechazada"
  fi
  echo "| $1 | $2 | $3 | $estado | $5 |" >> "$REPORTE"
  printf "  [%s] Etapa %s · %-22s %s\n" "$([ "$4" -eq 0 ] && echo OK || echo XX)" "$1" "$2" "$5"
}

# Detiene el flujo si la etapa falló, indicando el agente responsable.
detener_si_falla() {
  if [ "$1" -ne 0 ]; then
    echo "" >> "$REPORTE"
    echo "> **Flujo detenido.** El agente *$2* debe corregir su entregable y volver a ejecutar el orquestador." >> "$REPORTE"
    echo ""
    echo "Flujo detenido en la etapa de: $2. Ver $REPORTE"
    exit 1
  fi
}

# --- Etapas ----------------------------------------------------------------
titulo "Flujo agéntico · Cafetería The Bear"
iniciar_reporte

# Etapa 1 · Analista de dominio: la especificación describe el patrón Singleton.
ESPEC="$RAIZ/flujo-agentico/especificacion-casos-de-uso.md"
faltan=""
for patron in "Singleton" "CU-01"; do
  grep -q "$patron" "$ESPEC" 2>/dev/null || faltan="$faltan $patron"
done
[ -z "$faltan" ]; r=$?
registrar 1 "Analista de dominio" "Especificación del caso de uso" $r "${faltan:-CU-01 del patrón Singleton especificado}"
detener_si_falla $r "Analista de dominio"

# Etapa 2 · Arquitecto UML: se generan todos los diagramas.
"$RAIZ/scripts/generar-diagramas.sh" > /dev/null 2>&1; r_diagramas=$?
n_svg=$(find "$RAIZ/docs/uml" -maxdepth 1 -name "*.svg" | wc -l)
n_otros=$(find "$RAIZ/docs/uml" -mindepth 1 ! -name "*.svg" | wc -l)
n_puml=$(find "$RAIZ/uml-fuentes" -maxdepth 1 -name "*.puml" | wc -l)
# Falla si el script de diagramas falló, aunque existan SVG de una ejecución anterior.
# docs/uml debe contener ÚNICAMENTE los dos SVG (clases y secuencia).
[ "$r_diagramas" -eq 0 ] && [ "$n_otros" -eq 0 ] && [ -f "$RAIZ/docs/uml/diagrama-clases.svg" ] && [ -f "$RAIZ/docs/uml/diagrama-secuencia.svg" ] \
  && [ -f "$RAIZ/uml-fuentes/diagrama-clases.puml" ] && [ -f "$RAIZ/uml-fuentes/diagrama-secuencia.puml" ]; r=$?
registrar 2 "Arquitecto UML" "Diagramas UML generados (solo SVG)" $r "$n_svg diagramas SVG en docs/uml, $n_otros archivos de otro tipo; $n_puml fuentes .puml en uml-fuentes"
detener_si_falla $r "Arquitecto UML"

# Etapa 3 · Desarrollador Java: compila con -Xlint:all -Werror.
salida_compilar=$("$RAIZ/scripts/compilar.sh" 2>&1); r=$?
registrar 3 "Desarrollador Java" "Compilación sin advertencias" $r "$(echo "$salida_compilar" | tail -1)"
detener_si_falla $r "Desarrollador Java"

# Etapa 4 · Tester QA: todas las pruebas JUnit pasan.
salida_pruebas=$("$RAIZ/scripts/probar.sh" 2>&1)
echo "$salida_pruebas" | grep -q "^OK (" ; r=$?
registrar 4 "Tester QA" "Pruebas JUnit" $r "$(echo "$salida_pruebas" | grep -E '^(OK|Tests run)' | tail -1)"
detener_si_falla $r "Tester QA"

# Etapa 5 · Revisor de calidad: Javadoc sin advertencias y nombres en español.
avisos=$( { javadoc -encoding UTF-8 -Xdoclint:all -private -quiet -d "$SALIDA/javadoc" \
              -sourcepath "$FUENTES_MAIN" -subpackages com.thebear.cafeteria 2>&1;
            javadoc -encoding UTF-8 -Xdoclint:all -private -quiet -d "$SALIDA/javadoc-pruebas" \
              -sourcepath "$FUENTES_TEST" -cp "$CLASES_MAIN:$CLASSPATH_PRUEBAS" \
              -subpackages com.thebear.cafeteria 2>&1; } | grep -c "warning\|error" )
# Identificadores PROPIOS en inglés: solo se revisan las DECLARACIONES de métodos
# (las llamadas a la API de Java, como setScale(), son válidas).
ingles=$(grep -rhoE "(public|protected|private|static)[^=;(]*[[:space:]](get|set|is|create|build|make|calculate|add|remove)[A-Z][a-zA-Z]*[[:space:]]*\(" \
          "$FUENTES_MAIN" "$FUENTES_TEST" | wc -l)
# Además: variables locales/parámetros con nombres comunes en inglés.
ingles_vars=$(grep -rhoE "(instanceof [A-Z][a-zA-Z]*|\b(String|int|boolean|double|var|List<[A-Za-z]+>|BigDecimal)) (that|other|item|items|value|result|count|name|price|order|amount|list)\b" \
          "$FUENTES_MAIN" "$FUENTES_TEST" | wc -l)
ingles=$((ingles + ingles_vars))
total_java=$(find "$RAIZ/src" -name "*.java" | wc -l)
lineas_comentario=$(grep -rhE "^\s*(\*|//|/\*\*)" "$RAIZ/src" | wc -l)
lineas_totales=$(cat $(find "$RAIZ/src" -name "*.java") | wc -l)
[ "$avisos" -eq 0 ] && [ "$ingles" -eq 0 ]; r=$?
registrar 5 "Revisor de calidad" "Javadoc completo y código en español" $r \
  "$total_java archivos, $avisos avisos Javadoc, $ingles identificadores en inglés, $((100 * lineas_comentario / lineas_totales))% líneas de comentario"
detener_si_falla $r "Revisor de calidad"

# Etapa 6 · Documentador: documentos e infografías presentes.
faltantes=""
for doc in README.md docs/patrones/01-singleton.md uml-fuentes/README.md \
           docs/flujo_agentico.md docs/infografia/README.md docs/infografia/fotos/CREDITOS.md; do
  [ -f "$RAIZ/$doc" ] || faltantes="$faltantes $doc"
done
n_infografias=$(find "$RAIZ/docs" -maxdepth 1 -name "infografia_patron.png" | wc -l)
[ -z "$faltantes" ] && [ "$n_infografias" -eq 1 ]; r=$?
registrar 6 "Documentador" "README, docs e infografías PNG" $r "${faltantes:-Documentación completa}; $n_infografias infografía PNG"
detener_si_falla $r "Documentador"

# Etapa 7 · Integrador: la demostración se ejecuta y produce el ticket.
salida_demo=$("$RAIZ/scripts/ejecutar.sh" 2>&1)
echo "$salida_demo" | grep -q "¿Es la misma máquina para todos? Sí"; r=$?
registrar 7 "Integrador" "Demostración de CU-01" $r "$(echo "$salida_demo" | grep -c '▶') caso(s) ejecutado(s)"
detener_si_falla $r "Integrador"

# --- Cierre ------------------------------------------------------------------
{
  echo ""
  echo "**Resultado global:** $ETAPAS_OK de $ETAPAS_TOTAL compuertas aprobadas."
  echo ""
  echo "## Salida de la demostración"
  echo ""
  echo '```text'
  echo "$salida_demo"
  echo '```'
} >> "$REPORTE"

echo ""
echo "Flujo completado: $ETAPAS_OK/$ETAPAS_TOTAL etapas aprobadas. Reporte: flujo-agentico/reportes/reporte-ejecucion.md"
