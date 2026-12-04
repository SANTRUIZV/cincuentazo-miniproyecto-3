package com.example.cincuentazo.model.player;

import com.example.cincuentazo.model.card.Card;
import java.util.List;

/**
 * Estrategia que selecciona la carta válida
 * que deja la suma de la mesa lo más baja posible.
 */
public class SafestCardStrategy implements IPlayStrategy {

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
