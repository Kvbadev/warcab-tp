package pl.warcaby.common.protocol.serverevents;

import pl.warcaby.common.model.Color;

public record GameStartedEvent(Color playerColor, Color firstTurn) implements ServerEvent {}
