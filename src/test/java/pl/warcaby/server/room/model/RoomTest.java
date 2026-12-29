package pl.warcaby.server.room.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import pl.warcaby.common.model.PlayerId;
import pl.warcaby.common.model.RoomId;
import pl.warcaby.server.room.api.RoomConfig;
import pl.warcaby.server.room.api.RoomDomainException;
import pl.warcaby.server.room.api.RoomPlayer;
import pl.warcaby.server.room.api.RoomSnapshot;
import pl.warcaby.server.room.api.RoomStatus;

class RoomTest {
    private final PlayerId creator = new PlayerId("creator");
    private final PlayerId guest = new PlayerId("guest");
    private final Room room = new Room(new RoomId("room"), RoomConfig.standardCheckers(), creator);

    @Test
    void startsGameOnlyOnceWhenBothPlayersAreReady() {
        room.addPlayer(guest);

        RoomSnapshot afterCreatorReady = room.setPlayerReady(creator, true);
        assertFalse(afterCreatorReady.isInGame());
        assertEquals(RoomStatus.FULL, afterCreatorReady.status());

        RoomSnapshot afterGuestReady = room.setPlayerReady(guest, true);
        assertTrue(afterGuestReady.isInGame());
        assertEquals(RoomStatus.IN_GAME, afterGuestReady.status());

        assertThrows(RoomDomainException.class, () -> room.setPlayerReady(guest, true));
        assertThrows(RoomDomainException.class, () -> room.setPlayerReady(guest, false));
        assertThrows(RoomDomainException.class, () -> room.setPlayerReady(creator, true));
        assertThrows(RoomDomainException.class, () -> room.setPlayerReady(creator, false));
    }

    @Test
    void allowsNewGameAfterPlayerLeavesAndBothPlayersReadyUpAgain() {
        room.addPlayer(guest);
        room.setPlayerReady(creator, true);
        room.setPlayerReady(guest, true);

        RoomSnapshot afterLeave = room.removePlayer(guest).orElseThrow();
        assertEquals(RoomStatus.WAITING, afterLeave.status());
        assertFalse(afterLeave.isInGame());
        assertTrue(afterLeave.players().stream().noneMatch(RoomPlayer::ready));

        room.addPlayer(guest);

        assertFalse(room.setPlayerReady(guest, true).isInGame());
        assertTrue(room.setPlayerReady(creator, true).isInGame());
    }
    
    @Test
    void resetsReadyFlagsAndAllowsRematchAfterFinishGame() {
        room.addPlayer(guest);
        room.setPlayerReady(creator, true);
        room.setPlayerReady(guest, true);
    
        RoomSnapshot afterFinish = room.finishGame();
        assertEquals(RoomStatus.FULL, afterFinish.status());
        assertFalse(afterFinish.isInGame());
        assertTrue(afterFinish.players().stream().noneMatch(RoomPlayer::ready));

        assertFalse(room.setPlayerReady(creator, true).isInGame());
        assertTrue(room.setPlayerReady(guest, true).isInGame());
    }
}
