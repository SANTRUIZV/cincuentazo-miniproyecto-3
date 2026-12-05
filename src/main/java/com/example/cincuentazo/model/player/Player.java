package com.example.cincuentazo.model.player;

import com.example.cincuentazo.model.card.Card;
import java.util.ArrayList;
import java.util.List;

/**
 * Clase base que administra la mano y el estado de eliminación de un jugador.
 */
public abstract class Player {

    private final ArrayList<Card> hand;
    private boolean eliminated;

    /**
     * Inicializa la mano vacía y el estado activo.
     */
    public Player() {
        this.hand = new ArrayList<>();
        this.eliminated = false;
    }

    /**
     * Obtiene una copia de la mano.
     *
     * @return copia de las cartas de la mano
     */
    public List<Card> getHand() {
        return new ArrayList<>(hand);
    }

    /**
     * Agrega una carta al final de la mano.
     *
     * @param card carta que se agrega
     */
    public void addCard(Card card) {
        hand.add(card);
    }

    /**
     * Retira una carta de la mano.
     *
     * @param index posición de la carta
     * @return carta retirada
     * @throws IndexOutOfBoundsException si el índice no existe
     */
    public Card removeCard(int index) {
        return hand.remove(index);
    }

    /**
     * Consulta el tamaño de la mano.
     *
     * @return número de cartas
     */
    public int getHandSize() {
        return hand.size();
    }

    /**
     * Comprueba si alguna carta puede jugarse con la suma actual.
     *
     * @param currentSum suma de la mesa
     * @return true si existe una carta jugable
     */
    public boolean hasPlayableCard(int currentSum) {
        for (Card card : hand) {
            if (card.canBePlayedOn(currentSum)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Consulta el estado de eliminación.
     *
     * @return true si está eliminado
     */
    public boolean isEliminated() {
        return eliminated;
    }

    /**
     * Actualiza el estado de eliminación.
     *
     * @param eliminated nuevo estado de eliminación
     */
    public void setEliminated(boolean eliminated) {
        this.eliminated = eliminated;
    }

    /**
     * Vacía la mano del jugador.
     */
    public void clearHand() {
        hand.clear();
    }
}
