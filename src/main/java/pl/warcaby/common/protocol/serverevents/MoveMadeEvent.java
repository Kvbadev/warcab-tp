package pl.warcaby.common.protocol.serverevents;

import pl.warcaby.common.model.GameMove;

public record MoveMadeEvent(GameMove move) implements ServerEvent {}
