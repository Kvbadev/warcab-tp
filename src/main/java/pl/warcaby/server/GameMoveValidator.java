package pl.warcaby.server;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Objects;
import java.util.SequencedMap;

import pl.warcaby.client.exception.MoveFieldParityException;
import pl.warcaby.client.exception.MoveOutOfBoardException;
import pl.warcaby.common.model.Board;
import pl.warcaby.common.model.BoardPosition;
import pl.warcaby.common.model.Color;
import pl.warcaby.common.model.GameMove;
import pl.warcaby.common.model.IllegalMoveException;

final class GameMoveValidator {
    private enum Rule {
        MOVE_SHAPE, PIECE_OWNERSHIP, PLAYABLE_FIELDS
    }

    private interface Validation {
        void validate(Board board, GameMove move, Color playerColor);
    }

    private final SequencedMap<Rule, Validation> rules = new LinkedHashMap<>();

    GameMoveValidator() {
        rules.put(Rule.MOVE_SHAPE, GameMoveValidator::validateMoveShape);
        rules.put(Rule.PIECE_OWNERSHIP, GameMoveValidator::validatePieceOwnership);
        rules.put(Rule.PLAYABLE_FIELDS, GameMoveValidator::validatePlayableFields);
    }

    void validate(Board board, GameMove move, Color playerColor) {
        try {
            for (Validation validation : rules.values()) {
                validation.validate(board, move, playerColor);
            }
        } catch (MoveFieldParityException e) {
            throw new IllegalMoveException("Move contains a field that cannot be played on", e);
        } catch (MoveOutOfBoardException e) {
            throw new IllegalMoveException("Move contains a field outside the board", e);
        }
    }

    private static void validateMoveShape(Board board, GameMove move, Color playerColor) {
        List<BoardPosition> fields = move == null ? null : move.fields();
        if (fields == null || fields.size() < 2) {
            throw new IllegalMoveException("A move needs a starting field and a destination");
        }
        if (fields.stream().anyMatch(Objects::isNull)) {
            throw new IllegalMoveException("Move contains a missing field");
        }
    }

    private static void validatePieceOwnership(Board board, GameMove move, Color playerColor) {
        BoardPosition start = move.fields().getFirst();
        board.validateBounds(start);
        if (board.getPiece(start).filter(piece -> piece.color() == playerColor).isEmpty()) {
            throw new IllegalMoveException("Select one of your pieces");
        }
    }

    private static void validatePlayableFields(Board board, GameMove move, Color playerColor) {
        int unplayableParity = board.getLeftBotColor() == Color.BLACK ? 0 : 1;
        for (BoardPosition field : move.fields()) {
            board.validateBounds(field);
            if ((field.y() + field.x()) % 2 == unplayableParity) {
                throw new MoveFieldParityException();
            }
        }
    }
}
