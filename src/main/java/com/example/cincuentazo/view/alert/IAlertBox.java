package com.example.cincuentazo.view.alert;

/**
 * Contrato para mostrar las alertas de estado del juego.
 * <p>
 * La implementación concreta se encarga de la presentación (por ejemplo, con
 * {@link javafx.scene.control.Alert}). Los controladores usan esta interfaz
 * para avisar de jugadores eliminados, errores y del final de la partida sin
 * depender de una ventana concreta.
 * <p>
 * Los métodos deben invocarse desde el hilo de la aplicación JavaFX, ya que
 * muestran ventanas modales.
 *
 * @author Juan Manuel Cadena
 * @version 1.0
 */
public interface IAlertBox {

    /**
     * Elección del jugador cuando termina la partida.
     */
    enum GameOverChoice {
        /** Volver a jugar una nueva partida. */
        PLAY_AGAIN,
        /** Cerrar el juego. */
        EXIT
    }

    /**
     * Muestra un mensaje informativo.
     *
     * @param title   título de la alerta
     * @param message texto que se muestra al jugador
     */
    void showInfo(String title, String message);

    /**
     * Muestra un mensaje de error.
     *
     * @param title   título de la alerta
     * @param message texto que explica el error
     */
    void showError(String title, String message);

    /**
     * Avisa que un jugador quedó eliminado porque no tenía cartas jugables.
     *
     * @param playerIndex índice del jugador (0 es el humano, 1 a 3 las
     *                    máquinas)
     */
    void showPlayerEliminated(int playerIndex);

    /**
     * Avisa al humano que quedó eliminado y que las máquinas siguen jugando.
     */
    void showHumanEliminated();

    /**
     * Anuncia al ganador de la partida y devuelve la elección del jugador.
     *
     * @param winnerIndex índice del ganador (0 es el humano, 1 a 3 las
     *                    máquinas)
     * @return {@link GameOverChoice#PLAY_AGAIN} si el jugador quiere otra
     *         partida, o {@link GameOverChoice#EXIT} si quiere salir
     */
    GameOverChoice showWinner(int winnerIndex);
}
