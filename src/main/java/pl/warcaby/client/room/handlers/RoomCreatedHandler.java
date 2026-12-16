package pl.warcaby.client.room.handlers;

import pl.warcaby.client.controller.AbstractEventHandler;
import pl.warcaby.client.room.RoomClientService;
import pl.warcaby.common.protocol.serverevents.RoomCreatedEvent;

public class RoomCreatedHandler extends AbstractEventHandler {
    private final RoomClientService roomService;

    public RoomCreatedHandler(RoomClientService roomService) {
        super(RoomCreatedEvent.class);
        this.roomService = roomService;
    }

    public void handle(RoomCreatedEvent event) {
        roomService.onRoomCreated(event.roomId(), event.playerId());
    }
}
