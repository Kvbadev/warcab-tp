package pl.warcaby.service;

import pl.warcaby.model.Board;
import pl.warcaby.model.Color;
import pl.warcaby.model.GameMove;
import pl.warcaby.model.Piece;

import java.net.Socket;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ConsoleGameService extends GameService {
    protected ConsoleGameService(Board board, Socket controllerSocket) {
        super(board, controllerSocket);
    }

    @Override
    void sendMove(GameMove move) {

    }

    @Override
    void showBoard() {
        System.out.println(generateBoardForPrint());
    }

    String generateBoardForPrint() {
        StringBuilder boardBuilder = new StringBuilder();
        boardBuilder.repeat("-", 2 + board.getWidth()).append("\n");
        boardBuilder.append(" ").append(String.join("", getAlphabetLetters(board.getWidth()))).append(" \n");
        for (int i = 0; i < board.getWidth(); i++) {
            boardBuilder.append(board.getWidth() - i);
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
            boardBuilder.append(board.getWidth() - i);
            boardBuilder.append("\n");
        }
        boardBuilder.append(" ").append(String.join("", getAlphabetLetters(board.getWidth()))).append(" \n");
        boardBuilder.repeat("-", 2 + board.getWidth());
        return boardBuilder.toString();
    }

    private static class ColorService {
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

    private static List<String> getAlphabetLetters(int count) {
        int base = 97;
        List<String> letters = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            letters.add(String.valueOf((char) base++));
        }
        return letters;
    }
}
