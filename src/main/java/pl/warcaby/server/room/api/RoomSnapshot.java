package pl.warcaby.server.room.api;

import java.util.List;
import java.util.Set;

import pl.warcaby.server.controller.session.Session;
import pl.warcaby.server.room.model.RoomState;

public record RoomSnapshot(
    RoomId id,
    RoomState state,
    List<Session> players,
    Set<String> readyPlayerIds
) {
    public boolean isFull() {
        return state == RoomState.FULL;
    }

    public boolean isEmpty() {
        return state == RoomState.EMPTY;
    }

    public boolean isAllReady() {
        return isFull() && readyPlayerIds.size() == players.size();
    }

    public List<Session> allPlayers() {
        return players;
    }
}
