package pl.warcaby.common.exception;

public class InvalidPieceColorException extends RuntimeException {
    public InvalidPieceColorException(String message) {
        super(message);
    }
}
