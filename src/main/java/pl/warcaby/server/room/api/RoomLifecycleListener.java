package pl.warcaby.server.room.api;

import pl.warcaby.common.model.PlayerId;
import pl.warcaby.common.model.RoomId;

public interface RoomLifecycleListener {
    default void onGameStarted(RoomSnapshot room) {}
    default void onPlayerReadySet(RoomSnapshot room, PlayerId playerId, boolean isReady) {}
    default void onPlayerLeft(RoomSnapshot room, PlayerId playerId) {}
    default void onRoomClosed(RoomId roomId) {}
}
