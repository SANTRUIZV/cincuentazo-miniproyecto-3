package com.example.cincuentazo.model.player;

import com.example.cincuentazo.model.card.Card;
import com.example.cincuentazo.model.card.CardFactory;
import com.example.cincuentazo.model.card.Rank;
import com.example.cincuentazo.model.card.Suit;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Pruebas unitarias de {@link Player}, {@link MachinePlayer} y
 * {@link SafestCardStrategy}.
 * <p>
 * Verifican la administración de la mano, la detección de cartas jugables y
 * la regla de la estrategia: escoger la carta que deje la suma más baja.
 *
 * @author Juan Manuel Cadena
 * @version 1.0
 */
class PlayerStrategyTest {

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
     * Crea un jugador humano con las cartas indicadas.
     *
     * @param cards cartas iniciales
     * @return jugador con esas cartas en la mano
     */
    private HumanPlayer playerWith(Card... cards) {
        HumanPlayer player = new HumanPlayer();
        for (Card card : cards) {
            player.addCard(card);
        }
        return player;
    }

    /**
     * Comprueba que {@code getHand} devuelve una copia y no la lista interna.
     */
    @Test
    void getHandReturnsACopy() {
        Card card = card(Rank.TWO, Suit.HEARTS);
        HumanPlayer player = playerWith(card);

        List<Card> hand = player.getHand();
        hand.clear();

        assertEquals(1, player.getHandSize());
        assertEquals(card, player.getHand().get(0));
    }

    /**
     * Comprueba que agregar y quitar cartas actualiza la mano.
     */
    @Test
    void addAndRemoveCardsUpdateTheHand() {
        Card first = card(Rank.TWO, Suit.HEARTS);
        Card second = card(Rank.THREE, Suit.CLUBS);
        HumanPlayer player = playerWith(first, second);

        assertEquals(2, player.getHandSize());
        assertEquals(first, player.removeCard(0));
        assertEquals(1, player.getHandSize());
        assertEquals(second, player.getHand().get(0));
    }

    /**
     * Comprueba que {@code hasPlayableCard} respeta el límite de 50.
     */
    @Test
    void hasPlayableCardRespectsTheLimit() {
        HumanPlayer player = playerWith(
                card(Rank.TEN, Suit.HEARTS),
                card(Rank.TWO, Suit.CLUBS));

        assertTrue(player.hasPlayableCard(40));
        assertTrue(player.hasPlayableCard(41));
        assertFalse(player.hasPlayableCard(49));
    }

    /**
     * Comprueba que una mano vacía no tiene cartas jugables.
     */
    @Test
    void hasPlayableCardIsFalseWhenHandIsEmpty() {
        HumanPlayer player = new HumanPlayer();

        assertFalse(player.hasPlayableCard(0));
    }

    /**
     * Comprueba que vaciar la mano y marcar al jugador como eliminado
     * actualizan su estado.
     */
    @Test
    void clearHandAndEliminatedStateWork() {
        HumanPlayer player = playerWith(card(Rank.TWO, Suit.HEARTS));
        assertFalse(player.isEliminated());

        player.setEliminated(true);
        player.clearHand();

        assertTrue(player.isEliminated());
        assertEquals(0, player.getHandSize());
    }

    /**
     * Comprueba que la estrategia elige la carta que deja la suma más baja.
     */
    @Test
    void safestStrategyChoosesTheLowestResultingSum() {
        SafestCardStrategy strategy = new SafestCardStrategy();
        List<Card> hand = List.of(
                card(Rank.TEN, Suit.HEARTS),
                card(Rank.TWO, Suit.CLUBS),
                card(Rank.NINE, Suit.SPADES));

        assertEquals(2, strategy.chooseCard(hand, 20));
    }

    /**
     * Comprueba que la estrategia ignora las cartas que no se pueden jugar.
     */
    @Test
    void safestStrategyIgnoresUnplayableCards() {
        SafestCardStrategy strategy = new SafestCardStrategy();
        List<Card> hand = List.of(
                card(Rank.TEN, Suit.HEARTS),
                card(Rank.TWO, Suit.CLUBS));

        assertEquals(1, strategy.chooseCard(hand, 41));
    }

    /**
     * Comprueba que la estrategia devuelve -1 cuando ninguna carta cabe.
     */
    @Test
    void safestStrategyReturnsMinusOneWhenNoCardFits() {
        SafestCardStrategy strategy = new SafestCardStrategy();
        List<Card> hand = List.of(
                card(Rank.TEN, Suit.HEARTS),
                card(Rank.TEN, Suit.CLUBS));

        assertEquals(-1, strategy.chooseCard(hand, 41));
    }

    /**
     * Comprueba que, ante un empate, la estrategia conserva la primera opción.
     */
    @Test
    void safestStrategyKeepsFirstOptionOnTie() {
        SafestCardStrategy strategy = new SafestCardStrategy();
        List<Card> hand = List.of(
                card(Rank.NINE, Suit.HEARTS),
                card(Rank.NINE, Suit.CLUBS));

        assertEquals(0, strategy.chooseCard(hand, 20));
    }

    /**
     * Comprueba que la máquina delega la elección en su estrategia.
     */
    @Test
    void machinePlayerDelegatesToItsStrategy() {
        MachinePlayer machine = new MachinePlayer((hand, currentSum) -> 1);
        machine.addCard(card(Rank.TWO, Suit.HEARTS));

        assertEquals(1, machine.chooseCard(0));
    }
}
