package pl.warcaby.server.controller;

import java.util.Collection;

import pl.warcaby.common.protocol.serverevents.ServerEvent;
import pl.warcaby.server.controller.session.Session;

public interface EventSender {
    void sendTo(Session session, ServerEvent event);
    void sendTo(Collection<? extends Session> sessions, ServerEvent event);
}
