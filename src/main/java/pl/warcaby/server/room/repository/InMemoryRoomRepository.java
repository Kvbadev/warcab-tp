package pl.warcaby.server.room.repository;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicReference;

import pl.warcaby.common.model.GameMove;
import pl.warcaby.server.GameEngineService;
import pl.warcaby.server.controller.session.Session;
import pl.warcaby.server.room.api.RoomId;
import pl.warcaby.server.room.api.RoomReadyResult;
import pl.warcaby.server.room.api.RoomSnapshot;
import pl.warcaby.server.room.model.Room;
import pl.warcaby.server.room.model.RoomConfig;
import pl.warcaby.server.room.model.RoomDomainException;

public class InMemoryRoomRepository implements RoomRepository {
    private final Map<RoomId, Room> rooms = new ConcurrentHashMap<>();
    private final Map<String, Room> playerRooms = new ConcurrentHashMap<>();
    private final GameEngineService gameEngine;

    public InMemoryRoomRepository(GameEngineService gameEngine) {
        this.gameEngine = gameEngine;
    }

    @Override
    public RoomSnapshot create(RoomId roomId, RoomConfig config, Session creator) {
        Room room = new Room(roomId, config, creator);

        if (playerRooms.putIfAbsent(creator.getId(), room) != null) {
            throw new RoomDomainException("You are already in the room");
        }
        if (rooms.putIfAbsent(roomId, room) != null) {
            playerRooms.remove(creator.getId(), room);
            throw new RoomDomainException("Room with this ID already exists");
        }

        return room.toSnapshot();
    }

    @Override
    public RoomSnapshot join(RoomId roomId, Session player) {
        AtomicReference<RoomSnapshot> snapshotRef = new AtomicReference<>();

        playerRooms.compute(player.getId(), (sessionId, existingRoom) -> {
            if (existingRoom != null) {
                throw new RoomDomainException("You are already in the other the room");
            }
            Room room = rooms.get(roomId);
            if (room == null) {
                throw new RoomDomainException("Room does not exist");
            }
            snapshotRef.set(room.addPlayer(player));
            return room;
        });

        return snapshotRef.get();
    }

    @Override
    public RoomReadyResult setReady(Session session, boolean isReady) {
        return requireRoom(session).setPlayerReady(session, isReady);
    }

    @Override
    public RoomSnapshot makeMove(Session session, GameMove move) {
        return requireRoom(session).makeMove(session, move, gameEngine);
    }

    private Room requireRoom(Session session) {
        Room room = playerRooms.get(session.getId());
        if (room == null) {
            throw new RoomDomainException("You are not in any room");
        }
        return room;
    }

    @Override
    public Optional<RoomSnapshot> leave(Session player) {
        Room room = playerRooms.remove(player.getId());
        if (room == null) {
            return Optional.empty();
        }

        AtomicReference<RoomSnapshot> snapshotRef = new AtomicReference<>();
        rooms.computeIfPresent(room.getId(), (id, r) -> {
            RoomSnapshot updated = r.removePlayer(player);
            snapshotRef.set(updated);
            return updated.isEmpty() ? null : r;
        });

        return Optional.ofNullable(snapshotRef.get());
    }

    public Optional<RoomSnapshot> findByPlayer(Session player) {
        Room room = playerRooms.get(player.getId());
        return Optional.ofNullable(room).map(Room::toSnapshot);
    }
}
