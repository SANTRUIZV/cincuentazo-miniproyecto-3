package com.example.cincuentazo.view;

import java.io.IOException;
import java.io.InputStream;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.stage.Stage;

/**
 * Ventana de inicio del Cincuentazo.
 * <p>
 * Implementa el patrón Holder: la ventana se crea una sola vez y se
 * reutiliza a través de {@link #getInstance()}. Carga la vista
 * {@code welcome-view.fxml}, no se puede redimensionar y agrega un ícono
 * si el archivo existe entre los recursos de la aplicación.
 *
 * @author Juan Manuel Cadena
 * @version 1.0
 */
public class WelcomeStage extends Stage {

    /** Ruta del archivo FXML de la ventana de inicio. */
    private static final String FXML_PATH =
            "/com/example/cincuentazo/welcome-view.fxml";

    /** Rutas posibles del ícono de la ventana. */
    private static final String[] ICON_PATHS = {
        "/com/example/cincuentazo/images/favicon.png",
        "/com/example/cincuentazo/images/cards/favicon.png"
    };

    /** Única instancia de la ventana (patrón Holder). */
    private static WelcomeStage instance;

    /**
     * Carga la vista y configura la ventana.
     *
     * @throws IllegalStateException si no se puede cargar el archivo FXML
     */
    private WelcomeStage() {
        java.net.URL resource = getClass().getResource(FXML_PATH);
        if (resource == null) {
            throw new IllegalStateException(
                    "No se encontró el archivo FXML: " + FXML_PATH);
        }
        try {
            FXMLLoader loader = new FXMLLoader(resource);
            Parent root = loader.load();

            setTitle("Cincuentazo");
            setScene(new Scene(root));
            setResizable(false);
            applyIcon();
        } catch (IOException e) {
            throw new IllegalStateException(
                    "No se pudo cargar la ventana de inicio.", e);
        }
    }

    /**
     * Devuelve la instancia única de la ventana de inicio.
     * Si todavía no existe, la crea.
     *
     * @return la ventana de inicio
     */
    public static WelcomeStage getInstance() {
        if (instance == null) {
            instance = new WelcomeStage();
        }
        return instance;
    }

    /**
     * Agrega el ícono de la ventana si alguno de los archivos configurados
     * está disponible en los recursos. Si no existe, la ventana se muestra
     * sin ícono personalizado.
     */
    private void applyIcon() {
        for (String path : ICON_PATHS) {
            try (InputStream stream = getClass().getResourceAsStream(path)) {
                if (stream != null) {
                    getIcons().add(new Image(stream));
                    return;
                }
            } catch (IOException ignored) {
                // Si un ícono falla, se intenta con el siguiente.
            }
        }
    }
}
