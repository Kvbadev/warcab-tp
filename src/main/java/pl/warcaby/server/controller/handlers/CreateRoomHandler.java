package pl.warcaby.server.controller.handlers;

import pl.warcaby.common.protocol.clientevents.CreateRoomEvent;
import pl.warcaby.server.controller.AbstractEventHandler;
import pl.warcaby.server.controller.session.ClientSession;
import pl.warcaby.server.room.RoomService;

public class CreateRoomHandler extends AbstractEventHandler {
    private final RoomService roomService;

    public CreateRoomHandler(RoomService roomService) {
        super(CreateRoomEvent.class);
        this.roomService = roomService;
    }

    public void handle(ClientSession session, CreateRoomEvent event) {
        roomService.createRoom(session);
    }
}
