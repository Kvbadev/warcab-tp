package pl.warcaby.server.game.api;

import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

import pl.warcaby.common.model.Board;
import pl.warcaby.common.model.Color;
import pl.warcaby.common.model.PlayerId;
import pl.warcaby.common.model.RoomId;

public record GameSnapshot(
    RoomId roomId,
    GameStatus status,
    Board board,
    Color currentTurn,
    Map<PlayerId, Color> playerColors,
    Optional<PlayerId> winner,
    Optional<String> finishReason
) {
    public GameSnapshot {
        Objects.requireNonNull(roomId, "roomId must not be null");
        Objects.requireNonNull(status, "status must not be null");
        Objects.requireNonNull(board, "board must not be null");
        Objects.requireNonNull(currentTurn, "currentTurn must not be null");
        playerColors = Map.copyOf(Objects.requireNonNull(playerColors, "playerColors must not be null"));
        winner = Objects.requireNonNull(winner, "winner must not be null");
        finishReason = Objects.requireNonNull(finishReason, "finishReason must not be null");
    }

    public boolean isFinished() {
        return status == GameStatus.FINISHED;
    }

    public Set<PlayerId> allPlayerIds() {
        return playerColors.keySet();
    }
}
