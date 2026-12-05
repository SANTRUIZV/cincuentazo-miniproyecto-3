package com.example.cincuentazo.view;

import com.example.cincuentazo.controller.GameController;
import java.io.IOException;
import java.net.URL;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * Ventana principal de una partida de Cincuentazo.
 * <p>
 * Carga la vista {@code game-view.fxml}, aplica la hoja de estilos
 * {@code styles.css} y obtiene el {@link GameController} creado por el FXML.
 * Después inicia la partida con la cantidad de máquinas elegida y detiene los
 * hilos del modelo cuando la ventana se cierra.
 *
 * @author Juan Manuel Cadena
 * @version 1.0
 */
public class GameStage extends Stage {

    /** Ruta del archivo FXML de la ventana de juego. */
    private static final String FXML_PATH =
            "/com/example/cincuentazo/game-view.fxml";

    /** Ruta de la hoja de estilos de la ventana de juego. */
    private static final String CSS_PATH =
            "/com/example/cincuentazo/styles.css";

    /** Raíz de la vista cargada. */
    private final Parent root;

    /** Controlador que conecta la vista con el modelo. */
    private final GameController controller;

    /**
     * Carga la vista, conecta el controlador e inicia la partida.
     *
     * @param machines cantidad de máquinas (1 a 3)
     * @throws IllegalStateException si no se encuentra o no se puede cargar el
     *                               FXML, o si el FXML no crea el controlador
     */
    public GameStage(int machines) {
        URL resource = getClass().getResource(FXML_PATH);
        if (resource == null) {
            throw new IllegalStateException(
                    "No se encontró el archivo FXML: " + FXML_PATH);
        }

        Parent loadedRoot;
        GameController loadedController;
        try {
            FXMLLoader loader = new FXMLLoader(resource);
            loadedRoot = loader.load();
            loadedController = loader.getController();
        } catch (IOException e) {
            throw new IllegalStateException(
                    "No se pudo cargar la ventana de juego.", e);
        }

        if (loadedController == null) {
            throw new IllegalStateException(
                    "El archivo FXML no creó el GameController.");
        }

        this.root = loadedRoot;
        this.controller = loadedController;

        Scene scene = new Scene(root);
        URL css = getClass().getResource(CSS_PATH);
        if (css != null) {
            scene.getStylesheets().add(css.toExternalForm());
        }

        setScene(scene);
        setTitle("Cincuentazo - Partida");
        setMinWidth(900.0);
        setMinHeight(640.0);

        setOnCloseRequest(event -> {
            controller.shutdown();
            if (!controller.isExitRequested()) {
                WelcomeStage.getInstance().show();
            }
        });

        controller.startGame(this, machines);
    }

    /**
     * Devuelve la raíz de la vista cargada.
     *
     * @return nodo raíz del archivo {@code game-view.fxml}
     */
    public Parent getRoot() {
        return root;
    }

    /**
     * Devuelve el controlador de la partida.
     *
     * @return controlador conectado con el modelo
     */
    public GameController getController() {
        return controller;
    }
}
