package com.example.cincuentazo.controller;

import javafx.event.EventHandler;
import javafx.scene.input.MouseEvent;

/**
 * Adaptador de eventos de mouse para las cartas.
 * <p>
 * Implementa el patrón Adapter: {@link #handle(MouseEvent)} recibe todos los
 * eventos de mouse y los reparte a métodos vacíos que las subclases pueden
 * sobrescribir según lo que necesiten. Así el controlador no tiene que
 * implementar todos los métodos de {@link EventHandler} ni preguntar por el
 * tipo de evento.
 *
 * @author Juan Manuel Cadena
 * @version 1.0
 */
public abstract class CardClickAdapter implements EventHandler<MouseEvent> {

    /**
     * Recibe el evento de mouse y lo delega al método correspondiente.
     *
     * @param event evento de mouse producido sobre la carta
     */
    @Override
    public void handle(MouseEvent event) {
        if (event.getEventType() == MouseEvent.MOUSE_CLICKED) {
            onCardClicked(event);
        } else if (event.getEventType() == MouseEvent.MOUSE_ENTERED) {
            onCardHover(event);
        } else if (event.getEventType() == MouseEvent.MOUSE_EXITED) {
            onCardExited(event);
        } else if (event.getEventType() == MouseEvent.MOUSE_PRESSED) {
            onCardPressed(event);
        } else if (event.getEventType() == MouseEvent.MOUSE_RELEASED) {
            onCardReleased(event);
        }
    }

    /**
     * Se invoca cuando el jugador hace clic sobre la carta.
     * <p>
     * Por defecto no hace nada; la subclase lo sobrescribe si lo necesita.
     *
     * @param event evento de mouse
     */
    protected void onCardClicked(MouseEvent event) {
    }

    /**
     * Se invoca cuando el cursor entra en la carta.
     * <p>
     * Por defecto no hace nada; la subclase lo sobrescribe si lo necesita.
     *
     * @param event evento de mouse
     */
    protected void onCardHover(MouseEvent event) {
    }

    /**
     * Se invoca cuando el cursor sale de la carta.
     * <p>
     * Por defecto no hace nada; la subclase lo sobrescribe si lo necesita.
     *
     * @param event evento de mouse
     */
    protected void onCardExited(MouseEvent event) {
    }

    /**
     * Se invoca cuando se presiona un botón del mouse sobre la carta.
     * <p>
     * Por defecto no hace nada; la subclase lo sobrescribe si lo necesita.
     *
     * @param event evento de mouse
     */
    protected void onCardPressed(MouseEvent event) {
    }

    /**
     * Se invoca cuando se suelta un botón del mouse sobre la carta.
     * <p>
     * Por defecto no hace nada; la subclase lo sobrescribe si lo necesita.
     *
     * @param event evento de mouse
     */
    protected void onCardReleased(MouseEvent event) {
    }
}
