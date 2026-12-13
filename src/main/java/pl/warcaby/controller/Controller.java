package pl.warcaby.controller;

import pl.warcaby.controller.session.ClientSession;
import pl.warcaby.controller.session.SessionRegistry;
import pl.warcaby.network.ChannelContext;
import pl.warcaby.network.NetworkListener;
import pl.warcaby.protocol.EventSerializer;
import pl.warcaby.protocol.NetworkEvent;
import pl.warcaby.protocol.clientevents.PlayerDisconnectEvent;
import pl.warcaby.protocol.serverevents.ErrorEvent;

public class Controller implements NetworkListener, AutoCloseable {
    private final SessionRegistry sessionRegistry;
    private final EventRouter eventRouter;
    private final EventSerializer eventSerializer;

    public Controller(SessionRegistry sessionRegistry, EventRouter eventRouter, EventSerializer eventSerializer) {
        this.sessionRegistry = sessionRegistry;
        this.eventRouter = eventRouter;
        this.eventSerializer = eventSerializer;
    }

    @Override
    public void onConnected(ChannelContext context) {
        ClientSession sessionId = sessionRegistry.register(context, eventSerializer);
        System.out.println("Client connected: " + sessionId);
    }

    @Override
    public void onPacketReceived(ChannelContext context, byte[] payload) {
        sessionRegistry.find(context).ifPresent(session -> {
            boolean accepted = session.getActor().submit(() -> {
                try {
                    NetworkEvent event = eventSerializer.deserialize(payload);
                    eventRouter.route(session, event);
                } catch (Exception e) {
                    session.send(new ErrorEvent("Could not process request"));
                }
            });
            if (!accepted) {
                session.send(new ErrorEvent("Could not handle the request"));
            }
        });
    }

    @Override
    public void onDisconnected(ChannelContext context) {
        sessionRegistry.unregister(context).ifPresent(session -> {
            System.out.println("Client disconnected: " + session.getSessionId());
            session.getActor().closeAfter(() -> eventRouter.route(session, new PlayerDisconnectEvent()));
        });
    }

    public void close() {
        sessionRegistry.closeAll();
    }
}
