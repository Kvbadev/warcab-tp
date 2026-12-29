package pl.warcaby.server.game.api;

public class GameDomainException extends RuntimeException {
    public GameDomainException(String message) {
        super(message);
    }
}
