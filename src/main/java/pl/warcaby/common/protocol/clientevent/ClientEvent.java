package pl.warcaby.common.protocol.clientevent;

import pl.warcaby.common.protocol.NetworkEvent;

public sealed interface ClientEvent extends NetworkEvent
    permits CreateRoomEvent, JoinRoomEvent, LeaveRoomEvent, MakeMoveEvent, PlayerDisconnectEvent, SetPlayerReadyEvent, PlayerResigneEvent {}
