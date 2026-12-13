package pl.warcaby.controller;

import pl.warcaby.protocol.ClientEvent;

public interface EventHandler {
    Class<? extends ClientEvent> supportedMessageType();
    void handle(String sessionId, ClientEvent message);
}
