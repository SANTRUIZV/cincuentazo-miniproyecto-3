package com.example.cincuentazo.model.player;

/**
 * Jugador automático que delega la selección de cartas a una estrategia.
 */
public class MachinePlayer extends Player {

    private final IPlayStrategy strategy;

    /**
     * Inicializa un jugador automático.
     *
     * @param strategy estrategia de selección de cartas
     */
    public MachinePlayer(IPlayStrategy strategy) {
        super();
        this.strategy = strategy;
    }

    /**
     * Selecciona una carta mediante la estrategia.
     *
     * @param currentSum suma actual de la mesa
     * @return índice elegido, o -1 si la estrategia no encuentra una carta válida
     */
    public int chooseCard(int currentSum) {
        return strategy.chooseCard(getHand(), currentSum);
    }
}
