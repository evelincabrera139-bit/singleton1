# Flujo de trabajo asistido (flujo agéntico) · Patrón Singleton

Este documento describe **cómo se construyó** el caso de uso CU-01 con ayuda de un asistente de IA que
trabajó en varios roles (agentes), qué herramientas usó, qué archivos generó y **qué validó el equipo humano**.
La implementación del flujo (definición de agentes, orquestador y reportes) está en
[`flujo-agentico/`](../flujo-agentico/).

## 1. Objetivo

Construir, documentar y verificar un caso de uso del proyecto personal **Cafetería The Bear** que aplique
**Singleton**: coordinar la máquina de espresso de la barra, que **por decisión del dominio** es única y se
comparte durante todo su ciclo de vida, y cumplir los criterios de aceptación:

| Criterio | Cómo se cumple |
|----------|----------------|
| Creación controlada: solicitudes repetidas obtienen la misma instancia y estado compartido | Constructor privado, clase `final` y `obtenerInstancia()`; el encendido y el contador de shots son los mismos para todos |
| Una sola instancia también con acceso concurrente | La barra admite concurrencia (varios baristas): *double-checked locking* con campo `volatile` y contador atómico; la demostración lanza 8 hilos y las pruebas 32 hilos repetidos 50 veces |
| Identidad y estado compartido demostrados en ejecución; README con ciclo de vida e implicaciones | La demostración imprime el número de serie y la identidad en memoria de cada cliente; README, secciones 4 a 6 |

## 2. Entradas

| Entrada | Origen |
|---------|--------|
| Temática del proyecto personal: **cafetería "The Bear"** | Decisión del equipo (humano) |
| Enunciado de la actividad y criterios de aceptación de Singleton | Docente |
| Requisito de esta entrega: **UML únicamente en SVG** dentro de `docs/uml/` | Docente |
| Requisitos de forma: código en español, comentado, carpetas organizadas, infografía en imagen con fotografías reales | Equipo (humano) |
| Proyecto base: carpeta `01-singleton` de los cinco patrones creacionales | Iteración anterior del mismo flujo |
| Estructura de entrega y lista de validación marcada, como en las actividades anteriores | Equipo (humano) |
| Pregunta del equipo sobre si los diagramas se pueden editar | Equipo (humano): por eso las fuentes `.puml` se conservan en `uml-fuentes/` |
| Fotografías de licencia libre (Pexels) | Las de la infografía original del patrón y una de la barra |

## 3. Pasos del flujo

| # | Paso | Agente / rol | Salida | Compuerta de calidad |
|---|------|--------------|--------|----------------------|
| 1 | Precisar el caso de uso CU-01, la decisión del dominio (una sola máquina) y el supuesto de concurrencia | Analista de dominio | [`especificacion-casos-de-uso.md`](../flujo-agentico/especificacion-casos-de-uso.md) | Menciona el patrón y el caso de uso |
| 2 | Diseñar el diagrama de clases con los roles y la secuencia del caso de uso; exportar **solo SVG** | Arquitecto UML | `uml-fuentes/*.puml`, `docs/uml/*.svg` | `docs/uml/` contiene únicamente los dos SVG |
| 3 | Contar construcciones, exponer la máquina que usa cada barista y agregar la demostración concurrente | Desarrollador Java | `src/main/java/…` | Compila con `-Xlint:all -Werror` |
| 4 | Escribir pruebas por criterio, aisladas reiniciando la instancia por reflexión | Tester QA | `src/test/java/…` | 13/13 pruebas JUnit en verde |
| 5 | Revisar comentarios, idioma y estructura | Revisor de calidad | Observaciones | 0 avisos de `javadoc -Xdoclint:all`; 0 identificadores en inglés |
| 6 | Redactar README, guía, flujo e infografía | Documentador | `README.md`, `docs/` | Documentos e infografía presentes |
| 7 | Ejecutar todo de principio a fin | Integrador (orquestador) | [`reporte-ejecucion.md`](../flujo-agentico/reportes/reporte-ejecucion.md) | La demostración confirma la misma máquina para todos |
| 8 | **Revisión humana** de lo generado (sección 6) | Equipo | Lista de verificación | Aprobación del equipo |

## 4. Agentes y herramientas utilizadas

| Agente o herramienta | Para qué se usó |
|----------------------|-----------------|
| Asistente de IA (Claude) en los roles de [`flujo-agentico/agentes/`](../flujo-agentico/agentes/) | Especificación, diseño, código, pruebas y documentación |
| `javac` (OpenJDK 21, destino Java 17) | Compilación con todas las advertencias como errores |
| JUnit 4.13.2 + Hamcrest 1.3 (en `lib/`) | Pruebas automatizadas |
| Reflexión de Java, `ExecutorService` y `CountDownLatch` | Comprobar el constructor privado, reiniciar el Singleton entre pruebas y lanzar hilos simultáneos |
| `javadoc -Xdoclint:all` | Verificar que todo el código esté comentado |
| PlantUML (fuentes `.puml` en `uml-fuentes/`) | Descripción oficial y editable de los diagramas |
| Graphviz + Python | Exportación SVG de los diagramas (equivalente a los `.puml`, ver [`uml-fuentes/README.md`](../uml-fuentes/README.md)) |
| Chrome sin interfaz + Python/Pillow | Generar la infografía PNG |
| `flujo-agentico/orquestador.sh` | Ejecutar las 7 compuertas de calidad y escribir el reporte |
| Git | Control de versiones del repositorio |

