package com.thebear.cafeteria.singleton;

/**
 * Barista de la Cafetería The Bear.
 *
 * <p>Es el <b>cliente</b> del patrón Singleton: no crea su propia máquina,
 * sino que pide la única existente mediante
 * {@link MaquinaEspresso#obtenerInstancia()}. Así, todos los baristas
 * comparten el mismo contador de shots.</p>
 */
public class Barista {

    /** Nombre del barista (aparece en la bitácora de cada shot). */
    private final String nombre;

    /**
     * Crea un barista.
     *
     * @param nombre nombre del barista; no puede estar vacío
     * @throws IllegalArgumentException si el nombre es nulo o vacío
     */
    public Barista(String nombre) {
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El barista debe tener nombre");
        }
        this.nombre = nombre;
    }

    /**
     * Prepara un espresso usando la máquina compartida de la barra.
     *
     * @param tipoGrano origen del café a utilizar
     * @return descripción del shot preparado
     */
    public String prepararEspresso(String tipoGrano) {
        // No hay "new": se usa siempre la misma máquina.
        MaquinaEspresso maquina = MaquinaEspresso.obtenerInstancia();
        return maquina.extraerShot(tipoGrano, nombre);
    }

    /**
     * Máquina que usa este barista. Siempre es la única de la barra; sirve para
     * demostrar la identidad compartida.
     *
     * @return la instancia única de {@link MaquinaEspresso}
     */
    public MaquinaEspresso maquinaQueUsa() {
        return MaquinaEspresso.obtenerInstancia();
    }

    /**
     * Devuelve el nombre del barista.
     *
     * @return nombre del barista
     */
    public String obtenerNombre() {
        return nombre;
    }
}
