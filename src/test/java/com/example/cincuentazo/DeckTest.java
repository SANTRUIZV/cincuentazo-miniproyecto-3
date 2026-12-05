package com.example.cincuentazo;

import com.example.cincuentazo.model.card.Card;
import com.example.cincuentazo.model.card.CardFactory;
import com.example.cincuentazo.model.card.Rank;
import com.example.cincuentazo.model.card.Suit;
import com.example.cincuentazo.model.deck.Deck;
import com.example.cincuentazo.model.exceptions.EmptyDeckException;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Pruebas unitarias de {@link Deck}.
 * <p>
 * Verifican el tamaño inicial, el orden de extracción, las excepciones de
 * mazo vacío y el comportamiento de {@code addToBottom} y {@code refillFrom},
 * incluyendo que este último siempre vacía la lista recibida.
 *
 * @author Juan Manuel Cadena
 * @version 1.0
 */
class DeckTest {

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
     * Comprueba que un mazo nuevo contiene las 52 cartas.
     */
    @Test
    void newDeckHasFiftyTwoCards() {
        Deck deck = new Deck();

        assertEquals(52, deck.size());
        assertFalse(deck.isEmpty());
    }

    /**
     * Comprueba que {@code draw} respeta el orden y reduce el tamaño.
     */
    @Test
    void drawReturnsCardsInOrderAndReducesSize() {
        Card first = card(Rank.ACE, Suit.SPADES);
        Card second = card(Rank.TWO, Suit.HEARTS);
        Deck deck = new Deck(List.of(first, second));

        assertEquals(2, deck.size());
        assertEquals(first, deck.draw());
        assertEquals(1, deck.size());
        assertEquals(second, deck.draw());
        assertEquals(0, deck.size());
        assertTrue(deck.isEmpty());
    }

    /**
     * Comprueba que extraer de un mazo vacío lanza la excepción esperada.
     */
    @Test
    void drawOnEmptyDeckThrowsEmptyDeckException() {
        Deck deck = new Deck(List.of());

        assertThrows(EmptyDeckException.class, deck::draw);
    }

    /**
     * Comprueba que {@code addToBottom} agrega las cartas después de las
     * existentes.
     */
    @Test
    void addToBottomAddsCardsAfterExistingOnes() {
        Card top = card(Rank.ACE, Suit.SPADES);
        Card firstAdded = card(Rank.TWO, Suit.HEARTS);
        Card secondAdded = card(Rank.THREE, Suit.CLUBS);
        Deck deck = new Deck(List.of(top));

        deck.addToBottom(List.of(firstAdded, secondAdded));

        assertEquals(3, deck.size());
        assertEquals(top, deck.draw());
        assertEquals(firstAdded, deck.draw());
        assertEquals(secondAdded, deck.draw());
    }

    /**
     * Comprueba que {@code refillFrom} agrega las cartas al final, las baraja
     * y vacía siempre la lista recibida.
     */
    @Test
    void refillFromAddsShuffledCardsAtBottomAndClearsInput() {
        Card top = card(Rank.ACE, Suit.SPADES);
        Card refillOne = card(Rank.TWO, Suit.HEARTS);
        Card refillTwo = card(Rank.THREE, Suit.CLUBS);
        Deck deck = new Deck(List.of(top));
        List<Card> tableCards = new ArrayList<>(List.of(refillOne, refillTwo));

        deck.refillFrom(tableCards);

        assertEquals(3, deck.size());
        assertTrue(tableCards.isEmpty());
        assertEquals(top, deck.draw());

        Set<Card> remaining = new HashSet<>();
        remaining.add(deck.draw());
        remaining.add(deck.draw());
        assertEquals(Set.of(refillOne, refillTwo), remaining);
    }

    /**
     * Comprueba que rellenar con una lista vacía no altera el mazo.
     */
    @Test
    void refillFromEmptyListKeepsDeckUnchanged() {
        Card top = card(Rank.ACE, Suit.SPADES);
        Deck deck = new Deck(List.of(top));
        List<Card> tableCards = new ArrayList<>();

        deck.refillFrom(tableCards);

        assertEquals(1, deck.size());
        assertTrue(tableCards.isEmpty());
        assertEquals(top, deck.draw());
    }

    /**
     * Comprueba que barajar conserva todas las cartas del mazo.
     */
    @Test
    void shuffleKeepsAllCards() {
        Deck deck = new Deck();

        deck.shuffle();

        assertEquals(52, deck.size());
        Set<Card> drawn = new HashSet<>();
        while (!deck.isEmpty()) {
            drawn.add(deck.draw());
        }
        assertEquals(new HashSet<>(CardFactory.createFullDeck()), drawn);
    }

    /**
     * Comprueba que los argumentos nulos se rechazan con la excepción
     * esperada.
     */
    @Test
    void nullArgumentsAreRejected() {
        assertThrows(IllegalArgumentException.class, () -> new Deck(null));

        Deck deck = new Deck();
        assertThrows(IllegalArgumentException.class, () -> deck.addToBottom(null));
        assertThrows(IllegalArgumentException.class, () -> deck.refillFrom(null));
    }
}
