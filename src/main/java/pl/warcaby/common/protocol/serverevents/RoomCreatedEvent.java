package pl.warcaby.common.protocol.serverevents;

public record RoomCreatedEvent(String roomId, String playerId) implements ServerEvent {}
