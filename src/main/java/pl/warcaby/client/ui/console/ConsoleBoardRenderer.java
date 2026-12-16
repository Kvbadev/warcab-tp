package pl.warcaby.client.ui.console;

import java.util.Optional;

import pl.warcaby.client.ui.BoardRenderer;
import pl.warcaby.common.model.Alphabet;
import pl.warcaby.common.model.Board;
import pl.warcaby.common.model.Color;
import pl.warcaby.common.model.Piece;

public class ConsoleBoardRenderer implements BoardRenderer {
    
    @Override
    public void render(Board board, Color perspective) {
        System.out.println(generateBoardForPrint(board));
    }

    public String generateBoardForPrint(Board board) {
        StringBuilder boardBuilder = new StringBuilder();
        boardBuilder.repeat("-", 2 + board.getWidth()).append("\n");
        boardBuilder.append(" ").append(String.join("", Alphabet.getAlphabetLetters(board.getWidth()))).append(" \n");
        for (int i = 0; i < board.getWidth(); i++) {
            int row = i+1;
            boardBuilder.append(row);
            for (int j = 0; j < board.getWidth(); j++) {
                Optional<Piece> piece = board.getPiece(j, i);
                String bgColor = (i+j) % 2 == 0 ? ColorService.BG_LIGHT_YELLOW : ColorService.BG_GREEN;
                String fgColor = piece
                        .map(p -> Color.BLACK.equals(p.color()) ? ColorService.FG_BLACK : ColorService.FG_WHITE)
                        .orElse("");
                boardBuilder.append(
                        ColorService.colorize(piece.map(_ -> "o").orElse(" "), bgColor, fgColor)
                );
            }
            boardBuilder.append(row);
            boardBuilder.append("\n");
        }
        boardBuilder.append(" ").append(String.join("", Alphabet.getAlphabetLetters(board.getWidth()))).append(" \n");
        boardBuilder.repeat("-", 2 + board.getWidth());
        return boardBuilder.toString();
    }

    private static final class ColorService {
        static final String BG_GREEN = "\u001B[42m";
        static final String BG_LIGHT_YELLOW = "\u001B[103m";
        static final String FG_RED = "\u001B[31m";
        static final String FG_WHITE = "\u001B[97m";
        static final String FG_BLACK = "\u001B[30m";
        static final String RESET = "\u001B[0m";

        static String colorize(String s, String... colors) {
            return String.join("", colors) + s + RESET;
        }
    }
}
