package pl.warcaby.client.ui.console;

import pl.warcaby.client.room.RoomClientService;

public class MenuScreen implements ConsoleScreen {
    private final RoomClientService roomService;

    public MenuScreen(RoomClientService roomService) {
        this.roomService = roomService;
    }

    @Override
    public void render() {
        System.out.println("- Menu -");
    }

    @Override
    public void handleCommand(String command) {
        if ("create".equals(command)) {
            roomService.requestCreateRoom();
        } else if (command.startsWith("join ")) {
            roomService.requestJoinRoom(command.substring(5).trim());
        } else {
            System.out.println("Unknown command");
        }
    }
}
