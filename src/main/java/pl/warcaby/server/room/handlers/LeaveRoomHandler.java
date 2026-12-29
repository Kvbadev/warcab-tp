package pl.warcaby.server.room.handlers;

import pl.warcaby.common.model.PlayerId;
import pl.warcaby.common.protocol.clientevents.LeaveRoomEvent;
import pl.warcaby.common.protocol.serverevents.ErrorEvent;
import pl.warcaby.common.protocol.serverevents.PlayerLeftEvent;
import pl.warcaby.server.controller.AbstractEventHandler;
import pl.warcaby.server.controller.EventSender;
import pl.warcaby.server.controller.session.ClientSession;
import pl.warcaby.server.room.RoomService;

public class LeaveRoomHandler extends AbstractEventHandler {
    private final RoomService roomService;
    private final EventSender eventSender;

    public LeaveRoomHandler(RoomService roomService, EventSender eventSender) {
        super(LeaveRoomEvent.class);
        this.roomService = roomService;
        this.eventSender = eventSender;
    }

    public void handle(ClientSession session, LeaveRoomEvent event) {
        PlayerId playerId = toPlayerId(session);
        roomService.leaveRoom(playerId).ifPresentOrElse(
            room -> eventSender.sendTo(session, new PlayerLeftEvent(playerId.value())),
            () -> eventSender.sendTo(session, new ErrorEvent("You are not in a room"))
        );
    }
}
