package pl.warcaby.server.room.handlers;

import pl.warcaby.common.protocol.clientevents.PlayerReadyEvent;
import pl.warcaby.server.controller.AbstractEventHandler;
import pl.warcaby.server.controller.session.ClientSession;
import pl.warcaby.server.room.RoomService;

public class PlayerReadyHandler extends AbstractEventHandler {
    private final RoomService roomService;

    public PlayerReadyHandler(RoomService roomService) {
        super(PlayerReadyEvent.class);
        this.roomService = roomService;
    }

    public void handle(ClientSession session, PlayerReadyEvent event) {
        boolean isReady = event.isReady();
        roomService.setReady(session, isReady);
    }
}
