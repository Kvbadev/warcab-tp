package pl.warcaby.client.exception;

public class InvalidPieceColorException extends RuntimeException {
    public InvalidPieceColorException(String message) {
        super(message);
    }
}
