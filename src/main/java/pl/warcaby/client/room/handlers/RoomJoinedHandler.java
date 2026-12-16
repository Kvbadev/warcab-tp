package pl.warcaby.client.room.handlers;

import pl.warcaby.client.controller.AbstractEventHandler;
import pl.warcaby.client.room.RoomClientService;
import pl.warcaby.common.protocol.serverevents.RoomJoinedEvent;

public class RoomJoinedHandler extends AbstractEventHandler {
    private final RoomClientService roomService;

    public RoomJoinedHandler(RoomClientService roomService) {
        super(RoomJoinedEvent.class);
        this.roomService = roomService;
    }

    public void handle(RoomJoinedEvent event) {
        roomService.onRoomJoined(event.roomId(), event.playerId());
    }
}
