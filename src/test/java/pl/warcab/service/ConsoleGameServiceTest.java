package pl.warcab.service;
import pl.warcab.model.Board;
import pl.warcab.model.Color;
import org.junit.jupiter.api.Test;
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
