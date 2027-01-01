package pl.warcaby.common.protocol.serverevent;

import pl.warcaby.common.model.Color;

public record GameStartedEvent(Color playerColor, Color firstTurn) implements ServerEvent {}
