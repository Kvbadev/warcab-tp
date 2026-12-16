package pl.warcaby.server;

import pl.warcaby.common.model.Board;
import pl.warcaby.common.model.Color;

public record GameState(Board board, Color currentTurn) {
}
