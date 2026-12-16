package pl.warcaby.server;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import pl.warcaby.client.exception.MoveFieldParityException;
import pl.warcaby.client.exception.MoveOutOfBoardException;
import pl.warcaby.common.model.Board;
import pl.warcaby.common.model.BoardPosition;
import pl.warcaby.common.model.Color;
import pl.warcaby.common.model.GameMove;
import pl.warcaby.common.model.IllegalMoveException;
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
        board.getBoard()[from.y()][from.x()] = white;
        board.getBoard()[captured.y()][captured.x()] = black;
    }

    @Test
    void captureFollowedByAnOutOfBoundsStepLeavesTheOriginalBoardIntact() {
        BoardPosition outside = new BoardPosition(8, 0);
        GameMove invalid = new GameMove(List.of(from, landing, outside));
        IllegalMoveException failure = assertThrows(
                IllegalMoveException.class, () -> engine.applyMove(state, Color.WHITE, invalid));

        assertInstanceOf(MoveOutOfBoardException.class, failure.getCause());
        assertEquals(white, board.getPiece(from).orElseThrow());
        assertEquals(black, board.getPiece(captured).orElseThrow());
        assertTrue(board.getPiece(landing).isEmpty());
    }

    @Test
    void rejectsUnplayableFieldsAtAnyStepOfTheMove() {
        BoardPosition unplayable = new BoardPosition(4, 2);
        board.getBoard()[unplayable.y()][unplayable.x()] = white;

        assertInvalidParity(List.of(unplayable, landing));
        assertInvalidParity(List.of(from, unplayable, landing));
        assertInvalidParity(List.of(from, landing, unplayable));

        assertEquals(white, board.getPiece(from).orElseThrow());
        assertEquals(black, board.getPiece(captured).orElseThrow());
        assertTrue(board.getPiece(landing).isEmpty());
    }

    private void assertInvalidParity(List<BoardPosition> fields) {
        IllegalMoveException failure = assertThrows(
                IllegalMoveException.class,
                () -> engine.applyMove(state, Color.WHITE, new GameMove(fields)));
        assertInstanceOf(MoveFieldParityException.class, failure.getCause());
    }

    @Test
    void validCaptureUpdatesTheBoardCopyAndSwitchesTurns() {
        GameMove capture = new GameMove(List.of(from, landing));
        GameState updated = engine.applyMove(state, Color.WHITE, capture);

        assertEquals(white, updated.board().getPiece(landing).orElseThrow());
        assertTrue(updated.board().getPiece(captured).isEmpty());
        assertEquals(black, board.getPiece(captured).orElseThrow());
        assertEquals(Color.BLACK, updated.currentTurn());
    }
}
