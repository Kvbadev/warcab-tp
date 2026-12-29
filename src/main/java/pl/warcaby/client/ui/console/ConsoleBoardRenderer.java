package pl.warcaby.client.ui.console;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import pl.warcaby.client.ui.BoardRenderer;
import pl.warcaby.common.model.Alphabet;
import pl.warcaby.common.model.Board;
import pl.warcaby.common.model.Color;
import pl.warcaby.common.model.Piece;

public class ConsoleBoardRenderer implements BoardRenderer {
    
    @Override
    public void render(Board board, Color perspective) {
        System.out.println(generateBoardForPrint(board, perspective));
    }

    public String generateBoardForPrint(Board board, Color perspective) {
        int width = board.getWidth();
        boolean isBlackPerspective = perspective == Color.BLACK;
        int rowLabelWidth = String.valueOf(width).length();
        String rowFormat = "%" + rowLabelWidth + "d";
        String sidePadding = " ".repeat(rowLabelWidth);

        List<String> letters = new ArrayList<>(Alphabet.getAlphabetLetters(width));
        if (isBlackPerspective) {
            Collections.reverse(letters);
        }

        String columnHeader = sidePadding + String.join("", letters) + sidePadding;

        StringBuilder boardBuilder = new StringBuilder();
        boardBuilder.repeat("-", 2 * rowLabelWidth + width).append("\n");
        boardBuilder.append(columnHeader).append(" \n");

        for (int visRow = 0; visRow < width; visRow++) {
            int y = isBlackPerspective ? (width - 1 - visRow) : visRow;
            int rowNumber = width - y;
            String rowLabel = String.format(rowFormat, rowNumber);

            boardBuilder.append(rowLabel);
            for (int visCol = 0; visCol < width; visCol++) {
                int x = isBlackPerspective ? (width - 1 - visCol) : visCol;
                Optional<Piece> piece = board.getPiece(x, y);

                String bgColor = (x + y) % 2 == 0 ? ColorService.BG_LIGHT_YELLOW : ColorService.BG_GREEN;
                String fgColor = piece
                        .map(p -> Color.BLACK.equals(p.color()) ? ColorService.FG_BLACK : ColorService.FG_WHITE)
                        .orElse("");
                boardBuilder.append(
                        ColorService.colorize(piece.map(_ -> "●").orElse(" "), bgColor, fgColor)
                );
            }
            boardBuilder.append(rowLabel).append("\n");
        }

        boardBuilder.append(columnHeader).append("\n");
        boardBuilder.repeat("-", 2 * rowLabelWidth + width);
        return boardBuilder.toString();
    }

    private static final class ColorService {
        static final String BG_GREEN = "\u001B[42m";
        static final String BG_LIGHT_YELLOW = "\u001B[103m";
        // static final String FG_RED = "\u001B[31m";
        static final String FG_WHITE = "\u001B[97m";
        static final String FG_BLACK = "\u001B[30m";
        static final String RESET = "\u001B[0m";

        static String colorize(String s, String... colors) {
            return String.join("", colors) + s + RESET;
        }
    }
}
