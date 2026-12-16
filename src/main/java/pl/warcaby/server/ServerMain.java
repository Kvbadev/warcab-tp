package pl.warcaby.server;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;

import pl.warcaby.common.model.Board;
import pl.warcaby.common.protocol.json.ServerJsonEventSerializer;
import pl.warcaby.server.controller.Controller;
import pl.warcaby.server.controller.EventRouter;
import pl.warcaby.server.controller.handlers.CreateRoomHandler;
import pl.warcaby.server.controller.handlers.JoinRoomHandler;
import pl.warcaby.server.controller.handlers.LeaveRoomHandler;
import pl.warcaby.server.controller.handlers.PlayerDisconnectHandler;
import pl.warcaby.server.controller.handlers.SetPlayerReadyHandler;
import pl.warcaby.server.controller.session.SessionRegistry;
import pl.warcaby.server.network.NetworkServer;
import pl.warcaby.server.room.RoomIdGenerator;
import pl.warcaby.server.room.RoomService;
import pl.warcaby.server.room.api.RoomLifecycleListener;
import pl.warcaby.server.room.repository.InMemoryRoomRepository;

public final class ServerMain {
    private ServerMain() {
    }

    public static void main(String[] args) throws IOException {
        int port = 8080;
        int ioThreads = Runtime.getRuntime().availableProcessors();

        SessionRegistry sessionRegistry = new SessionRegistry();
        EventRouter eventRouter = new EventRouter();
        var eventSerializer = new ServerJsonEventSerializer();
        Controller controller = new Controller(sessionRegistry, eventRouter, eventSerializer);

        RoomService roomService = new RoomService(
                controller,
                new InMemoryRoomRepository(),
                RoomIdGenerator.uuidShort()
        );
        GameEngineService gameEngineService = new GameEngineService(
                Board.standardCheckerBoard(),
                new HashMap<>()
        );
        roomService.addLifecycleListener(new RoomLifecycleListener(controller));

        PlayerDisconnectHandler disconnectHandler = new PlayerDisconnectHandler();
        disconnectHandler.addDisconnectListener(roomService::leaveRoom);
        eventRouter.registerHandlers(List.of(
                new CreateRoomHandler(roomService),
                new JoinRoomHandler(roomService),
                new SetPlayerReadyHandler(roomService),
                new LeaveRoomHandler(roomService),
                disconnectHandler
        ));
        eventRouter.registerHandlers(gameEngineService.getHandlers());

        NetworkServer server = new NetworkServer(port, ioThreads, controller);

        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            server.close();
            controller.close();
        }));

        server.start();
    }
}
