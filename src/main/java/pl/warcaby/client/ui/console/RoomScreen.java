package pl.warcaby.client.ui.console;

import pl.warcaby.client.room.RoomCommands;
import pl.warcaby.client.room.RoomViewListener;
import pl.warcaby.client.ui.ScreenNavigator;

public class RoomScreen implements ConsoleScreen, RoomViewListener {
    private final RoomCommands roomCommands;
    private final ScreenNavigator navigator;

    public RoomScreen(RoomCommands roomCommands, ScreenNavigator navigator) {
        this.roomCommands = roomCommands;
        this.navigator = navigator;
    }

    @Override
    public void onRoomChanged() {
        navigator.switchTo(this);
    }

    @Override
    public void onRoomLeft() {
        navigator.switchToDefault();
    }

    @Override
    public void onRoomMessage(String message) {
        navigator.showMessage(message);
    }

    @Override
    public void render() {
        roomCommands.getCurrentRoom().ifPresent(current -> {
            System.out.println("- Room " + current.roomId() + " -");
            current.playersReady().forEach((playerId, isReady) -> {
                System.out.println(" - " + playerId + " : " + (isReady ? "ready" : "waiting"));
            });
            System.out.println("Ready: " + current.readyCount() + "/" + current.totalPlayers());
        });
    }

    @Override
    public void handleCommand(String command) {
        if ("ready".equals(command)) {
            roomCommands.requestSetReady(true);
        } else if ("unready".equals(command)) {
            roomCommands.requestSetReady(false);
        } else if ("leave".equals(command)) {
            roomCommands.requestLeaveRoom();
        } else {
            System.out.println("Unknow command");
        }
    }
}
