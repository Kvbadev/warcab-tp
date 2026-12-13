package pl.warcaby.protocol.servermessages;

import pl.warcaby.protocol.ServerMessage;

public record ErrorEvent(String message) implements ServerMessage {}
