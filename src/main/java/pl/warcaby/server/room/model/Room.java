package pl.warcaby.server.room.model;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

import pl.warcaby.common.model.PlayerId;
import pl.warcaby.common.model.RoomId;
import pl.warcaby.server.room.api.RoomConfig;
import pl.warcaby.server.room.api.RoomDomainException;
import pl.warcaby.server.room.api.RoomPlayer;
import pl.warcaby.server.room.api.RoomSnapshot;
import pl.warcaby.server.room.api.RoomStatus;

public class Room {
    private final RoomId id;
    private final RoomConfig config;
    private final Map<PlayerId, RoomPlayer> players = new LinkedHashMap<>();
    private boolean inGame;

    public Room(RoomId id, RoomConfig config, PlayerId creatorId) {
        this.id = Objects.requireNonNull(id, "id must not be null");
        this.config = Objects.requireNonNull(config, "config must not be null");
        Objects.requireNonNull(creatorId, "creatorId must not be null");
        if (config.maxPlayers() < 1) {
            throw new IllegalArgumentException("maxPlayers must be at least 1");
        }
        this.players.put(creatorId, new RoomPlayer(creatorId, false));
    }

    public RoomId getId() {
        return id;
    }

    public RoomConfig getConfig() {
        return config;
    }

    public synchronized boolean isEmpty() {
        return players.isEmpty();
    }

    public synchronized RoomStatus getStatus() {
        if (inGame) {
            return RoomStatus.IN_GAME;
        }
        if (players.isEmpty()) {
            return RoomStatus.EMPTY;
        }
        return players.size() >= config.maxPlayers() ? RoomStatus.FULL : RoomStatus.WAITING;
    }

    public synchronized RoomSnapshot addPlayer(PlayerId playerId) {
        Objects.requireNonNull(playerId, "playerId must not be null");
        if (players.containsKey(playerId)) {
            throw new RoomDomainException("You are already in the room");
        }
        RoomStatus currentState = getStatus();
        if (currentState == RoomStatus.IN_GAME) {
            throw new RoomDomainException("Game is already in progress");
        }
        if (currentState == RoomStatus.FULL) {
            throw new RoomDomainException("Room is full");
        }
        if (currentState == RoomStatus.EMPTY) {
            throw new RoomDomainException("Room is not active");
        }

        players.put(playerId, new RoomPlayer(playerId, false));
        return toSnapshot();
    }

    public synchronized RoomSnapshot setPlayerReady(PlayerId playerId, boolean isReady) {
        Objects.requireNonNull(playerId, "playerId must not be null");
        RoomPlayer player = players.get(playerId);
        if (player == null) {
            throw new RoomDomainException("You are not in the room");
        }
        RoomStatus currenState = getStatus();
        if (currenState == RoomStatus.IN_GAME) {
            throw new RoomDomainException("Game is already in the progress");
        }
        if (currenState != RoomStatus.FULL) {
            throw new RoomDomainException("Room is not full");
        }

        players.put(playerId, player.withReady(isReady));
        if (isReady && areAllPlayersReady()) {
            inGame = true;
        }
        return toSnapshot();
    }

    public synchronized Optional<RoomSnapshot> removePlayer(PlayerId playerId) {
        Objects.requireNonNull(playerId, "playerId must not be null");
        if (players.remove(playerId) == null) {
            return Optional.empty();
        }
        inGame = false;
        resetAllReady();
        return Optional.of(toSnapshot());
    }

    public synchronized RoomSnapshot finishGame() {
        inGame = false;
        resetAllReady();
        return toSnapshot();
    }

    public synchronized RoomSnapshot toSnapshot() {
        return new RoomSnapshot(
            id,
            getStatus(),
            config,
            List.copyOf(players.values())
        );
    }

    private boolean areAllPlayersReady() {
        return !players.isEmpty()
            && players.size() >= config.maxPlayers()
            && players.values().stream().allMatch(RoomPlayer::ready);
    }

    private void resetAllReady() {
        players.replaceAll((id, player) -> player.withReady(false));
    }
}
