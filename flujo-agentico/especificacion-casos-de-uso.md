# Especificación del caso de uso — Cafetería The Bear · Singleton

> **Entregable del agente:** Analista de dominio · **Entrada del flujo agéntico**
> Este documento es lo primero que se escribe; todos los demás agentes trabajan a partir de él.

## 1. Contexto del negocio

**Cafetería The Bear** es una cafetería de especialidad con barra de café, cocina de sándwiches
y panadería propia. Atiende clientes que comen **en mesa** o piden **para llevar**.
El sistema modela la operación diaria para poner en práctica el patrón creacional **Singleton** (GoF).

### Actores

| Actor | Descripción |
|-------|-------------|
| Gerente | Abre la barra y enciende la máquina de espresso. |
| Barista | Extrae shots de espresso en la máquina de la barra. |

## 2. Caso de uso

### CU-01 · Abrir la barra y compartir la máquina de espresso — **Singleton**
- **Decisión explícita del dominio:** la barra tiene **una sola** máquina de espresso física (de dos grupos). Su **contador de shots** decide cuándo toca el mantenimiento (cada 200 shots), así que todos los baristas deben compartir esa misma máquina y ese mismo contador durante toda la ejecución.
- **Flujo principal:** 1) Al abrir, 8 baristas piden la máquina al mismo tiempo: se crea una sola. 2) El gerente, Ana y Luis obtienen la misma máquina (mismo número de serie e identidad). 3) El gerente la enciende y Ana y Luis la encuentran encendida; sus shots (#1, #2, #3) suman al mismo contador. 4) En la hora pico, 8 baristas extraen 5 shots cada uno al mismo tiempo.
- **Concurrencia:** el caso **sí** admite acceso concurrente (varios baristas y la tableta de pedidos). Se garantiza una sola instancia con *double-checked locking* sobre un campo `volatile`, y el contador de shots es atómico.
- **Flujos alternos:** máquina apagada → `IllegalStateException("La máquina de espresso está apagada")`; 200 shots sin mantenimiento → `IllegalStateException` hasta `darMantenimiento()`.
- **Resultado esperado:** 1 máquina construida, misma identidad para todos, contador de 43 shots sin números repetidos.
- **Criterios de aceptación:** (CA1) creación controlada: solicitudes repetidas obtienen la misma instancia y estado compartido; (CA2) una sola instancia también con acceso concurrente; (CA3) identidad y estado compartido demostrados en ejecución, y el README documenta el ciclo de vida y sus implicaciones para el acoplamiento y el mantenimiento.

## 3. Requisitos no funcionales

1. Java 17 o superior, sin dependencias de producción (solo JUnit 4 para pruebas).
2. Todos los identificadores, textos y comentarios **en español**.
3. Cada clase, método y atributo con comentario Javadoc (verificado con `-Xdoclint:all`).
4. Compilación sin advertencias (`-Xlint:all -Werror`).
5. UML entregado **únicamente en SVG** dentro de `docs/uml/`.
