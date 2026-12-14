package pl.warcaby.model;

import pl.warcaby.exception.InvalidBoardPositionFormat;

public record BoardPosition(String y, int x) {
    @Override
    public String toString() {
        return String.format("%s%d", y,x);
    }
    public static BoardPosition fromString(String pos) {
        try {
            return new BoardPosition(pos.substring(0, 1), Integer.parseInt(pos.substring(1)));
        } catch (NumberFormatException e) {
            throw new InvalidBoardPositionFormat(String.format("Correct format: A3, provided: %s. %s",pos, e.getMessage()));
        }
    }
}
