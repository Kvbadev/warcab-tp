package pl.warcaby.server.game.handlers;

import java.util.List;

import pl.warcaby.server.controller.EventHandler;
import pl.warcaby.server.controller.EventSender;
import pl.warcaby.server.game.GameService;

public class GameHandlers {
    private final List<EventHandler> handlers;

    public GameHandlers(GameService gameService, EventSender eventSender) {
        this.handlers = List.of(
            new MakeMoveHandler(gameService, eventSender)
        );
    }

    public List<EventHandler> getHandlers() {
        return handlers;
    }
}
