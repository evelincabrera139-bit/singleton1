package com.thebear.cafeteria.casosdeuso;

import java.util.List;

/**
 * Contrato común de los casos de uso de la Cafetería The Bear.
 *
 * <p>Cada caso de uso demuestra un patrón creacional en una situación real
 * del negocio. En lugar de imprimir directamente, devuelve una
 * <b>bitácora</b> (lista de líneas) para que el resultado pueda mostrarse en
 * consola y, además, verificarse en las pruebas automáticas.</p>
 */
public interface CasoDeUso {

    /**
     * Nombre del caso de uso.
     *
     * @return por ejemplo "CU-01 Abrir la barra y compartir la máquina de espresso"
     */
    String obtenerNombre();

    /**
     * Patrón de diseño creacional que pone en práctica.
     *
     * @return nombre del patrón
     */
    String obtenerPatron();

    /**
     * Ejecuta el caso de uso.
     *
     * @return bitácora con lo ocurrido, línea por línea
     */
    List<String> ejecutar();
}
