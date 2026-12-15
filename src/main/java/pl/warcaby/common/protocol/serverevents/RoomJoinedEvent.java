package pl.warcaby.common.protocol.serverevents;

public record RoomJoinedEvent(String roomId, String playerId) implements ServerEvent {}
