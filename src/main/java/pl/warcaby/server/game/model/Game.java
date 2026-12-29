package pl.warcaby.server.game.model;

import java.util.Map;
import java.util.Optional;
import java.util.Set;

import pl.warcaby.common.model.Board;
import pl.warcaby.common.model.Color;
import pl.warcaby.common.model.GameMove;
import pl.warcaby.common.model.PlayerId;
import pl.warcaby.common.model.RoomId;
import pl.warcaby.server.game.api.GameDomainException;
import pl.warcaby.server.game.api.GameSnapshot;
import pl.warcaby.server.game.api.GameStatus;

public class Game {
    private final RoomId roomId;
    private final Map<PlayerId, Color> playerColors;
    private Board board;
    private Color currentTurn;
    private GameStatus status = GameStatus.IN_PROGRESS;
    private PlayerId winner;
    private String finishReason;

    public Game(RoomId roomId, Map<PlayerId, Color> playerColors, Board initialBoard, Color firstTurn) {
        this.roomId = roomId;
        this.board = initialBoard;
        this.currentTurn = firstTurn;
        this.playerColors = Map.copyOf(playerColors);
    }

    public RoomId getRoomId() {
        return roomId;
    }

    public Set<PlayerId> getPlayerIds() {
        return playerColors.keySet();
    }

    public synchronized boolean isFinished() {
        return status == GameStatus.FINISHED;
    }

    public synchronized GameSnapshot makeMove(PlayerId playerId, GameMove move) {
        ensureInProgress();
        Color playerColor = playerColors.get(playerId);
        if (playerColor == null) {
            throw new GameDomainException("You are not a player in this game");
        }
        if (currentTurn != playerColor) {
            throw new GameDomainException("It is not your turn");
        }

        GameMoveValidator.validate(board, move, playerColor);

        Board updatedBoard = board.copy();
        updatedBoard.move(move);
        this.board = updatedBoard;
        this.currentTurn = playerColor.opposite();

        // Winner check in the future
        // winnerColor.ifPresent(color -> {
        //     this.status = GameStatus.FINISHED;
        //     this.winner = findPlayerByColor(color).orElse(null);
        //     this.finishReason = "Game Over";
        // });
        return toSnapshot();
    }

    public synchronized Optional<GameSnapshot> finishByPlayerLeft(PlayerId playerId) {
        if (status == GameStatus.FINISHED) {
            return Optional.empty();
        }
        this.status = GameStatus.FINISHED;
        this.winner = playerColors.keySet().stream()
            .filter(id -> !id.equals(playerId))
            .findFirst()
            .orElse(null);
        this.finishReason = "Opponent left";
        return Optional.of(toSnapshot());
    }

    public synchronized GameSnapshot toSnapshot() {
        return new GameSnapshot(
            roomId,
            status,
            board.copy(),
            currentTurn,
            playerColors,
            Optional.ofNullable(winner),
            Optional.ofNullable(finishReason)
        );
    }

    private void ensureInProgress() {
        if (status != GameStatus.IN_PROGRESS) {
            throw new GameDomainException("The game has already finished");
        }
    }
}
