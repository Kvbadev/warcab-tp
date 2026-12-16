package pl.warcaby.client.game;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.CopyOnWriteArrayList;

import pl.warcaby.client.controller.EventHandler;
import pl.warcaby.client.controller.EventSender;
import pl.warcaby.client.controller.Service;
import pl.warcaby.client.game.handlers.GameEndedHandler;
import pl.warcaby.client.game.handlers.GameStartedHandler;
import pl.warcaby.client.game.handlers.MoveMadeHandler;
import pl.warcaby.common.model.Color;
import pl.warcaby.common.model.GameMove;
import pl.warcaby.common.protocol.clientevents.MakeMoveEvent;
import pl.warcaby.common.protocol.clientevents.PlayerResigneEvent;

public class GameClientService implements Service, GameCommands {
    private final EventSender eventSender;
    private final List<GameLifecycleListener> lifecycleListeners = new CopyOnWriteArrayList<>();

    private volatile GameViewListener viewListener = new GameViewListener() {};
    private volatile ClientGameState currentState;
    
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
        if (currentState == null) {
            throw new IllegalStateException("Game has not started yet");
        }
        if (!currentState.isMyTurn()) {
            throw new IllegalStateException("You are not on move");
        }
        eventSender.send(new MakeMoveEvent(gameMove));
    }

    public void requestResign() {
        if (currentState != null) {
            eventSender.send(new PlayerResigneEvent());
        }
    }

    public synchronized void onGameStarted(Color assignedColor) {
        this.currentState = ClientGameState.started(assignedColor);
        lifecycleListeners.forEach(listener -> listener.onGameStarted(assignedColor));
        viewListener.onGameChanged();
    }

    public synchronized void onMoveMade(GameMove move, Color nextTurn) {
        if (currentState == null) {
            return;
        }
        this.currentState = currentState.withMoveMade(move, nextTurn);
        viewListener.onGameChanged();
    }

    public synchronized void onGameEnded(String reason) {
        this.currentState = null;
        lifecycleListeners.forEach(listener -> listener.onGameEnded(reason));
        viewListener.onGameEnded(reason);
    }

    public void onError(String errorMessage) {
        System.out.println(errorMessage);
    }

    public Optional<ClientGameState> getCurrentGame() {
        return Optional.of(currentState);
    }
}
