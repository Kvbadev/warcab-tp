package pl.warcaby.model;

public enum Color {
    BLACK, WHITE;
    public Color opposite() {
        return BLACK == this ? WHITE : BLACK;
    }
}
