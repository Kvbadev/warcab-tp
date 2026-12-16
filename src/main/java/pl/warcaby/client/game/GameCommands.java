package pl.warcaby.client.game;

import java.util.Optional;

import pl.warcaby.common.model.GameMove;

public interface GameCommands {
    void requestMove(GameMove move);
    void requestResign();

    Optional<ClientGameState> getCurrentGame();
}
