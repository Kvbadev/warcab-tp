package pl.warcaby.server.room.handlers;

import java.util.List;

import pl.warcaby.server.controller.EventHandler;
import pl.warcaby.server.controller.EventSender;
import pl.warcaby.server.room.RoomService;

public class RoomHandlers {
    private final List<EventHandler> handlers;

    public RoomHandlers(RoomService roomService, EventSender eventSender) {
        this.handlers = List.of(
            new CreateRoomHandler(roomService, eventSender),
            new JoinRoomHandler(roomService, eventSender),
            new SetReadyHandler(roomService, eventSender),
            new LeaveRoomHandler(roomService, eventSender)
        );
    }

    public List<EventHandler> getHandlers() {
        return handlers;
    }
}
