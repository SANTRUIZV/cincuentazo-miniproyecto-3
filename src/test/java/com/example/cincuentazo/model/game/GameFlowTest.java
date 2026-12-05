package com.example.cincuentazo.model.game;

import com.example.cincuentazo.model.card.Card;
import com.example.cincuentazo.model.card.CardFactory;
import com.example.cincuentazo.model.card.Rank;
import com.example.cincuentazo.model.card.Suit;
import com.example.cincuentazo.model.deck.Deck;
import com.example.cincuentazo.model.exceptions.InvalidCardPlayException;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Pruebas de integración del flujo de una partida.
 * <p>
 * Usan el constructor de {@link Game} que recibe un mazo armado a mano y
 * desactiva los hilos. Cubren el orden de los turnos, las validaciones del
 * humano, las jugadas de la máquina, el rechazo de cartas que pasan de 50, el
 * reciclado del mazo y la detención de la partida.
 *
 * @author Juan Manuel Cadena
 * @version 1.0
 */
class GameFlowTest {

    /**
     * Crea una carta de prueba.
     *
     * @param rank valor de la carta
     * @param suit palo de la carta
     * @return carta nueva
     */
    private Card card(Rank rank, Suit suit) {
        return CardFactory.createCard(rank, suit);
    }

    /**
     * Crea un juego con las cartas indicadas en el orden del mazo.
     *
     * @param cards cartas del mazo, de arriba hacia abajo
     * @return juego de prueba sin hilos
     */
    private Game gameWith(Card... cards) {
        return new Game(new Deck(new ArrayList<>(List.of(cards))));
    }

    /**
     * Crea un juego con la baraja completa.
     *
     * @return juego de prueba sin hilos
     */
    private Game fullDeckGame() {
        return new Game(new Deck(CardFactory.createFullDeck()));
    }

    /**
     * Comprueba que el humano no puede tomar carta antes de jugar.
     */
    @Test
    void humanCannotDrawBeforePlaying() {
        Game game = fullDeckGame();
        game.start(1);

        assertThrows(IllegalStateException.class, game::humanDrawCard);
    }

    /**
     * Comprueba que el humano no puede jugar una posición inválida.
     */
    @Test
    void humanCannotPlayAnInvalidIndex() {
        Game game = fullDeckGame();
        game.start(1);

        assertThrows(InvalidCardPlayException.class,
                () -> game.playHumanCard(-1));
        assertThrows(InvalidCardPlayException.class,
                () -> game.playHumanCard(4));
    }

    /**
     * Comprueba que el humano no puede jugar dos cartas antes de tomar una.
     *
     * @throws Exception si una jugada válida falla de forma inesperada
     */
    @Test
    void humanCannotPlayTwiceBeforeDrawing() throws Exception {
        Game game = fullDeckGame();
        game.start(1);
        game.playHumanCard(0);

        assertThrows(IllegalStateException.class,
                () -> game.playHumanCard(0));
    }

    /**
     * Comprueba que tomar carta después de jugar pasa el turno a la máquina.
     *
     * @throws Exception si una jugada válida falla de forma inesperada
     */
    @Test
    void humanDrawAdvancesTurnToTheMachine() throws Exception {
        Game game = fullDeckGame();
        game.start(1);
        game.playHumanCard(0);

        assertEquals(0, game.getCurrentPlayerIndex());
        game.humanDrawCard();

        assertEquals(1, game.getCurrentPlayerIndex());
        assertEquals(4, game.getHumanHand().size());
        assertFalse(game.isEliminated(0));
    }

    /**
     * Comprueba que el humano no puede actuar durante el turno de la máquina.
     *
     * @throws Exception si una jugada válida falla de forma inesperada
     */
    @Test
    void humanCannotActDuringTheMachineTurn() throws Exception {
        Game game = fullDeckGame();
        game.start(1);
        game.playHumanCard(0);
        game.humanDrawCard();

        assertThrows(IllegalStateException.class,
                () -> game.playHumanCard(0));
        assertThrows(IllegalStateException.class, game::humanDrawCard);
    }

    /**
     * Comprueba que la máquina conserva el tamaño de su mano al jugar y robar,
     * y que devuelve el turno al humano.
     *
     * @throws Exception si una jugada válida falla de forma inesperada
     */
    @Test
    void machinePlayAndDrawKeepTheHandSizeAndReturnTheTurn() throws Exception {
        Game game = fullDeckGame();
        game.start(1);
        game.playHumanCard(0);
        game.humanDrawCard();
        int handSizeBefore = game.getMachineHandSize(1);

        game.playMachineCard();
        assertEquals(handSizeBefore - 1, game.getMachineHandSize(1));

        game.machineDrawCard();
        assertEquals(handSizeBefore, game.getMachineHandSize(1));
        assertEquals(0, game.getCurrentPlayerIndex());
        assertFalse(game.isEliminated(1));
    }

