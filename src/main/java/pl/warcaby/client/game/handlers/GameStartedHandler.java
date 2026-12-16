package pl.warcaby.client.game.handlers;

import pl.warcaby.client.controller.AbstractEventHandler;
import pl.warcaby.client.game.GameClientService;
import pl.warcaby.common.model.Color;
import pl.warcaby.common.protocol.serverevents.GameStartedEvent;

public class GameStartedHandler extends AbstractEventHandler {
    private final GameClientService gameService;

    public GameStartedHandler(GameClientService gameService) {
        super(GameStartedEvent.class);
        this.gameService = gameService;
    }

    public void handle(GameStartedEvent event) {
        gameService.onGameStarted(Color.BLACK);
    }
}
