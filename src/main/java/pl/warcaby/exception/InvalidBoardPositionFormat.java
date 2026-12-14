package pl.warcaby.exception;

public class InvalidBoardPositionFormat extends RuntimeException {
    public InvalidBoardPositionFormat(String message) {
        super(message);
    }
}
