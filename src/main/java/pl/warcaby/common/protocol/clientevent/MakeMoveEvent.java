package pl.warcaby.common.protocol.clientevent;

import pl.warcaby.common.model.GameMove;

public record MakeMoveEvent(GameMove move) implements ClientEvent {
}
