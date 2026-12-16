package pl.warcaby.client.room.handlers;

import pl.warcaby.client.controller.AbstractEventHandler;
import pl.warcaby.client.room.RoomClientService;
import pl.warcaby.common.protocol.serverevents.PlayerReadySetEvent;

public class PlayerReadySetHandler extends AbstractEventHandler {
    private final RoomClientService roomService;

    public PlayerReadySetHandler(RoomClientService roomService) {
        super(PlayerReadySetEvent.class);
        this.roomService = roomService;
    }

    public void handle(PlayerReadySetEvent event) {
        roomService.onPlayerReadySet(event.playerId(), event.isReady());
    }
}
