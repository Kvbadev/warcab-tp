package pl.warcaby.server.room.api;

import pl.warcaby.common.model.Color;
import pl.warcaby.common.protocol.serverevents.GameStartedEvent;
import pl.warcaby.server.controller.EventSender;
import pl.warcaby.server.controller.session.Session;

public class RoomLifecycleListener {
    private final EventSender eventSender;

    public RoomLifecycleListener(EventSender eventSender) {
        this.eventSender = eventSender;
    }

    public void onAllPlayersReady(RoomSnapshot room) {
        for (int i = 0; i < room.allPlayers().size(); i++) {
            var p = room.allPlayers().get(i);
            eventSender.sendTo(p, new GameStartedEvent(i % 2 == 0 ? Color.BLACK : Color.WHITE, Color.WHITE));
        }

    }

    public void onPlayerLeft(RoomSnapshot room, Session player) {

    }

    public void onRoomClosed(RoomId roomId) {

    }
}
