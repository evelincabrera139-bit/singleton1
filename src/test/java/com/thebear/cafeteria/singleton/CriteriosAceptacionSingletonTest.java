package com.thebear.cafeteria.singleton;

import org.junit.Before;
import org.junit.Test;

import java.io.IOException;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Set;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

/**
 * Pruebas de los <b>criterios de aceptación</b> del patrón Singleton.
 *
 * <ul>
 *   <li><b>CA1</b>: la creación está controlada; las solicitudes repetidas obtienen la misma
 *       instancia y el mismo estado.</li>
 *   <li><b>CA2</b>: el caso admite concurrencia; se garantiza una sola instancia también con
 *       solicitudes simultáneas.</li>
 *   <li><b>CA3</b>: identidad y estado compartido demostrados en ejecución; el README documenta el
 *       ciclo de vida y sus implicaciones.</li>
 * </ul>
 *
 * <p>Implicación de mantenimiento: como la instancia es global y vive todo el programa, las
 * pruebas deben <b>reiniciarla por reflexión</b> ({@link #reiniciarSingleton()}); el código de
 * producción, a propósito, no ofrece una forma de hacerlo.</p>
 */
public class CriteriosAceptacionSingletonTest {

    /** Hilos que compiten en las pruebas concurrentes. */
    private static final int HILOS = 32;

    /**
     * Crea una instancia de la clase de pruebas.
     */
    public CriteriosAceptacionSingletonTest() {
        // El estado se prepara en reiniciarSingleton().
    }

    /**
     * Devuelve el Singleton a su estado "nunca creado" para aislar cada prueba.
     *
     * @throws ReflectiveOperationException si cambian los campos internos
     */
    @Before
    public void reiniciarSingleton() throws ReflectiveOperationException {
        Field instancia = MaquinaEspresso.class.getDeclaredField("instancia");
        instancia.setAccessible(true);
        instancia.set(null, null);
        Field construcciones = MaquinaEspresso.class.getDeclaredField("CONSTRUCCIONES");
        construcciones.setAccessible(true);
        ((AtomicInteger) construcciones.get(null)).set(0);
    }

    // ---------------------------------------------------------------- CA1

    /** CA1: el constructor es privado y la clase final; solo existe el punto de acceso. */
    @Test
    public void ca1_laCreacionEstaControlada() {
        Constructor<?>[] constructores = MaquinaEspresso.class.getDeclaredConstructors();
        assertEquals(1, constructores.length);
        assertTrue("El constructor debe ser privado", Modifier.isPrivate(constructores[0].getModifiers()));
        assertTrue("La clase debe ser final", Modifier.isFinal(MaquinaEspresso.class.getModifiers()));
    }

    /** CA1: la instancia no existe hasta la primera solicitud (creación perezosa). */
    @Test
    public void ca1_seCreaEnLaPrimeraSolicitud() {
        assertEquals(0, MaquinaEspresso.obtenerConstrucciones());
        MaquinaEspresso.obtenerInstancia();
        assertEquals(1, MaquinaEspresso.obtenerConstrucciones());
    }

    /** CA1: muchas solicitudes repetidas devuelven la misma instancia y se construye una sola vez. */
    @Test
    public void ca1_solicitudesRepetidasObtienenLaMismaInstancia() {
        MaquinaEspresso primera = MaquinaEspresso.obtenerInstancia();
        for (int i = 0; i < 1000; i++) {
            assertSame(primera, MaquinaEspresso.obtenerInstancia());
        }
        assertEquals(1, MaquinaEspresso.obtenerConstrucciones());
        assertEquals("TB-ESP-001", primera.obtenerNumeroSerie());
    }

    /** CA1: el estado (encendido y contador) se comparte entre todos los que la usan. */
    @Test
    public void ca1_elEstadoSeComparte() {
        MaquinaEspresso.obtenerInstancia().encender();
        Barista ana = new Barista("Ana");
        Barista luis = new Barista("Luis");
        assertTrue(luis.maquinaQueUsa().estaEncendida());
        ana.prepararEspresso("Chiapas");
        luis.prepararEspresso("Veracruz");
        assertEquals(2, MaquinaEspresso.obtenerInstancia().obtenerShotsPreparados());
        assertSame(ana.maquinaQueUsa(), luis.maquinaQueUsa());
        MaquinaEspresso.obtenerInstancia().apagar();
        assertThrows(IllegalStateException.class, () -> ana.prepararEspresso("Oaxaca"));
    }

    // ---------------------------------------------------------------- CA2

    /**
     * CA2: 32 hilos piden la máquina al mismo tiempo, antes de que exista; se construye una
     * sola y todos reciben la misma.
     *
     * @throws Exception si un hilo falla o no termina a tiempo
     */
    @Test
    public void ca2_unaSolaInstanciaConSolicitudesSimultaneas() throws Exception {
        List<MaquinaEspresso> recibidas = enParalelo(MaquinaEspresso::obtenerInstancia);
        Set<MaquinaEspresso> distintas = Collections.newSetFromMap(new IdentityHashMap<>());
        distintas.addAll(recibidas);
        assertEquals(HILOS, recibidas.size());
        assertEquals(1, distintas.size());
        assertEquals(1, MaquinaEspresso.obtenerConstrucciones());
    }

    /**
     * CA2: la creación concurrente se repite 50 veces desde cero y siempre hay una sola instancia.
     *
     * @throws Exception si un hilo falla o no termina a tiempo
     */
    @Test
    public void ca2_laUnicidadSeSostieneEnRepeticiones() throws Exception {
        for (int vuelta = 0; vuelta < 50; vuelta++) {
            reiniciarSingleton();
            Set<MaquinaEspresso> distintas = Collections.newSetFromMap(new IdentityHashMap<>());
            distintas.addAll(enParalelo(MaquinaEspresso::obtenerInstancia));
            assertEquals("Vuelta " + vuelta, 1, distintas.size());
            assertEquals("Vuelta " + vuelta, 1, MaquinaEspresso.obtenerConstrucciones());
        }
    }

