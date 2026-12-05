package com.example.cincuentazo.model.game;

import com.example.cincuentazo.model.card.Card;
import com.example.cincuentazo.model.deck.Deck;
import com.example.cincuentazo.model.deck.Table;
import com.example.cincuentazo.model.exceptions.EmptyDeckException;
import com.example.cincuentazo.model.exceptions.InvalidCardPlayException;
import com.example.cincuentazo.model.player.*;
import com.example.cincuentazo.model.threads.MachineTurnThread;
import com.example.cincuentazo.model.threads.GameClockThread;

import javafx.application.Platform;
import java.util.ArrayList;
import java.util.List;

/**
 * Fachada del motor de Cincuentazo. Administra jugadores, mazo, mesa, turnos, observadores e hilos.
 */
public class Game implements IGame {

    private Deck deck;
    private Table table;

    private final List<Player> players = new ArrayList<>();
    private final List<IGameObserver> observers = new ArrayList<>();

    private int currentPlayerIndex;
    private boolean waitingForDraw;
    private boolean gameOver;
    private MachineTurnThread machineTurnThread;
    private GameClockThread gameClockThread;
    private final Deck predefinedDeck;
    private final boolean threadsEnabled;
    /**
     * Crea un motor normal con los hilos habilitados.
     */
    public Game() {
        this.predefinedDeck = null;
        this.threadsEnabled = true;
        this.deck = new Deck();
        this.table = new Table();
    }

    /**
     * Crea un motor de prueba sin hilos. El mazo recibido se consume directamente; usar una instancia por partida.
     *
     * @param predefinedDeck mazo ordenado para la prueba
     */
    public Game(Deck predefinedDeck) {
        this.predefinedDeck = predefinedDeck;
        this.threadsEnabled = false;
        this.deck = predefinedDeck;
        this.table = new Table();
    }

    /**
     * Inicia una partida, reparte cuatro cartas por jugador y coloca la carta inicial.
     *
     * @param machines número de máquinas, entre 1 y 3
     * @throws IllegalArgumentException si el número de máquinas está fuera del rango
     */
    @Override
    public void start(int machines) {

        if (machines < 1 || machines > 3) {
            throw new IllegalArgumentException(
                    "Debe haber entre 1 y 3 máquinas");
        }
        stopMachineTurn();
        stopClock();
        deck = predefinedDeck == null
                ? new Deck()
                : predefinedDeck;
        table = new Table();

        players.clear();

        currentPlayerIndex = 0;
        waitingForDraw = false;
        gameOver = false;

        if (predefinedDeck == null) {
            deck.shuffle();
        }

        players.add(new HumanPlayer());

        for (int i = 0; i < machines; i++) {
            players.add(
                    new MachinePlayer(new SafestCardStrategy()));
        }

        for (Player player : players) {
            for (int i = 0; i < 4; i++) {
                player.addCard(deck.draw());
            }
        }

        table.placeInitialCard(deck.draw());
        notifyTableChanged();

        for (int i = 0; i < players.size(); i++) {
            notifyHandChanged(i);
        }

        if (threadsEnabled) {
            startClock();
        }

        checkCurrentTurn();
    }
    /**
     * Consulta las cartas del humano.
     *
     * @return copia de la mano humana
     */
    @Override
    public List<Card> getHumanHand() {
        return players.get(0).getHand();
    }

    /**
     * Consulta el tamaño de la mano de una máquina.
     *
     * @param machineIndex índice de la máquina, desde 1
     * @return número de cartas de la máquina
     */
    @Override
    public int getMachineHandSize(int machineIndex) {
        return players.get(machineIndex).getHandSize();
    }

    /**
     * Consulta la carta visible de la mesa.
     *
     * @return carta superior de la mesa
     */
    @Override
    public Card getTopCard() {
        return table.getTopCard();
    }

    /**
     * Consulta la suma acumulada.
     *
     * @return suma de la mesa
     */
    @Override
    public int getTableSum() {
        return table.getSum();
    }

    /**
     * Consulta las cartas disponibles en el mazo.
     *
     * @return cantidad de cartas restantes
     */
    @Override
    public int getDeckSize() {
        return deck.size();
    }

    /**
     * Consulta el índice del turno actual.
     *
     * @return índice del jugador en turno; cero representa al humano
     */
    @Override
    public int getCurrentPlayerIndex() {
        return currentPlayerIndex;
    }

    /**
     * Consulta si un jugador está eliminado.
     *
     * @param playerIndex índice del jugador
     * @return true si el jugador está eliminado
     */
    @Override
    public boolean isEliminated(int playerIndex) {
        return players.get(playerIndex).isEliminated();
    }
    /**
     * Registra un observador del juego.
     *
     * @param observer observador que recibirá notificaciones
     */
    @Override
    public void addObserver(IGameObserver observer) {
        observers.add(observer);
    }

