package pl.warcaby.client.room;

import java.util.Optional;

public interface RoomCommands {
    void requestCreateRoom();
    void requestJoinRoom(String roomId);
    void requestSetReady(boolean isReady);
    void requestLeaveRoom();

    Optional<ClientRoomState> getCurrentRoom();
}
