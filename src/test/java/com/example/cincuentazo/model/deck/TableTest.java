package com.example.cincuentazo.model.deck;

import com.example.cincuentazo.model.card.Card;
import com.example.cincuentazo.model.card.CardFactory;
import com.example.cincuentazo.model.card.Rank;
import com.example.cincuentazo.model.card.Suit;
import com.example.cincuentazo.model.exceptions.InvalidCardPlayException;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Pruebas unitarias de {@link Table}.
 * <p>
 * Cubren el valor de la carta inicial, el cálculo del As al jugar, el límite
 * de 50, las cartas nulas y el reciclado de la mesa con
 * {@code takeAllButTop}.
 *
 * @author Juan Manuel Cadena
 * @version 1.0
 */
class TableTest {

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
     * Comprueba que una mesa nueva está vacía y su suma es cero.
     */
    @Test
    void newTableIsEmptyAndSumIsZero() {
        Table table = new Table();

        assertNull(table.getTopCard());
        assertEquals(0, table.getSum());
        assertEquals(0, table.size());
    }

    /**
     * Comprueba que la carta inicial usa el valor base del rango, incluido el
     * As, que vale 1.
     */
    @Test
    void placeInitialCardUsesBaseValue() {
        Table ace = new Table();
        ace.placeInitialCard(card(Rank.ACE, Suit.SPADES));
        assertEquals(1, ace.getSum());

        Table king = new Table();
        king.placeInitialCard(card(Rank.KING, Suit.HEARTS));
        assertEquals(-10, king.getSum());

        Table nine = new Table();
        nine.placeInitialCard(card(Rank.NINE, Suit.CLUBS));
        assertEquals(0, nine.getSum());
    }

    /**
     * Comprueba que colocar otra carta inicial reemplaza la anterior y
     * reinicia la suma.
     */
    @Test
    void placeInitialCardReplacesPreviousCards() {
        Card initial = card(Rank.TEN, Suit.SPADES);
        Card replacement = card(Rank.FIVE, Suit.HEARTS);
        Table table = new Table();
        table.placeInitialCard(initial);

        table.placeInitialCard(replacement);

        assertEquals(1, table.size());
        assertEquals(replacement, table.getTopCard());
        assertEquals(5, table.getSum());
    }

    /**
     * Comprueba que jugar una carta la agrega a la mesa y actualiza la suma.
     *
     * @throws InvalidCardPlayException si la carta no se puede jugar
     */
    @Test
    void playAddsCardAndUpdatesSum() throws InvalidCardPlayException {
        Table table = new Table();
        table.placeInitialCard(card(Rank.TEN, Suit.SPADES));

        table.play(card(Rank.FIVE, Suit.HEARTS));

        assertEquals(15, table.getSum());
        assertEquals(card(Rank.FIVE, Suit.HEARTS), table.getTopCard());
        assertEquals(2, table.size());
    }

    /**
     * Comprueba que el As inicial vale 1, pero uno jugado después puede valer
     * 10 si cabe en la suma.
     *
     * @throws InvalidCardPlayException si la carta no se puede jugar
     */
    @Test
    void initialAceIsOneButPlayedAceCanBeTen() throws InvalidCardPlayException {
        Table table = new Table();
        table.placeInitialCard(card(Rank.ACE, Suit.SPADES));
        assertEquals(1, table.getSum());

        table.play(card(Rank.ACE, Suit.HEARTS));

        assertEquals(11, table.getSum());
    }

    /**
     * Comprueba que un As jugado vale 1 cuando sumar 10 superaría el límite.
     *
     * @throws InvalidCardPlayException si alguna carta no se puede jugar
     */
    @Test
    void playedAceUsesOneWhenTenDoesNotFit() throws InvalidCardPlayException {
        Table table = new Table();
        table.placeInitialCard(card(Rank.TEN, Suit.SPADES));
        table.play(card(Rank.TEN, Suit.HEARTS));
        table.play(card(Rank.TEN, Suit.DIAMONDS));
        table.play(card(Rank.TEN, Suit.CLUBS));
        table.play(card(Rank.TWO, Suit.SPADES));
        assertEquals(42, table.getSum());

        table.play(card(Rank.ACE, Suit.HEARTS));

        assertEquals(43, table.getSum());
    }

    /**
     * Comprueba que una carta que haría pasar la suma de 50 se rechaza sin
     * modificar la mesa.
     *
     * @throws InvalidCardPlayException si alguna carta válida no se puede
     *                                  jugar
     */
    @Test
    void playRejectsCardThatPassesTheLimit() throws InvalidCardPlayException {
        Table table = new Table();
        table.placeInitialCard(card(Rank.TEN, Suit.SPADES));
        table.play(card(Rank.TEN, Suit.HEARTS));
        table.play(card(Rank.TEN, Suit.DIAMONDS));
        table.play(card(Rank.TEN, Suit.CLUBS));
        table.play(card(Rank.TEN, Suit.SPADES));
        assertEquals(50, table.getSum());
        int sizeBefore = table.size();

        assertThrows(InvalidCardPlayException.class,
                () -> table.play(card(Rank.TWO, Suit.HEARTS)));

        assertEquals(50, table.getSum());
        assertEquals(sizeBefore, table.size());
    }

    /**
     * Comprueba que {@code takeAllButTop} devuelve las cartas intermedias,
     * conserva la superior y no cambia la suma.
     *
     * @throws InvalidCardPlayException si alguna carta no se puede jugar
     */
    @Test
    void takeAllButTopReturnsOtherCardsAndKeepsSum()
            throws InvalidCardPlayException {
        Card initial = card(Rank.TEN, Suit.SPADES);
        Card second = card(Rank.FIVE, Suit.HEARTS);
        Card top = card(Rank.TWO, Suit.CLUBS);
        Table table = new Table();
        table.placeInitialCard(initial);
        table.play(second);
        table.play(top);

        List<Card> taken = table.takeAllButTop();

        assertEquals(2, taken.size());
        assertTrue(taken.contains(initial));
        assertTrue(taken.contains(second));
        assertEquals(1, table.size());
        assertEquals(top, table.getTopCard());
        assertEquals(17, table.getSum());
    }

    /**
     * Comprueba que {@code takeAllButTop} devuelve una lista vacía cuando solo
     * hay una carta.
     */
    @Test
    void takeAllButTopOnSingleCardReturnsEmpty() {
        Card initial = card(Rank.TEN, Suit.SPADES);
        Table table = new Table();
        table.placeInitialCard(initial);

        List<Card> taken = table.takeAllButTop();

        assertTrue(taken.isEmpty());
        assertEquals(1, table.size());
        assertEquals(initial, table.getTopCard());
        assertEquals(10, table.getSum());
    }

    /**
     * Comprueba que {@code takeAllButTop} devuelve una lista vacía cuando la
     * mesa está vacía.
     */
    @Test
    void takeAllButTopOnEmptyTableReturnsEmpty() {
        Table table = new Table();

        List<Card> taken = table.takeAllButTop();

        assertTrue(taken.isEmpty());
        assertEquals(0, table.size());
        assertEquals(0, table.getSum());
    }

    /**
     * Comprueba que las cartas nulas se rechazan con la excepción esperada.
     */
    @Test
    void nullCardsAreRejected() {
        Table table = new Table();

        assertThrows(IllegalArgumentException.class,
                () -> table.placeInitialCard(null));
        assertThrows(IllegalArgumentException.class,
                () -> table.play(null));
    }
}
