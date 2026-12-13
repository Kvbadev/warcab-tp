package pl.warcaby.controller;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import pl.warcaby.protocol.ClientEvent;
import pl.warcaby.protocol.NetworkEvent;

public class EventRouter {
    private final Map<Class<? extends ClientEvent>, EventHandler> handlers = new ConcurrentHashMap<>();

    public void registerHandlers(List<EventHandler> handlerList) {
        for (EventHandler handler : handlerList) {
            Class<? extends ClientEvent> type = handler.supportedMessageType();
            if (handlers.putIfAbsent(type, handler) != null) {
                throw new IllegalStateException("Duplicate handler: " + type.getSimpleName());
            }
        }
    }

    public void route(String sessionId, NetworkEvent message) {
        EventHandler handler = handlers.get(message.getClass());
        if (handler == null) {
            throw new IllegalStateException("No handler for: " + message.getClass().getSimpleName());
        }
        handler.handle(sessionId, (ClientEvent) message);
    }
}
