package pl.warcaby.server;

import pl.warcaby.common.model.PlayerId;
import pl.warcaby.common.model.RoomId;
import pl.warcaby.server.game.GameService;
import pl.warcaby.server.game.api.GameLifecycleListener;
import pl.warcaby.server.game.api.GameSnapshot;
import pl.warcaby.server.room.RoomService;
import pl.warcaby.server.room.api.RoomLifecycleListener;
import pl.warcaby.server.room.api.RoomSnapshot;

public class RoomGameBridge implements RoomLifecycleListener, GameLifecycleListener {
    private final RoomService roomService;
    private final GameService gameService;

    public RoomGameBridge(RoomService roomService, GameService gameService) {
        this.roomService = roomService;
        this.gameService = gameService;
    }

    @Override
    public void onGameStarted(RoomSnapshot room) {
        gameService.startGame(room.id(), room.allPlayerIds());
    }

    @Override
    public void onPlayerLeft(RoomSnapshot room, PlayerId playerId) {
        gameService.handlePlayerLeft(room.id(), playerId);
    }

    @Override
    public void onRoomClosed(RoomId roomId) {
        gameService.removeGame(roomId);
    }

    @Override
    public void onGameFinished(GameSnapshot game) {
        roomService.finishGame(game.roomId());
    }
}
