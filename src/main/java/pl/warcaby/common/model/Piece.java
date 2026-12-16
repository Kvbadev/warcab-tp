package pl.warcaby.common.model;

public record Piece(
        Color color, boolean queen
) {
    @Override
    public String toString() {
        return color.toString()+(queen ? "Q" : "P");
    }
}

