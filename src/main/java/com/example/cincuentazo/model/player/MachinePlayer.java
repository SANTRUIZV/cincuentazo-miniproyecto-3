package com.example.cincuentazo.model.player;

public class MachinePlayer extends Player {

    private final IPlayStrategy strategy;

    public MachinePlayer(IPlayStrategy strategy) {
        super();
        this.strategy = strategy;
    }

    public int chooseCard(int currentSum) {
        return strategy.chooseCard(getHand(), currentSum);
    }
}
