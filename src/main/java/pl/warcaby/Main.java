package pl.warcaby;

import java.io.IOException;
import java.util.List;

import pl.warcaby.controller.Controller;
import pl.warcaby.controller.MessageRouter;
import pl.warcaby.controller.Service;
import pl.warcaby.controller.SessionRegistry;
import pl.warcaby.network.Server;
import pl.warcaby.protocol.ServerJsonSerializer;
// import com.warcaby.room.RoomService;

public final class Main {
    private Main() {}

    public static void main(String[] args) throws IOException {
        int port = 8080;
        int ioThreads = Runtime.getRuntime().availableProcessors();

        SessionRegistry sessionRegistry = new SessionRegistry();
        MessageRouter messageRouter = new MessageRouter();
        var messageSerializer = new ServerJsonSerializer();
        Controller controller = new Controller(sessionRegistry, messageRouter, messageSerializer);

        List<Service> services = List.of(
            // new RoomService()
        );

        for (Service service : services) {
            messageRouter.registerHandlers(service.handlers());
        }

        Server server = new Server(port, ioThreads, controller);

        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            server.shutdown();
            controller.shutdown();
        }));

        server.start();
    }
}
