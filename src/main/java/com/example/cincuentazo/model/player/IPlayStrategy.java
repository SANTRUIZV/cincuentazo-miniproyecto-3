package com.example.cincuentazo.model.player;

import com.example.cincuentazo.model.card.Card;
import java.util.List;

public interface IPlayStrategy {

    int chooseCard(List<Card> hand, int currentSum);

}
