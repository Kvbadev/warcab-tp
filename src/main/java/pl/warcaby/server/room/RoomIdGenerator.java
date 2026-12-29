package pl.warcaby.server.room;

import java.util.UUID;

import pl.warcaby.common.model.RoomId;

public interface RoomIdGenerator {
    RoomId nextId();

    static RoomIdGenerator uuidShort() {
        return () -> new RoomId(UUID.randomUUID().toString().substring(0, 8));
    }
}
