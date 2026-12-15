package pl.warcaby.server.room.api;

import pl.warcaby.server.controller.session.Session;

public interface RoomLifecycleListener {
    default void onAllPlayersReady(RoomSnapshot room) {}
    default void onPlayerLeft(RoomSnapshot room, Session player) {}
    default void onRoomClosed(RoomId roomId) {}
}
