package pl.warcaby.model;

import org.junit.jupiter.api.Test;

public class BoardTest {
    Board b = new Board(Color.BLACK,8,12);
    @Test
    void MoveToInvalidPositionShouldThrow() {
        b.move(BoardPosition.fromString("A0"), BoardPosition.fromString("A9"));
    }
}
