package pl.warcaby.server.game.api;

public interface GameLifecycleListener {
    default void onGameStarted(GameSnapshot game) {}
    default void onGameFinished(GameSnapshot game) {}
}
