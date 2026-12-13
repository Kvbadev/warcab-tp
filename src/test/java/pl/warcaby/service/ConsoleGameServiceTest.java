package pl.warcaby.service;
import org.junit.jupiter.api.Test;

import pl.warcaby.model.Board;
import pl.warcaby.model.Color;
import pl.warcaby.service.ConsoleGameService;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.lang.reflect.InvocationTargetException;

public class ConsoleGameServiceTest {
    @Test
    void ConsoleGameServiceGeneratesCorrectBoard() {
        var board = new Board(Color.BLACK, 8, 12);
        var cgs = new ConsoleGameService(board, null);

        var generated = cgs.generateBoardForPrint();
        System.out.printf(generated);
        assertEquals("", generated);
    }

}
