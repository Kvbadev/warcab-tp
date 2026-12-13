package pl.warcaby.controller;

import java.util.Collection;

import pl.warcaby.protocol.ServerEvent;

public interface EventSender {
    void sendTo(String sessionId, ServerEvent message);
    void sendTo(Collection<String> sessionIds, ServerEvent message);
}
