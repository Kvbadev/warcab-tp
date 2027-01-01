package pl.warcaby.common.protocol.serverevent;

public record RoomCreatedEvent(String roomId, String playerId) implements ServerEvent {}
