package pl.warcaby.client.room.handlers;

import pl.warcaby.client.controller.AbstractEventHandler;
import pl.warcaby.client.room.RoomClientService;
import pl.warcaby.common.protocol.serverevents.PlayerJoinedEvent;

public class RoomJoinedHandler extends AbstractEventHandler {
    private final RoomClientService roomService;

    public RoomJoinedHandler(RoomClientService roomService) {
        super(PlayerJoinedEvent.class);
        this.roomService = roomService;
    }

    public void handle(PlayerJoinedEvent event) {
        roomService.onPlayerJoined(event.roomId(), event.playerIds());
    }
}
