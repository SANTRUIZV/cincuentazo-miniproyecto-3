package com.example.cincuentazo.view;

import java.io.IOException;
import java.net.URL;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * Ventana principal de una partida de Cincuentazo.
 * <p>
 * Carga la vista {@code game-view.fxml} y la hoja de estilos
 * {@code styles.css}. La conexión con el modelo y los controladores se
 * realiza en una fase posterior del proyecto; esta clase solo se encarga de
 * construir y mostrar la ventana.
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

    /** Raíz de la vista cargada, útil para que el controlador la reutilice. */
    private final Parent root;

    /**
     * Carga la vista, aplica los estilos y configura la ventana.
     *
     * @throws IllegalStateException si no se encuentra el FXML o no se puede
     *                               cargar
     */
    public GameStage() {
        URL resource = getClass().getResource(FXML_PATH);
        if (resource == null) {
            throw new IllegalStateException(
                    "No se encontró el archivo FXML: " + FXML_PATH);
        }

        try {
            FXMLLoader loader = new FXMLLoader(resource);
            root = loader.load();

            Scene scene = new Scene(root);
            URL css = getClass().getResource(CSS_PATH);
            if (css != null) {
                scene.getStylesheets().add(css.toExternalForm());
            }

            setScene(scene);
            setTitle("Cincuentazo - Partida");
            setMinWidth(900.0);
            setMinHeight(640.0);
        } catch (IOException e) {
            throw new IllegalStateException(
                    "No se pudo cargar la ventana de juego.", e);
        }
    }

    /**
     * Devuelve la raíz de la vista cargada.
     *
     * @return nodo raíz del archivo {@code game-view.fxml}
     */
    public Parent getRoot() {
        return root;
    }
}
