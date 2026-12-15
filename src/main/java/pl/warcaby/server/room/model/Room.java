package pl.warcaby.server.room.model;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import pl.warcaby.server.controller.session.Session;
import pl.warcaby.server.room.api.RoomId;
import pl.warcaby.server.room.api.RoomSnapshot;

public class Room {
    private final RoomId id;
    private final RoomConfig config;
    private final List<Session> players;
    private final Set<String> readyPlayerIds = new HashSet<>();
    private RoomState state;

    public Room(RoomId id, RoomConfig config, Session creator) {
        this.id = id;
        this.config = config;
        this.players = new ArrayList<>(config.maxPlayers());
        this.players.add(creator);
        this.state = RoomState.WAITING;
    }

    public RoomId getId() {
        return id;
    }

    public synchronized RoomSnapshot addPlayer(Session session) {
        if (state == RoomState.FULL) {
            throw new RoomDomainException("Room is full");
        }
        if (state == RoomState.EMPTY) {
            throw new RoomDomainException("Room is not active");
        }
        if (players.contains(session)) {
            throw new RoomDomainException("You are already in the room");
        }

        players.add(session);
        updateState();
        return toSnapshot();
    }

    public synchronized RoomSnapshot setPlayerReady(Session session, boolean isReady) {
        if (!players.contains(session)) {
            throw new RoomDomainException("You are not in the room");
        }
        if (state != RoomState.FULL) {
            throw new RoomDomainException("Room is not full");
        }
        if (isReady) {
            readyPlayerIds.add(session.getId());
        }
        else {
            readyPlayerIds.remove(session.getId());
        }
        return toSnapshot();
    }

    public synchronized RoomSnapshot removePlayer(Session session) {
        if (players.remove(session)) {
            readyPlayerIds.clear();
        }
        updateState();
        return toSnapshot();
    }

    private void updateState() {
        if (players.isEmpty()) {
            state = RoomState.EMPTY;
        } else if (players.size() >= config.maxPlayers()) {
            state = RoomState.FULL;
        } else {
            state = RoomState.WAITING;
        }
    }

    public synchronized RoomSnapshot toSnapshot() {
        return new RoomSnapshot(
            id,
            state,
            List.copyOf(players),
            Set.copyOf(readyPlayerIds)
        );
    }
}
