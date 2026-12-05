package com.example.cincuentazo.model.game;

import com.example.cincuentazo.model.card.Card;
import com.example.cincuentazo.model.card.CardFactory;
import com.example.cincuentazo.model.deck.Deck;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class GameTest {

    private Game createGame() {
        return new Game(
                new Deck(CardFactory.createFullDeck()));
    }

    @Test
    void startWithOneMachine() {
        Game game = createGame();
        game.start(1);

        assertEquals(4, game.getHumanHand().size());
        assertEquals(4, game.getMachineHandSize(1));
        assertEquals(43, game.getDeckSize());
    }

    @Test
    void startWithTwoMachines() {
        Game game = createGame();
        game.start(2);

        assertEquals(4, game.getHumanHand().size());
        assertEquals(4, game.getMachineHandSize(1));
        assertEquals(4, game.getMachineHandSize(2));
        assertEquals(39, game.getDeckSize());
    }

    @Test
    void startWithThreeMachines() {
        Game game = createGame();
        game.start(3);

        assertEquals(4, game.getHumanHand().size());
        assertEquals(4, game.getMachineHandSize(1));
        assertEquals(4, game.getMachineHandSize(2));
        assertEquals(4, game.getMachineHandSize(3));
        assertEquals(35, game.getDeckSize());
    }

    @Test
    void startWithZeroMachines() {
        Game game = createGame();

        assertThrows(IllegalArgumentException.class,
                () -> game.start(0));
    }

    @Test
    void startWithFourMachines() {
        Game game = createGame();

        assertThrows(IllegalArgumentException.class,
                () -> game.start(4));
    }

    private Card takeCard(List<Card> cards, int value) {

        for (int i = 0; i < cards.size(); i++) {

            if (cards.get(i).getRank().getValue() == value) {
                return cards.remove(i);
            }
        }

        throw new IllegalStateException(
                "No se encontró la carta solicitada");
    }

    private Game createEliminationGame() {

        List<Card> available = CardFactory.createFullDeck();
        List<Card> ordered = new ArrayList<>();

        // Mano del humano
        ordered.add(takeCard(available, 10));
        ordered.add(takeCard(available, 10));
        ordered.add(takeCard(available, 2));
        ordered.add(takeCard(available, 3));

        // Mano de la máquina: cuatro ases
        for (int i = 0; i < 4; i++) {
            ordered.add(takeCard(available, 1));
        }

        // Carta inicial de la mesa
        ordered.add(takeCard(available, 10));

        // Cartas que se robarán durante los turnos
        ordered.add(takeCard(available, 2));
        ordered.add(takeCard(available, 10));
        ordered.add(takeCard(available, 3));
        ordered.add(takeCard(available, 4));

        ordered.addAll(available);

        return new Game(new Deck(ordered));
    }

    private Game playUntilElimination() throws Exception {

        Game game = createEliminationGame();
        game.start(1);

        game.playHumanCard(0);
        game.humanDrawCard();

        game.playMachineCard();
        game.machineDrawCard();

        game.playHumanCard(0);
        game.humanDrawCard();

        game.playMachineCard();
        game.machineDrawCard();

        return game;
    }

    @Test
    void eliminatePlayerWithoutPlayableCards()
            throws Exception {

        Game game = playUntilElimination();

        assertEquals(50, game.getTableSum());
        assertTrue(game.isEliminated(0));
        assertFalse(game.isEliminated(1));
        assertTrue(game.getHumanHand().isEmpty());
    }

    @Test
    void returnEliminatedCardsToDeck()
            throws Exception {

        Game game = playUntilElimination();

        assertEquals(43, game.getDeckSize());
    }

    @Test
    void detectWinner()
            throws Exception {

        Game game = playUntilElimination();

        assertTrue(game.isEliminated(0));
        assertFalse(game.isEliminated(1));
        assertEquals(4, game.getMachineHandSize(1));

        assertThrows(IllegalStateException.class,
                () -> game.playHumanCard(0));
    }
}
