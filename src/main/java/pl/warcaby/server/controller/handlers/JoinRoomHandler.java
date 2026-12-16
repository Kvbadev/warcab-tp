package pl.warcaby.server.controller.handlers;

import pl.warcaby.common.protocol.clientevents.JoinRoomEvent;
import pl.warcaby.server.controller.AbstractEventHandler;
import pl.warcaby.server.controller.session.ClientSession;
import pl.warcaby.server.room.RoomService;
import pl.warcaby.server.room.api.RoomId;

public class JoinRoomHandler extends AbstractEventHandler {
    private final RoomService roomService;

    public JoinRoomHandler(RoomService roomService) {
        super(JoinRoomEvent.class);
        this.roomService = roomService;
    }

    public void handle(ClientSession session, JoinRoomEvent event) {
        RoomId roomId = new RoomId(event.roomId());
        roomService.joinRoom(roomId, session);
    }
}
