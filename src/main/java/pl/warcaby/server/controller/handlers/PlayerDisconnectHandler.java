package pl.warcaby.server.controller.handlers;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;

import pl.warcaby.server.controller.AbstractEventHandler;
import pl.warcaby.common.protocol.clientevents.PlayerDisconnectEvent;
import pl.warcaby.server.controller.session.ClientSession;

public class PlayerDisconnectHandler extends AbstractEventHandler {
    private final List<Consumer<ClientSession>> disconnectListeners = new CopyOnWriteArrayList<>();

    public PlayerDisconnectHandler() {
        super(PlayerDisconnectEvent.class);
    }

    public void addDisconnectListener(Consumer<ClientSession> listener) {
        if (listener != null) {
            disconnectListeners.add(listener);
        }
    }

    public void handle(ClientSession session, PlayerDisconnectEvent event) {
        disconnectListeners.forEach(listener -> listener.accept(session));
    }
}
