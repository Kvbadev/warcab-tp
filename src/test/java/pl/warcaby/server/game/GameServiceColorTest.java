package pl.warcaby.server.game;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import pl.warcaby.common.model.Color;
import pl.warcaby.common.model.PlayerId;
import pl.warcaby.common.model.RoomId;
import pl.warcaby.server.game.api.GameLifecycleListener;
import pl.warcaby.server.game.api.GameSnapshot;
import pl.warcaby.server.game.repository.GameRepository;
import pl.warcaby.server.game.repository.InMemoryGameRepository;

class GameServiceColorTest {
    private final RoomId roomId = new RoomId("room");
    private final PlayerId creator = new PlayerId("creator");
    private final PlayerId guest = new PlayerId("guest");

    private GameRepository repository;
    private GameService service;
    private List<GameSnapshot> startedGames;
    private List<GameSnapshot> finishedGames;

    @BeforeEach
    void setUp() {
        repository = new InMemoryGameRepository();
        service = new GameService(repository);
        startedGames = new ArrayList<>();
        finishedGames = new ArrayList<>();

        service.addLifecycleListener(new GameLifecycleListener() {
            @Override
            public void onGameStarted(GameSnapshot game) {
                startedGames.add(game);
            }

            @Override
            public void onGameFinished(GameSnapshot game) {
                finishedGames.add(game);
            }
        });
    }

    @Test
    void assignsWhiteToCreatorAndSwapsColorsOnRematches() {
        service.startGame(roomId, List.of(creator, guest));
        GameSnapshot firstGame = startedGames.getLast();
        assertEquals(Color.WHITE, firstGame.currentTurn());
        assertEquals(Color.WHITE, firstGame.playerColors().get(creator));
        assertEquals(Color.BLACK, firstGame.playerColors().get(guest));

        repository.delete(roomId);
        service.startGame(roomId, List.of(creator, guest));
        GameSnapshot secondGame = startedGames.getLast();
        assertEquals(Color.WHITE, secondGame.currentTurn());
        assertEquals(Color.BLACK, secondGame.playerColors().get(creator));
        assertEquals(Color.WHITE, secondGame.playerColors().get(guest));

        repository.delete(roomId);
        service.startGame(roomId, List.of(creator, guest));
        GameSnapshot thirdGame = startedGames.getLast();
        assertEquals(Color.WHITE, thirdGame.playerColors().get(creator));
        assertEquals(Color.BLACK, thirdGame.playerColors().get(guest));
    }

    @Test
    void doesNotStartDuplicateGameWhileOneIsAlreadyActive() {
        service.startGame(roomId, List.of(creator, guest));
        service.startGame(roomId, List.of(creator, guest));

        assertEquals(1, startedGames.size());
    }

    @Test
    void resetsColorSwapAndFinishesGameWhenPlayerLeaves() {
        service.startGame(roomId, List.of(creator, guest));
        service.handlePlayerLeft(roomId, guest);

        assertEquals(1, finishedGames.size());
        GameSnapshot finished = finishedGames.getFirst();
        assertTrue(finished.isFinished());
        assertEquals(Optional.of(creator), finished.winner());

        service.startGame(roomId, List.of(creator, guest));
        GameSnapshot newGame = startedGames.getLast();
        assertEquals(Color.WHITE, newGame.playerColors().get(creator));
        assertEquals(Color.BLACK, newGame.playerColors().get(guest));
    }

    @Test
    void resetsColorSwapHistoryWhenRoomCloses() {
        service.startGame(roomId, List.of(creator, guest));
        service.removeGame(roomId);

        service.startGame(roomId, List.of(creator, guest));
        GameSnapshot newGame = startedGames.getLast();
        assertEquals(Color.WHITE, newGame.playerColors().get(creator));
        assertEquals(Color.BLACK, newGame.playerColors().get(guest));
    }
}
