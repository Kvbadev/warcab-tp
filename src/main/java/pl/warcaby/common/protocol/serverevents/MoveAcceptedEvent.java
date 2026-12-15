package pl.warcaby.common.protocol.serverevents;

public record MoveAcceptedEvent(int fromX, int fromY, int toX, int toY) implements ServerEvent {
    
}
