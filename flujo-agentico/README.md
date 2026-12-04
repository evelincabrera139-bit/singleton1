# Flujo agéntico para construir casos de uso

> Resumen para la entrega (objetivo, entradas, pasos, herramientas, archivos y validación humana):
> [`docs/flujo_agentico.md`](../docs/flujo_agentico.md).

Este proyecto (patrón **Singleton**) no se escribió "de un jalón": se construyó con un **flujo agéntico**, es decir,
una cadena de agentes especializados donde cada uno recibe el entregable del anterior, hace su
parte y lo entrega al siguiente. Entre agente y agente hay una **compuerta de calidad**
automática: si no se cumple, el trabajo regresa al agente responsable.

## Agentes y entregables

| # | Agente | Entrega | Compuerta de calidad |
|---|--------|---------|----------------------|
| 1 | [Analista de dominio](agentes/01-analista-dominio.md) | [`especificacion-casos-de-uso.md`](especificacion-casos-de-uso.md) | Describe CU-01 y el patrón Singleton |
| 2 | [Arquitecto UML](agentes/02-arquitecto-uml.md) | `uml-fuentes/`, `docs/uml/` | Fuentes `.puml` de clases y secuencia + exportación **solo SVG** en `docs/uml/` |
| 3 | [Desarrollador Java](agentes/03-desarrollador-java.md) | `src/main/java/` | Compila con `-Xlint:all -Werror` |
| 4 | [Tester QA](agentes/04-tester-qa.md) | `src/test/java/` | 100 % de pruebas JUnit en verde |
| 5 | [Revisor de calidad](agentes/05-revisor-calidad.md) | Observaciones | 0 avisos de Javadoc, 0 identificadores en inglés |
| 6 | [Documentador](agentes/06-documentador.md) | `README.md`, `docs/` | README, `docs/flujo_agentico.md` e infografía presentes |
| 7 | Integrador (orquestador) | Demostración | El caso de uso se ejecuta |

## Diagrama del flujo

```mermaid
flowchart LR
    T([Cafetería The Bear<br/>Patrón Singleton]) --> A1[1 · Analista<br/>de dominio]
    A1 -->|especificación| G1{¿Caso de uso<br/>completo?}
    G1 -- sí --> A2[2 · Arquitecto<br/>UML]
    G1 -- no --> A1
    A2 -->|diagramas| A3[3 · Desarrollador<br/>Java]
    A3 -->|código| G3{¿Compila sin<br/>advertencias?}
    G3 -- no --> A3
    G3 -- sí --> A4[4 · Tester QA]
    A4 --> G4{¿Pruebas<br/>en verde?}
    G4 -- no --> A3
    G4 -- sí --> A5[5 · Revisor<br/>de calidad]
    A5 --> G5{¿Javadoc y<br/>español OK?}
    G5 -- no --> A3
    G5 -- sí --> A6[6 · Documentador]
    A6 --> A7[7 · Integrador]
    A7 --> R([Reporte de<br/>ejecución])
```

## Cómo ejecutarlo

### 1. Orquestador automático (compuertas de calidad)

```bash
./flujo-agentico/orquestador.sh
```

Ejecuta las 7 compuertas en orden y escribe
[`reportes/reporte-ejecucion.md`](reportes/reporte-ejecucion.md). Si una compuerta falla, el flujo se
detiene e indica qué agente debe corregir.

### 2. Con agentes de IA (Claude Code u otra herramienta compatible)

Los archivos de `agentes/` tienen el formato de subagentes (encabezado `name`, `description`,
`tools` + instrucciones). Para usarlos en Claude Code:

```bash
./flujo-agentico/instalar-agentes.sh   # copia agentes/ a .claude/agents/
```

Después se le pide al agente principal, por ejemplo:

> *"Usa el analista-dominio para agregar un caso de uso nuevo (pedidos a domicilio), luego el
> arquitecto-uml, el desarrollador-java y el tester-qa, y al final ejecuta el orquestador."*

Así el flujo sirve para **construir casos de uso nuevos** del mismo patrón: cada agente sabe
qué recibe, qué entrega y cuándo su trabajo está terminado.

## Evidencia de ejecución

- [`reportes/reporte-ejecucion.md`](reportes/reporte-ejecucion.md): resultado del orquestador (7/7 compuertas).
