package com.example.cincuentazo.controller;

import com.example.cincuentazo.model.card.Card;
import com.example.cincuentazo.model.exceptions.InvalidCardPlayException;
import com.example.cincuentazo.model.game.Game;
import com.example.cincuentazo.model.game.IGame;
import com.example.cincuentazo.model.game.IGameObserver;
import com.example.cincuentazo.view.CardView;
import com.example.cincuentazo.view.alert.AlertBox;
import com.example.cincuentazo.view.alert.IAlertBox;
import java.util.List;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.Cursor;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

/**
 * Controlador de la ventana de juego.
 * <p>
 * Implementa {@link IGameObserver} para redibujar la vista cuando el modelo
 * avisa de cambios en la mesa, las manos, el turno, las eliminaciones, el
 * tiempo o el final de la partida. Las actualizaciones que llegan desde los
 * hilos del modelo se ejecutan siempre con {@link Platform#runLater(Runnable)}.
 * <p>
 * También conecta los clics de las cartas del humano mediante
 * {@link CardClickAdapter}, controla el clic en el mazo y usa
 * {@link IAlertBox} para los avisos de eliminación y del ganador.
 *
 * @author Juan Manuel Cadena
 * @version 1.0
 */
public class GameController implements IGameObserver {

    /** Índice del jugador humano. */
    private static final int HUMAN_INDEX = 0;

    /** Cantidad máxima de jugadores (humano + tres máquinas). */
    private static final int MAX_PLAYERS = 4;

    /** Clase CSS de una carta jugable. */
    private static final String PLAYABLE = "playable";

    /** Clase CSS de una carta no jugable o deshabilitada. */
    private static final String NOT_PLAYABLE = "not-playable";

    /** Clase CSS del jugador que tiene el turno. */
    private static final String CURRENT_TURN = "current-turn";

    /** Clase CSS de un jugador eliminado. */
    private static final String ELIMINATED = "eliminated";

    /** Clase CSS que resalta el mazo cuando se puede tomar una carta. */
    private static final String DRAWABLE = "drawable";

    /** Etiqueta con el turno actual. */
    @FXML
    private Label turnLabel;

    /** Etiqueta con el cronómetro de la partida. */
    @FXML
    private Label timerLabel;

    /** Contenedor de la primera máquina (arriba). */
    @FXML
    private VBox machine1Pane;

    /** Contenedor de la segunda máquina (izquierda). */
    @FXML
    private VBox machine2Pane;

    /** Contenedor de la tercera máquina (derecha). */
    @FXML
    private VBox machine3Pane;

    /** Contenedor lateral de la segunda máquina. */
    @FXML
    private VBox machine2Container;

    /** Contenedor lateral de la tercera máquina. */
    @FXML
    private VBox machine3Container;

    /** Nombre visible de la primera máquina. */
    @FXML
    private Label machine1Name;

    /** Nombre visible de la segunda máquina. */
    @FXML
    private Label machine2Name;

    /** Nombre visible de la tercera máquina. */
    @FXML
    private Label machine3Name;

    /** Cartas boca abajo de la primera máquina. */
    @FXML
    private HBox machine1Cards;

    /** Cartas boca abajo de la segunda máquina. */
    @FXML
    private HBox machine2Cards;

    /** Cartas boca abajo de la tercera máquina. */
    @FXML
    private HBox machine3Cards;

    /** Mazo boca abajo; al hacer clic se toma una carta. */
    @FXML
    private CardView deckCardView;

    /** Carta visible de la mesa. */
    @FXML
    private CardView tableCardView;

    /** Contador de cartas que quedan en el mazo. */
    @FXML
    private Label deckCounterLabel;

    /** Contenedor del mazo, usado para resaltarlo cuando se puede tomar. */
    @FXML
    private VBox deckPane;

    /** Suma actual de la mesa. */
    @FXML
    private Label sumLabel;

    /** Contenedor del jugador humano. */
    @FXML
    private VBox humanPane;

