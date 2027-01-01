package pl.warcaby.common.protocol.serverevent;

public record PlayerLeftEvent(String playerId) implements ServerEvent {}
