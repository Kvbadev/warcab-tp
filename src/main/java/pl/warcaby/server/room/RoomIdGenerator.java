package pl.warcaby.server.room;

import java.util.UUID;

import pl.warcaby.server.room.api.RoomId;

public interface RoomIdGenerator {
    RoomId nextId();

    static RoomIdGenerator uuidShort() {
        return () -> new RoomId(UUID.randomUUID().toString().substring(0, 8));
    }
}