    /** Nombre visible del jugador humano. */
    @FXML
    private Label humanName;

    /** Mano del jugador humano, boca arriba. */
    @FXML
    private HBox humanHand;

    /** Texto de ayuda para el jugador. */
    @FXML
    private Label hintLabel;

    /** Modelo del juego. */
    private IGame game;

    /** Caja de alertas reutilizable. */
    private IAlertBox alertBox;

    /** Ventana de la partida. */
    private Stage stage;

    /** Cantidad de máquinas de la partida actual. */
    private int machines = 1;

    /** Indica si el humano ya jugó y debe tomar una carta del mazo. */
    private boolean awaitingDraw;

    /** Indica si la partida terminó. */
    private boolean gameEnded;

    /** Indica si el controlador sigue activo y puede actualizar la vista. */
    private boolean active;

    /** Indica si el jugador eligió salir del juego. */
    private boolean exitRequested;

    /** Evita mostrar varias veces la alerta del mismo jugador eliminado. */
    private final boolean[] eliminationNotified = new boolean[MAX_PLAYERS];

    /**
     * Constructor sin argumentos requerido por {@code FXMLLoader}.
     */
    public GameController() {
    }

    /**
     * Se ejecuta al cargar el FXML y conecta el clic del mazo.
     */
    @FXML
    private void initialize() {
        deckCardView.setOnMouseClicked(event -> handleDeckClick());
    }

    /**
     * Inicia una partida y conecta el controlador con el modelo.
     * <p>
     * Si el controlador ya tenía una partida, primero detiene sus hilos para
     * no dejar procesos de la partida anterior.
     *
     * @param owner    ventana que mostrará la partida
     * @param machines cantidad de máquinas (1 a 3)
     * @throws IllegalArgumentException si {@code machines} no está entre 1 y 3
     */
    public void startGame(Stage owner, int machines) {
        if (machines < 1 || machines > 3) {
            throw new IllegalArgumentException(
                    "Debe haber entre 1 y 3 máquinas");
        }

        this.stage = owner;
        this.alertBox = new AlertBox(owner);
        this.machines = machines;

        if (game == null) {
            game = new Game();
            game.addObserver(this);
        } else if (game instanceof Game) {
            ((Game) game).stop();
        }

        active = true;
        configureMachines();
        resetUiState();
        game.start(machines);
    }

    /**
     * Detiene la partida y sus hilos. Se llama al cerrar la ventana o salir.
     */
    public void shutdown() {
        active = false;
        gameEnded = true;
        if (game instanceof Game) {
            ((Game) game).stop();
        }
    }

