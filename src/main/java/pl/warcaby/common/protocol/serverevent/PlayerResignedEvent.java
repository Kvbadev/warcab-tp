package pl.warcaby.common.protocol.serverevent;

public record PlayerResignedEvent(String playerId) implements ServerEvent {}
