package com.thebear.cafeteria.casosdeuso;

import com.thebear.cafeteria.AplicacionCafeteria;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Pruebas de integración del caso de uso CU-01 (Singleton): se ejecuta de principio a fin.
 */
public class CasosDeUsoTest {

    /**
     * Crea una instancia de {@code CasosDeUsoTest}.
     */
    public CasosDeUsoTest() {
        // Sin estado inicial que configurar.
    }

    /** El catálogo contiene el caso de uso del patrón y produce bitácora. */
    @Test
    public void elCasoDeUsoSeEjecuta() {
        List<CasoDeUso> casos = AplicacionCafeteria.catalogoCasosDeUso();
        assertEquals(1, casos.size());
        assertEquals("Singleton", casos.get(0).obtenerPatron());
        assertFalse(casos.get(0).ejecutar().isEmpty());
    }

    /** La demostración muestra identidad, estado compartido y acceso concurrente correctos. */
    @Test
    public void demuestraIdentidadYEstadoCompartido() {
        String bitacora = String.join("\n", new CasoUsoAbrirBarra().ejecutar());
        assertTrue(bitacora.contains("máquinas distintas recibidas: 1"));
        assertTrue(bitacora.contains("¿Es la misma máquina para todos? Sí"));
        assertTrue(bitacora.contains("¿Luis la ve encendida? Sí"));
        assertTrue(bitacora.contains("Shot #3 de grano Oaxaca extraído por Ana"));
        assertTrue(bitacora.contains("Contador visto por el gerente: 3 shots"));
        assertTrue(bitacora.contains("contador: 43 · números de shot repetidos: 0"));
    }
}
