package pl.warcaby.server.room.handlers;

import pl.warcaby.common.model.PlayerId;
import pl.warcaby.common.protocol.clientevents.CreateRoomEvent;
import pl.warcaby.common.protocol.serverevents.ErrorEvent;
import pl.warcaby.common.protocol.serverevents.RoomCreatedEvent;
import pl.warcaby.server.controller.AbstractEventHandler;
import pl.warcaby.server.controller.EventSender;
import pl.warcaby.server.controller.session.ClientSession;
import pl.warcaby.server.room.RoomService;
import pl.warcaby.server.room.api.RoomDomainException;
import pl.warcaby.server.room.api.RoomSnapshot;

public class CreateRoomHandler extends AbstractEventHandler {
    private final RoomService roomService;
    private final EventSender eventSender;

    public CreateRoomHandler(RoomService roomService, EventSender eventSender) {
        super(CreateRoomEvent.class);
        this.roomService = roomService;
        this.eventSender = eventSender;
    }

    public void handle(ClientSession session, CreateRoomEvent event) {
        PlayerId playerId = toPlayerId(session);
        try {
            RoomSnapshot roomSnapshot = roomService.createRoom(playerId);
            eventSender.sendTo(session, new RoomCreatedEvent(roomSnapshot.id().value(), playerId.value()));
        } catch (RoomDomainException e) {
            eventSender.sendTo(session, new ErrorEvent(e.getMessage()));
        }
    }
}
