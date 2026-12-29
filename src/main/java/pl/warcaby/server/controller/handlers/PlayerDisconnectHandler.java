package pl.warcaby.server.controller.handlers;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;

import pl.warcaby.server.controller.AbstractEventHandler;
import pl.warcaby.common.model.PlayerId;
import pl.warcaby.common.protocol.clientevents.PlayerDisconnectEvent;
import pl.warcaby.server.controller.session.ClientSession;

public class PlayerDisconnectHandler extends AbstractEventHandler {
    private final List<Consumer<PlayerId>> disconnectListeners = new CopyOnWriteArrayList<>();

    public PlayerDisconnectHandler() {
        super(PlayerDisconnectEvent.class);
    }

    public void addDisconnectListener(Consumer<PlayerId> listener) {
        if (listener != null) {
            disconnectListeners.add(listener);
        }
    }

    public void handle(ClientSession session, PlayerDisconnectEvent event) {
        PlayerId playerId = toPlayerId(session);
        for (Consumer<PlayerId> listener : disconnectListeners) {
            try {
                listener.accept(playerId);
            } catch (RuntimeException e) {
                System.err.println("Error in disconnect listener for player " + playerId.toString() + ": " + e.getMessage());
            }
        }
    }
}
