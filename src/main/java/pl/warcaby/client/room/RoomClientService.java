package pl.warcaby.client.room;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Optional;

import pl.warcaby.client.controller.EventHandler;
import pl.warcaby.client.controller.EventSender;
import pl.warcaby.client.controller.Service;
import pl.warcaby.client.room.handlers.RoomCreatedHandler;
import pl.warcaby.client.room.handlers.RoomJoinedHandler;
import pl.warcaby.client.room.handlers.PlayerLeftHandler;
import pl.warcaby.client.room.handlers.PlayerReadySetHandler;
import pl.warcaby.common.protocol.clientevents.CreateRoomEvent;
import pl.warcaby.common.protocol.clientevents.JoinRoomEvent;
import pl.warcaby.common.protocol.clientevents.LeaveRoomEvent;
import pl.warcaby.common.protocol.clientevents.SetPlayerReadyEvent;

public class RoomClientService implements Service, RoomCommands {
    private final EventSender eventSender;
    private volatile RoomViewListener viewListener = new RoomViewListener() {};
    private volatile ClientRoomState currentState;

    public RoomClientService(EventSender eventSender) {
        this.eventSender = eventSender;
    }

    public void setViewListener(RoomViewListener viewListener) {
        this.viewListener = (viewListener != null) ? viewListener : new RoomViewListener() {};
    }

    @Override
    public List<EventHandler> getHandlers() {
        return List.of(
            new RoomCreatedHandler(this),
            new RoomJoinedHandler(this),
            new PlayerReadySetHandler(this),
            new PlayerLeftHandler(this)
        );
    }

    public void requestCreateRoom() {
        if (currentState != null) {
            throw new IllegalStateException("You are already in the room " + currentState.roomId());
        }
        eventSender.send(new CreateRoomEvent());
    }
    
    public void requestJoinRoom(String roomId) {
        if (currentState != null) {
            throw new IllegalStateException("You are already in the room " + currentState.roomId());
        }
        if (roomId == null || roomId.isBlank()) {
            throw new IllegalArgumentException("Provide room ID");
        }
        eventSender.send(new JoinRoomEvent(roomId));
    }

    public void requestSetReady(boolean isReady) {
        if (currentState == null) {
            throw new IllegalStateException("You are not in a room");
        }
        eventSender.send(new SetPlayerReadyEvent(isReady));
    }

    public void requestLeaveRoom() {
        if (currentState == null) {
            throw new IllegalStateException("You are not in a room");
        }
        eventSender.send(new LeaveRoomEvent());
        this.currentState = null;
        viewListener.onRoomLeft();
    }

    public synchronized void onRoomCreated(String roomId, String creatorId) {
        this.currentState = ClientRoomState.created(roomId, creatorId);
        viewListener.onRoomMessage("Created room " + roomId);
        viewListener.onRoomChanged();
    }

    public void onRoomJoined(String roomId, String playerId) {
        this.currentState = (currentState != null && currentState.roomId().equals(roomId))
            ? currentState.withPlayerJoined(playerId)
            : new ClientRoomState(roomId, new LinkedHashMap<>()).withPlayerJoined(playerId);

        viewListener.onRoomMessage("Player " + playerId + " joined room " + roomId);
        viewListener.onRoomChanged();
    }

    public synchronized void onPlayerReadySet(String playerId, boolean isReady) {
        if (currentState == null) {
            return;
        }
        this.currentState = currentState.withPlayerReady(playerId, isReady);
        String status = isReady ? " is ready " : " is unready ";
        viewListener.onRoomMessage("Player " + playerId + status);
        viewListener.onRoomChanged();
    }

    public synchronized void onPlayerLeft(String playerId) {
        if (currentState == null) {
            return;
        }
        this.currentState = currentState.withPlayerLeft(playerId);
        viewListener.onRoomMessage("Player " + playerId + " left room");
        viewListener.onRoomChanged();
    }

    public void resetAllReady() {
        if (currentState != null) {
            this.currentState = currentState.withAllUnready();
        }
    }

    public Optional<ClientRoomState> getCurrentRoom() {
        return Optional.of(currentState);
    }
}