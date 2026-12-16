package pl.warcaby.client.game;

public interface GameViewListener {
    default void onGameChanged() {}
    default void onGameEnded(String reason) {}
    default void onGameMessage(String message) {}
}
