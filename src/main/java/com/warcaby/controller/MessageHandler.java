package com.warcaby.controller;

import com.warcaby.protocol.ClientMessage;

public interface MessageHandler {
    Class<? extends ClientMessage> supportedMessageType();
    void handle(String sessionId, ClientMessage message);
}
