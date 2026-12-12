package com.warcaby.controller;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import com.warcaby.protocol.ClientMessage;

public class MessageRouter {
    private final Map<Class<? extends ClientMessage>, MessageHandler<? extends ClientMessage>> handlers = new ConcurrentHashMap<>();

    public <T extends ClientMessage> void route(String sessionId, T message) {
        MessageHandler<T> handler = (MessageHandler<T>) handlers.get(message.getClass());
        if (handler == null) {
            throw new IllegalStateException();
        }
        handler.handle(sessionId, message);
    }
}
