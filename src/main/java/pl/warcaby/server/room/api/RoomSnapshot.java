package pl.warcaby.server.room.api;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

import pl.warcaby.common.model.PlayerId;
import pl.warcaby.common.model.RoomId;

public record RoomSnapshot(
    RoomId id,
    RoomStatus status,
    RoomConfig config,
    List<RoomPlayer> players
) {
    public RoomSnapshot {
        Objects.requireNonNull(id, "id must not be null");
        Objects.requireNonNull(status, "state must not be null");
        Objects.requireNonNull(config, "state must not be null");
        players = List.copyOf(Objects.requireNonNull(players, "players must not be null"));
    }

    public boolean isFull() {
        return players.size() >= config.maxPlayers();
    }

    public boolean isEmpty() {
        return players.isEmpty();
    }

    public boolean isInGame() {
        return status == RoomStatus.IN_GAME;
    }

    public boolean isAllReady() {
        return !players.isEmpty()
            && players.size() >= config.maxPlayers()
            && players.stream().allMatch(RoomPlayer::ready);
    }

    public List<PlayerId> allPlayerIds() {
        return players.stream().map(RoomPlayer::id).toList();
    }

    public Optional<RoomPlayer> findPlayer(PlayerId playerId) {
        return players.stream().filter(player -> player.id().equals(playerId)).findFirst();
    }
}
