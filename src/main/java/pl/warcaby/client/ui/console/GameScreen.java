package pl.warcaby.client.ui.console;

import java.util.List;

import pl.warcaby.client.game.GameClientService;
import pl.warcaby.client.game.GameViewListener;
import pl.warcaby.client.ui.BoardRenderer;
import pl.warcaby.client.ui.ScreenNavigator;
import pl.warcaby.common.exception.InvalidBoardPositionFormat;
import pl.warcaby.common.model.Board;
import pl.warcaby.common.model.BoardPosition;
import pl.warcaby.common.model.GameMove;

public class GameScreen implements ConsoleScreen, GameViewListener {
    private final GameClientService gameService;
    private final BoardRenderer boardRenderer;
    private final ScreenNavigator navigator;

    public GameScreen(GameClientService gameService, BoardRenderer boardRenderer, ScreenNavigator navigator) {
        this.gameService = gameService;
        this.boardRenderer = boardRenderer;
        this.navigator = navigator;
    }

    @Override
    public void onGameChanged() {
        navigator.switchTo(this);
    }

    @Override
    public void onGameEnded(String reason) {
        navigator.showMessage("Game ended: " + reason);
    }

    @Override
    public void onGameMessage(String message) {
        navigator.showMessage(message);
    }

    @Override
    public void render() {
        Board board = gameService.getBoard();
        if (board == null) {
            return;
        }
        String turnInfo = (gameService.getCurrentTurn() == gameService.getMyColor()) ? "Your turn" : "Oponent's turn";
        System.out.println(turnInfo);
        boardRenderer.render(board, gameService.getMyColor());
    }

    @Override
    public void handleCommand(String command) {
        if ("move ".equals(command.substring(0,5)) && command.length() >= 10) {
            try {
                GameMove move = new GameMove(List.of(BoardPosition.fromString(command.substring(5, 7)), BoardPosition.fromString(command.substring(8, 10))));
                gameService.requestMove(move);
            } catch (InvalidBoardPositionFormat e) {
                System.out.println(e.getMessage());
            }
        } else if ("resign".equals(command)) {
            gameService.requestResign();
        } else {
            System.out.println("Unknown command");
        }
    }
}
