package pl.warcaby.exception;

public class BoardFieldEmptyException extends RuntimeException {
    public BoardFieldEmptyException() {

    }

    public BoardFieldEmptyException(String message) {
        super(message);
    }
}
