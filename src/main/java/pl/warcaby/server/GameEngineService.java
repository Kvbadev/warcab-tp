package pl.warcaby.server;

import java.util.List;
import java.util.Objects;

import pl.warcaby.client.exception.BoardFieldEmptyException;
import pl.warcaby.client.exception.MoveFieldParityException;
import pl.warcaby.client.exception.MoveOutOfBoardException;
import pl.warcaby.common.model.Board;
import pl.warcaby.common.model.BoardPosition;
import pl.warcaby.common.model.Color;
import pl.warcaby.common.model.GameMove;
import pl.warcaby.common.model.IllegalMoveException;

public class GameEngineService {
    public GameState applyMove(GameState state, Color playerColor, GameMove move) {
        if (state.currentTurn() != playerColor) {
            throw new IllegalMoveException("It is not your turn");
        }
        List<BoardPosition> fields = getFields(move);
        BoardPosition start = fields.getFirst();
        Board board = state.board();
        try {
            board.validateBounds(start);
            if (board.getPiece(start).filter(piece -> piece.color() == playerColor).isEmpty()) {
                throw new IllegalMoveException("Select one of your pieces");
            }
            Board updatedBoard = board.copy();
            updatedBoard.move(fields);
            return new GameState(updatedBoard, playerColor.opposite());
        } catch (MoveFieldParityException e) {
            throw new IllegalMoveException("Move contains a field that cannot be played on", e);
        } catch (MoveOutOfBoardException e) {
            throw new IllegalMoveException("Move contains a field outside the board", e);
        } catch (BoardFieldEmptyException e) {
            throw new IllegalMoveException("Select one of your pieces", e);
        }
    }

    private static List<BoardPosition> getFields(GameMove move) {
        List<BoardPosition> fields = move == null ? null : move.fields();
        if (fields == null || fields.size() < 2) {
            throw new IllegalMoveException("A move needs a starting field and a destination");
        }
        if (fields.stream().anyMatch(Objects::isNull)) {
            throw new IllegalMoveException("Move contains a missing field");
        }
        return fields;
    }
}
