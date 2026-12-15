package pl.warcaby.common.protocol.serverevents;

public record PlayerResignedEvent(String playerId) implements ServerEvent {}
