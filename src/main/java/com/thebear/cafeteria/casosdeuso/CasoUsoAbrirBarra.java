package com.thebear.cafeteria.casosdeuso;

import com.thebear.cafeteria.singleton.Barista;
import com.thebear.cafeteria.singleton.MaquinaEspresso;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.CountDownLatch;
import java.util.function.Consumer;

/**
 * <b>CU-01 · Abrir la barra y compartir la máquina de espresso</b> (Singleton).
 *
 * <p>Demuestra <b>en ejecución</b>:</p>
 * <ol>
 *   <li>La creación perezosa y segura: 8 baristas piden la máquina al mismo tiempo antes de
 *       que exista, y se construye una sola.</li>
 *   <li>La identidad: el gerente, Ana y Luis obtienen el mismo objeto (mismo número de serie y
 *       misma identidad en memoria).</li>
 *   <li>El estado compartido: el gerente enciende la máquina y Ana y Luis la encuentran encendida;
 *       todos suman al mismo contador de shots.</li>
 *   <li>El acceso concurrente: 8 baristas extraen 5 shots cada uno a la vez sin perder ni repetir
 *       números de shot.</li>
 * </ol>
 */
public class CasoUsoAbrirBarra implements CasoDeUso {

    /** Baristas que trabajan a la vez en la hora pico. */
    public static final int BARISTAS_SIMULTANEOS = 8;

    /** Shots que extrae cada barista en la hora pico. */
    public static final int SHOTS_POR_BARISTA = 5;

    /**
     * Crea el caso de uso.
     */
    public CasoUsoAbrirBarra() {
        // Sin estado inicial que configurar.
    }

    /** {@inheritDoc} */
    @Override
    public String obtenerNombre() {
        return "CU-01 Abrir la barra y compartir la máquina de espresso";
    }

    /** {@inheritDoc} */
    @Override
    public String obtenerPatron() {
        return "Singleton";
    }

    /** {@inheritDoc} */
    @Override
    public List<String> ejecutar() {
        List<String> bitacora = new ArrayList<>();

        // 1. Apertura: 8 baristas piden la máquina a la vez (creación concurrente).
        Set<MaquinaEspresso> recibidas = Collections.newSetFromMap(new IdentityHashMap<>());
        Set<MaquinaEspresso> recibidasSincronizado = Collections.synchronizedSet(recibidas);
        enParalelo(i -> recibidasSincronizado.add(MaquinaEspresso.obtenerInstancia()));
        bitacora.add("Apertura: " + BARISTAS_SIMULTANEOS + " baristas piden la máquina al mismo tiempo → "
                + "máquinas distintas recibidas: " + recibidas.size() + " · máquinas construidas en el programa: "
                + MaquinaEspresso.obtenerConstrucciones());

        // 2. Identidad: el gerente, Ana y Luis obtienen el mismo objeto.
        MaquinaEspresso deGerente = MaquinaEspresso.obtenerInstancia();
        Barista ana = new Barista("Ana");
        Barista luis = new Barista("Luis");
        bitacora.add("Gerente → " + describir(deGerente));
        bitacora.add("Ana     → " + describir(ana.maquinaQueUsa()));
        bitacora.add("Luis    → " + describir(luis.maquinaQueUsa()));
        bitacora.add("¿Es la misma máquina para todos? "
                + (deGerente == ana.maquinaQueUsa() && ana.maquinaQueUsa() == luis.maquinaQueUsa() ? "Sí" : "No"));

        // 3. Estado compartido: el gerente enciende; Ana y Luis la encuentran encendida.
        deGerente.darMantenimiento();
        deGerente.encender();
        bitacora.add("El gerente enciende la máquina; ¿Luis la ve encendida? "
                + (luis.maquinaQueUsa().estaEncendida() ? "Sí" : "No"));
        bitacora.add(ana.prepararEspresso("Chiapas"));
        bitacora.add(luis.prepararEspresso("Veracruz"));
        bitacora.add(ana.prepararEspresso("Oaxaca"));
        bitacora.add("Contador visto por el gerente: " + deGerente.obtenerShotsPreparados() + " shots");

        // 4. Hora pico: 8 baristas extraen a la vez sobre el mismo contador.
        ConcurrentLinkedQueue<String> shots = new ConcurrentLinkedQueue<>();
        enParalelo(i -> {
            Barista barista = new Barista("Barista " + (i + 1));
            for (int s = 0; s < SHOTS_POR_BARISTA; s++) {
                shots.add(barista.prepararEspresso("Chiapas"));
            }
        });
        Set<String> numeros = new HashSet<>();
        shots.forEach(shot -> numeros.add(shot.substring(0, shot.indexOf(" de grano"))));
        bitacora.add("Hora pico: " + BARISTAS_SIMULTANEOS + " baristas × " + SHOTS_POR_BARISTA + " shots a la vez → "
                + "contador: " + deGerente.obtenerShotsPreparados() + " · números de shot repetidos: "
                + (shots.size() - numeros.size()));
        bitacora.add("¿Requiere mantenimiento? " + (deGerente.necesitaMantenimiento() ? "Sí" : "No")
                + " (límite: " + MaquinaEspresso.LIMITE_SHOTS_MANTENIMIENTO + " shots)");
        return bitacora;
    }

    /**
     * Describe la identidad de una máquina: número de serie e identidad en memoria.
     *
     * @param maquina máquina a describir
     * @return por ejemplo "TB-ESP-001 · identidad @1b6d3586"
     */
    private static String describir(MaquinaEspresso maquina) {
        return maquina.obtenerNumeroSerie() + " · identidad @" + Integer.toHexString(System.identityHashCode(maquina));
    }

    /**
     * Ejecuta una tarea en {@link #BARISTAS_SIMULTANEOS} hilos que arrancan al mismo tiempo.
     *
     * @param tarea tarea que recibe el número de barista (0, 1, 2…)
     */
    private static void enParalelo(Consumer<Integer> tarea) {
        CountDownLatch salida = new CountDownLatch(1);
        List<Thread> hilos = new ArrayList<>();
        for (int i = 0; i < BARISTAS_SIMULTANEOS; i++) {
            int numero = i;
            Thread hilo = new Thread(() -> {
                try {
                    salida.await();
                    tarea.accept(numero);
                } catch (InterruptedException error) {
                    Thread.currentThread().interrupt();
                }
            }, "barista-" + (i + 1));
            hilos.add(hilo);
            hilo.start();
        }
        salida.countDown();
        for (Thread hilo : hilos) {
            try {
                hilo.join();
            } catch (InterruptedException error) {
                Thread.currentThread().interrupt();
            }
        }
    }
}
