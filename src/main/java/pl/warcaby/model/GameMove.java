package pl.warcaby.model;

import java.io.Serializable;

public record GameMove(int newX, int newY) implements Serializable {
    public String serialize() {
        return "{"+newX+","+newY+"}";
    }
}
