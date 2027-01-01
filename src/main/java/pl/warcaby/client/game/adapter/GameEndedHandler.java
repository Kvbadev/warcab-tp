package pl.warcaby.client.game.adapter;

import pl.warcaby.client.controller.AbstractEventHandler;
import pl.warcaby.client.game.GameClientService;
import pl.warcaby.common.protocol.serverevent.PlayerResignedEvent;

public class GameEndedHandler extends AbstractEventHandler {
    private final GameClientService gameService;

    public GameEndedHandler(GameClientService gameService) {
        super(PlayerResignedEvent.class);
        this.gameService = gameService;
    }

    public void handle(PlayerResignedEvent event) {
        gameService.onGameEnded("Player resigned");
    }
}
