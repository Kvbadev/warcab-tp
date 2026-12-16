package pl.warcaby.server.room.api;

import java.util.Optional;

import pl.warcaby.common.model.Color;

public record RoomReadyResult(RoomSnapshot room, Optional<Color> firstTurn) {
}
