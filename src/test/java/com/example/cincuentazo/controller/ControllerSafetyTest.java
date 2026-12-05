package com.example.cincuentazo.controller;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Pruebas de seguridad del {@link GameController}.
 * <p>
 * Verifican que el controlador rechaza cantidades de máquinas inválidas antes
 * de tocar la interfaz y que se puede detener sin haber iniciado una partida.
 *
 * @author Juan Manuel Cadena
 * @version 1.0
 */
class ControllerSafetyTest {

    /**
     * Comprueba que iniciar con cero máquinas lanza una excepción.
     */
    @Test
    void startGameRejectsZeroMachines() {
        GameController controller = new GameController();

        assertThrows(IllegalArgumentException.class,
                () -> controller.startGame(null, 0));
    }

    /**
     * Comprueba que iniciar con cuatro máquinas lanza una excepción.
     */
    @Test
    void startGameRejectsFourMachines() {
        GameController controller = new GameController();

        assertThrows(IllegalArgumentException.class,
                () -> controller.startGame(null, 4));
    }

    /**
     * Comprueba que detener el controlador sin partida no lanza excepciones.
     */
    @Test
    void shutdownWithoutAGameDoesNotThrow() {
        GameController controller = new GameController();

        assertDoesNotThrow(controller::shutdown);
        assertDoesNotThrow(controller::shutdown);
    }

    /**
     * Comprueba que la bandera de salida empieza en {@code false}.
     */
    @Test
    void exitRequestedStartsFalse() {
        GameController controller = new GameController();

        assertFalse(controller.isExitRequested());
    }
}
