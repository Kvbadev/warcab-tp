package pl.warcaby.common.model;

import pl.warcaby.client.exception.InvalidBoardPositionFormat;

public record BoardPosition(int x, int y) {
    @Override
    public String toString() {
        return String.format("%s%d", x,y);
    }
    public static BoardPosition fromString(String pos) {
        try {
            return new BoardPosition(Alphabet.CAPITALS.indexOf(pos.substring(0, 1)), Integer.parseInt(pos.substring(1, 2))-1);
        } catch (NumberFormatException e) {
            throw new InvalidBoardPositionFormat(String.format("Correct format: A3, provided: %s. %s",pos, e.getMessage()));
        }
    }
}
