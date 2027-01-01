package pl.warcaby.common.protocol.clientevent;

public record JoinRoomEvent(String roomId) implements ClientEvent {}
