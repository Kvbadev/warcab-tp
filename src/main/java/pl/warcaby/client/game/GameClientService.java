package pl.warcaby.client.game;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import pl.warcaby.client.controller.EventHandler;
import pl.warcaby.client.controller.EventSender;
import pl.warcaby.client.controller.Service;
import pl.warcaby.client.game.handlers.GameEndedHandler;
import pl.warcaby.client.game.handlers.GameStartedHandler;
import pl.warcaby.client.game.handlers.MoveMadeHandler;
import pl.warcaby.common.model.Board;
import pl.warcaby.common.model.Color;
import pl.warcaby.common.model.GameMove;
import pl.warcaby.common.protocol.clientevents.MakeMoveEvent;
import pl.warcaby.common.protocol.clientevents.PlayerResigneEvent;

public class GameClientService implements Service {
    private final EventSender eventSender;
    private final List<GameLifecycleListener> lifecycleListeners = new CopyOnWriteArrayList<>();

    private volatile GameViewListener viewListener = new GameViewListener() {};

    private Board board;
    private Color myColor;
    private Color currentTurn;

    public GameClientService(EventSender eventSender) {
        this.eventSender = eventSender;
    }

    public void addLifecycleListener(GameLifecycleListener listener) {
        lifecycleListeners.add(listener);
    }

    public void setViewListener(GameViewListener viewListener) {
        this.viewListener = (viewListener != null) ? viewListener : new GameViewListener() {};
    }

    @Override
    public List<EventHandler> getHandlers() {
        return List.of(
            new GameEndedHandler(this),
            new GameStartedHandler(this),
            new MoveMadeHandler(this)
        );
    }

    public void requestMove(GameMove gameMove) {
        eventSender.send(new MakeMoveEvent(gameMove));
    }

    public void requestResign() {
        eventSender.send(new PlayerResigneEvent());
    }

    public Board getBoard() {
        return board;
    }

    public Color getMyColor() {
        return myColor;
    }

    public Color getCurrentTurn() {
        return currentTurn;
    }

    public synchronized void onGameStarted(Color assignedColor, Color firstTurn) {
        this.myColor = assignedColor;
        this.currentTurn = firstTurn;
        this.board = Board.standardCheckerBoard();

        lifecycleListeners.forEach(listener -> listener.onGameStarted(assignedColor));
        viewListener.onGameChanged();
    }

    public synchronized void onMoveMade(GameMove move) {
        if (board == null) {
            return;
        }
        Board updatedBoard = board.copy();
        updatedBoard.move(move.fields());
        board = updatedBoard;
        currentTurn = currentTurn.next();
        viewListener.onGameChanged();
    }

    public synchronized void onGameEnded(String reason) {
        lifecycleListeners.forEach(listener -> listener.onGameEnded(reason));
        viewListener.onGameEnded(reason);
    }

    public void onError(String errorMessage) {
        System.out.println(errorMessage);
    }
}
