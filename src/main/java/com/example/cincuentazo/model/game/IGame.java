package com.example.cincuentazo.model.game;

import com.example.cincuentazo.model.card.Card;
import com.example.cincuentazo.model.exceptions.InvalidCardPlayException;
import java.util.List;

public interface IGame {

    int TARGET = 50;

    void start(int machines);

    List<Card> getHumanHand();

    int getMachineHandSize(int machineIndex);

    Card getTopCard();

    int getTableSum();

    int getDeckSize();

    int getCurrentPlayerIndex();

    boolean isEliminated(int playerIndex);

    void playHumanCard(int handIndex)
            throws InvalidCardPlayException;

    void humanDrawCard();

    void addObserver(IGameObserver observer);
}
