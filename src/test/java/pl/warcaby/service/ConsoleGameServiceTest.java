package pl.warcaby.service;
import org.junit.jupiter.api.Test;

import pl.warcaby.client.ui.console.ConsoleBoardRenderer;
import pl.warcaby.common.model.Board;
import pl.warcaby.common.model.Color;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class ConsoleGameServiceTest {
    @Test
    void ConsoleGameServiceGeneratesCorrectBoard() {
        var board = new Board(Color.BLACK, 8, 12);
        ConsoleBoardRenderer renderer = new ConsoleBoardRenderer();

        var generated = renderer.generateBoardForPrint(board);
        System.out.printf(generated);
        assertEquals("", generated);
    }

}
