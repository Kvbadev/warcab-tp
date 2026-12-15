package pl.warcaby.server.room.model;

public record RoomConfig(int maxPlayers) {
    public RoomConfig {
        if (maxPlayers < 2) {
            throw new IllegalArgumentException("Room need to have at least 2 players");
        }
    }

    public static RoomConfig standardCheckers() {
        return new RoomConfig(2);
    }
}
