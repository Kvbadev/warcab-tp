package pl.warcaby.client.ui;

import pl.warcaby.common.model.Board;
import pl.warcaby.common.model.Color;

public interface BoardRenderer {
    void render(Board board, Color perspective);
}
