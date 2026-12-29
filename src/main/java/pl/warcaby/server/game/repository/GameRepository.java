package pl.warcaby.server.game.repository;

import java.util.Collection;
import java.util.Optional;
import java.util.function.Function;

import pl.warcaby.common.model.PlayerId;
import pl.warcaby.common.model.RoomId;
import pl.warcaby.server.game.model.Game;

public interface GameRepository {
    boolean saveIfAbsent(Game game);
    void delete(RoomId roomId);
    Optional<RoomId> findRoomIdByPlayer(PlayerId playerId);
    void unbindPlayers(Collection<PlayerId> playerIds, RoomId roomId);
    <R> Optional<R> executeInGame(RoomId roomId, Function<Game, R> action);
}
