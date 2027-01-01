package pl.warcaby.client.controller;

import pl.warcaby.common.protocol.clientevent.ClientEvent;

public interface EventSender {
    void send(ClientEvent event);
}