    /**
     * Notifica la carta visible y la suma en el hilo de JavaFX.
     */
    private void notifyTableChanged() {
        Card top = table.getTopCard();
        int sum = table.getSum();

        for (IGameObserver observer : observers) {
            Platform.runLater(() ->
                    observer.onTableChanged(top, sum));
        }
    }

    /**
     * Notifica el cambio de mano en el hilo de JavaFX.
     *
     * @param playerIndex índice del jugador
     */
    private void notifyHandChanged(int playerIndex) {
        for (IGameObserver observer : observers) {
            Platform.runLater(() ->
                    observer.onHandChanged(playerIndex));
        }
    }

    /**
     * Notifica el turno actual en el hilo de JavaFX.
     */
    private void notifyTurnChanged() {
        int playerIndex = currentPlayerIndex;

        for (IGameObserver observer : observers) {
            Platform.runLater(() ->
                    observer.onTurnChanged(playerIndex));
        }
    }

    /**
     * Notifica la eliminación en el hilo de JavaFX.
     *
     * @param playerIndex índice del eliminado
     */
    private void notifyPlayerEliminated(int playerIndex) {
        for (IGameObserver observer : observers) {
            Platform.runLater(() ->
                    observer.onPlayerEliminated(playerIndex));
        }
    }

    /**
     * Notifica el ganador en el hilo de JavaFX.
     *
     * @param winnerIndex índice del ganador
     */
    private void notifyGameOver(int winnerIndex) {
        for (IGameObserver observer : observers) {
            Platform.runLater(() ->
                    observer.onGameOver(winnerIndex));
        }
    }

    /**
     * Notifica el tiempo en el hilo de JavaFX.
     *
     * @param time tiempo formateado
     */
    private void notifyTimeChanged(String time) {
        for (IGameObserver observer : observers) {
            Platform.runLater(() ->
                    observer.onTimeChanged(time));
        }
    }


    /**
     * Juega una carta del humano y deja pendiente el robo.
     *
     * @param handIndex índice de la carta en la mano
     * @throws InvalidCardPlayException si el índice o la jugada son inválidos
     * @throws IllegalStateException si no corresponde jugar una carta
     */
    @Override
    public void playHumanCard(int handIndex)
            throws InvalidCardPlayException {

        if (gameOver || currentPlayerIndex != 0) {
            throw new IllegalStateException(
                    "No es el turno del humano");
        }

        if (waitingForDraw) {
            throw new IllegalStateException(
                    "Primero debes tomar una carta");
        }

        Player human = players.get(0);

        if (handIndex < 0 || handIndex >= human.getHandSize()) {
            throw new InvalidCardPlayException(
                    "Indice de carta inválido");
        }

        Card card = human.getHand().get(handIndex);

        table.play(card);
        human.removeCard(handIndex);

        waitingForDraw = true;

        notifyTableChanged();
        notifyHandChanged(0);
    }

    /**
     * Roba una carta después de jugar y avanza el turno.
     *
     * @throws IllegalStateException si no corresponde robar o no hay cartas disponibles
     */
    @Override
    public void humanDrawCard() {

        if (gameOver || currentPlayerIndex != 0) {
            throw new IllegalStateException(
                    "No es el turno del humano");
        }

        if (!waitingForDraw) {
            throw new IllegalStateException(
                    "Primero debes jugar una carta");
        }

        Player human = players.get(0);

        human.addCard(drawFromDeck());

        waitingForDraw = false;

        notifyHandChanged(0);

        advanceTurn();
    }
    /**
     * Roba una carta y recicla la mesa salvo su carta superior si el mazo está vacío.
     *
     * @return carta robada
     * @throws IllegalStateException si no hay cartas disponibles
     */
    private Card drawFromDeck() {

        if (deck.isEmpty()) {
            deck.refillFrom(table.takeAllButTop());
        }

        try {
            return deck.draw();

        } catch (EmptyDeckException e) {
            throw new IllegalStateException(
                    "No hay cartas disponibles para robar", e);
        }
    }
    /**
     * Avanza al siguiente jugador activo y comprueba su turno.
     */
    private void advanceTurn() {

        if (gameOver || checkWinner()) {
            return;
        }

        do {
            currentPlayerIndex =
                    (currentPlayerIndex + 1) % players.size();

        } while (players.get(currentPlayerIndex).isEliminated());

        waitingForDraw = false;

        checkCurrentTurn();
    }

