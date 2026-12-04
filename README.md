# ☕ Cafetería The Bear — Patrón Singleton

Caso de uso del proyecto personal **Cafetería The Bear** que aplica **Singleton** en Java: la barra tiene
**una sola máquina de espresso**, y todos los baristas (también cuando trabajan al mismo tiempo) obtienen
**la misma instancia** y comparten **su estado**: si está encendida y cuántos shots lleva.

![Infografía del patrón](docs/infografia_patron.png)

## Contenido

1. [Problema y caso de uso](#1-problema-y-caso-de-uso)
2. [Patrón aplicado](#2-patrón-aplicado)
3. [Concurrencia: una sola instancia con varios hilos](#3-concurrencia-una-sola-instancia-con-varios-hilos)
4. [Demostración en ejecución: identidad y estado compartido](#4-demostración-en-ejecución-identidad-y-estado-compartido)
5. [Ciclo de vida](#5-ciclo-de-vida)
6. [Implicaciones para el acoplamiento y el mantenimiento](#6-implicaciones-para-el-acoplamiento-y-el-mantenimiento)
7. [Estructura de carpetas](#7-estructura-de-carpetas)
8. [Requisitos](#8-requisitos)
9. [Instrucciones para ejecutar](#9-instrucciones-para-ejecutar)
10. [Pruebas](#10-pruebas)
11. [UML, infografía y flujo agéntico](#11-uml-infografía-y-flujo-agéntico)

## 1. Problema y caso de uso

**Problema.** The Bear tiene **una sola máquina de espresso física** (de dos grupos). Esa máquina lleva un
**contador de shots** que decide cuándo toca el mantenimiento (cada 200 shots). Si en el software cada barista
creara "su" máquina con `new MaquinaEspresso()`:

- habría varias máquinas para un solo equipo físico, cada una con su propio contador;
- el mantenimiento llegaría tarde, porque ningún contador vería todos los shots;
- si el gerente enciende "su" máquina, los baristas verían la suya apagada.

**Decisión explícita del dominio:** *existe una sola máquina de espresso y todos la comparten durante todo el
turno.* Eso es exactamente lo que garantiza un Singleton.

**Caso de uso CU-01 · Abrir la barra y compartir la máquina de espresso.**

| | |
|---|---|
| **Actores** | Gerente, baristas |
| **Precondición** | La barra está por abrir; la máquina aún no existe en el programa |
| **Flujo principal** | 1. Al abrir, **8 baristas** piden la máquina al mismo tiempo: se construye **una sola**. 2. El gerente, Ana y Luis obtienen la máquina y es **la misma** (misma serie, misma identidad en memoria). 3. El gerente la **enciende**; Luis la encuentra encendida. 4. Ana y Luis extraen shots #1, #2 y #3 sobre **el mismo contador**. 5. En la hora pico, 8 baristas extraen 5 shots cada uno **a la vez**. |
| **Flujos alternos** | Máquina apagada → `IllegalStateException("La máquina de espresso está apagada")`; 200 shots sin mantenimiento → `IllegalStateException` hasta `darMantenimiento()` |
| **Postcondición** | 1 máquina construida; contador de 43 shots sin números repetidos |

## 2. Patrón aplicado

**Singleton**: garantiza que una clase tenga **una sola instancia** y ofrece un **punto de acceso global** a ella.

| Rol | Elemento | Responsabilidad |
|-----|----------|-----------------|
| Singleton | [`MaquinaEspresso`](src/main/java/com/thebear/cafeteria/singleton/MaquinaEspresso.java) (`final`) | Guarda su única instancia en un campo `static volatile` |
| Constructor privado | `MaquinaEspresso()` | Impide que alguien haga `new MaquinaEspresso()` |
| Punto de acceso global | `obtenerInstancia()` | Crea la máquina la primera vez y después devuelve siempre la misma |
| Estado compartido | encendido, contador de shots (`AtomicInteger`) | Lo ven y modifican todos los clientes |
| Clientes | [`Barista`](src/main/java/com/thebear/cafeteria/singleton/Barista.java), [`CasoUsoAbrirBarra`](src/main/java/com/thebear/cafeteria/casosdeuso/CasoUsoAbrirBarra.java) | Piden "la máquina" sin crearla |

```java
public final class MaquinaEspresso {
    private static volatile MaquinaEspresso instancia;      // la única instancia

    private MaquinaEspresso() { … }                         // nadie más puede hacer new

    public static MaquinaEspresso obtenerInstancia() { … }  // punto de acceso global (sección 3)
}

// Cliente: el barista nunca crea la máquina, la pide
public String prepararEspresso(String tipoGrano) {
    MaquinaEspresso maquina = MaquinaEspresso.obtenerInstancia();
    return maquina.extraerShot(tipoGrano, nombre);
}
```

## 3. Concurrencia: una sola instancia con varios hilos

**El caso sí admite concurrencia:** en la barra trabajan varios baristas a la vez y la tableta de pedidos
también consulta la máquina. Si dos hilos llamaran al mismo tiempo a una versión ingenua
(`if (instancia == null) instancia = new MaquinaEspresso();`), ambos podrían ver `null` y crear **dos**
máquinas. Por eso `obtenerInstancia()` usa ***double-checked locking*** con un campo `volatile`:

```java
public static MaquinaEspresso obtenerInstancia() {
    MaquinaEspresso resultado = instancia;      // lectura local: más rápida
    if (resultado == null) {                    // 1.ª comprobación, sin candado
        synchronized (MaquinaEspresso.class) {
            resultado = instancia;
            if (resultado == null) {            // 2.ª comprobación, con candado
                resultado = new MaquinaEspresso();
                instancia = resultado;
            }
        }
    }
    return resultado;
}
```

- **Una sola construcción:** solo un hilo a la vez entra al bloque `synchronized`; el siguiente que entra ya
  encuentra la instancia y no crea otra.
- **Publicación segura:** `volatile` garantiza que todos los hilos vean la máquina **completamente construida**.
- **Sin costo después:** una vez creada, `obtenerInstancia()` ya no toma el candado.
- **Estado también seguro:** el contador de shots es un `AtomicInteger` y cada shot reserva su número con
  `compareAndSet`, así que dos baristas simultáneos nunca reciben el mismo número ni rebasan el límite de 200.

**Cómo se comprueba:** la demostración lanza 8 hilos que piden la máquina al mismo tiempo antes de que exista;
las pruebas lanzan 32 hilos y repiten la creación concurrente **50 veces desde cero**, y verifican que siempre
hay **una sola construcción** y que ningún número de shot se repite.
Como contraprueba, al quitar el bloque `synchronized` estas pruebas **fallan** (se construye más de una
máquina), así que sí detectan una creación insegura.

## 4. Demostración en ejecución: identidad y estado compartido

`./scripts/ejecutar.sh` (o **Run** en VS Code) imprime la evidencia:

```text
==============================================
   CAFETERÍA THE BEAR · Patrón Singleton
==============================================

▶ CU-01 Abrir la barra y compartir la máquina de espresso  [Singleton]
----------------------------------------------
  Apertura: 8 baristas piden la máquina al mismo tiempo → máquinas distintas recibidas: 1 · máquinas construidas en el programa: 1
  Gerente → TB-ESP-001 · identidad @239e03fb
  Ana     → TB-ESP-001 · identidad @239e03fb
  Luis    → TB-ESP-001 · identidad @239e03fb
  ¿Es la misma máquina para todos? Sí
  El gerente enciende la máquina; ¿Luis la ve encendida? Sí
  Shot #1 de grano Chiapas extraído por Ana a 9.0 bar y 93 °C
  Shot #2 de grano Veracruz extraído por Luis a 9.0 bar y 93 °C
  Shot #3 de grano Oaxaca extraído por Ana a 9.0 bar y 93 °C
  Contador visto por el gerente: 3 shots
  Hora pico: 8 baristas × 5 shots a la vez → contador: 43 · números de shot repetidos: 0
  ¿Requiere mantenimiento? No (límite: 200 shots)
```

| Evidencia | Qué demuestra |
|-----------|---------------|
| `máquinas distintas recibidas: 1 · máquinas construidas: 1` | Una sola instancia aunque 8 hilos la pidieron a la vez |
| Misma serie `TB-ESP-001` e **identidad** `@…` para el gerente, Ana y Luis | **Identidad**: es el mismo objeto en memoria (`System.identityHashCode`). El valor hexadecimal cambia en cada ejecución, pero siempre es igual para los tres |
| `¿Luis la ve encendida? Sí` | **Estado compartido**: el gerente la encendió y Luis ve el cambio |
| Shots #1, #2, #3 entre Ana y Luis; el gerente ve `3` | **Estado compartido**: un solo contador |
| `contador: 43 · repetidos: 0` | El estado sigue siendo consistente con acceso concurrente (3 + 8 × 5) |

## 5. Ciclo de vida

```text
 (no existe) ──1.ª obtenerInstancia()──▶ CREADA (TB-ESP-001) ──…──▶ fin del programa (la JVM la libera)
                                           │   ▲
                                           └───┘ obtenerInstancia(): siempre la misma
                    encender() · apagar() · darMantenimiento(): cambian el ESTADO, no la IDENTIDAD
```

| Etapa | Qué pasa |
|-------|----------|
| **Antes de la primera solicitud** | Cargar la clase **no** crea la máquina (`obtenerConstrucciones()` vale 0) |
| **Creación perezosa** | La primera llamada a `obtenerInstancia()` construye la máquina, una sola vez, aunque lleguen varios hilos |
| **Uso compartido** | Toda solicitud posterior devuelve la misma instancia durante el resto del programa |
| **Cambios de estado** | `encender()`, `apagar()`, `extraerShot()` y `darMantenimiento()` modifican el estado compartido; la identidad nunca cambia |
| **Fin** | La instancia vive mientras viva el programa (la JVM). **No hay** método para destruirla ni reemplazarla: es una decisión de diseño, porque la máquina física tampoco se reemplaza durante el turno |

## 6. Implicaciones para el acoplamiento y el mantenimiento

**Acoplamiento**

- **Dependencia oculta:** `Barista` no recibe la máquina en su constructor; la **busca** con
  `MaquinaEspresso.obtenerInstancia()`. Leyendo solo la firma de `Barista` no se sabe que depende de ella.
- **Acoplamiento a una clase concreta:** los clientes dependen de `MaquinaEspresso` y de su método estático,
  no de una interfaz. Cambiar a otra máquina (por ejemplo, un simulador) obliga a modificar a los clientes.
- **Estado global:** cualquier parte del programa puede encender, apagar o reiniciar la máquina; un cambio en un
  lugar afecta a todos.

**Mantenimiento**

- **Pruebas más difíciles:** como la instancia vive todo el programa, una prueba puede dejar estado que afecte a
  la siguiente. Aquí cada prueba **reinicia el Singleton por reflexión**
  (`CriteriosAceptacionSingletonTest.reiniciarSingleton()`); el código de producción, a propósito, no ofrece esa
  operación.
- **Cambios de requisitos costosos:** si mañana la cafetería compra **una segunda máquina**, el Singleton deja de
  servir y hay que tocar a todos los clientes (pasaría a ser un Multiton o una instancia inyectada).
- **Dos responsabilidades en una clase:** `MaquinaEspresso` controla su propio ciclo de vida **y** la lógica de
  extracción.
- **Concurrencia:** el código de creación y del estado compartido debe mantenerse seguro entre hilos; un cambio
  descuidado (quitar `volatile` o `synchronized`) reintroduce el riesgo de dos instancias.

**Cómo se mitiga en este proyecto:** la decisión del dominio está documentada en la clase; la única dependencia
global es la máquina (el resto del código no usa estado global); y las pruebas verifican la unicidad con hilos.
Si el sistema creciera, la alternativa sería crear **una** máquina al arrancar y **pasarla** a quien la necesite
(inyección de dependencias): seguiría habiendo una sola, pero sin dependencias ocultas.

## 7. Estructura de carpetas

```text
sg-the-bear/
├── README.md                          ← este documento
├── pom.xml                            ← compilación opcional con Maven
├── lib/                               ← JUnit 4.13.2 y Hamcrest 1.3 (sin internet)
├── scripts/
│   ├── compilar.sh                    ← compila código y pruebas
│   ├── probar.sh                      ← ejecuta las pruebas JUnit
│   ├── ejecutar.sh                    ← ejecuta la demostración
│   ├── generar-diagramas.sh           ← exporta los UML a SVG en docs/uml/
│   └── comun.sh                       ← rutas compartidas por los scripts
├── src/
│   ├── main/java/com/thebear/cafeteria/
│   │   ├── AplicacionCafeteria.java   ← punto de entrada de la demostración
│   │   ├── casosdeuso/
│   │   │   ├── CasoDeUso.java
│   │   │   └── CasoUsoAbrirBarra.java          ← CU-01 (demostración)
│   │   └── singleton/
│   │       ├── MaquinaEspresso.java            ← Singleton
│   │       └── Barista.java                    ← cliente
│   └── test/java/com/thebear/cafeteria/
│       ├── casosdeuso/CasosDeUsoTest.java
│       └── singleton/CriteriosAceptacionSingletonTest.java   ← criterios CA1 a CA3
├── docs/
│   ├── flujo_agentico.md              ← flujo de trabajo asistido y validación humana
│   ├── infografia_patron.png          ← infografía del patrón
│   ├── infografia/                    ← fotos, créditos y generador de la infografía
│   ├── patrones/01-singleton.md       ← guía del patrón
│   └── uml/                           ← ÚNICAMENTE SVG
│       ├── diagrama-clases.svg        ← roles del patrón
│       └── diagrama-secuencia.svg     ← CU-01
├── uml-fuentes/                       ← fuentes editables de los diagramas (.puml) y su README
└── flujo-agentico/
    ├── agentes/                       ← los 6 agentes del flujo
    ├── especificacion-casos-de-uso.md
    ├── orquestador.sh                 ← ejecuta las 7 compuertas de calidad
    └── reportes/reporte-ejecucion.md
```

## 8. Requisitos

- **JDK 17 o superior** (probado con OpenJDK 21). Comprobar con `java -version`.
- **Visual Studio Code** con la extensión *Extension Pack for Java* (Microsoft), o cualquier IDE Java.
- Opcional: **Maven 3.8+**. JUnit y Hamcrest ya vienen en `lib/`, así que los scripts no necesitan internet.
- Opcional, para editar y regenerar diagramas: **PlantUML** (o la extensión *PlantUML* de VS Code), o Graphviz + Python 3.
- Opcional, para regenerar la infografía: Python 3 con Pillow y Google Chrome o Chromium.

## 9. Instrucciones para ejecutar

### En Visual Studio Code

1. **File → Open Folder…** y elegir esta carpeta (la que contiene `pom.xml`). Esperar a que abajo diga *Java: Ready*.
2. Abrir `src/main/java/com/thebear/cafeteria/AplicacionCafeteria.java` y presionar **Run** (o **F5**).

### Con los scripts (Linux, macOS o Git Bash en Windows)

```bash
./scripts/compilar.sh
./scripts/ejecutar.sh
```

### En Windows con PowerShell

```powershell
mkdir build\clases
javac -encoding UTF-8 -d build\clases (Get-ChildItem -Recurse src\main\java\*.java).FullName
java -cp build\clases com.thebear.cafeteria.AplicacionCafeteria
```

### Con Maven

```bash
mvn -q compile exec:java
```

La salida esperada está en la [sección 4](#4-demostración-en-ejecución-identidad-y-estado-compartido).

## 10. Pruebas

```bash
./scripts/compilar.sh && ./scripts/probar.sh     # o: mvn test   ·   en VS Code: 🧪 Testing → ▶ Run Tests
```

```text
=== Ejecutando pruebas JUnit ===
JUnit version 4.13.2
.............
Time: 0.58

OK (13 tests)
```

Las 11 pruebas de [`CriteriosAceptacionSingletonTest`](src/test/java/com/thebear/cafeteria/singleton/CriteriosAceptacionSingletonTest.java)
cubren los criterios (cada una empieza con el Singleton reiniciado):

| Criterio | Pruebas |
|----------|---------|
| **CA1** · Creación controlada; misma instancia y estado compartido | `ca1_laCreacionEstaControlada`, `ca1_seCreaEnLaPrimeraSolicitud`, `ca1_solicitudesRepetidasObtienenLaMismaInstancia` (1000 solicitudes), `ca1_elEstadoSeComparte` |
| **CA2** · Una sola instancia con acceso concurrente | `ca2_unaSolaInstanciaConSolicitudesSimultaneas` (32 hilos), `ca2_laUnicidadSeSostieneEnRepeticiones` (50 × 32 hilos), `ca2_elEstadoCompartidoEsConsistenteConHilos`, `ca2_elLimiteNoSeRebasaConHilos` |
| **CA3** · Identidad demostrable; README con ciclo de vida e implicaciones | `ca3_laIdentidadEsDemostrable`, `ca3_elCicloDeVidaNoCambiaLaIdentidad`, `ca3_elReadmeDocumentaCicloDeVidaEImplicaciones` |

Además: [`CasosDeUsoTest`](src/test/java/com/thebear/cafeteria/casosdeuso/CasosDeUsoTest.java) (2 pruebas que
verifican la salida de la demostración). El flujo completo se comprueba con `./flujo-agentico/orquestador.sh`
([reporte](flujo-agentico/reportes/reporte-ejecucion.md)).

## 11. UML, infografía y flujo agéntico

- **UML** ([`docs/uml/`](docs/uml/)): **únicamente SVG**, como pide la actividad.

  | Diagrama de clases (roles del patrón) | Diagrama de secuencia (CU-01) |
  |---|---|
  | ![Clases](docs/uml/diagrama-clases.svg) | ![Secuencia](docs/uml/diagrama-secuencia.svg) |

  Las fuentes editables (`.puml`) están en [`uml-fuentes/`](uml-fuentes/), fuera de `docs/uml/`; ahí se explica
  cómo modificarlas y volver a exportar a SVG.
- **Infografía** ([`docs/infografia_patron.png`](docs/infografia_patron.png)): definición, funcionamiento,
  ciclo de vida, cuándo usarlo, ventajas y limitaciones, con fotografías reales.
- **Flujo agéntico** ([`docs/flujo_agentico.md`](docs/flujo_agentico.md)): objetivo, entradas, pasos, agentes y
  herramientas, archivos generados y validación humana.
- **Guía del patrón**: [`docs/patrones/01-singleton.md`](docs/patrones/01-singleton.md).

---

<sub>Proyecto académico. "The Bear" es el nombre de la cafetería del proyecto personal; las fotografías
son reales, de licencia libre y se acreditan en `docs/infografia/fotos/CREDITOS.md`.</sub>
