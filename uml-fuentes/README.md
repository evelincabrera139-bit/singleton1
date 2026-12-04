# Fuentes editables de los diagramas UML · Patrón Singleton

Por requisito de la actividad, **`docs/uml/` contiene únicamente los diagramas en formato SVG**:

| Diagrama | Tipo UML | Entregable (SVG) | Fuente editable |
|----------|----------|------------------|-----------------|
| Roles del patrón Singleton | **Clases** | [`docs/uml/diagrama-clases.svg`](../docs/uml/diagrama-clases.svg) | [`diagrama-clases.puml`](diagrama-clases.puml) |
| CU-01 Abrir la barra y compartir la máquina de espresso | **Secuencia** | [`docs/uml/diagrama-secuencia.svg`](../docs/uml/diagrama-secuencia.svg) | [`diagrama-secuencia.puml`](diagrama-secuencia.puml) |

Las fuentes viven aquí, en `uml-fuentes/`, para que los diagramas se puedan **editar** sin mezclar otros
formatos con los entregables.

## Cómo editar y regenerar

```bash
./scripts/generar-diagramas.sh        # escribe solo los .svg en docs/uml/
```

- **Con PlantUML instalado** (comando `plantuml`, o `PLANTUML_JAR=/ruta/plantuml.jar`), el script exporta a SVG
  directamente desde los `.puml`.
- **Sin PlantUML**, usa las fuentes equivalentes de [`exportacion/`](exportacion/): Graphviz (`.dot`) para el
  diagrama de clases y un script de Python para el de secuencia. Así se generaron los SVG incluidos, porque en
  el entorno donde se construyó el proyecto no se pudo ejecutar PlantUML. El contenido (clases, roles,
  relaciones y mensajes) es el mismo que el de los `.puml`.
- En **VS Code**, con la extensión *PlantUML* (jebbs.plantuml): abrir el `.puml` → `Alt+D` para la vista
  previa → *Export Current Diagram* → **SVG**, y guardarlo en `docs/uml/`.

## Roles del patrón en el diagrama de clases

| Estereotipo / sección | Elemento | Rol |
|-----------------------|----------|-----|
| `«Singleton · final»` | `MaquinaEspresso` | La clase que garantiza su única instancia |
| campo `instancia {static, volatile}` y relación consigo misma | `MaquinaEspresso.instancia` | Donde se guarda la única instancia |
| constructor `«privado»` | `MaquinaEspresso()` | Impide crear máquinas con `new` |
| *punto de acceso global* | `obtenerInstancia()` | Crea la máquina la primera vez (*double-checked locking*) y luego la reutiliza |
| *estado compartido* | encendido, contador de shots | Lo que todos los clientes ven y modifican |
| `«Cliente»` | `Barista`, `CasoUsoAbrirBarra` | Piden la máquina sin crearla |

## Diagrama de secuencia

Muestra que 8 baristas piden la máquina a la vez y se construye **una sola**; que el gerente, Ana y Luis
reciben **la misma** (`TB-ESP-001`); y que el encendido y el contador de shots son **compartidos**.