    /**
     * Comprueba que el orden de turnos recorre humano y las tres máquinas.
     *
     * @throws Exception si una jugada válida falla de forma inesperada
     */
    @Test
    void turnOrderCyclesThroughAllPlayers() throws Exception {
        Game game = fullDeckGame();
        game.start(3);
        assertEquals(0, game.getCurrentPlayerIndex());

        game.playHumanCard(0);
        game.humanDrawCard();
        assertEquals(1, game.getCurrentPlayerIndex());

        game.playMachineCard();
        game.machineDrawCard();
        assertEquals(2, game.getCurrentPlayerIndex());

        game.playMachineCard();
        game.machineDrawCard();
        assertEquals(3, game.getCurrentPlayerIndex());

        game.playMachineCard();
        game.machineDrawCard();
        assertEquals(0, game.getCurrentPlayerIndex());
    }

    /**
     * Comprueba que una carta que haría pasar la suma de 50 se rechaza sin
     * modificar la mesa ni la mano.
     *
     * @throws Exception si una jugada válida falla de forma inesperada
     */
    @Test
    void invalidCardOverFiftyIsRejectedWithoutChangingTheState()
            throws Exception {
        Game game = gameForInvalidPlay();
        game.start(1);

        for (int round = 0; round < 4; round++) {
            game.playHumanCard(0);
            game.humanDrawCard();
            game.playMachineCard();
            game.machineDrawCard();
        }

        assertEquals(50, game.getTableSum());
        assertFalse(game.isEliminated(0));
        assertEquals(4, game.getHumanHand().size());
        Card topBefore = game.getTopCard();

        assertThrows(InvalidCardPlayException.class,
                () -> game.playHumanCard(0));

        assertEquals(topBefore, game.getTopCard());
        assertEquals(50, game.getTableSum());
        assertEquals(4, game.getHumanHand().size());
    }

    /**
     * Comprueba que el mazo se rellena con las cartas de la mesa cuando queda
     * vacío.
     *
     * @throws Exception si una jugada válida falla de forma inesperada
     */
    @Test
    void deckRefillsFromTheTableWhenItIsEmpty() throws Exception {
        Game game = gameWith(
                card(Rank.TWO, Suit.CLUBS),
                card(Rank.THREE, Suit.CLUBS),
                card(Rank.FOUR, Suit.CLUBS),
                card(Rank.FIVE, Suit.CLUBS),
                card(Rank.TWO, Suit.DIAMONDS),
                card(Rank.THREE, Suit.DIAMONDS),
                card(Rank.FOUR, Suit.DIAMONDS),
                card(Rank.FIVE, Suit.DIAMONDS),
                card(Rank.TWO, Suit.HEARTS));
        game.start(1);
        assertEquals(0, game.getDeckSize());

        game.playHumanCard(0);
        game.humanDrawCard();

        assertEquals(0, game.getDeckSize());
        assertEquals(4, game.getHumanHand().size());
        assertEquals(4, game.getTableSum());
        assertEquals(card(Rank.TWO, Suit.CLUBS), game.getTopCard());
        assertEquals(1, game.getCurrentPlayerIndex());
    }

    /**
     * Comprueba que detener la partida impide nuevas acciones del humano.
     *
     * @throws Exception si una jugada válida falla de forma inesperada
     */
    @Test
    void stopPreventsFurtherHumanActions() throws Exception {
        Game game = fullDeckGame();
        game.start(1);

        game.stop();

        assertThrows(IllegalStateException.class,
                () -> game.playHumanCard(0));
        assertThrows(IllegalStateException.class, game::humanDrawCard);
    }

    /**
     * Arma un mazo que permite al humano llegar a 50 con cuatro jugadas y
     * conservar un rey jugable para intentar después una carta inválida.
     *
     * @return juego listo para iniciar
     */
    private Game gameForInvalidPlay() {
        return gameWith(
                // Mano del humano: dos dieces y dos ases.
                card(Rank.TEN, Suit.CLUBS),
                card(Rank.TEN, Suit.DIAMONDS),
                card(Rank.ACE, Suit.CLUBS),
                card(Rank.ACE, Suit.DIAMONDS),
                // Mano de la máquina: cuatro nueves.
                card(Rank.NINE, Suit.CLUBS),
                card(Rank.NINE, Suit.DIAMONDS),
                card(Rank.NINE, Suit.HEARTS),
                card(Rank.NINE, Suit.SPADES),
                // Carta inicial.
                card(Rank.TEN, Suit.HEARTS),
                // Robos intercalados: humano, máquina, humano, máquina...
                card(Rank.TEN, Suit.SPADES),
                card(Rank.TWO, Suit.DIAMONDS),
                card(Rank.ACE, Suit.HEARTS),
                card(Rank.THREE, Suit.CLUBS),
                card(Rank.ACE, Suit.SPADES),
                card(Rank.THREE, Suit.DIAMONDS),
                card(Rank.KING, Suit.HEARTS),
                card(Rank.THREE, Suit.HEARTS));
    }
}
