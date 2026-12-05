package com.example.cincuentazo.controller;

import javafx.event.EventType;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Pruebas del adaptador de eventos {@link CardClickAdapter}.
 * <p>
 * Verifican que cada tipo de evento de mouse se reparte al método
 * correspondiente y que los eventos no manejados no alteran los contadores.
 *
 * @author Juan Manuel Cadena
 * @version 1.0
 */
class CardClickAdapterTest {

    /**
     * Adaptador que cuenta cuántas veces se invoca cada método.
     */
    private static final class RecordingAdapter extends CardClickAdapter {

        /** Cantidad de clics recibidos. */
        private int clicked;

        /** Cantidad de entradas del cursor recibidas. */
        private int hovered;

        /** Cantidad de salidas del cursor recibidas. */
        private int exited;

        /** Cantidad de pulsaciones recibidas. */
        private int pressed;

        /** Cantidad de liberaciones recibidas. */
        private int released;

        /**
         * Incrementa el contador de clics.
         *
         * @param event evento de mouse
         */
        @Override
        protected void onCardClicked(MouseEvent event) {
            clicked++;
        }

        /**
         * Incrementa el contador de entradas del cursor.
         *
         * @param event evento de mouse
         */
        @Override
        protected void onCardHover(MouseEvent event) {
            hovered++;
        }

        /**
         * Incrementa el contador de salidas del cursor.
         *
         * @param event evento de mouse
         */
        @Override
        protected void onCardExited(MouseEvent event) {
            exited++;
        }

        /**
         * Incrementa el contador de pulsaciones.
         *
         * @param event evento de mouse
         */
        @Override
        protected void onCardPressed(MouseEvent event) {
            pressed++;
        }

        /**
         * Incrementa el contador de liberaciones.
         *
         * @param event evento de mouse
         */
        @Override
        protected void onCardReleased(MouseEvent event) {
            released++;
        }
    }

    /**
     * Construye un evento de mouse del tipo indicado.
     *
     * @param type tipo de evento
     * @return evento listo para entregar al adaptador
     */
    private MouseEvent event(EventType<MouseEvent> type) {
        return new MouseEvent(type, 0, 0, 0, 0, MouseButton.NONE, 0,
                false, false, false, false,
                false, false, false, false, false, false, null);
    }

    /**
     * Comprueba que cada evento de mouse se reparte a su método.
     */
    @Test
    void dispatchesEachMouseEventToItsMethod() {
        RecordingAdapter adapter = new RecordingAdapter();

        adapter.handle(event(MouseEvent.MOUSE_CLICKED));
        adapter.handle(event(MouseEvent.MOUSE_ENTERED));
        adapter.handle(event(MouseEvent.MOUSE_EXITED));
        adapter.handle(event(MouseEvent.MOUSE_PRESSED));
        adapter.handle(event(MouseEvent.MOUSE_RELEASED));

        assertEquals(1, adapter.clicked);
        assertEquals(1, adapter.hovered);
        assertEquals(1, adapter.exited);
        assertEquals(1, adapter.pressed);
        assertEquals(1, adapter.released);
    }

    /**
     * Comprueba que los eventos no manejados no alteran los contadores.
     */
    @Test
    void ignoresOtherEventTypes() {
        RecordingAdapter adapter = new RecordingAdapter();

        adapter.handle(event(MouseEvent.MOUSE_MOVED));

        assertEquals(0, adapter.clicked);
        assertEquals(0, adapter.hovered);
        assertEquals(0, adapter.exited);
        assertEquals(0, adapter.pressed);
        assertEquals(0, adapter.released);
    }
}
