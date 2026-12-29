package pl.warcaby.server.room.handlers;

import java.util.List;

import pl.warcaby.common.model.PlayerId;
import pl.warcaby.common.model.RoomId;
import pl.warcaby.common.protocol.clientevents.JoinRoomEvent;
import pl.warcaby.common.protocol.serverevents.ErrorEvent;
import pl.warcaby.common.protocol.serverevents.PlayerJoinedEvent;
import pl.warcaby.server.controller.AbstractEventHandler;
import pl.warcaby.server.controller.EventSender;
import pl.warcaby.server.controller.session.ClientSession;
import pl.warcaby.server.room.RoomService;
import pl.warcaby.server.room.api.RoomDomainException;
import pl.warcaby.server.room.api.RoomSnapshot;

public class JoinRoomHandler extends AbstractEventHandler {
    private final RoomService roomService;
    private final EventSender eventSender;

    public JoinRoomHandler(RoomService roomService, EventSender eventSender) {
        super(JoinRoomEvent.class);
        this.roomService = roomService;
        this.eventSender = eventSender;
    }

    public void handle(ClientSession session, JoinRoomEvent event) {
        PlayerId playerId = toPlayerId(session);
        try {
            RoomId roomId = new RoomId(event.roomId());
            RoomSnapshot room = roomService.joinRoom(roomId, playerId);
            List<String> rawIds = room.allPlayerIds().stream()
                .map(PlayerId::value)
                .toList();
            eventSender.sendToPlayers(
                room.allPlayerIds(),
                new PlayerJoinedEvent(room.id().value(), rawIds)
            );
        } catch (RoomDomainException | IllegalArgumentException e) {
            eventSender.sendTo(session, new ErrorEvent(e.getMessage()));
        }
    }
}
