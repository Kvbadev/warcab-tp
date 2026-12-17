package pl.warcaby.common.exception;

public class InvalidBoardPositionFormat extends RuntimeException {
    public InvalidBoardPositionFormat(String message) {
        super(message);
    }
}
