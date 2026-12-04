package com.example.cincuentazo.model.threads;

import java.util.function.Consumer;


public class GameClockThread extends Thread {

    private volatile boolean running = true;
    private final Consumer<String> timeAction;

    public GameClockThread(Consumer<String> timeAction) {
        this.timeAction = timeAction;
        setDaemon(true);
    }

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

    public void stopRunning() {
        running = false;
        interrupt();
    }
}
