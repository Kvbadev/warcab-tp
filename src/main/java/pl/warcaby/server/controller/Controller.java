package pl.warcaby.server.controller;

import java.io.IOException;
import java.util.Collection;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

import pl.warcaby.common.model.PlayerId;
import pl.warcaby.common.protocol.EventSerializer;
import pl.warcaby.common.protocol.clientevents.ClientEvent;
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
    private final AtomicBoolean closed = new AtomicBoolean(false);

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
        sessionRegistry.findByContext(context).ifPresent(session -> {
            boolean accepted = session.getActor().submit(() -> {
                try {
                    ClientEvent event = (ClientEvent) eventSerializer.deserialize(payload);
                    eventRouter.route(session, event);
                } catch (Exception e) {
                    sendTo(session, new ErrorEvent("Could not process request"));
                    System.err.println("Error processing event for session " + session.getId() + ": " + e.getMessage());
                }
            });
            if (!accepted) {
                System.err.println("Session queue overflow, disconnecting client: " + session.getId());
                closeChannelQuietly(context);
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
    public void sendTo(PlayerId playerId, ServerEvent event) {
        if (playerId == null) {
            return;
        }
        sessionRegistry.findByPlayerId(playerId)
            .ifPresent(clientSession -> clientSession.send(eventSerializer.serialize(event)));
    }

    @Override
    public void sendToPlayers(Collection<PlayerId> playerIds, ServerEvent event) {
        if (playerIds == null || playerIds.isEmpty()) {
            return;
        }
        byte[] payload = eventSerializer.serialize(event);
        for (PlayerId playerId : playerIds) {
            if (playerId != null) {
                sessionRegistry.findByPlayerId(playerId)
                    .ifPresent(clientSession -> clientSession.send(payload));
            }
        }
    }

    @Override
    public void onDisconnected(ChannelContext context) {
        sessionRegistry.unregister(context).ifPresent(session -> {
            System.out.println("Client disconnected: " + session.getId());
            session.getActor().closeAfter(() -> {
                try {
                    eventRouter.route(session, new PlayerDisconnectEvent());
                } catch (Exception e) {
                    System.err.println("Error handling disconnect for session: " + session.getId() + ": " + e.getMessage());
                }
            });
        });
    }

    @Override
    public void close() {
        if (closed.compareAndSet(false, true)) {
            sessionRegistry.closeAll();
        }
    }

    private void closeChannelQuietly(ChannelContext context) {
        try {
            context.getChannel().close();
        } catch (IOException ignored) {}
    }
}
