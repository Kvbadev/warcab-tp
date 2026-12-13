package com.warcaby.controller;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import com.warcaby.protocol.ClientMessage;
import com.warcaby.protocol.NetworkMessage;

public class MessageRouter {
    private final Map<Class<? extends ClientMessage>, MessageHandler> handlers = new ConcurrentHashMap<>();

    public void registerHandlers(List<MessageHandler> handlerList) {
        for (MessageHandler handler : handlerList) {
            Class<? extends ClientMessage> type = handler.supportedMessageType();
            if (handlers.putIfAbsent(type, handler) != null) {
                throw new IllegalStateException("Duplicate handler: " + type.getSimpleName());
            }
        }
    }

    public void route(String sessionId, NetworkMessage message) {
        MessageHandler handler = handlers.get(message.getClass());
        if (handler == null) {
            throw new IllegalStateException("No handler for: " + message.getClass().getSimpleName());
        }
        handler.handle(sessionId, (ClientMessage) message);
    }
}
