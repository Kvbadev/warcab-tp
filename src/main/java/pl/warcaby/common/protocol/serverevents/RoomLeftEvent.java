package pl.warcaby.common.protocol.serverevents;

public record RoomLeftEvent(String playerId) implements ServerEvent {}
