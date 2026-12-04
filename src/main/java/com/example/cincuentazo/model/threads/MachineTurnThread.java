package com.example.cincuentazo.model.threads;

import java.util.concurrent.ThreadLocalRandom;

public class MachineTurnThread extends Thread {

    private final Runnable playAction;
    private final Runnable drawAction;

    public MachineTurnThread(Runnable playAction,
                             Runnable drawAction) {

        this.playAction = playAction;
        this.drawAction = drawAction;

        setDaemon(true);
    }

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

    private int randomDelay() {
        return ThreadLocalRandom.current()
                .nextInt(2000, 4001);
    }
}
