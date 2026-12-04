#!/usr/bin/env bash
# ---------------------------------------------------------------------------
# comun.sh — Variables y funciones compartidas por todos los scripts.
# Se importa con:  source "$(dirname "$0")/comun.sh"
# ---------------------------------------------------------------------------

# Carpeta raíz del proyecto (un nivel arriba de /scripts o /flujo-agentico).
RAIZ="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"

# Carpetas de código fuente y de salida de la compilación.
FUENTES_MAIN="$RAIZ/src/main/java"
FUENTES_TEST="$RAIZ/src/test/java"
SALIDA="$RAIZ/build"
CLASES_MAIN="$SALIDA/clases"
CLASES_TEST="$SALIDA/clases-prueba"

# Bibliotecas de prueba incluidas en /lib (JUnit 4 + Hamcrest) para poder
# trabajar sin conexión a internet ni Maven.
CLASSPATH_PRUEBAS="$RAIZ/lib/junit-4.13.2.jar:$RAIZ/lib/hamcrest-core-1.3.jar"

# Forzar UTF-8 en la salida de Java para que se vean bien los acentos.
OPCIONES_JAVA="-Dfile.encoding=UTF-8 -Dstdout.encoding=UTF-8 -Dstderr.encoding=UTF-8"

# Imprime un título de sección.
titulo() {
  echo ""
  echo "=== $* ==="
}

# Filtra las líneas informativas que agrega la JVM del entorno.
sin_ruido_jvm() {
  grep -v "^Picked up" || true
}
