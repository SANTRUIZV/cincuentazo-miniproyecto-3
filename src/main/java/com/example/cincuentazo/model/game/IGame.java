package com.example.cincuentazo.model.game;

import com.example.cincuentazo.model.card.Card;
import com.example.cincuentazo.model.exceptions.InvalidCardPlayException;
import java.util.List;

/**
 * Contrato de acceso al motor del juego para el controlador. El humano ocupa el índice cero.
 */
public interface IGame {

    /** Límite máximo permitido para la suma de la mesa. */
    int TARGET = 50;

    /**
     * Inicia una partida, reparte cuatro cartas por jugador y coloca la carta inicial.
     *
     * @param machines número de máquinas, entre 1 y 3
     * @throws IllegalArgumentException si el número de máquinas está fuera del rango
     */
    void start(int machines);

    /**
     * Consulta las cartas del humano.
     *
     * @return copia de la mano humana
     */
    List<Card> getHumanHand();

    /**
     * Consulta el tamaño de la mano de una máquina.
     *
     * @param machineIndex índice de la máquina, desde 1
     * @return número de cartas de la máquina
     */
    int getMachineHandSize(int machineIndex);

    /**
     * Consulta la carta visible de la mesa.
     *
     * @return carta superior de la mesa
     */
    Card getTopCard();

    /**
     * Consulta la suma acumulada.
     *
     * @return suma de la mesa
     */
    int getTableSum();

    /**
     * Consulta las cartas disponibles en el mazo.
     *
     * @return cantidad de cartas restantes
     */
    int getDeckSize();

    /**
     * Consulta el índice del turno actual.
     *
     * @return índice del jugador en turno; cero representa al humano
     */
    int getCurrentPlayerIndex();

    /**
     * Consulta si un jugador está eliminado.
     *
     * @param playerIndex índice del jugador
     * @return true si el jugador está eliminado
     */
    boolean isEliminated(int playerIndex);

    /**
     * Juega una carta del humano y deja pendiente el robo.
     *
     * @param handIndex índice de la carta en la mano
     * @throws InvalidCardPlayException si el índice o la jugada son inválidos
     * @throws IllegalStateException si no corresponde jugar una carta
     */
    void playHumanCard(int handIndex)
            throws InvalidCardPlayException;

    /**
     * Roba una carta después de jugar y avanza el turno.
     *
     * @throws IllegalStateException si no corresponde robar o no hay cartas disponibles
     */
    void humanDrawCard();

    /**
     * Registra un observador del juego.
     *
     * @param observer observador que recibirá notificaciones
     */
    void addObserver(IGameObserver observer);
}
