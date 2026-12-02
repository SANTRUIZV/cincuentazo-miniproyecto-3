package com.example.cincuentazo.model.game;

import com.example.cincuentazo.model.card.Card;

public interface IGameObserver {

    void onTableChanged(Card top, int sum);

    void onHandChanged(int playerIndex);

    void onTurnChanged(int playerIndex);

    void onPlayerEliminated(int playerIndex);

    void onGameOver(int winnerIndex);

    void onTimeChanged(String time);
}
