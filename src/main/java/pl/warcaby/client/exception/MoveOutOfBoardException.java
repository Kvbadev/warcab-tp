package pl.warcaby.client.exception;

public class MoveOutOfBoardException extends RuntimeException {
    public MoveOutOfBoardException() {
    }

    public MoveOutOfBoardException(String message) {
        super(message);
    }
}
