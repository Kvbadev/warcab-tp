package pl.warcaby.server.game.model;

import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Objects;
import java.util.SequencedMap;
import java.util.Set;

import pl.warcaby.common.exception.IllegalMoveException;
import pl.warcaby.common.exception.MoveFieldParityException;
import pl.warcaby.common.exception.MoveOutOfBoardException;
import pl.warcaby.common.model.Board;
import pl.warcaby.common.model.BoardPosition;
import pl.warcaby.common.model.Color;
import pl.warcaby.common.model.GameMove;

public final class GameMoveValidator {
    private enum Rule {
        MOVE_SHAPE, PIECE_OWNERSHIP, PLAYABLE_FIELDS, DIAGONAL_PATH, PAWN_DIRECTION, PAWN_STEPS
    }

    private interface Validation {
        void validate(Board board, GameMove move, Color playerColor);
    }

    private static final SequencedMap<Rule, Validation> RULES = createRules();

    private GameMoveValidator() {}

    private static SequencedMap<Rule, Validation> createRules() {
        SequencedMap<Rule, Validation> rules = new LinkedHashMap<>();
        rules.put(Rule.MOVE_SHAPE, GameMoveValidator::validateMoveShape);
        rules.put(Rule.PIECE_OWNERSHIP, GameMoveValidator::validatePieceOwnership);
        rules.put(Rule.PLAYABLE_FIELDS, GameMoveValidator::validatePlayableFields);
        rules.put(Rule.DIAGONAL_PATH, GameMoveValidator::validateDiagonalPath);
        rules.put(Rule.PAWN_DIRECTION, GameMoveValidator::validatePawnDirection);
        rules.put(Rule.PAWN_STEPS, GameMoveValidator::validatePawnSteps);
        return Collections.unmodifiableSequencedMap(rules);
    }

    public static void validate(Board board, GameMove move, Color playerColor) throws IllegalMoveException {
        try {
            for (Validation validation : RULES.values()) {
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

    private static void validateDiagonalPath(Board board, GameMove move, Color playerColor) {
        List<BoardPosition> fields = move.fields();
        BoardPosition previous = fields.getFirst();
        for (BoardPosition next : fields.subList(1, fields.size())) {
            int dx = next.x() - previous.x();
            int dy = next.y() - previous.y();
            if (dx == 0 || Math.abs(dx) != Math.abs(dy)) {
                throw new IllegalMoveException("Every move segment must be diagonal");
            }
            previous = next;
        }
    }

    private static void validatePawnDirection(Board board, GameMove move, Color playerColor) {
        List<BoardPosition> fields = move.fields();
        BoardPosition start = fields.getFirst();
        if (isCapturePath(fields) || board.getPiece(start).orElseThrow().queen()) {
            return;
        }

        int forwardDirection = playerColor == board.getLeftBotColor() ? 1 : -1;
        if (Integer.signum(fields.getLast().y() - start.y()) != forwardDirection) {
            throw new IllegalMoveException("A pawn can only move forward");
        }
    }

    private static void validatePawnSteps(Board board, GameMove move, Color playerColor) {
        List<BoardPosition> fields = move.fields();
        BoardPosition previous = fields.getFirst();
        if (board.getPiece(previous).orElseThrow().queen()) {
            return;
        }

        boolean capture = isCapturePath(fields);
        int stepLength = capture ? 2 : 1;
        Set<BoardPosition> vacated = new HashSet<>();
        vacated.add(previous);
        for (BoardPosition next : fields.subList(1, fields.size())) {
            if (Math.abs(next.x() - previous.x()) != stepLength) {
                throw new IllegalMoveException("A pawn must take one step or make only capture jumps");
            }
            if (!vacated.contains(next) && board.getPiece(next).isPresent()) {
                throw new IllegalMoveException("A pawn must land on an empty field");
            }
            if (capture) {
                BoardPosition jumped = new BoardPosition((previous.x() + next.x()) / 2, (previous.y() + next.y()) / 2);
                if (board.getPiece(jumped).filter(piece -> piece.color() != playerColor).isEmpty()
                        || !vacated.add(jumped)) {
                    throw new IllegalMoveException("A pawn must jump over an opponent's piece to capture");
                }
            }
            previous = next;
        }
    }

    private static boolean isCapturePath(List<BoardPosition> fields) {
        return fields.size() > 2 || Math.abs(fields.getLast().x() - fields.getFirst().x()) > 1;
    }
}
