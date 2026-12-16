package pl.warcaby.client;

import java.util.List;

import pl.warcaby.client.controller.Controller;
import pl.warcaby.client.controller.EventRouter;
import pl.warcaby.client.controller.Service;
import pl.warcaby.client.controller.handlers.ErrorHandler;
import pl.warcaby.client.game.GameClientService;
import pl.warcaby.client.game.GameLifecycleListener;
import pl.warcaby.client.network.NetworkClient;
import pl.warcaby.client.room.RoomClientService;
import pl.warcaby.client.ui.console.ConsoleApp;
import pl.warcaby.client.ui.console.ConsoleBoardRenderer;
import pl.warcaby.client.ui.console.GameScreen;
import pl.warcaby.client.ui.console.MenuScreen;
import pl.warcaby.client.ui.console.RoomScreen;
import pl.warcaby.common.protocol.json.ClientJsonEventSerializer;

public final class ClientMain {
    private ClientMain() {}

    public static void main(String[] args) throws Exception {
        EventRouter eventRouter = new EventRouter();
        var eventSerializer = new ClientJsonEventSerializer();
        Controller controller = new Controller(eventRouter, eventSerializer);

        RoomClientService roomService = new RoomClientService(controller);
        GameClientService gameService = new GameClientService(controller);

        ConsoleApp consoleApp = new ConsoleApp();

        MenuScreen menuScreen = new MenuScreen(roomService);
        RoomScreen roomScreen = new RoomScreen(roomService, consoleApp);
        GameScreen gameScreen = new GameScreen(gameService, new ConsoleBoardRenderer(), consoleApp);

        roomService.setViewListener(roomScreen);
        gameService.setViewListener(gameScreen);

        List<Service> services = List.of(
            roomService,
            gameService
        );

        for (Service service : services) {
            eventRouter.registerHandlers(service.getHandlers());
        }

        eventRouter.registerHandlers(List.of(new ErrorHandler(message -> consoleApp.showMessage(message))));

        gameService.addLifecycleListener(new GameLifecycleListener() {
            @Override
            public void onGameEnded(String reason) {
                roomService.resetAllReady();
            }
        });

        try (NetworkClient networkClient = new NetworkClient("localhost", 8080, controller)) {
            networkClient.connect();
            consoleApp.run(menuScreen);
        }
    }
}
