package pl.warcaby.server.room;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;
import java.util.function.Function;

import pl.warcaby.common.model.PlayerId;
import pl.warcaby.common.model.RoomId;
import pl.warcaby.server.room.api.RoomConfig;
import pl.warcaby.server.room.api.RoomDomainException;
import pl.warcaby.server.room.api.RoomLifecycleListener;
import pl.warcaby.server.room.api.RoomSnapshot;
import pl.warcaby.server.room.model.Room;
import pl.warcaby.server.room.repository.RoomRepository;

public class RoomService {
    private final RoomRepository repository;
    private final RoomIdGenerator idGenerator;
    private final List<RoomLifecycleListener> lifecycleListeners = new CopyOnWriteArrayList<>();

    public RoomService(RoomRepository repository, RoomIdGenerator idGenerator) {
        this.repository = Objects.requireNonNull(repository, "repository must not be null");
        this.idGenerator = Objects.requireNonNull(idGenerator, "idGenerator must not be null");
    }

    public void addLifecycleListener(RoomLifecycleListener listener) {
        lifecycleListeners.add(Objects.requireNonNull(listener, "listener must not be null"));
    }

    public RoomSnapshot createRoom(PlayerId creatorId) {
        return createRoom(creatorId, RoomConfig.standardCheckers());
    }

    public RoomSnapshot createRoom(PlayerId creatorId, RoomConfig config) {
        Objects.requireNonNull(creatorId, "creatorId must not be null");
        Objects.requireNonNull(config, "config must not be null");
        
        RoomId roomId = idGenerator.nextId();
        if (!repository.bindPlayerToRoom(creatorId, roomId)) {
            throw new RoomDomainException("You are already in a room");
        }
        
        try {
            Room room = new Room(roomId, config, creatorId);
            RoomSnapshot roomSnapshot = room.toSnapshot();
            repository.save(room);
            return roomSnapshot;
        } catch (RuntimeException e) {
            repository.unbindPlayerFromRoom(creatorId, roomId);
            throw e;
        }
    }

    public RoomSnapshot joinRoom(RoomId roomId, PlayerId playerId) {
        Objects.requireNonNull(roomId, "roomId must not be null");
        Objects.requireNonNull(playerId, "playerId must not be null");
        
        if (!repository.bindPlayerToRoom(playerId, roomId)) {
            throw new RoomDomainException("You are already in a room");
        }
        
        try {
            return repository.executeInRoom(roomId, room -> room.addPlayer(playerId))
                .orElseThrow(() -> new RoomDomainException("Room not found"));
        } catch (RuntimeException e) {
            repository.unbindPlayerFromRoom(playerId, roomId);
            throw e;
        }
    }

    public RoomSnapshot setReady(PlayerId playerId, boolean isReady) {
        Objects.requireNonNull(playerId, "playerId must not be null");
        
        RoomId roomId = repository.findRoomByPlayer(playerId)
            .orElseThrow(() -> new RoomDomainException("You are not in a room"));
        
        RoomSnapshot roomSnapshot = repository.executeInRoom(roomId, room -> room.setPlayerReady(playerId, isReady))
            .orElseThrow(() -> {
                repository.unbindPlayerFromRoom(playerId, roomId);
                return new RoomDomainException("Room is no longer active");
            });

        notifyListeners(listener -> listener.onPlayerReadySet(roomSnapshot, playerId, isReady));
        if (roomSnapshot.isInGame()) {
            notifyListeners(listener -> listener.onGameStarted(roomSnapshot));
        }
        return roomSnapshot;
    }

    public Optional<RoomSnapshot> leaveRoom(PlayerId playerId) {
        Objects.requireNonNull(playerId, "playerId must not be null");

        Optional<RoomId> roomIdOpt = repository.findRoomByPlayer(playerId);
        if (roomIdOpt.isEmpty()) {
            return Optional.empty();
        }
        RoomId roomId = roomIdOpt.get();

        Optional<RoomSnapshot> snapshotOpt = repository
            .executeInRoom(roomId, room -> room.removePlayer(playerId))
            .flatMap(Function.identity());

        repository.unbindPlayerFromRoom(playerId, roomId);
        if (snapshotOpt.isEmpty()) {
            return Optional.empty();
        }

        RoomSnapshot snapshot = snapshotOpt.get();
        if (snapshot.isEmpty()) {
            notifyListeners(listener -> listener.onRoomClosed(roomId));
        } else {
            notifyListeners(listener -> listener.onPlayerLeft(snapshot, playerId));
        }
        return snapshotOpt;
    }

    public Optional<RoomSnapshot> finishGame(RoomId roomId) {
        Objects.requireNonNull(roomId, "roomId must not be null");
        return repository.executeInRoom(roomId, Room::finishGame);
    }

    private void notifyListeners(Consumer<RoomLifecycleListener> action) {
        for (RoomLifecycleListener listener : lifecycleListeners) {
            try {
                action.accept(listener);
            } catch (RuntimeException e) {
                System.err.println("Error in RoomLifecycleListener: " + e.getMessage());
            }
        }
    }
}
