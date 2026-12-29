package pl.warcaby.server.controller;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

import pl.warcaby.common.protocol.clientevents.ClientEvent;
import pl.warcaby.server.controller.session.ClientSession;

public class EventRouter {
    private final Map<Class<? extends ClientEvent>, List<EventHandler>> handlers = new ConcurrentHashMap<>();

    public void register(EventHandler handler) {
        handlers.computeIfAbsent(handler.supportedEventType(), k -> new CopyOnWriteArrayList<>()).add(handler);
    }

    public void registerAll(List<EventHandler> handlerList) {
        for (EventHandler handler : handlerList) {
            handlers.computeIfAbsent(handler.supportedEventType(), k -> new CopyOnWriteArrayList<>()).add(handler);
        }
    }

    public void route(ClientSession session, ClientEvent event) {
        List<EventHandler> matchedHandlers = handlers.get(event.getClass());
        if (matchedHandlers == null) {
            throw new IllegalStateException("No handler for: " + event.getClass().getSimpleName());
        }

        for (EventHandler handler : matchedHandlers) {
            System.out.println("handling: " + handler.getClass().getSimpleName());
            handler.handle(session, event);
        }
    }
}
