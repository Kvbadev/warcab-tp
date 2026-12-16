package pl.warcaby.server.room;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import pl.warcaby.common.protocol.serverevents.ErrorEvent;
import pl.warcaby.common.protocol.serverevents.PlayerLeftEvent;
import pl.warcaby.common.protocol.serverevents.PlayerReadySetEvent;
import pl.warcaby.common.protocol.serverevents.RoomCreatedEvent;
import pl.warcaby.common.protocol.serverevents.RoomJoinedEvent;
import pl.warcaby.server.controller.EventSender;
import pl.warcaby.server.controller.EventHandler;
import pl.warcaby.server.controller.Service;
import pl.warcaby.server.controller.session.Session;
import pl.warcaby.server.room.api.RoomId;
import pl.warcaby.server.room.api.RoomLifecycleListener;
import pl.warcaby.server.room.api.RoomSnapshot;
import pl.warcaby.server.room.handlers.CreateRoomHandler;
import pl.warcaby.server.room.handlers.JoinRoomHandler;
import pl.warcaby.server.room.handlers.LeaveRoomHandler;
import pl.warcaby.server.room.handlers.SetPlayerReadyHandler;
import pl.warcaby.server.room.model.RoomConfig;
import pl.warcaby.server.room.model.RoomDomainException;
import pl.warcaby.server.room.repository.RoomRepository;

public class RoomService implements Service {
    private final EventSender eventSender;
    private final RoomRepository repository;
    private final RoomIdGenerator idGenerator;
    private final List<RoomLifecycleListener> lifecycleListeners = new CopyOnWriteArrayList<>();

    public RoomService(EventSender eventSender, RoomRepository repository, RoomIdGenerator idGenerator) {
        this.eventSender = eventSender;
        this.repository = repository;
        this.idGenerator = idGenerator;
    }

    public void addLifecycleListener(RoomLifecycleListener listener) {
        lifecycleListeners.add(listener);
    }

    @Override
    public List<EventHandler> getHandlers() {
        return List.of(
            new CreateRoomHandler(this),
            new JoinRoomHandler(this),
            new SetPlayerReadyHandler(this),
            new LeaveRoomHandler(this)
        );
    }

    public void createRoom(Session session) {
        try {
            RoomSnapshot room = repository.create(idGenerator.nextId(), RoomConfig.standardCheckers(), session);
            eventSender.sendTo(session, new RoomCreatedEvent(room.id().value(), session.getId()));
        } catch (RoomDomainException e) {
            eventSender.sendTo(session, new ErrorEvent(e.getMessage()));
        }
    }

    public void joinRoom(RoomId roomId, Session session) {
        try {
            RoomSnapshot room = repository.join(roomId, session);
            eventSender.sendTo(room.allPlayers(), new RoomJoinedEvent(room.id().value(), session.getId()));
        } catch (RoomDomainException e) {
            eventSender.sendTo(session, new ErrorEvent(e.getMessage()));
        }
    }

    public void setReady(Session session, boolean isReady) {
        try {
            RoomSnapshot room = repository.setReady(session, isReady);
            eventSender.sendTo(room.allPlayers(), new PlayerReadySetEvent(session.getId(), isReady));
            if (room.isAllReady()) {
                lifecycleListeners.forEach(listener -> listener.onAllPlayersReady(room));
            }
        } catch (RoomDomainException e) {
            eventSender.sendTo(session, new ErrorEvent(e.getMessage()));
        }
    }

    public void leaveRoom(Session session) {
        repository.leave(session).ifPresent(room -> {
            if (room.isEmpty()) {
                lifecycleListeners.forEach(listener -> listener.onRoomClosed(room.id()));
            } else {
                eventSender.sendTo(room.allPlayers(), new PlayerLeftEvent(session.getId()));
                lifecycleListeners.forEach(listener -> listener.onPlayerLeft(room, session));
            }
        });
    }
}
