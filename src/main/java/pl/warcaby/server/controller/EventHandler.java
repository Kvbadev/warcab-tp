package pl.warcaby.server.controller;

import pl.warcaby.common.protocol.clientevents.ClientEvent;
import pl.warcaby.server.controller.session.ClientSession;

public interface EventHandler {
    Class<? extends ClientEvent> supportedEventType();
    void handle(ClientSession session, ClientEvent event);
}
