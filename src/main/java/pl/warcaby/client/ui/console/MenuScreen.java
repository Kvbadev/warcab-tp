package pl.warcaby.client.ui.console;

import pl.warcaby.client.room.RoomCommands;

public class MenuScreen implements ConsoleScreen {
    private final RoomCommands roomCommands;

    public MenuScreen(RoomCommands roomCommands) {
        this.roomCommands = roomCommands;
    }

    @Override
    public void render() {
        System.out.println("- Menu -");
    }

    @Override
    public void handleCommand(String command) {
        if ("create".equals(command)) {
            roomCommands.requestCreateRoom();
        } else if (command.startsWith("join ")) {
            roomCommands.requestJoinRoom(command.substring(5).trim());
        } else {
            System.out.println("Unknown command");
        }
    }
}
