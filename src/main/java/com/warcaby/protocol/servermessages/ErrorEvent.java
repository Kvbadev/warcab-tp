package com.warcaby.protocol.servermessages;

import com.warcaby.protocol.ServerMessage;

public record ErrorEvent(String message) implements ServerMessage {}
