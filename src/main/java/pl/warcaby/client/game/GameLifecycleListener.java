package pl.warcaby.client.game;

import pl.warcaby.common.model.Color;

public interface GameLifecycleListener {
    default void onGameStarted(Color assignedColor) {}
    default void onGameEnded(String reason) {}
}
