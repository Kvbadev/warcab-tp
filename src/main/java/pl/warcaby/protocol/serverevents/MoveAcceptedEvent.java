package pl.warcaby.protocol.serverevents;

import pl.warcaby.protocol.ServerEvent;

public record MoveAcceptedEvent(int fromX, int fromY, int toX, int toY) implements ServerEvent {
    
}
