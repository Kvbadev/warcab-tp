package pl.warcaby.common.protocol.serverevent;

public record PlayerReadySetEvent(String playerId, boolean isReady) implements ServerEvent {}
