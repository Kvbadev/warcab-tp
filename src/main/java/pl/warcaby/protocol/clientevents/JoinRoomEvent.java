package pl.warcaby.protocol.clientevents;

import pl.warcaby.protocol.ClientEvent;

public record JoinRoomEvent(String roomId) implements ClientEvent {}
