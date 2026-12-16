package pl.warcaby.client.game;

import pl.warcaby.common.model.Board;
import pl.warcaby.common.model.Color;
import pl.warcaby.common.model.GameMove;

public record ClientGameState(
    Board board,
    Color myColor,
    Color currentTurn
) {
    public static ClientGameState started(Color color) {
        return new ClientGameState(Board.standardCheckerBoard(), color, Color.WHITE);
    }

    public ClientGameState withMoveMade(GameMove move, Color nextTurn) {
        board.move(move.fields().get(0), move.fields().get(1));
        return new ClientGameState(board, myColor, nextTurn);
    }

    public boolean isMyTurn() {
        return myColor == currentTurn;
    }
}
