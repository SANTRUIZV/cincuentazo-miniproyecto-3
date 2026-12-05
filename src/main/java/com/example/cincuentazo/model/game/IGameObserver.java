package com.example.cincuentazo.model.game;

import com.example.cincuentazo.model.card.Card;

/**
 * Contrato Observer para recibir cambios del estado de la partida.
 */
public interface IGameObserver {

    /**
     * Recibe un cambio de la mesa.
     *
     * @param top carta visible
     * @param sum suma acumulada
     */
    void onTableChanged(Card top, int sum);

    /**
     * Recibe un cambio en una mano.
     *
     * @param playerIndex índice del jugador
     */
    void onHandChanged(int playerIndex);

    /**
     * Recibe un cambio de turno.
     *
     * @param playerIndex índice del jugador en turno
     */
    void onTurnChanged(int playerIndex);

    /**
     * Recibe una eliminación.
     *
     * @param playerIndex índice del eliminado
     */
    void onPlayerEliminated(int playerIndex);

    /**
     * Recibe la finalización de la partida.
     *
     * @param winnerIndex índice del ganador
     */
    void onGameOver(int winnerIndex);

    /**
     * Recibe una actualización del cronómetro.
     *
     * @param time tiempo en formato minutos:segundos
     */
    void onTimeChanged(String time);
}
