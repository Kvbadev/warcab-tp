package pl.warcaby.common.exception;

public class MoveOutOfBoardException extends RuntimeException {
    public MoveOutOfBoardException() {
    }

    public MoveOutOfBoardException(String message) {
        super(message);
    }
}
