package pl.warcaby.server.room.api;

public record RoomId(String value) {
    public RoomId {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Room ID cannot be empty");
        }
    }

    @Override
    public String toString() {
        return value;
    }
}