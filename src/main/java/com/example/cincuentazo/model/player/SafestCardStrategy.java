package com.example.cincuentazo.model.player;

import com.example.cincuentazo.model.card.Card;
import java.util.List;

/**
 * Estrategia que selecciona la carta válida que deja la suma más baja. En empate conserva la primera opción.
 */
public class SafestCardStrategy implements IPlayStrategy {

    /**
     * Selecciona la primera carta válida que minimiza la suma.
     *
     * @param hand cartas disponibles
     * @param currentSum suma actual de la mesa
     * @return índice seleccionado o -1 si no hay una carta válida
     */
    @Override
    public int chooseCard(List<Card> hand, int currentSum) {

        int bestIndex = -1;
        int lowestSum = Integer.MAX_VALUE;

        for (int i = 0; i < hand.size(); i++) {

            Card card = hand.get(i);

            if (card.canBePlayedOn(currentSum)) {

                int newSum = currentSum + card.getValueFor(currentSum);

                if (newSum < lowestSum) {
                    lowestSum = newSum;
                    bestIndex = i;
                }
            }
        }

        return bestIndex;
    }
}
