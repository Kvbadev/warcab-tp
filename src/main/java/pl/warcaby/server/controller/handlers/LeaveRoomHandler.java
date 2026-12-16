package pl.warcaby.server.controller.handlers;

import pl.warcaby.common.protocol.clientevents.LeaveRoomEvent;
import pl.warcaby.server.controller.AbstractEventHandler;
import pl.warcaby.server.controller.session.ClientSession;
import pl.warcaby.server.room.RoomService;

public class LeaveRoomHandler extends AbstractEventHandler {
    private final RoomService roomService;

    public LeaveRoomHandler(RoomService roomService) {
        super(LeaveRoomEvent.class);
        this.roomService = roomService;
    }

    public void handle(ClientSession session, LeaveRoomEvent event) {
        roomService.leaveRoom(session);
    }
}
