package pl.warcaby.client.controller;

import pl.warcaby.common.protocol.serverevents.ServerEvent;

public interface EventHandler {
    Class<? extends ServerEvent> supportedEventType();
    void handle(ServerEvent event);
}
