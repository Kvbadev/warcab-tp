package pl.warcaby.common.protocol.serverevents;

import pl.warcaby.common.model.Color;
import pl.warcaby.common.model.GameMove;

public record MoveMadeEvent(GameMove move, Color nextTurn) implements ServerEvent {}
