package pl.warcaby.client.game.handlers;

import pl.warcaby.client.controller.AbstractEventHandler;
import pl.warcaby.client.game.GameClientService;
import pl.warcaby.common.protocol.serverevents.MoveMadeEvent;

public class MoveMadeHandler extends AbstractEventHandler {
    private final GameClientService gameService;

    public MoveMadeHandler(GameClientService gameService) {
        super(MoveMadeEvent.class);
        this.gameService = gameService;
    }

    public void handle(MoveMadeEvent event) {
        gameService.onMoveMade(event.move(), event.nextTurn());
    }
}
