package com.example.cincuentazo.controller;

import com.example.cincuentazo.view.GameStage;
import com.example.cincuentazo.view.WelcomeStage;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Toggle;
import javafx.scene.control.ToggleGroup;

/**
 * Controlador de la ventana de inicio ({@code welcome-view.fxml}).
 * <p>
 * Se encarga de habilitar el botón "Iniciar juego" solo cuando el jugador
 * elige entre 1 y 3 máquinas y, al iniciar, oculta la ventana de bienvenida y
 * abre la {@link GameStage} conectada con el modelo y el
 * {@link GameController}.
 *
 * @author Juan Manuel Cadena
 * @version 1.0
 */
public class WelcomeController {

    /** Grupo de selección de la cantidad de máquinas. */
    @FXML
    private ToggleGroup machinesGroup;

    /** Botón que inicia la partida; empieza deshabilitado. */
    @FXML
    private Button startButton;

    /** Etiqueta para mostrar mensajes de ayuda al jugador. */
    @FXML
    private Label statusLabel;

    /**
     * Se ejecuta automáticamente al cargar el FXML.
     * <p>
     * Deja el botón deshabilitado y agrega un escucha al grupo de selección
     * para habilitarlo cuando haya una cantidad de máquinas elegida.
     */
    @FXML
    private void initialize() {
        startButton.setDisable(true);
        machinesGroup.selectedToggleProperty().addListener(
                (observable, oldToggle, newToggle) -> {
                    boolean haySeleccion = newToggle != null;
                    startButton.setDisable(!haySeleccion);
                    if (haySeleccion) {
                        statusLabel.setText("Máquinas seleccionadas: "
                                + getSelectedMachines());
                    } else {
                        statusLabel.setText("");
                    }
                });
    }

    /**
     * Devuelve la cantidad de máquinas elegida por el jugador.
     *
     * @return 1, 2 o 3 según la opción marcada; 0 si no hay selección
     */
    public int getSelectedMachines() {
        Toggle selected = machinesGroup.getSelectedToggle();
        if (selected == null) {
            return 0;
        }
        Object data = selected.getUserData();
        if (data instanceof Number) {
            return ((Number) data).intValue();
        }
        return 0;
    }

    /**
     * Maneja el clic en el botón "Iniciar juego".
     * <p>
     * Valida que se haya elegido una cantidad de máquinas entre 1 y 3,
     * crea la ventana de juego y, solo si se creó correctamente, oculta la
     * ventana de inicio y muestra la partida.
     *
     * @param event evento generado por el botón
     */
    @FXML
    private void handleStartGame(ActionEvent event) {
        int machines = getSelectedMachines();
        if (machines < 1 || machines > 3) {
            statusLabel.setText("Elige entre 1 y 3 máquinas para jugar.");
            return;
        }

        statusLabel.setText("Partida preparada con " + machines
                + (machines == 1 ? " máquina." : " máquinas."));

        GameStage gameStage = new GameStage(machines);
        WelcomeStage.getInstance().hide();
        gameStage.show();
    }
}
