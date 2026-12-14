package pl.warcaby.model;

import java.io.Serializable;

public record GameMove(BoardPosition oldPos, BoardPosition newPos) implements Serializable {
}
