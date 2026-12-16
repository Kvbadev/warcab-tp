package pl.warcaby.common.protocol.clientevents;

import pl.warcaby.common.model.GameMove;
import pl.warcaby.common.protocol.serverevents.ServerEvent;

public record MakeMoveEvent(GameMove move) implements ClientEvent {
}
