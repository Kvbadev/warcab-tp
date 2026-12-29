package pl.warcaby.server.room.handlers;

import java.util.Objects;

import pl.warcaby.common.model.PlayerId;
import pl.warcaby.common.protocol.clientevents.SetPlayerReadyEvent;
import pl.warcaby.common.protocol.serverevents.ErrorEvent;
import pl.warcaby.server.controller.AbstractEventHandler;
import pl.warcaby.server.controller.EventSender;
import pl.warcaby.server.controller.session.ClientSession;
import pl.warcaby.server.room.RoomService;
import pl.warcaby.server.room.api.RoomDomainException;

public class SetReadyHandler extends AbstractEventHandler {
    private final RoomService roomService;
    private final EventSender eventSender;

    public SetReadyHandler(RoomService roomService, EventSender eventSender) {
        super(SetPlayerReadyEvent.class);
        this.roomService = Objects.requireNonNull(roomService, "roomService must not be null");
        this.eventSender = Objects.requireNonNull(eventSender, "eventSender must not be null");
    }

    public void handle(ClientSession session, SetPlayerReadyEvent event) {
        PlayerId playerId = toPlayerId(session);
        try {
            roomService.setReady(playerId, event.isReady());
        } catch (RoomDomainException e) {
            eventSender.sendTo(session, new ErrorEvent(e.getMessage()));
        }
    }
}
