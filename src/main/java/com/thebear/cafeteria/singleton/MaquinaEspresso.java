package com.thebear.cafeteria.singleton;

import java.util.Locale;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * <h2>Patrón Singleton — La máquina de espresso de la barra</h2>
 *
 * <p><b>Decisión del dominio:</b> The Bear tiene <b>una sola</b> máquina de espresso
 * (un equipo físico de dos grupos). Todos los baristas extraen en ella y comparten su
 * <b>contador de shots</b>, que decide cuándo toca el mantenimiento (cada
 * {@value #LIMITE_SHOTS_MANTENIMIENTO} shots). Si cada barista tuviera "su" máquina en el
 * software, los contadores se separarían y el mantenimiento llegaría tarde.</p>
 *
 * <ul>
 *   <li><b>Constructor privado</b> y clase {@code final}: nadie puede hacer
 *       {@code new MaquinaEspresso()} ni heredar de ella.</li>
 *   <li><b>Punto de acceso global</b>: {@link #obtenerInstancia()} devuelve siempre la misma
 *       instancia.</li>
 *   <li><b>Seguro entre hilos</b>: la barra admite concurrencia (varios baristas y la tableta de
 *       pedidos a la vez). La instancia se crea con <i>double-checked locking</i> sobre un campo
 *       {@code volatile}, y el contador de shots es atómico.</li>
 * </ul>
 *
 * <h2>Ciclo de vida</h2>
 * <ol>
 *   <li><b>Creación perezosa</b>: la instancia se crea en la primera llamada a
 *       {@link #obtenerInstancia()}, no al cargar la clase.</li>
 *   <li><b>Uso compartido</b>: vive hasta que termina el programa (la JVM); no hay método para
 *       destruirla ni reemplazarla.</li>
 *   <li><b>Estado</b>: encender/apagar y dar mantenimiento cambian su <i>estado</i>, pero nunca su
 *       <i>identidad</i>.</li>
 * </ol>
 */
public final class MaquinaEspresso {

    /** Número de shots tras el cual la máquina requiere mantenimiento. */
    public static final int LIMITE_SHOTS_MANTENIMIENTO = 200;

    /** Presión ideal de extracción, en bares. */
    public static final double PRESION_IDEAL_BAR = 9.0;

    /** Temperatura ideal del agua, en grados Celsius. */
    public static final int TEMPERATURA_IDEAL_CELSIUS = 93;

    /**
     * La única instancia. {@code volatile} garantiza que todos los hilos vean el objeto ya
     * construido por completo.
     */
    private static volatile MaquinaEspresso instancia;

    /** Cuántas veces se ejecutó el constructor (debe ser 1); sirve para demostrar el patrón. */
    private static final AtomicInteger CONSTRUCCIONES = new AtomicInteger();

    /** Shots extraídos desde el último mantenimiento (estado compartido). */
    private final AtomicInteger shotsPreparados = new AtomicInteger(0);

    /** Indica si la máquina está encendida. */
    private volatile boolean encendida;

    /** Número de serie de esta instancia. */
    private final String numeroSerie;

    /**
     * Constructor <b>privado</b>: la única forma de obtener la máquina es
     * {@link #obtenerInstancia()}.
     */
    private MaquinaEspresso() {
        int numero = CONSTRUCCIONES.incrementAndGet();
        this.numeroSerie = String.format("TB-ESP-%03d", numero);
        this.encendida = false;
    }

    /**
     * Devuelve la única máquina de espresso, creándola la primera vez
     * (<i>double-checked locking</i>).
     *
     * @return la instancia única
     */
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

    /**
     * Cuántas veces se ha construido una máquina en este programa.
     *
     * @return 1 si el patrón funciona (0 si nadie la ha pedido todavía)
     */
    public static int obtenerConstrucciones() {
        return CONSTRUCCIONES.get();
    }

    /** Enciende la máquina (cambia el estado, no la identidad). */
    public void encender() {
        this.encendida = true;
    }

    /** Apaga la máquina al cerrar la barra. */
    public void apagar() {
        this.encendida = false;
    }

    /**
     * Indica si la máquina está encendida.
     *
     * @return {@code true} si está encendida
     */
    public boolean estaEncendida() {
        return encendida;
    }

    /**
     * Extrae un shot. El número de shot se reserva de forma atómica, así que dos baristas
     * simultáneos nunca reciben el mismo número ni rebasan el límite de mantenimiento.
     *
     * @param tipoGrano     origen del grano
     * @param nombreBarista quién extrae
     * @return descripción del shot extraído
     * @throws IllegalStateException si la máquina está apagada o necesita mantenimiento
     */
    public String extraerShot(String tipoGrano, String nombreBarista) {
        if (!encendida) {
            throw new IllegalStateException("La máquina de espresso está apagada");
        }
        int numeroShot;
        do {
            int actual = shotsPreparados.get();
            if (actual >= LIMITE_SHOTS_MANTENIMIENTO) {
                throw new IllegalStateException(
                        "La máquina requiere mantenimiento antes de seguir extrayendo");
            }
            numeroShot = actual + 1;
        } while (!shotsPreparados.compareAndSet(numeroShot - 1, numeroShot));
        // Locale.ROOT: el punto decimal no depende de la configuración regional.
        return String.format(Locale.ROOT, "Shot #%d de grano %s extraído por %s a %.1f bar y %d °C",
                numeroShot, tipoGrano, nombreBarista,
                PRESION_IDEAL_BAR, TEMPERATURA_IDEAL_CELSIUS);
    }

    /**
     * Indica si se alcanzó el límite de shots.
     *
     * @return {@code true} si requiere mantenimiento
     */
    public boolean necesitaMantenimiento() {
        return shotsPreparados.get() >= LIMITE_SHOTS_MANTENIMIENTO;
    }

    /** Da mantenimiento: reinicia el contador de shots. */
    public void darMantenimiento() {
        shotsPreparados.set(0);
    }

    /**
     * Shots extraídos desde el último mantenimiento.
     *
     * @return número de shots
     */
    public int obtenerShotsPreparados() {
        return shotsPreparados.get();
    }

    /**
     * Número de serie de la máquina.
     *
     * @return por ejemplo "TB-ESP-001"
     */
    public String obtenerNumeroSerie() {
        return numeroSerie;
    }
}
