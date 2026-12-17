package pl.warcaby.client.room;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public record ClientRoomState(
    String roomId,
    Map<String, Boolean> playersReady
) {
    public ClientRoomState {
        playersReady = Collections.unmodifiableMap(new LinkedHashMap<>(playersReady));
    }

    public static ClientRoomState created(String roomId, String creatorId) {
        Map<String, Boolean> initial = new LinkedHashMap<>();
        initial.put(creatorId, false);
        return new ClientRoomState(roomId, initial);
    }

    public ClientRoomState withPlayerJoined(String playerId) {
        Map<String, Boolean> updated = new LinkedHashMap<>(playersReady);
        updated.putIfAbsent(playerId, false);
        return new ClientRoomState(roomId, updated);
    }

    public ClientRoomState withPlayersJoined(List<String> playerIds) {
        Map<String, Boolean> updated = new LinkedHashMap<>(playersReady);
        playerIds.forEach(playerId -> updated.putIfAbsent(playerId, false));
        return new ClientRoomState(roomId, updated);
    }

    public ClientRoomState withPlayerReady(String playerId, boolean isReady) {
        if (!playersReady.containsKey(playerId)) {
            return this;
        }
        Map<String, Boolean> updated = new LinkedHashMap<>(playersReady);
        updated.put(playerId, isReady);
        return new ClientRoomState(roomId, updated);
    }

    public ClientRoomState withAllUnready() {
        Map<String, Boolean> reset = new LinkedHashMap<>();
        for (String playerId : playersReady.keySet()) {
            reset.put(playerId, false);
        }
        return new ClientRoomState(roomId, reset);
    }

    public ClientRoomState withPlayerLeft(String playerId) {
        Map<String, Boolean> updated = new LinkedHashMap<>(playersReady);
        updated.remove(playerId);
        for (String id : updated.keySet()) {
            updated.put(id, false);
        }
        return new ClientRoomState(roomId, updated);
    }

    public int totalPlayers() {
        return playersReady.size();
    }

    public long readyCount() {
        return playersReady.values().stream().filter(Boolean::booleanValue).count();
    }

    public boolean isPlayerReady(String playerId) {
        return playersReady.getOrDefault(playerId, false);
    }
}
