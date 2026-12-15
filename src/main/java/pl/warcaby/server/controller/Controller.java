package pl.warcaby.server.controller;

import java.util.Collection;
import java.util.List;

import pl.warcaby.common.protocol.EventSerializer;
import pl.warcaby.common.protocol.NetworkEvent;
import pl.warcaby.common.protocol.clientevents.PlayerDisconnectEvent;
import pl.warcaby.common.protocol.serverevents.ErrorEvent;
import pl.warcaby.common.protocol.serverevents.ServerEvent;
import pl.warcaby.server.controller.session.ClientSession;
import pl.warcaby.server.controller.session.Session;
import pl.warcaby.server.controller.session.SessionRegistry;
import pl.warcaby.server.network.ChannelContext;
import pl.warcaby.server.network.NetworkListener;

public class Controller implements NetworkListener, EventSender, AutoCloseable {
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
        ClientSession session = sessionRegistry.register(context);
        System.out.println("Client connected: " + session.getId());
    }

    @Override
    public void onPacketReceived(ChannelContext context, byte[] payload) {
        sessionRegistry.find(context).ifPresent(session -> {
            boolean accepted = session.getActor().submit(() -> {
                try {
                    NetworkEvent event = eventSerializer.deserialize(payload);
                    eventRouter.route(session, event);
                } catch (Exception e) {
                    sendTo(session, new ErrorEvent("Could not process request"));
                    System.out.println("Error sent");
                    System.out.println(e);
                }
            });
            if (!accepted) {
                sendTo(session, new ErrorEvent("Could not handle the request"));
            }
        });
    }

    @Override
    public void sendTo(Session session, ServerEvent event) {
        if (session != null) {
            sendTo(List.of(session), event);
        }
    }

    @Override
    public void sendTo(Collection<? extends Session> sessions, ServerEvent event) {
        if (sessions == null || sessions.isEmpty()) {
            return;
        }
        byte[] payload = eventSerializer.serialize(event);
        for (Session session : sessions) {
            if (session instanceof ClientSession clientSession) {
                clientSession.send(payload);
            }
        }
    }

    @Override
    public void onDisconnected(ChannelContext context) {
        sessionRegistry.unregister(context).ifPresent(session -> {
            System.out.println("Client disconnected: " + session.getId());
            session.getActor().closeAfter(() -> eventRouter.route(session, new PlayerDisconnectEvent()));
        });
    }

    public void close() {
        sessionRegistry.closeAll();
    }
}