    /**
     * CA2: el estado compartido también es consistente con acceso concurrente: 32 baristas
     * extraen 5 shots cada uno sin perder ni repetir números de shot.
     *
     * @throws Exception si un hilo falla o no termina a tiempo
     */
    @Test
    public void ca2_elEstadoCompartidoEsConsistenteConHilos() throws Exception {
        MaquinaEspresso.obtenerInstancia().encender();
        List<List<String>> porBarista = enParalelo(() -> {
            List<String> shots = new ArrayList<>();
            Barista barista = new Barista(Thread.currentThread().getName());
            for (int i = 0; i < 5; i++) {
                shots.add(barista.prepararEspresso("Chiapas"));
            }
            return shots;
        });
        Set<String> numeros = new HashSet<>();
        porBarista.forEach(shots -> shots.forEach(shot -> numeros.add(shot.substring(0, shot.indexOf(" de grano")))));
        assertEquals(HILOS * 5, MaquinaEspresso.obtenerInstancia().obtenerShotsPreparados());
        assertEquals("Ningún número de shot repetido", HILOS * 5, numeros.size());
    }

    /**
     * CA2: el límite de mantenimiento se respeta aunque muchos baristas extraigan a la vez.
     *
     * @throws Exception si un hilo falla o no termina a tiempo
     */
    @Test
    public void ca2_elLimiteNoSeRebasaConHilos() throws Exception {
        MaquinaEspresso maquina = MaquinaEspresso.obtenerInstancia();
        maquina.encender();
        AtomicInteger rechazados = new AtomicInteger();
        enParalelo(() -> {
            for (int i = 0; i < 10; i++) {
                try {
                    maquina.extraerShot("Chiapas", "Hora pico");
                } catch (IllegalStateException error) {
                    rechazados.incrementAndGet();
                }
            }
            return null;
        });
        assertEquals(MaquinaEspresso.LIMITE_SHOTS_MANTENIMIENTO, maquina.obtenerShotsPreparados());
        assertEquals(HILOS * 10 - MaquinaEspresso.LIMITE_SHOTS_MANTENIMIENTO, rechazados.get());
        assertTrue(maquina.necesitaMantenimiento());
        maquina.darMantenimiento();
        assertFalse(maquina.necesitaMantenimiento());
    }

    /**
     * Ejecuta la tarea en {@link #HILOS} hilos que arrancan a la vez.
     *
     * @param tarea tarea de cada hilo
     * @param <T>   tipo del resultado
     * @return resultados de todos los hilos
     * @throws Exception si un hilo falla o no termina a tiempo
     */
    private static <T> List<T> enParalelo(Callable<T> tarea) throws Exception {
        ExecutorService hilos = Executors.newFixedThreadPool(HILOS);
        CountDownLatch salida = new CountDownLatch(1);
        List<Future<T>> futuros = new ArrayList<>();
        for (int i = 0; i < HILOS; i++) {
            futuros.add(hilos.submit(() -> {
                salida.await();
                return tarea.call();
            }));
        }
        salida.countDown();
        List<T> resultados = new ArrayList<>();
        for (Future<T> futuro : futuros) {
            resultados.add(futuro.get(10, TimeUnit.SECONDS));
        }
        hilos.shutdown();
        assertTrue(hilos.awaitTermination(10, TimeUnit.SECONDS));
        return resultados;
    }

    // ---------------------------------------------------------------- CA3

    /** CA3: la identidad se puede demostrar: mismo número de serie e identidad en memoria. */
    @Test
    public void ca3_laIdentidadEsDemostrable() {
        MaquinaEspresso deGerente = MaquinaEspresso.obtenerInstancia();
        MaquinaEspresso deAna = new Barista("Ana").maquinaQueUsa();
        assertEquals(System.identityHashCode(deGerente), System.identityHashCode(deAna));
        assertEquals(deGerente.obtenerNumeroSerie(), deAna.obtenerNumeroSerie());
    }

    /** CA3: encender, apagar y dar mantenimiento cambian el estado, nunca la identidad. */
    @Test
    public void ca3_elCicloDeVidaNoCambiaLaIdentidad() {
        MaquinaEspresso maquina = MaquinaEspresso.obtenerInstancia();
        maquina.encender();
        maquina.extraerShot("Oaxaca", "Ana");
        maquina.darMantenimiento();
        maquina.apagar();
        assertSame(maquina, MaquinaEspresso.obtenerInstancia());
        assertEquals(1, MaquinaEspresso.obtenerConstrucciones());
        assertEquals(0, maquina.obtenerShotsPreparados());
    }

    /**
     * CA3: el README documenta el ciclo de vida y sus implicaciones.
     *
     * @throws IOException si no se puede leer el README
     */
    @Test
    public void ca3_elReadmeDocumentaCicloDeVidaEImplicaciones() throws IOException {
        String readme = Files.readString(Path.of("README.md"), StandardCharsets.UTF_8);
        assertTrue(readme.contains("## 3. Concurrencia: una sola instancia con varios hilos"));
        assertTrue(readme.contains("## 4. Demostración en ejecución: identidad y estado compartido"));
        assertTrue(readme.contains("## 5. Ciclo de vida"));
        assertTrue(readme.contains("## 6. Implicaciones para el acoplamiento y el mantenimiento"));
    }
}
