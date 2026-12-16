package pl.warcaby.client.game;

import java.util.Optional;

import pl.warcaby.common.model.Board;
import pl.warcaby.common.model.Color;
import pl.warcaby.common.model.GameMove;

public abstract class GameCommands {
    protected Board board;
    protected Color myColor;
    protected Color currentTurn;
    public abstract void requestMove(GameMove move);
    public abstract void requestResign();

    public Board getBoard() {
        return board;
    }

    public Color getMyColor() {
        return myColor;
    }

    public Color getCurrentTurn() {
        return currentTurn;
    }
}
