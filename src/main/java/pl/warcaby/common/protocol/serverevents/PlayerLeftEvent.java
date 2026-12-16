package pl.warcaby.common.protocol.serverevents;

public record PlayerLeftEvent(String playerId) implements ServerEvent {}
