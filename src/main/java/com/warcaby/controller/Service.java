package com.warcaby.controller;

import java.util.List;

public interface Service {
    List<MessageHandler> handlers();

    default void onPlayerDisconnect(String sessionId) {
        // No action by default
    }
}
