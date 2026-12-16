package pl.warcaby.model;

import org.junit.jupiter.api.Test;
import pl.warcaby.client.exception.MoveFieldParityException;
import pl.warcaby.client.ui.console.ConsoleBoardRenderer;
import pl.warcaby.common.model.Board;
import pl.warcaby.common.model.BoardPosition;
import pl.warcaby.common.model.Color;
import pl.warcaby.common.model.GameMove;
import pl.warcaby.common.model.Piece;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static pl.warcaby.common.model.Color.WHITE;

public class BoardTest {
    Board b = new Board(Color.BLACK, 6, 8);

    @Test
    void MoveToInvalidPositionShouldThrow() {
        String whitePawn = new Piece(WHITE, false).toString();
        b.move(new GameMove(List.of(BoardPosition.fromString("B5"), BoardPosition.fromString("A4"))));
        assertEquals("[%s, null, null, null, null, null]".formatted(whitePawn),
                Arrays.toString(b.getBoard()[3]));
        assertEquals("[null, null, null, %s, null, %s]".formatted(whitePawn, whitePawn),
                Arrays.toString(b.getBoard()[4]));
        b.move(new GameMove(List.of(BoardPosition.fromString("A4"), BoardPosition.fromString("B3"))));
        assertEquals("[null, null, null, null, null, null]",
                Arrays.toString(b.getBoard()[3]));
        assertEquals("[null, %s, null, null, null, null]".formatted(whitePawn),
                Arrays.toString(b.getBoard()[2]));
        assertThrows(MoveFieldParityException.class, () -> b.move(new GameMove(List.of(BoardPosition.fromString("B3"), BoardPosition.fromString("B4")))));
    }

    @Test
    void show() {
        System.out.println(new ConsoleBoardRenderer().generateBoardForPrint(b));
    }
}
