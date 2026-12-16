package pl.warcaby.model;

import org.junit.jupiter.api.Test;
import pl.warcaby.client.ui.console.ConsoleBoardRenderer;
import pl.warcaby.common.model.Board;
import pl.warcaby.common.model.BoardPosition;
import pl.warcaby.common.model.Color;
import pl.warcaby.common.model.GameMove;
import pl.warcaby.common.model.Piece;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static pl.warcaby.common.model.Color.WHITE;

public class BoardTest {
    Board b = new Board(Color.BLACK, 6, 8);

    @Test
    void movesPieceAcrossTheBoard() {
        String whitePawn = new Piece(WHITE, false).toString();
        b.move(new GameMove(List.of(BoardPosition.fromString("B2", 6), BoardPosition.fromString("A3", 6))));
        assertEquals("[%s, null, null, null, null, null]".formatted(whitePawn),
                Arrays.toString(b.getBoard()[3]));
        assertEquals("[null, null, null, %s, null, %s]".formatted(whitePawn, whitePawn),
                Arrays.toString(b.getBoard()[4]));
        b.move(new GameMove(List.of(BoardPosition.fromString("A3", 6), BoardPosition.fromString("B4", 6))));
        assertEquals("[null, null, null, null, null, null]",
                Arrays.toString(b.getBoard()[3]));
        assertEquals("[null, %s, null, null, null, null]".formatted(whitePawn),
                Arrays.toString(b.getBoard()[2]));
    }

    @Test
    void show() {
        System.out.println(new ConsoleBoardRenderer().generateBoardForPrint(b, Color.BLACK));
    }
}
