package pl.warcaby.common.model;

import pl.warcaby.common.exception.InvalidBoardPositionFormat;

public record BoardPosition(int x, int y) {
    private static final int BOARD_WIDTH = 8;

    public String toString() {
        return toString(BOARD_WIDTH);
    }

    public String toString(int boardWidth) {
        String col = (x >= 0 && x < Alphabet.CAPITALS.size()) ? Alphabet.CAPITALS.get(x) : "?";
        return col + (boardWidth - y);
    }

    public static BoardPosition fromString(String pos) {
        return fromString(pos, BOARD_WIDTH);
    }

    public static BoardPosition fromString(String pos, int boarWidth) {
        if (pos == null || pos.trim().length() < 2) {
            throw new InvalidBoardPositionFormat("Correct format: A3, provided: " + pos);
        }
        String normalized = pos.trim().toUpperCase();
        int x = Alphabet.CAPITALS.indexOf(normalized.substring(0, 1));
        if (x < 0) {
            throw new InvalidBoardPositionFormat("Invalid column in position " + pos);
        }
        try {
            int row = Integer.parseInt(normalized.substring(1));
            int y = boarWidth - row;
            return new BoardPosition(x, y);
        } catch (NumberFormatException e) {
            throw new InvalidBoardPositionFormat(String.format("Correct format: A3, provided: %s. %s",pos, e.getMessage()));
        }
    }
}