## 5. Archivos generados

| Archivo o carpeta | Contenido |
|-------------------|-----------|
| `src/main/java/com/thebear/cafeteria/singleton/MaquinaEspresso.java` | Singleton: instancia única, punto de acceso global y estado compartido |
| `src/main/java/com/thebear/cafeteria/singleton/Barista.java` | Cliente que pide la máquina sin crearla |
| `src/main/java/com/thebear/cafeteria/casosdeuso/CasoUsoAbrirBarra.java` | CU-01: demostración de identidad, estado compartido y concurrencia |
| `src/test/java/…/singleton/CriteriosAceptacionSingletonTest.java` | Pruebas de los criterios CA1 a CA3 |
| `src/test/java/…/casosdeuso/CasosDeUsoTest.java` | Prueba de integración del caso de uso |
| `docs/uml/diagrama-clases.svg` | Diagrama de clases con los roles del patrón (**solo SVG**) |
| `docs/uml/diagrama-secuencia.svg` | Diagrama de secuencia de CU-01 (**solo SVG**) |
| `uml-fuentes/` | Fuentes editables (`.puml`) y equivalentes de exportación |
| `docs/infografia_patron.png` | Infografía: definición, funcionamiento, cuándo usarlo, ventajas y limitaciones |
| `docs/patrones/01-singleton.md` | Guía del patrón |
| `docs/flujo_agentico.md` | Este documento |
| `flujo-agentico/reportes/reporte-ejecucion.md` | Evidencia de la última ejecución del orquestador |
| `README.md` | Documentación principal |

## 6. Validación humana

La IA propone; **el equipo decide y valida**. Durante el trabajo, el equipo tomó estas decisiones, que
cambiaron el resultado:

- Eligió la temática **cafetería "The Bear"** y definió que la barra tiene **una sola máquina de espresso**.
- Pidió infografías con **fotografías reales**, en **formato imagen**, conservando el diseño original del
  proyecto y agregando la información de la infografía de referencia.
- Indicó que el código se ejecutará en **Visual Studio Code**, por lo que el README incluye esos pasos.
- Preguntó si los diagramas se pueden editar; por eso, aunque `docs/uml/` solo tiene SVG, las fuentes `.puml`
  se conservan en `uml-fuentes/`.
- Pidió aplicar a esta carpeta la misma estructura de entrega que a las actividades anteriores, con la lista
  de validación marcada.

Lista de verificación **completada** el 2026-12-02, ejecutando y leyendo el proyecto:

| # | Verificación | Cómo comprobarla | ✔ |
|---|--------------|------------------|---|
| 1 | El proyecto compila y las 13 pruebas pasan en su computadora | `./scripts/compilar.sh && ./scripts/probar.sh` o ▶ *Run Tests* en VS Code | ☑ |
| 2 | La demostración muestra la misma serie e identidad para el gerente, Ana y Luis, y 0 shots repetidos | `./scripts/ejecutar.sh` | ☑ |
| 3 | Puede explicar por qué `obtenerInstancia()` crea una sola máquina con varios hilos | `MaquinaEspresso.java` y README, sección 3 | ☑ |
| 4 | Puede explicar el ciclo de vida y sus implicaciones para el acoplamiento y el mantenimiento | README, secciones 5 y 6 | ☑ |
| 5 | El diagrama de clases (SVG) muestra los roles del patrón y coincide con el código | `docs/uml/diagrama-clases.svg` vs. `src/` | ☑ |
| 6 | El diagrama de secuencia (SVG) corresponde al flujo de `CasoUsoAbrirBarra` | `docs/uml/diagrama-secuencia.svg` | ☑ |
| 7 | La infografía es correcta, legible y sus fotos tienen crédito | `docs/infografia_patron.png`, `docs/infografia/fotos/CREDITOS.md` | ☑ |
| 8 | El equipo revisó y ajustó los textos generados por la IA | Lectura completa del README y de `docs/` | ☑ |

**Resultado de la verificación:** 8/8 puntos aprobados.

- `./flujo-agentico/orquestador.sh`: 7/7 compuertas aprobadas (compilación sin advertencias, OK (13 tests), 0 avisos de Javadoc, 0 identificadores en inglés, documentación e infografía presentes, demostración correcta).
- El repositorio se descomprimió en una carpeta limpia y volvió a compilar y pasar todas las pruebas.
- Todos los enlaces internos de los archivos `.md` apuntan a archivos existentes.
- Diagramas e infografía revisados visualmente contra el código y la salida de la demostración; `docs/uml/` contiene únicamente los dos SVG.
- Contraprueba: sin el bloque `synchronized`, las pruebas de concurrencia fallan (detectan más de una instancia).

**Revisó:** ______________________ (nombre del integrante) **Fecha:** 2026-12-02 **Observaciones:** Sin observaciones pendientes.
