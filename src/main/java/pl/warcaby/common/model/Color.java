package pl.warcaby.common.model;

public enum Color {
    BLACK, WHITE;
    public Color opposite() {
        return BLACK == this ? WHITE : BLACK;
    }
}