    /**
     * Indica si el jugador eligió salir del juego.
     *
     * @return {@code true} si se debe cerrar la aplicación
     */
    public boolean isExitRequested() {
        return exitRequested;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void onTableChanged(Card top, int sum) {
        Platform.runLater(() -> {
            if (!active) {
                return;
            }
            tableCardView.showCard(top);
            sumLabel.setText("Suma: " + sum);
            updateDeckCounter();
            updateHumanCardStyles();
        });
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void onHandChanged(int playerIndex) {
        Platform.runLater(() -> {
            if (!active) {
                return;
            }
            if (playerIndex == HUMAN_INDEX) {
                renderHumanHand();
            } else {
                renderMachineHand(playerIndex);
            }
            updateDeckCounter();
        });
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void onTurnChanged(int playerIndex) {
        Platform.runLater(() -> {
            if (!active) {
                return;
            }

            if (playerIndex == HUMAN_INDEX) {
                awaitingDraw = false;
            }

            turnLabel.setText("Turno: " + playerDisplayName(playerIndex));
            updateCurrentTurnStyle(playerIndex);
            updateHumanCardStyles();
            updateDeckInteraction();

            if (!gameEnded) {
                if (playerIndex == HUMAN_INDEX) {
                    hintLabel.setText("Selecciona una carta jugable.");
                } else {
                    hintLabel.setText("Turno de la "
                            + playerDisplayName(playerIndex).toLowerCase()
                            + "...");
                }
            }
        });
    }

    /**
     * Marca al jugador eliminado y muestra el aviso correspondiente.
     * <p>
     * Si el humano queda eliminado, las máquinas siguen jugando y el aviso
     * del ganador se muestra al terminar la partida. Para no acumular
     * diálogos mientras el humano observa, las eliminaciones de las máquinas
     * no abren otra alerta cuando el humano ya fue eliminado.
     */
    @Override
    public void onPlayerEliminated(int playerIndex) {
        Platform.runLater(() -> {
            if (!active || playerIndex < 0 || playerIndex >= MAX_PLAYERS) {
                return;
            }
            if (eliminationNotified[playerIndex]) {
                return;
            }

            eliminationNotified[playerIndex] = true;
            setEliminatedStyle(playerIndex, true);
            updateHumanCardStyles();

            if (playerIndex == HUMAN_INDEX) {
                hintLabel.setText(
                        "Quedaste eliminado. Las máquinas siguen jugando.");
                if (machines > 1) {
                    alertBox.showHumanEliminated();
                }
            } else if (!eliminationNotified[HUMAN_INDEX]) {
                alertBox.showPlayerEliminated(playerIndex);
            }
        });
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void onGameOver(int winnerIndex) {
        Platform.runLater(() -> {
            if (!active || gameEnded) {
                return;
            }

            gameEnded = true;
            awaitingDraw = false;
            updateCurrentTurnStyle(winnerIndex);
            updateHumanCardStyles();
            updateDeckInteraction();
            hintLabel.setText("Fin de la partida.");

            IAlertBox.GameOverChoice choice = alertBox.showWinner(winnerIndex);

            if (choice == IAlertBox.GameOverChoice.PLAY_AGAIN) {
                resetUiState();
                game.start(machines);
            } else {
                exitRequested = true;
                shutdown();
                if (stage != null) {
                    stage.close();
                }
                Platform.exit();
            }
        });
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void onTimeChanged(String time) {
        Platform.runLater(() -> {
            if (!active) {
                return;
            }
            timerLabel.setText(time);
        });
    }

    /**
     * Muestra u oculta las máquinas según la cantidad elegida.
     */
    private void configureMachines() {
        setVisible(machine1Pane, machines >= 1);
        setVisible(machine2Container, machines >= 2);
        setVisible(machine3Container, machines >= 3);

        machine1Name.setText("Máquina 1");
        machine2Name.setText("Máquina 2");
        machine3Name.setText("Máquina 3");
    }

    /**
     * Cambia la visibilidad y la administración de un nodo.
     *
     * @param node    nodo a cambiar
     * @param visible nuevo estado de visibilidad
     */
    private void setVisible(Node node, boolean visible) {
        node.setVisible(visible);
        node.setManaged(visible);
    }

    /**
     * Deja la interfaz lista para una partida nueva.
     */
    private void resetUiState() {
        awaitingDraw = false;
        gameEnded = false;
        exitRequested = false;

        for (int i = 0; i < eliminationNotified.length; i++) {
            eliminationNotified[i] = false;
            setEliminatedStyle(i, false);
        }

        updateCurrentTurnStyle(-1);

        humanHand.getChildren().clear();
        machine1Cards.getChildren().clear();
        machine2Cards.getChildren().clear();
        machine3Cards.getChildren().clear();

        tableCardView.showBack();
        deckCardView.showBack();
        deckCardView.setCursor(Cursor.DEFAULT);
        toggleStyleClass(deckPane, DRAWABLE, false);
        sumLabel.setText("Suma: 0");
        deckCounterLabel.setText("52 cartas");
        turnLabel.setText("Turno: Tú");
        timerLabel.setText("00:00");
        hintLabel.setText("Preparando la partida...");
    }

    /**
     * Dibuja la mano del humano y conecta el clic de cada carta.
     */
    private void renderHumanHand() {
        humanHand.getChildren().clear();
        if (game == null) {
            return;
        }

        List<Card> hand = game.getHumanHand();
        for (int i = 0; i < hand.size(); i++) {
            CardView view = new CardView(hand.get(i));
            view.setPickOnBounds(true);

            final int index = i;
            view.setOnMouseClicked(new CardClickAdapter() {
                @Override
                protected void onCardClicked(MouseEvent event) {
                    handleHumanCardClick(index);
                }
            });

            humanHand.getChildren().add(view);
        }

        updateHumanCardStyles();
    }

    /**
     * Dibuja las cartas boca abajo de una máquina.
     *
     * @param playerIndex índice de la máquina (1 a 3)
     */
    private void renderMachineHand(int playerIndex) {
        HBox target = machineHand(playerIndex);
        if (target == null || game == null) {
            return;
        }

        target.getChildren().clear();
        int handSize = game.getMachineHandSize(playerIndex);
        for (int i = 0; i < handSize; i++) {
            target.getChildren().add(new CardView());
        }
    }

    /**
     * Juega la carta del humano en la posición indicada.
     *
     * @param handIndex posición de la carta en la mano
     */
    private void handleHumanCardClick(int handIndex) {
        if (!isHumanTurn() || awaitingDraw || gameEnded) {
            return;
        }

        try {
            game.playHumanCard(handIndex);
            awaitingDraw = true;
            updateHumanCardStyles();
            updateDeckInteraction();
            hintLabel.setText("Ahora toma una carta del mazo.");
        } catch (InvalidCardPlayException e) {
            alertBox.showError("Jugada inválida",
                    "Esa carta pasa de 50. Elige otra carta.");
        } catch (IllegalStateException e) {
            alertBox.showError("No se puede jugar", e.getMessage());
        }
    }

    /**
     * Toma una carta del mazo cuando el humano ya jugó y es su turno.
     */
    private void handleDeckClick() {
        if (!isHumanTurn() || gameEnded) {
            return;
        }

        if (!awaitingDraw) {
            alertBox.showInfo("Toma una carta",
                    "Primero debes jugar una carta de tu mano.");
            return;
        }

        try {
            game.humanDrawCard();
            awaitingDraw = false;
            updateHumanCardStyles();
            updateDeckInteraction();
            hintLabel.setText("Turno de la máquina...");
        } catch (IllegalStateException e) {
            alertBox.showError("No puedes tomar carta", e.getMessage());
        }
    }

    /**
     * Indica si el humano puede interactuar en este momento.
     *
     * @return {@code true} si es el turno del humano y sigue vivo
     */
    private boolean isHumanTurn() {
        return active && game != null && !gameEnded
                && game.getCurrentPlayerIndex() == HUMAN_INDEX
                && !game.isEliminated(HUMAN_INDEX);
    }

    /**
     * Actualiza las clases CSS de las cartas de la mano del humano.
     */
    private void updateHumanCardStyles() {
        if (game == null) {
            return;
        }

        int sum = game.getTableSum();
        boolean interactive = isHumanTurn() && !awaitingDraw;

        for (Node node : humanHand.getChildren()) {
            if (!(node instanceof CardView)) {
                continue;
            }
            CardView view = (CardView) node;
            Card card = view.getCard();
            boolean playable = interactive && card != null
                    && card.canBePlayedOn(sum);

            view.getStyleClass().removeAll(PLAYABLE, NOT_PLAYABLE);
            view.getStyleClass().add(playable ? PLAYABLE : NOT_PLAYABLE);
        }
    }

    /**
     * Actualiza el cursor y el resaltado del mazo según si se puede tomar una
     * carta.
     */
    private void updateDeckInteraction() {
        boolean canDraw = isHumanTurn() && awaitingDraw && !gameEnded;
        deckCardView.setCursor(canDraw ? Cursor.HAND : Cursor.DEFAULT);
        toggleStyleClass(deckPane, DRAWABLE, canDraw);
    }

    /**
     * Actualiza el contador de cartas del mazo.
     */
    private void updateDeckCounter() {
        if (game == null) {
            return;
        }
        int size = game.getDeckSize();
        deckCounterLabel.setText(size == 1 ? "1 carta" : size + " cartas");
    }

    /**
     * Marca visualmente al jugador que tiene el turno.
     *
     * @param playerIndex índice del jugador; {@code -1} quita la marca
     */
    private void updateCurrentTurnStyle(int playerIndex) {
        for (int i = 0; i < MAX_PLAYERS; i++) {
            Node pane = playerPane(i);
            if (pane != null) {
                pane.getStyleClass().remove(CURRENT_TURN);
            }
        }

        Node activePane = playerPane(playerIndex);
        if (activePane != null) {
            activePane.getStyleClass().add(CURRENT_TURN);
        }
    }

    /**
     * Marca o desmarca visualmente a un jugador eliminado. Al marcarlo también
     * se le quita el resaltado de turno, porque un jugador eliminado ya no
     * juega.
     *
     * @param playerIndex índice del jugador
     * @param eliminated  {@code true} si quedó eliminado
     */
    private void setEliminatedStyle(int playerIndex, boolean eliminated) {
        Node pane = playerPane(playerIndex);
        Label name = playerNameLabel(playerIndex);

        if (pane != null) {
            toggleStyleClass(pane, ELIMINATED, eliminated);
            if (eliminated) {
                pane.getStyleClass().remove(CURRENT_TURN);
            }
        }
        if (name != null) {
            toggleStyleClass(name, ELIMINATED, eliminated);
        }
    }

    /**
     * Agrega o quita una clase CSS de un nodo.
     *
     * @param node  nodo a modificar
     * @param style clase CSS
     * @param add   {@code true} para agregarla, {@code false} para quitarla
     */
    private void toggleStyleClass(Node node, String style, boolean add) {
        node.getStyleClass().remove(style);
        if (add) {
            node.getStyleClass().add(style);
        }
    }

    /**
     * Devuelve el nombre visible de un jugador.
     *
     * @param playerIndex índice del jugador
     * @return "Tú" para el humano o "Máquina n"
     */
    private String playerDisplayName(int playerIndex) {
        if (playerIndex == HUMAN_INDEX) {
            return "Tú";
        }
        if (playerIndex > 0) {
            return "Máquina " + playerIndex;
        }
        return "Jugador";
    }

    /**
     * Devuelve el contenedor de un jugador.
     *
     * @param playerIndex índice del jugador
     * @return contenedor, o {@code null} si el índice no existe
     */
    private Node playerPane(int playerIndex) {
        switch (playerIndex) {
            case 0:
                return humanPane;
            case 1:
                return machine1Pane;
            case 2:
                return machine2Pane;
            case 3:
                return machine3Pane;
            default:
                return null;
        }
    }

    /**
     * Devuelve la etiqueta con el nombre de un jugador.
     *
     * @param playerIndex índice del jugador
     * @return etiqueta, o {@code null} si el índice no existe
     */
    private Label playerNameLabel(int playerIndex) {
        switch (playerIndex) {
            case 0:
                return humanName;
            case 1:
                return machine1Name;
            case 2:
                return machine2Name;
            case 3:
                return machine3Name;
            default:
                return null;
        }
    }

    /**
     * Devuelve el contenedor de cartas de una máquina.
     *
     * @param playerIndex índice de la máquina (1 a 3)
     * @return contenedor, o {@code null} si el índice no existe
     */
    private HBox machineHand(int playerIndex) {
        switch (playerIndex) {
            case 1:
                return machine1Cards;
            case 2:
                return machine2Cards;
            case 3:
                return machine3Cards;
            default:
                return null;
        }
    }
}
