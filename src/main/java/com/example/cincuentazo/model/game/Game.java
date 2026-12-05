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
    public Game() {
        this.predefinedDeck = null;
        this.threadsEnabled = true;
        this.deck = new Deck();
        this.table = new Table();
    }

    public Game(Deck predefinedDeck) {
        this.predefinedDeck = predefinedDeck;
        this.threadsEnabled = false;
        this.deck = predefinedDeck;
        this.table = new Table();
    }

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
    @Override
    public List<Card> getHumanHand() {
        return players.get(0).getHand();
    }

    @Override
    public int getMachineHandSize(int machineIndex) {
        return players.get(machineIndex).getHandSize();
    }

    @Override
    public Card getTopCard() {
        return table.getTopCard();
    }

    @Override
    public int getTableSum() {
        return table.getSum();
    }

    @Override
    public int getDeckSize() {
        return deck.size();
    }

    @Override
    public int getCurrentPlayerIndex() {
        return currentPlayerIndex;
    }

    @Override
    public boolean isEliminated(int playerIndex) {
        return players.get(playerIndex).isEliminated();
    }
    @Override
    public void addObserver(IGameObserver observer) {
        observers.add(observer);
    }

    private void notifyTableChanged() {
        Card top = table.getTopCard();
        int sum = table.getSum();

        for (IGameObserver observer : observers) {
            Platform.runLater(() ->
                    observer.onTableChanged(top, sum));
        }
    }

    private void notifyHandChanged(int playerIndex) {
        for (IGameObserver observer : observers) {
            Platform.runLater(() ->
                    observer.onHandChanged(playerIndex));
        }
    }

    private void notifyTurnChanged() {
        int playerIndex = currentPlayerIndex;

        for (IGameObserver observer : observers) {
            Platform.runLater(() ->
                    observer.onTurnChanged(playerIndex));
        }
    }

    private void notifyPlayerEliminated(int playerIndex) {
        for (IGameObserver observer : observers) {
            Platform.runLater(() ->
                    observer.onPlayerEliminated(playerIndex));
        }
    }

    private void notifyGameOver(int winnerIndex) {
        for (IGameObserver observer : observers) {
            Platform.runLater(() ->
                    observer.onGameOver(winnerIndex));
        }
    }

    private void notifyTimeChanged(String time) {
        for (IGameObserver observer : observers) {
            Platform.runLater(() ->
                    observer.onTimeChanged(time));
        }
    }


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
                    "Índice de carta inválido");
        }

        Card card = human.getHand().get(handIndex);

        table.play(card);
        human.removeCard(handIndex);

        waitingForDraw = true;

        notifyTableChanged();
        notifyHandChanged(0);
    }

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
    private void eliminatePlayer(int playerIndex) {

        Player player = players.get(playerIndex);

        deck.addToBottom(player.getHand());

        player.clearHand();
        player.setEliminated(true);

        notifyHandChanged(playerIndex);
        notifyPlayerEliminated(playerIndex);
    }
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
                    "La máquina no seleccionó una carta válida");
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
                    "Jugada inválida de la máquina", e);
        }
    }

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

    private void stopMachineTurn() {

        if (machineTurnThread != null) {
            machineTurnThread.interrupt();
            machineTurnThread = null;
        }
    }
    public void stop() {

        gameOver = true;

        stopMachineTurn();
        stopClock();
    }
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

    private void stopClock() {

        if (gameClockThread != null) {

            gameClockThread.stopRunning();
            gameClockThread = null;
        }
    }





}