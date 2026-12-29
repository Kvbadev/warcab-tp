package pl.warcaby.server.room.repository;

import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Function;

import pl.warcaby.common.model.PlayerId;
import pl.warcaby.common.model.RoomId;
import pl.warcaby.server.room.model.Room;

public class InMemoryRoomRepository implements RoomRepository {
    private final Map<RoomId, Room> rooms = new ConcurrentHashMap<>();
    private final Map<PlayerId, RoomId> playerRooms = new ConcurrentHashMap<>();

    @Override
    public void save(Room room) {
        rooms.put(room.getId(), room);
    }

    @Override
    public void delete(RoomId roomId) {
        rooms.remove(roomId);
    }

    @Override
    public Optional<RoomId> findRoomByPlayer(PlayerId playerId) {
        return Optional.ofNullable(playerRooms.get(playerId));
    }

    @Override
    public boolean bindPlayerToRoom(PlayerId playerId, RoomId roomId) {
        return playerRooms.putIfAbsent(playerId, roomId) == null;
    }

    @Override
    public void unbindPlayerFromRoom(PlayerId playerId, RoomId roomId) {
        playerRooms.remove(playerId, roomId);
    }

    @Override
    public <R> Optional<R> executeInRoom(RoomId roomId, Function<Room, R> action) {
        AtomicReference<R> resultRef = new AtomicReference<>();
        rooms.computeIfPresent(roomId, (id, room) -> {
            R result  = Objects.requireNonNull(action.apply(room), "Action result must not be null");
            resultRef.set(result);
            return room.isEmpty() ? null : room;
        });
        return Optional.ofNullable(resultRef.get());
    }
}
