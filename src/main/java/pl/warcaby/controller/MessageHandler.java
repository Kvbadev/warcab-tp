package pl.warcaby.controller;

import pl.warcaby.protocol.ClientMessage;

public interface MessageHandler {
    Class<? extends ClientMessage> supportedMessageType();
    void handle(String sessionId, ClientMessage message);
}
