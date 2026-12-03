package com.example.cincuentazo.model.player;

import com.example.cincuentazo.model.card.Card;
import java.util.ArrayList;
import java.util.List;

public abstract class Player {

    private final ArrayList<Card> hand;
    private boolean eliminated;

    public Player() {
        this.hand = new ArrayList<>();
        this.eliminated = false;
    }

    public List<Card> getHand() {
        return new ArrayList<>(hand);
    }

    public void addCard(Card card) {
        hand.add(card);
    }

    public Card removeCard(int index) {
        return hand.remove(index);
    }

    public int getHandSize() {
        return hand.size();
    }

    public boolean hasPlayableCard(int currentSum) {
        for (Card card : hand) {
            if (card.canBePlayedOn(currentSum)) {
                return true;
            }
        }
        return false;
    }

    public boolean isEliminated() {
        return eliminated;
    }

    public void setEliminated(boolean eliminated) {
        this.eliminated = eliminated;
    }

    public void clearHand() {
        hand.clear();
    }
}
