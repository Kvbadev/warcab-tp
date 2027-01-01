package pl.warcaby.server.room.adapter;

import pl.warcaby.common.model.PlayerId;
import pl.warcaby.common.protocol.serverevent.PlayerLeftEvent;
import pl.warcaby.common.protocol.serverevent.PlayerReadySetEvent;
import pl.warcaby.server.controller.EventSender;
import pl.warcaby.server.room.api.RoomLifecycleListener;
import pl.warcaby.server.room.api.RoomSnapshot;

public class RoomNotifier implements RoomLifecycleListener {
    private final EventSender eventSender;

    public RoomNotifier(EventSender eventSender) {
        this.eventSender = eventSender;
    }

    @Override
    public void onPlayerReadySet(RoomSnapshot room, PlayerId playerId, boolean isReady) {
        eventSender.sendToPlayers(room.allPlayerIds(), new PlayerReadySetEvent(playerId.value(), isReady));
    }

    @Override
    public void onPlayerLeft(RoomSnapshot room, PlayerId playerId) {
        eventSender.sendToPlayers(room.allPlayerIds(), new PlayerLeftEvent(playerId.value()));
    }
}
