package pl.warcaby.server.game.handlers;

import pl.warcaby.common.exception.IllegalMoveException;
import pl.warcaby.common.protocol.clientevents.MakeMoveEvent;
import pl.warcaby.common.protocol.serverevents.ErrorEvent;
import pl.warcaby.common.protocol.serverevents.MoveMadeEvent;
import pl.warcaby.server.controller.AbstractEventHandler;
import pl.warcaby.server.controller.EventSender;
import pl.warcaby.server.controller.session.ClientSession;
import pl.warcaby.server.game.GameService;
import pl.warcaby.server.game.api.GameDomainException;
import pl.warcaby.server.game.api.GameSnapshot;

public class MakeMoveHandler extends AbstractEventHandler {
    private final GameService gameService;
    private final EventSender eventSender;

    public MakeMoveHandler(GameService gameService, EventSender eventSender) {
        super(MakeMoveEvent.class);
        this.gameService = gameService;
        this.eventSender = eventSender;
    }

    public void handle(ClientSession session, MakeMoveEvent event) {
        try {
            GameSnapshot snapshot = gameService.makeMove(toPlayerId(session), event.move());
            eventSender.sendToPlayers(snapshot.allPlayerIds(), new MoveMadeEvent(event.move()));
        } catch (GameDomainException | IllegalMoveException e) {
            eventSender.sendTo(session, new ErrorEvent(e.getMessage()));
        }
    }
}
