package pl.warcaby.controller.session;

import pl.warcaby.protocol.ServerEvent;

public interface Session {
    String getSessionId();
    void send(ServerEvent event);
}
