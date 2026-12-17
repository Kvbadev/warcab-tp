package pl.warcaby.server;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import pl.warcaby.common.exception.IllegalMoveException;
import pl.warcaby.common.exception.MoveFieldParityException;
import pl.warcaby.common.exception.MoveOutOfBoardException;
import pl.warcaby.common.model.Board;
import pl.warcaby.common.model.BoardPosition;
import pl.warcaby.common.model.Color;
import pl.warcaby.common.model.GameMove;
import pl.warcaby.common.model.Piece;

class GameEngineServiceTest {
    private final GameEngineService engine = new GameEngineService();
    private final Board board = new Board(Color.BLACK, 8, 0);
    private final GameState state = new GameState(board, Color.WHITE);
    private final Piece white = new Piece(Color.WHITE, false);
    private final Piece black = new Piece(Color.BLACK, false);
    private final BoardPosition from = new BoardPosition(1, 4);
    private final BoardPosition captured = new BoardPosition(2, 3);
    private final BoardPosition landing = new BoardPosition(3, 2);

    @BeforeEach
    void setUpCapture() {
        put(from, white);
        put(captured, black);
    }

    @Test
    void captureFollowedByAnOutOfBoundsStepLeavesTheOriginalBoardIntact() {
        assertInstanceOf(MoveOutOfBoardException.class, reject(from, landing, new BoardPosition(8, 0)).getCause());
        assertEquals(white, board.getPiece(from).orElseThrow());
        assertEquals(black, board.getPiece(captured).orElseThrow());
        assertTrue(board.getPiece(landing).isEmpty());
    }

    @Test
    void rejectsUnplayableFieldsAtAnyStepOfTheMove() {
        BoardPosition unplayable = new BoardPosition(4, 2);
        put(unplayable, white);
        assertInstanceOf(MoveFieldParityException.class, reject(unplayable, landing).getCause());
        assertInstanceOf(MoveFieldParityException.class, reject(from, unplayable, landing).getCause());
        assertInstanceOf(MoveFieldParityException.class, reject(from, landing, unplayable).getCause());
    }

    @Test
    void validCaptureUpdatesTheBoardCopyAndSwitchesTurns() {
        assertCapture(List.of(from, landing), captured);
    }

    @Test
    void acceptsBackwardCaptureAfterAForwardCapture() {
        BoardPosition secondOpponent = new BoardPosition(4, 3);
        put(secondOpponent, black);
        assertCapture(List.of(from, landing, new BoardPosition(5, 4)), captured, secondOpponent);
    }

    @Test
    void acceptsSingleBackwardCapture() {
        BoardPosition opponent = new BoardPosition(2, 5);
        put(opponent, black);
        assertCapture(List.of(from, new BoardPosition(3, 6)), opponent);
    }

    @Test
    void rejectsJumpingOverTheSameOpponentTwice() {
        assertEquals("A pawn must jump over an opponent's piece to capture", reject(from, landing, from).getMessage());
    }

    @Test
    void validatorAllowsReturningToTheVacatedStartingField() {
        put(new BoardPosition(4, 3), black);
        put(new BoardPosition(4, 5), black);
        put(new BoardPosition(2, 5), black);
        GameMove loop = new GameMove(List.of(from, landing, new BoardPosition(5, 4), new BoardPosition(3, 6), from));
        assertDoesNotThrow(() -> new GameMoveValidator().validate(board, loop, Color.WHITE));
    }

    @Test
    void rejectsWrongStepLengthAndNonCapturingStepsInASequence() {
        BoardPosition destination = new BoardPosition(4, 1);
        reject(from, destination);
        reject(from, landing, destination);
    }

    @Test
    void rejectsCaptureJumpsOverAnEmptyFieldOrFriendlyPiece() {
        put(captured, null);
        reject(from, landing);
        put(captured, white);
        reject(from, landing);
    }

    @Test
    void rejectsOccupiedLandingFields() {
        put(landing, black);
        reject(from, captured);
        reject(from, landing);
    }

    @Test
    void everyMoveSegmentMustBeDiagonalAndChangePosition() {
        for (BoardPosition destination : List.of(from, new BoardPosition(1, 2),
                new BoardPosition(3, 4), new BoardPosition(4, 3))) {
            assertEquals("Every move segment must be diagonal", reject(from, destination).getMessage());
        }
        assertEquals("Every move segment must be diagonal",
                reject(from, landing, new BoardPosition(3, 0)).getMessage());
    }

    @Test
    void whitePawnCannotTakeAnOrdinaryStepBackward() {
        assertEquals("A pawn can only move forward", reject(from, new BoardPosition(2, 5)).getMessage());
    }

    @Test
    void blackPawnMovesTowardHigherRowsOnTheStandardBoard() {
        GameState blackTurn = new GameState(board, Color.BLACK);
        GameMove backward = new GameMove(List.of(captured, landing));
        BoardPosition forwardDestination = new BoardPosition(3, 4);
        GameMove forward = new GameMove(List.of(captured, forwardDestination));

        assertThrows(IllegalMoveException.class, () -> engine.applyMove(blackTurn, Color.BLACK, backward));
        GameState updated = engine.applyMove(blackTurn, Color.BLACK, forward);
        assertEquals(black, updated.board().getPiece(forwardDestination).orElseThrow());
    }

    @Test
    void queenCanMoveBackward() {
        Piece queen = new Piece(Color.WHITE, true);
        put(from, queen);
        BoardPosition destination = new BoardPosition(2, 5);
        GameMove backward = new GameMove(List.of(from, destination));

        assertEquals(queen, engine.applyMove(state, Color.WHITE, backward).board().getPiece(destination).orElseThrow());
    }

    private void put(BoardPosition field, Piece piece) {
        board.getBoard()[field.y()][field.x()] = piece;
    }

    private IllegalMoveException reject(BoardPosition... fields) {
        return assertThrows(IllegalMoveException.class,
                () -> engine.applyMove(state, Color.WHITE, new GameMove(List.of(fields))));
    }

    private void assertCapture(List<BoardPosition> fields, BoardPosition... opponents) {
        GameState updated = engine.applyMove(state, Color.WHITE, new GameMove(fields));
        assertEquals(white, updated.board().getPiece(fields.getLast()).orElseThrow());
        assertEquals(Color.BLACK, updated.currentTurn());
        for (BoardPosition opponent : opponents) {
            assertTrue(updated.board().getPiece(opponent).isEmpty());
            assertEquals(black, board.getPiece(opponent).orElseThrow());
        }
    }
}
