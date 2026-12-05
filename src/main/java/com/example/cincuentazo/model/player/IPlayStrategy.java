package com.example.cincuentazo.model.player;

import com.example.cincuentazo.model.card.Card;
import java.util.List;

/**
 * Contrato del patrón Strategy para seleccionar cartas de una mano.
 */
public interface IPlayStrategy {

    /**
     * Selecciona una carta de acuerdo con la estrategia.
     *
     * @param hand cartas disponibles
     * @param currentSum suma actual de la mesa
     * @return índice seleccionado o -1 si no hay una carta válida
     */
    int chooseCard(List<Card> hand, int currentSum);

}
