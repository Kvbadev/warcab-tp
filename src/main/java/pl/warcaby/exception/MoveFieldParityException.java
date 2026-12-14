package pl.warcaby.exception;

public class MoveFieldParityException extends RuntimeException {
    public MoveFieldParityException() {
    }

    public MoveFieldParityException(String message) {
        super(message);
    }
}
