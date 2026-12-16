package pl.warcaby.common.protocol.clientevents;

import pl.warcaby.common.model.GameMove;

public record MakeMoveEvent(GameMove move) implements ClientEvent {
}
