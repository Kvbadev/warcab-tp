package com.warcaby.controller;

import com.warcaby.network.ChannelContext;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class SessionRegistry {
    private final Map<String, ChannelContext> sessions = new ConcurrentHashMap<>();

    public String register(ChannelContext context) {
        String sessionId = UUID.randomUUID().toString();
        context.setSessionId(sessionId);
        sessions.put(sessionId, context);
        return sessionId;
    }

    public Optional<ChannelContext> find(String sessionId) {
        return Optional.ofNullable(sessions.get(sessionId));
    }

    public String unregister(ChannelContext context) {
        String sessionId = context.getSessionId();
        if (sessionId != null) {
            sessions.remove(sessionId);
        }
        return sessionId;
    }
}
