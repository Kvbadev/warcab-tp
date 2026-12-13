package pl.warcaby.controller;

import java.util.Collection;

import pl.warcaby.protocol.ServerMessage;

public interface MessageSender {
    void sendTo(String sessionId, ServerMessage message);
    void sendTo(Collection<String> sessionIds, ServerMessage message);
}
