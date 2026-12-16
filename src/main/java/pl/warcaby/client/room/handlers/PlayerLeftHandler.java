package pl.warcaby.client.room.handlers;

import pl.warcaby.client.controller.AbstractEventHandler;
import pl.warcaby.client.room.RoomClientService;
import pl.warcaby.common.protocol.serverevents.PlayerLeftEvent;

public class PlayerLeftHandler extends AbstractEventHandler {
    private final RoomClientService roomService;

    public PlayerLeftHandler(RoomClientService roomService) {
        super(PlayerLeftEvent.class);
        this.roomService = roomService;
    }

    public void handle(PlayerLeftEvent event) {
        roomService.onPlayerLeft(event.playerId());
    }
}
