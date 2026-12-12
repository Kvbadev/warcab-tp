package com.warcaby.controller;

import com.warcaby.protocol.ClientMessage;;

public interface MessageHandler<T extends ClientMessage> {
    void handle(String sessionId, T message);
}
