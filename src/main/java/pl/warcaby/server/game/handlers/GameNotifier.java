package pl.warcaby.server.game.handlers;

import pl.warcaby.common.protocol.serverevents.GameStartedEvent;
import pl.warcaby.server.controller.EventSender;
import pl.warcaby.server.game.api.GameLifecycleListener;
import pl.warcaby.server.game.api.GameSnapshot;

public class GameNotifier implements GameLifecycleListener {
    private final EventSender eventSender;

    public GameNotifier(EventSender eventSender) {
        this.eventSender = eventSender;
    }

    @Override
    public void onGameStarted(GameSnapshot game) {
        game.playerColors().forEach((playerId, color) -> {
            eventSender.sendTo(playerId, new GameStartedEvent(color, game.currentTurn()));
        });
    }

    @Override
    public void onGameFinished(GameSnapshot game) {
        // eventSender.sendToPlayers(game.allPlayerIds());
    }
}
