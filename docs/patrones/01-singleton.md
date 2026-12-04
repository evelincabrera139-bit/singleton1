# Singleton (Instancia única)

> Patrón creacional · Caso de uso: **CU-01 Abrir la barra y compartir la máquina de espresso** · Paquete: `com.thebear.cafeteria.singleton`

![Máquina de espresso: un recurso único que comparten todos los baristas.](../infografia/fotos/singleton-maquina.jpg)
*Máquina de espresso: un recurso único que comparten todos los baristas. Foto: Mike Jones (Pexels License), ver [créditos](../infografia/fotos/CREDITOS.md).*

📊 **Infografía (imagen):** [`../infografia_patron.png`](../infografia_patron.png)

## 1. Definición conceptual

Garantiza que una clase tenga **una sola instancia** y proporciona un **punto de acceso global** a ella.

## 2. Problema en la Cafetería The Bear

La cafetería tiene **una** máquina de espresso profesional. Su contador de shots decide cuándo darle mantenimiento (cada 200 shots). Si cada barista hiciera `new MaquinaEspresso()`, cada objeto llevaría su propio contador y el mantenimiento nunca se dispararía a tiempo.

## 3. Solución aplicada

`MaquinaEspresso` tiene constructor **privado**, guarda su única instancia en un campo `static volatile` y la entrega con `obtenerInstancia()`, usando *double-checked locking* para ser segura con varios hilos. `Barista` nunca crea la máquina: la pide.

## 4. Participantes

| Rol en el patrón | Clase(s) | Responsabilidad |
|---|---|---|
| Singleton | `MaquinaEspresso` | Única instancia; controla su creación. |
| Cliente | `Barista`, `CasoUsoAbrirBarra` | Obtiene la instancia con `obtenerInstancia()`. |

## 5. Diagrama de clases UML

![Diagrama UML de Singleton](../uml/diagrama-clases.svg)

Fuente PlantUML: [`uml-fuentes/diagrama-clases.puml`](../../uml-fuentes/diagrama-clases.puml)

## 6. Fragmento clave del código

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

## 7. Ventajas

- Asegura una sola instancia y un estado compartido coherente (contador de shots).
- Acceso global sin pasar la máquina como parámetro por todo el sistema.
- Inicialización perezosa: la máquina se crea solo cuando alguien la usa.

## 8. Desventajas

- Es estado global: puede ocultar dependencias y dificultar las pruebas (por eso las pruebas reinician la instancia por reflexión).
- Viola el principio de responsabilidad única (controla su ciclo de vida y su lógica).
- Requiere cuidado con la concurrencia.

## 9. ¿Cuándo usarlo?

Cuando debe existir exactamente un objeto que coordina un recurso compartido: configuración, caja registradora, pool de conexiones, un equipo físico único.

## 10. Cómo comprobarlo

```bash
./scripts/compilar.sh && ./scripts/ejecutar.sh
```

Pruebas: [`src/test/java/com/thebear/cafeteria/singleton/CriteriosAceptacionSingletonTest.java`](../../src/test/java/com/thebear/cafeteria/singleton/CriteriosAceptacionSingletonTest.java)

## 11. Infografía

![Infografía de 01-singleton](../infografia_patron.png)

---
[← Volver al README](../../README.md)
