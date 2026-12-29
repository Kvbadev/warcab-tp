package pl.warcaby.server.game;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;
import java.util.function.Function;

import pl.warcaby.common.model.Board;
import pl.warcaby.common.model.Color;
import pl.warcaby.common.model.GameMove;
import pl.warcaby.common.model.PlayerId;
import pl.warcaby.common.model.RoomId;
import pl.warcaby.server.game.api.GameDomainException;
import pl.warcaby.server.game.api.GameLifecycleListener;
import pl.warcaby.server.game.api.GameSnapshot;
import pl.warcaby.server.game.model.Game;
import pl.warcaby.server.game.repository.GameRepository;

public class GameService {
    private static final Color FIRST_TURN = Color.WHITE;

    private final GameRepository repository;
    private final List<GameLifecycleListener> lifecycleListeners = new CopyOnWriteArrayList<>();
    private final Map<RoomId, PlayerId> lastWhitePlayers = new ConcurrentHashMap<>();

    public GameService(GameRepository repository) {
        this.repository = repository;
    }

    public void addLifecycleListener(GameLifecycleListener listener) {
        lifecycleListeners.add(listener);
    }

    public void startGame(RoomId roomId, List<PlayerId> players) {
        if (players.size() != 2) {
            throw new GameDomainException("Game requires exactly 2 players");
        }

        PlayerId first = players.get(0);
        PlayerId second = players.get(1);

        boolean swap = first.equals(lastWhitePlayers.get(roomId));
        PlayerId whitePlayer = swap ? second : first;
        PlayerId blackPlayer = swap ? first : second;

        Map<PlayerId, Color> playerColors = Map.of(
            whitePlayer, Color.WHITE,
            blackPlayer, Color.BLACK
        );

        Game game = new Game(roomId, playerColors, Board.standardCheckerBoard(), FIRST_TURN);
        GameSnapshot snapshot = game.toSnapshot();

        if (!repository.saveIfAbsent(game)) {
            return;
        }

        lastWhitePlayers.put(roomId, whitePlayer);
        notifyListeners(listener -> listener.onGameStarted(snapshot));
    }

    public GameSnapshot makeMove(PlayerId playerId, GameMove move) {
        RoomId roomId = repository.findRoomIdByPlayer(playerId)
            .orElseThrow(() -> new GameDomainException("You are not in an active game"));

        GameSnapshot snapshot = repository.executeInGame(roomId, game -> game.makeMove(playerId, move))
            .orElseThrow(() -> {
                repository.unbindPlayers(List.of(playerId), roomId);
                return new GameDomainException("Game is no longer active");
            });

        if (snapshot.isFinished()) {
            repository.unbindPlayers(snapshot.allPlayerIds(), roomId);
            notifyListeners(listener -> listener.onGameFinished(snapshot));
        }
        return snapshot;
    }

    public void handlePlayerLeft(RoomId roomId, PlayerId playerId) {
        lastWhitePlayers.remove(roomId);

        Optional<GameSnapshot> finishedOpt = repository
            .executeInGame(roomId, game -> game.finishByPlayerLeft(playerId))
            .flatMap(Function.identity());

        finishedOpt.ifPresent(snapshot -> {
            repository.unbindPlayers(snapshot.allPlayerIds(), roomId);
            notifyListeners(listener -> listener.onGameFinished(snapshot));
        });
    }

    public void removeGame(RoomId roomId) {
        lastWhitePlayers.remove(roomId);
        repository.delete(roomId);
    }

    private void notifyListeners(Consumer<GameLifecycleListener> action) {
        for (GameLifecycleListener listener : lifecycleListeners) {
            try {
                action.accept(listener);
            } catch (RuntimeException e) {
                System.err.println("Error in GameLifecycleListener: " + e.getMessage());
            }
        }
    }

}
