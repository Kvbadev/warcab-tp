package pl.warcaby.server.room.repository;

import java.util.Optional;

import pl.warcaby.common.model.GameMove;
import pl.warcaby.server.controller.session.Session;
import pl.warcaby.server.room.api.RoomId;
import pl.warcaby.server.room.api.RoomReadyResult;
import pl.warcaby.server.room.api.RoomSnapshot;
import pl.warcaby.server.room.model.RoomConfig;

public interface RoomRepository {
    RoomSnapshot create(RoomId roomId, RoomConfig config, Session craetor);
    RoomSnapshot join(RoomId roomId, Session player);
    RoomReadyResult setReady(Session player, boolean isReady);
    RoomSnapshot makeMove(Session player, GameMove move);
    Optional<RoomSnapshot> leave(Session player);
    Optional<RoomSnapshot> findByPlayer(Session player);
}
