package pl.warcaby.server.room.handlers;

import pl.warcaby.common.protocol.clientevents.SetPlayerReadyEvent;
import pl.warcaby.server.controller.AbstractEventHandler;
import pl.warcaby.server.controller.session.ClientSession;
import pl.warcaby.server.room.RoomService;

public class SetPlayerReadyHandler extends AbstractEventHandler {
    private final RoomService roomService;

    public SetPlayerReadyHandler(RoomService roomService) {
        super(SetPlayerReadyEvent.class);
        this.roomService = roomService;
    }

    public void handle(ClientSession session, SetPlayerReadyEvent event) {
        boolean isReady = event.isReady();
        roomService.setReady(session, isReady);
    }
}
