package pl.warcaby.common.protocol.clientevents;

import pl.warcaby.common.protocol.NetworkEvent;

public sealed interface ClientEvent extends NetworkEvent
    permits CreateRoomEvent, JoinRoomEvent, LeaveRoomEvent, MakeMoveEvent, PlayerDisconnectEvent, SetPlayerReadyEvent, PlayerResigneEvent {}
