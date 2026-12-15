package pl.warcaby.common.protocol.clientevents;

public record JoinRoomEvent(String roomId) implements ClientEvent {}
