package pl.warcaby.server.game.repository;

import java.util.Collection;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Function;

import pl.warcaby.common.model.PlayerId;
import pl.warcaby.common.model.RoomId;
import pl.warcaby.server.game.model.Game;

public class InMemoryGameRepository implements GameRepository {
    private final Map<RoomId, Game> games = new ConcurrentHashMap<>();
    private final Map<PlayerId, RoomId> playerGames = new ConcurrentHashMap<>();

    @Override
    public boolean saveIfAbsent(Game game) {
        RoomId roomId = game.getRoomId();
        if (games.putIfAbsent(roomId, game) != null) {
            return false;
        }
        for (PlayerId playerId : game.getPlayerIds()) {
            playerGames.put(playerId, roomId);
        }
        return true;
    }

    @Override
    public void delete(RoomId roomId) {
        Game removed = games.remove(roomId);
        if (removed != null) {
            unbindPlayers(removed.getPlayerIds(), roomId);
        }
    }

    @Override
    public Optional<RoomId> findRoomIdByPlayer(PlayerId playerId) {
        return Optional.ofNullable(playerGames.get(playerId));
    }

    @Override
    public void unbindPlayers(Collection<PlayerId> playerIds, RoomId roomId) {
        for (PlayerId playerId : playerIds) {
            playerGames.remove(playerId, roomId);
        }
    }

    @Override
    public <R> Optional<R> executeInGame(RoomId roomId, Function<Game, R> action) {
        AtomicReference<R> resultRef = new AtomicReference<>();
        games.computeIfPresent(roomId, (id, game) -> {
            R result = Objects.requireNonNull(action.apply(game), "Action result must not be null");
            resultRef.set(result);
            return game.isFinished() ? null : game;
        });
        return Optional.ofNullable(resultRef.get());
    }
}
