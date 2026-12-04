package com.example.cincuentazo;

import com.example.cincuentazo.view.WelcomeStage;
import javafx.application.Application;
import javafx.stage.Stage;

/**
 * Punto de entrada de la aplicación JavaFX del Cincuentazo.
 *
 * @author Santiago Ruiz Vanegas
 * @author Jose Luis Valencia
 * @author Juan Manuel Cadena
 * @version 1.0
 */
public class Main extends Application {

    /**
     * Abre la ventana de inicio del juego.
     * <p>
     * La ventana se obtiene con {@code WelcomeStage.getInstance()}, que
     * aplica el patrón Holder, y luego se muestra.
     *
     * @param stage ventana que entrega JavaFX (no se usa; la ventana de
     *              inicio se crea y administra con el patrón Holder)
     */
    @Override
    public void start(Stage stage) {
        WelcomeStage.getInstance().show();
    }
}
