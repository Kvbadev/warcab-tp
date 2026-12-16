package pl.warcaby.client.controller;

import pl.warcaby.common.protocol.clientevents.ClientEvent;

public interface EventSender {
    void send(ClientEvent event);
}
