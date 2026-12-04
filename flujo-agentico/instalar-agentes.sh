#!/usr/bin/env bash
# ---------------------------------------------------------------------------
# instalar-agentes.sh — Copia las definiciones de agentes a .claude/agents/
# para que Claude Code las reconozca como subagentes del proyecto.
# Uso:  ./flujo-agentico/instalar-agentes.sh
# ---------------------------------------------------------------------------
set -euo pipefail
RAIZ="$(cd "$(dirname "$0")/.." && pwd)"
DESTINO="$RAIZ/.claude/agents"
mkdir -p "$DESTINO"
for agente in "$RAIZ"/flujo-agentico/agentes/*.md; do
  # Se quita el prefijo numérico: 03-desarrollador-java.md -> desarrollador-java.md
  nombre="$(basename "$agente" | sed -E 's/^[0-9]+-//')"
  cp "$agente" "$DESTINO/$nombre"
  echo "  ✔ $nombre"
done
echo "Agentes instalados en .claude/agents/"
