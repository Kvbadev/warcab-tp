package pl.warcaby.controller;

import java.util.List;

public interface Service {
    List<EventHandler> handlers();

    default void onPlayerDisconnect(String sessionId) {
        // No action by default
    }
}
