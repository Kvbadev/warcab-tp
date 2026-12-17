package pl.warcaby.server.room;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import pl.warcaby.common.exception.IllegalMoveException;
import pl.warcaby.common.model.GameMove;
import pl.warcaby.common.protocol.serverevents.ErrorEvent;
import pl.warcaby.common.protocol.serverevents.MoveMadeEvent;
import pl.warcaby.common.protocol.serverevents.PlayerLeftEvent;
import pl.warcaby.common.protocol.serverevents.PlayerReadySetEvent;
import pl.warcaby.common.protocol.serverevents.RoomCreatedEvent;
import pl.warcaby.common.protocol.serverevents.PlayerJoinedEvent;
import pl.warcaby.server.controller.EventHandler;
import pl.warcaby.server.controller.EventSender;
import pl.warcaby.server.controller.Service;
import pl.warcaby.server.controller.handlers.MakeMoveHandler;
import pl.warcaby.server.controller.session.Session;
import pl.warcaby.server.room.api.RoomId;
import pl.warcaby.server.room.api.RoomLifecycleListener;
import pl.warcaby.server.room.api.RoomReadyResult;
import pl.warcaby.server.room.api.RoomSnapshot;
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
        return List.of(new MakeMoveHandler(this::makeMove));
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
            eventSender.sendTo(room.allPlayers(), new PlayerJoinedEvent(room.id().value(), room.allPlayerIds()));
        } catch (RoomDomainException e) {
            eventSender.sendTo(session, new ErrorEvent(e.getMessage()));
        }
    }

    public synchronized void setReady(Session session, boolean isReady) {
        try {
            RoomReadyResult result = repository.setReady(session, isReady);
            RoomSnapshot room = result.room();
            eventSender.sendTo(room.allPlayers(), new PlayerReadySetEvent(session.getId(), isReady));
            result.firstTurn().ifPresent(firstTurn ->
                lifecycleListeners.forEach(listener -> listener.onGameStarted(room, firstTurn)));
        } catch (RoomDomainException e) {
            eventSender.sendTo(session, new ErrorEvent(e.getMessage()));
        }
    }

    public synchronized void makeMove(Session session, GameMove move) {
        RoomSnapshot room;
        try {
            room = repository.makeMove(session, move);
        } catch (RoomDomainException | IllegalMoveException e) {
            eventSender.sendTo(session, new ErrorEvent(e.getMessage()));
            return;
        }
        eventSender.sendTo(room.allPlayers(), new MoveMadeEvent(move));
    }

    public synchronized void leaveRoom(Session session) {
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
