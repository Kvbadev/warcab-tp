package pl.warcaby;

import java.io.IOException;
import java.util.List;

import pl.warcaby.controller.Controller;
import pl.warcaby.controller.EventRouter;
import pl.warcaby.controller.Service;
import pl.warcaby.controller.session.SessionRegistry;
import pl.warcaby.network.Server;
import pl.warcaby.protocol.json.ServerJsonEventSerializer;

public final class Main {
    private Main() {}

    public static void main(String[] args) throws IOException {
        int port = 8080;
        int ioThreads = Runtime.getRuntime().availableProcessors();

        SessionRegistry sessionRegistry = new SessionRegistry();
        EventRouter eventRouter = new EventRouter();
        var eventSerializer = new ServerJsonEventSerializer();
        Controller controller = new Controller(sessionRegistry, eventRouter, eventSerializer);

        List<Service> services = List.of(
            // new RoomService()
        );

        for (Service service : services) {
            eventRouter.registerHandlers(service.handlers());
        }

        Server server = new Server(port, ioThreads, controller);

        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            server.shutdown();
            controller.close();
        }));

        server.start();
    }
}
