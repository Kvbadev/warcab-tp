package pl.warcaby.controller;

import pl.warcaby.controller.session.ClientSession;
import pl.warcaby.protocol.ClientEvent;

public interface EventHandler {
    Class<? extends ClientEvent> supportedEventType();
    void handle(ClientSession session, ClientEvent event);
}
