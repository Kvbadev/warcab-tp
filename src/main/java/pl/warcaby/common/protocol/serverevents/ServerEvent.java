package pl.warcaby.common.protocol.serverevents;

import pl.warcaby.common.protocol.NetworkEvent;

public sealed interface ServerEvent extends NetworkEvent
    permits ErrorEvent, GameStartedEvent, MoveMadeEvent, PlayerReadySetEvent, PlayerResignedEvent, RoomCreatedEvent, RoomJoinedEvent, PlayerLeftEvent {}
