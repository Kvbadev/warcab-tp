package pl.warcaby.server.controller.handlers;

import java.util.function.BiConsumer;

import pl.warcaby.common.model.GameMove;
import pl.warcaby.common.protocol.clientevents.MakeMoveEvent;
import pl.warcaby.server.controller.AbstractEventHandler;
import pl.warcaby.server.controller.session.ClientSession;

public class MakeMoveHandler extends AbstractEventHandler {
    private final BiConsumer<ClientSession, GameMove> makeMove;

    public MakeMoveHandler(BiConsumer<ClientSession, GameMove> makeMove) {
        super(MakeMoveEvent.class);
        this.makeMove = makeMove;
    }

    public void handle(ClientSession session, MakeMoveEvent event) {
        makeMove.accept(session, event.move());
    }
}
