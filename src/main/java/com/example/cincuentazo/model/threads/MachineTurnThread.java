package com.example.cincuentazo.model.threads;

import java.util.concurrent.ThreadLocalRandom;

/**
 * Hilo demonio que ejecuta las acciones de jugar y robar con esperas aleatorias.
 */
public class MachineTurnThread extends Thread {

    private final Runnable playAction;
    private final Runnable drawAction;

    /**
     * Crea un hilo demonio para el turno automático.
     *
     * @param playAction acción de jugar una carta
     * @param drawAction acción de robar una carta
     */
    public MachineTurnThread(Runnable playAction,
                             Runnable drawAction) {

        this.playAction = playAction;
        this.drawAction = drawAction;

        setDaemon(true);
    }

    /**
     * Espera, ejecuta la acción de jugar, espera nuevamente y ejecuta la acción de robar; conserva el estado de interrupción.
     */
    @Override
    public void run() {

        try {

            Thread.sleep(randomDelay());

            if (isInterrupted()) {
                return;
            }

            playAction.run();

            Thread.sleep(randomDelay());

            if (isInterrupted()) {
                return;
            }

            drawAction.run();

        } catch (InterruptedException e) {

            Thread.currentThread().interrupt();
        }
    }

    /**
     * Genera una espera aleatoria.
     *
     * @return duración en milisegundos entre 2000 y 4000 inclusive
     */
    private int randomDelay() {
        return ThreadLocalRandom.current()
                .nextInt(2000, 4001);
    }
}
