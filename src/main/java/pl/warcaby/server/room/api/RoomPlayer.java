package pl.warcaby.server.room.api;

import pl.warcaby.common.model.PlayerId;

public record RoomPlayer(PlayerId id, boolean ready) {
    public RoomPlayer withReady(boolean newReady) {
        return new RoomPlayer(id, newReady);
    }
}
