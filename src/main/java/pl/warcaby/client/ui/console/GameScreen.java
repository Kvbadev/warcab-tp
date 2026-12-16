package pl.warcaby.client.ui.console;

import java.util.List;

import pl.warcaby.client.game.GameCommands;
import pl.warcaby.client.game.GameViewListener;
import pl.warcaby.client.ui.BoardRenderer;
import pl.warcaby.client.ui.ScreenNavigator;
import pl.warcaby.common.model.BoardPosition;
import pl.warcaby.common.model.GameMove;

public class GameScreen implements ConsoleScreen, GameViewListener {
    private final GameCommands gameCommands;
    private final BoardRenderer boardRenderer;
    private final ScreenNavigator navigator;

    public GameScreen(GameCommands gameCommands, BoardRenderer boardRenderer, ScreenNavigator navigator) {
        this.gameCommands = gameCommands;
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
        gameCommands.getCurrentGame().ifPresent(current -> {
            if (current == null) {
                return;
            }
            String turnInfo = current.isMyTurn() ? "Your turn" : "Oponent's turn";
            System.out.println(turnInfo);
            boardRenderer.render(current.board(), current.myColor());
        });
    }

    @Override
    public void handleCommand(String command) {
        if ("move ".equals(command.substring(0,5))) {
            GameMove move = new GameMove(List.of(BoardPosition.fromString(command.substring(5, 7)), BoardPosition.fromString(command.substring(8, 10))));
            gameCommands.requestMove(move);
        } else if ("resign".equals(command)) {
            gameCommands.requestResign();
        } else {
            System.out.println("Unknown command");
        }
    }
}
