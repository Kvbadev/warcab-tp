package pl.warcaby.controller;

import pl.warcaby.protocol.ClientEvent;

public interface EventHandler {
    Class<? extends ClientEvent> supportedEventType();
    void handle(String sessionId, ClientEvent event);
}
