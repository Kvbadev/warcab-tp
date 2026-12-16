package pl.warcaby.server.room.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Optional;

import org.junit.jupiter.api.Test;

import pl.warcaby.common.model.Color;
import pl.warcaby.server.controller.session.Session;
import pl.warcaby.server.room.api.RoomId;

class RoomTest {
    private final Session creator = () -> "creator";
    private final Session guest = () -> "guest";
    private final Room room = new Room(new RoomId("room"), RoomConfig.standardCheckers(), creator);

    @Test
    void startsGameOnlyOnceWhenBothPlayersAreReady() {
        room.addPlayer(guest);

        assertTrue(room.setPlayerReady(creator, true).firstTurn().isEmpty());
        assertEquals(Optional.of(Color.WHITE), room.setPlayerReady(guest, true).firstTurn());
        assertTrue(room.setPlayerReady(guest, true).firstTurn().isEmpty());
        assertTrue(room.setPlayerReady(guest, false).firstTurn().isEmpty());
        assertTrue(room.setPlayerReady(guest, true).firstTurn().isEmpty());
    }

    @Test
    void allowsNewGameAfterPlayerLeavesAndBothPlayersReadyUpAgain() {
        room.addPlayer(guest);
        room.setPlayerReady(creator, true);
        room.setPlayerReady(guest, true);

        room.removePlayer(guest);
        room.addPlayer(guest);

        assertTrue(room.setPlayerReady(guest, true).firstTurn().isEmpty());
        assertEquals(Optional.of(Color.WHITE), room.setPlayerReady(creator, true).firstTurn());
    }
}
