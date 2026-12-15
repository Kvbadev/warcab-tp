package pl.warcaby.common.protocol.serverevents;

public record PlayerReadySetEvent(String playerId, boolean isReady) implements ServerEvent {}
