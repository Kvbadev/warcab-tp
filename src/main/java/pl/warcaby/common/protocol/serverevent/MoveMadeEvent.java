package pl.warcaby.common.protocol.serverevent;

import pl.warcaby.common.model.GameMove;

public record MoveMadeEvent(GameMove move) implements ServerEvent {}
