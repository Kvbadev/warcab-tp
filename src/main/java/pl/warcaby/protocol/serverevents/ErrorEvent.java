package pl.warcaby.protocol.serverevents;

import pl.warcaby.protocol.ServerEvent;

public record ErrorEvent(String errorMessage) implements ServerEvent {}
