package pl.warcaby.server;

import pl.warcaby.common.model.Board;
import pl.warcaby.common.model.Color;
import pl.warcaby.common.model.GameMove;
import pl.warcaby.common.model.IllegalMoveException;

public class GameEngineService {
    private final GameMoveValidator validator = new GameMoveValidator();

    public GameState applyMove(GameState state, Color playerColor, GameMove move) {
        if (state.currentTurn() != playerColor) {
            throw new IllegalMoveException("It is not your turn");
        }
        Board board = state.board();
        validator.validate(board, move, playerColor);
        Board updatedBoard = board.copy();
        updatedBoard.move(move.fields());
        return new GameState(updatedBoard, playerColor.opposite());
    }
}
