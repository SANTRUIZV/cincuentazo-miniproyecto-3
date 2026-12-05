package com.example.cincuentazo.model.threads;

import java.util.function.Consumer;


/**
 * Hilo demonio que comunica el tiempo transcurrido de la partida.
 */
public class GameClockThread extends Thread {

    private volatile boolean running = true;
    private final Consumer<String> timeAction;

    /**
     * Crea un cronómetro demonio.
     *
     * @param timeAction acción que recibe el tiempo formateado
     */
    public GameClockThread(Consumer<String> timeAction) {
        this.timeAction = timeAction;
        setDaemon(true);
    }

    /**
     * Actualiza el tiempo aproximadamente cada segundo hasta recibir una solicitud de detención.
     */
    @Override
    public void run() {

        long startTime = System.nanoTime();

        try {

            while (running && !isInterrupted()) {

                long seconds =
                        (System.nanoTime() - startTime)
                                / 1_000_000_000L;

                long minutes = seconds / 60;
                long remainingSeconds = seconds % 60;

                String time = String.format(
                        "%02d:%02d",
                        minutes,
                        remainingSeconds
                );

                timeAction.accept(time);

                Thread.sleep(1000);
            }

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    /**
     * Solicita detener el cronómetro mediante la bandera y una interrupción.
     */
    public void stopRunning() {
        running = false;
        interrupt();
    }
}
