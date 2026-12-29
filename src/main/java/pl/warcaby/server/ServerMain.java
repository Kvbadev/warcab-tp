package pl.warcaby.server;

import java.io.IOException;

import pl.warcaby.common.protocol.json.ServerJsonEventSerializer;
import pl.warcaby.server.controller.Controller;
import pl.warcaby.server.controller.EventRouter;
import pl.warcaby.server.room.handlers.RoomHandlers;
import pl.warcaby.server.room.handlers.RoomNotifier;
import pl.warcaby.server.controller.handlers.PlayerDisconnectHandler;
import pl.warcaby.server.controller.session.SessionRegistry;
import pl.warcaby.server.game.GameService;
import pl.warcaby.server.game.handlers.GameHandlers;
import pl.warcaby.server.game.handlers.GameNotifier;
import pl.warcaby.server.game.repository.GameRepository;
import pl.warcaby.server.game.repository.InMemoryGameRepository;
import pl.warcaby.server.network.NetworkServer;
import pl.warcaby.server.room.RoomIdGenerator;
import pl.warcaby.server.room.RoomService;
import pl.warcaby.server.room.repository.InMemoryRoomRepository;
import pl.warcaby.server.room.repository.RoomRepository;

public final class ServerMain {
    private ServerMain() {
    }

    public static void main(String[] args) throws IOException {
        int port = 8080;
        int ioThreads = Runtime.getRuntime().availableProcessors();

        // Controller
        SessionRegistry sessionRegistry = new SessionRegistry();
        EventRouter eventRouter = new EventRouter();
        var eventSerializer = new ServerJsonEventSerializer();
        Controller controller = new Controller(sessionRegistry, eventRouter, eventSerializer);

        // Room
        RoomRepository roomRepository = new InMemoryRoomRepository();
        RoomIdGenerator roomIdGenerator = RoomIdGenerator.uuidShort();
        RoomService roomService = new RoomService(roomRepository, roomIdGenerator);

        // Game
        GameRepository gameRepository = new InMemoryGameRepository();
        GameService gameService = new GameService(gameRepository);

        // Handlers
        // transport layer -> module
        RoomHandlers roomHandlers = new RoomHandlers(roomService, controller);
        GameHandlers gameHandlers = new GameHandlers(gameService, controller);
        PlayerDisconnectHandler disconnectHandler = new PlayerDisconnectHandler();
        disconnectHandler.addDisconnectListener(roomService::leaveRoom);

        eventRouter.registerAll(roomHandlers.getHandlers());
        eventRouter.registerAll(gameHandlers.getHandlers());
        eventRouter.register(disconnectHandler);

        // Listeners
        // first: module -> transport layer
        // then:  module -> module
        RoomNotifier roomNotifier = new RoomNotifier(controller);
        GameNotifier gameNotifier = new GameNotifier(controller);
        RoomGameBridge roomGameBridge = new RoomGameBridge(roomService, gameService);

        roomService.addLifecycleListener(roomNotifier);
        roomService.addLifecycleListener(roomGameBridge);

        gameService.addLifecycleListener(gameNotifier);
        gameService.addLifecycleListener(roomGameBridge);

        NetworkServer server = new NetworkServer(port, ioThreads, controller);

        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            server.close();
            controller.close();
        }));

        server.start();
    }
}
