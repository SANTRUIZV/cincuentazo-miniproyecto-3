package com.example.cincuentazo.view.alert;

import java.util.Optional;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.stage.Window;

/**
 * Implementación de {@link IAlertBox} basada en {@link Alert}.
 * <p>
 * Muestra alertas informativas, de error, de eliminación y de fin de partida.
 * El texto está en español y la alerta del ganador ofrece los botones
 * "Jugar de nuevo" y "Salir".
 * <p>
 * Todos los métodos deben invocarse desde el hilo de la aplicación JavaFX.
 *
 * @author Juan Manuel Cadena
 * @version 1.0
 */
public class AlertBox implements IAlertBox {

    /** Título común de las ventanas de alerta. */
    private static final String WINDOW_TITLE = "Cincuentazo";

    /** Ancho mínimo del diálogo para que los textos se lean bien. */
    private static final double MIN_WIDTH = 430.0;

    /** Ventana propietaria de las alertas; puede ser {@code null}. */
    private final Window owner;

    /**
     * Crea una caja de alertas sin ventana propietaria.
     */
    public AlertBox() {
        this(null);
    }

    /**
     * Crea una caja de alertas asociada a una ventana.
     *
     * @param owner ventana propietaria de los diálogos; puede ser
     *              {@code null}
     */
    public AlertBox(Window owner) {
        this.owner = owner;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void showInfo(String title, String message) {
        show(Alert.AlertType.INFORMATION, title, null, message);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void showError(String title, String message) {
        show(Alert.AlertType.ERROR, title, null, message);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void showPlayerEliminated(int playerIndex) {
        show(Alert.AlertType.INFORMATION,
                "Jugador eliminado",
                playerName(playerIndex) + " quedó eliminado",
                "No tenía ninguna carta que pudiera jugar sin pasar de 50. "
                + "Sus cartas volvieron al final del mazo.");
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void showHumanEliminated() {
        show(Alert.AlertType.WARNING,
                "Quedaste eliminado",
                "Ya no tienes cartas jugables",
                "Tus cartas volvieron al final del mazo. Las máquinas siguen "
                + "jugando hasta que quede una ganadora.");
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public GameOverChoice showWinner(int winnerIndex) {
        Alert alert = createAlert(Alert.AlertType.CONFIRMATION,
                "Fin de la partida",
                winnerHeader(winnerIndex),
                "¿Quieres jugar otra partida o salir del juego?");

        ButtonType playAgain = new ButtonType("Jugar de nuevo",
                ButtonBar.ButtonData.YES);
        ButtonType exit = new ButtonType("Salir",
                ButtonBar.ButtonData.CANCEL_CLOSE);
        alert.getButtonTypes().setAll(playAgain, exit);

        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent() && result.get() == playAgain) {
            return GameOverChoice.PLAY_AGAIN;
        }
        return GameOverChoice.EXIT;
    }

    /**
     * Muestra una alerta y espera a que el jugador la cierre.
     *
     * @param type    tipo de alerta
     * @param title   título de la alerta
     * @param header  encabezado; puede ser {@code null}
     * @param content texto principal
     */
    private void show(Alert.AlertType type, String title, String header,
            String content) {
        createAlert(type, title, header, content).showAndWait();
    }

    /**
     * Construye y configura una alerta de JavaFX.
     *
     * @param type    tipo de alerta
     * @param title   título de la alerta
     * @param header  encabezado; puede ser {@code null}
     * @param content texto principal
     * @return alerta configurada, sin mostrar
     */
    private Alert createAlert(Alert.AlertType type, String title,
            String header, String content) {
        Alert alert = new Alert(type);
        alert.setTitle(WINDOW_TITLE + " - " + title);
        alert.setHeaderText(header);
        alert.setContentText(content);
        if (owner != null) {
            alert.initOwner(owner);
        }
        alert.getDialogPane().setMinWidth(MIN_WIDTH);
        return alert;
    }

    /**
     * Devuelve el nombre que se muestra para un jugador.
     *
     * @param playerIndex índice del jugador
     * @return "Tú" para el humano, "Máquina n" para las máquinas
     */
    private String playerName(int playerIndex) {
        if (playerIndex == 0) {
            return "Tú";
        }
        if (playerIndex > 0) {
            return "Máquina " + playerIndex;
        }
        return "Jugador desconocido";
    }

    /**
     * Redacta el encabezado del anuncio del ganador.
     *
     * @param winnerIndex índice del ganador
     * @return texto del encabezado
     */
    private String winnerHeader(int winnerIndex) {
        if (winnerIndex == 0) {
            return "¡Ganaste la partida!";
        }
        if (winnerIndex > 0) {
            return "¡Ganó la máquina " + winnerIndex + "!";
        }
        return "¡Fin de la partida!";
    }
}
