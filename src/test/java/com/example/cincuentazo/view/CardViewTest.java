package com.example.cincuentazo.view;

import com.example.cincuentazo.model.card.Card;
import com.example.cincuentazo.model.card.CardFactory;
import com.example.cincuentazo.model.card.Rank;
import com.example.cincuentazo.model.card.Suit;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Pruebas de seguridad de {@link CardView}.
 * <p>
 * Comprueban que la vista arranca mostrando el reverso, que puede cambiar
 * entre cara y reverso y que siempre tiene una imagen disponible aunque falte
 * el archivo de la carta.
 *
 * @author Juan Manuel Cadena
 * @version 1.0
 */
class CardViewTest {

    /**
     * Comprueba que una vista nueva muestra el reverso y tiene imagen.
     */
    @Test
    void startsFaceDownAndCanShowACard() {
        CardView view = new CardView();

        assertTrue(view.isFaceDown());
        assertNull(view.getCard());
        assertNotNull(view.getImage());
    }

    /**
     * Comprueba que mostrar una carta y volver al reverso actualiza el estado
     * y mantiene una imagen disponible.
     */
    @Test
    void showCardAndShowBackUpdateTheState() {
        CardView view = new CardView();
        Card card = CardFactory.createCard(Rank.ACE, Suit.SPADES);

        view.showCard(card);

        assertFalse(view.isFaceDown());
        assertEquals(card, view.getCard());
        assertNotNull(view.getImage());

        view.showBack();

        assertTrue(view.isFaceDown());
        assertNotNull(view.getImage());
    }
}