    /**
     * Comprueba las jugadas disponibles, elimina jugadores sin opciones y activa el turno automático cuando corresponde.
     */
    private void checkCurrentTurn() {

        while (!gameOver) {

            Player player = players.get(currentPlayerIndex);

            if (player.hasPlayableCard(table.getSum())) {

                notifyTurnChanged();

                if (currentPlayerIndex != 0 && threadsEnabled) {
                    startMachineTurn();
                }

                return;
            }

            eliminatePlayer(currentPlayerIndex);

            if (checkWinner()) {
                return;
            }

            do {
                currentPlayerIndex =
                        (currentPlayerIndex + 1) % players.size();

            } while (players.get(currentPlayerIndex).isEliminated());
        }
    }
    /**
     * Devuelve la mano al fondo del mazo, marca al jugador eliminado y notifica el cambio.
     *
     * @param playerIndex índice del jugador eliminado
     */
    private void eliminatePlayer(int playerIndex) {

        Player player = players.get(playerIndex);

        deck.addToBottom(player.getHand());

        player.clearHand();
        player.setEliminated(true);

        notifyHandChanged(playerIndex);
        notifyPlayerEliminated(playerIndex);
    }
    /**
     * Finaliza la partida y detiene los hilos cuando queda un solo jugador activo.
     *
     * @return true si se detectó un ganador
     */
    private boolean checkWinner() {

        int activePlayers = 0;
        int winnerIndex = -1;

        for (int i = 0; i < players.size(); i++) {

            if (!players.get(i).isEliminated()) {
                activePlayers++;
                winnerIndex = i;
            }
        }

        if (activePlayers == 1) {

            gameOver = true;

            stopMachineTurn();
            stopClock();

            notifyGameOver(winnerIndex);

            return true;
        }

        return false;
    }
    /**
     * Ejecuta la jugada de la máquina actual mediante su estrategia, si corresponde.
     *
     * @throws IllegalStateException si la estrategia selecciona una jugada inválida
     */
    void playMachineCard() {

        if (gameOver || currentPlayerIndex == 0
                || waitingForDraw) {
            return;
        }

        MachinePlayer machine =
                (MachinePlayer) players.get(currentPlayerIndex);

        int cardIndex = machine.chooseCard(table.getSum());

        if (cardIndex < 0 || cardIndex >= machine.getHandSize()) {
            throw new IllegalStateException(
                    "La maquina no selecciona una carta valida");
        }

        Card card = machine.getHand().get(cardIndex);

        try {
            table.play(card);
            machine.removeCard(cardIndex);

            waitingForDraw = true;

            notifyTableChanged();
            notifyHandChanged(currentPlayerIndex);

        } catch (InvalidCardPlayException e) {
            throw new IllegalStateException(
                    "Jugada invalida de la maquina", e);
        }
    }

    /**
     * Roba una carta para la máquina actual y avanza el turno, si corresponde.
     */
    void machineDrawCard() {

        if (gameOver || currentPlayerIndex == 0
                || !waitingForDraw) {
            return;
        }

        Player machine = players.get(currentPlayerIndex);

        machine.addCard(drawFromDeck());

        waitingForDraw = false;

        notifyHandChanged(currentPlayerIndex);

        advanceTurn();
    }
    /**
     * Inicia el hilo de turno y programa sus acciones en JavaFX.
     */
    private void startMachineTurn() {

        stopMachineTurn();

        if (gameOver || currentPlayerIndex == 0) {
            return;
        }

        machineTurnThread = new MachineTurnThread(

                () -> {
                    Thread source = Thread.currentThread();

                    Platform.runLater(() -> {
                        if (machineTurnThread == source) {
                            playMachineCard();
                        }
                    });
                },

                () -> {
                    Thread source = Thread.currentThread();

                    Platform.runLater(() -> {
                        if (machineTurnThread == source) {
                            machineDrawCard();
                        }
                    });
                }
        );

        machineTurnThread.start();
    }

    /**
     * Interrumpe el hilo de turno y elimina su referencia.
     */
    private void stopMachineTurn() {

        if (machineTurnThread != null) {
            machineTurnThread.interrupt();
            machineTurnThread = null;
        }
    }
    /**
     * Marca la partida como finalizada y solicita detener ambos hilos.
     */
    public void stop() {

        gameOver = true;

        stopMachineTurn();
        stopClock();
    }
    /**
     * Inicia el cronómetro y programa sus notificaciones en JavaFX.
     */
    private void startClock() {

        stopClock();

        gameClockThread = new GameClockThread(time -> {

            Thread source = Thread.currentThread();

            Platform.runLater(() -> {

                if (gameClockThread == source && !gameOver) {
                    notifyTimeChanged(time);
                }
            });
        });

        gameClockThread.start();
    }

    /**
     * Solicita detener el cronómetro y elimina su referencia.
     */
    private void stopClock() {

        if (gameClockThread != null) {

            gameClockThread.stopRunning();
            gameClockThread = null;
        }
    }





}
