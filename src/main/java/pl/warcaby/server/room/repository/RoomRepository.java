package pl.warcaby.server.room.repository;

import java.util.Optional;
import java.util.function.Function;

import pl.warcaby.common.model.PlayerId;
import pl.warcaby.common.model.RoomId;
import pl.warcaby.server.room.model.Room;

public interface RoomRepository {
    void save(Room room);
    void delete(RoomId roomId);
    Optional<RoomId> findRoomByPlayer(PlayerId playerId);
    boolean bindPlayerToRoom(PlayerId playerId, RoomId roomId);
    void unbindPlayerFromRoom(PlayerId playerId, RoomId roomId);
    <R> Optional<R> executeInRoom(RoomId roomId, Function<Room, R> action);
}
