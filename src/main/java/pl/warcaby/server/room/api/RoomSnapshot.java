package pl.warcaby.server.room.api;

import java.util.List;
import java.util.Set;

import pl.warcaby.common.model.Color;
import pl.warcaby.server.controller.session.Session;
import pl.warcaby.server.room.model.RoomDomainException;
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

    public List<String> allPlayerIds() {
        return players.stream().map(Session::getId).toList();
    }

    public Color playerColor(Session player) {
        int index = players.indexOf(player);
        if (index < 0) {
            throw new RoomDomainException("You are not in the room");
        }
        return index % 2 == 0 ? Color.BLACK : Color.WHITE;
    }
}
