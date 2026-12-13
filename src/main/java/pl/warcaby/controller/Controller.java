package pl.warcaby.controller;

import pl.warcaby.network.ChannelContext;
import pl.warcaby.network.NetworkListener;
import pl.warcaby.protocol.EventSerializer;
import pl.warcaby.protocol.NetworkEvent;
import pl.warcaby.protocol.ServerEvent;
import pl.warcaby.protocol.clientevents.PlayerDisconnectEvent;
import pl.warcaby.protocol.serverevents.ErrorEvent;

import java.util.Collection;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class Controller implements NetworkListener, EventSender {
    private final SessionRegistry sessionRegistry;
    private final EventRouter eventRouter;
    private final EventSerializer eventSerializer;
    private final ExecutorService logicExecutor = Executors.newVirtualThreadPerTaskExecutor();

    public Controller(SessionRegistry sessionRegistry, EventRouter eventRouter, EventSerializer eventSerializer) {
        this.sessionRegistry = sessionRegistry;
        this.eventRouter = eventRouter;
        this.eventSerializer = eventSerializer;
    }

    @Override
    public void onConnected(ChannelContext context) {
        String sessionId = sessionRegistry.register(context);
        System.out.println("Client connected: " + sessionId);
    }

    @Override
    public void onPacketReceived(ChannelContext context, byte[] payload) {
        String sessionId = context.getSessionId();
        if (sessionId == null) {
            return;
        }

        logicExecutor.submit(() -> {
            try {
                NetworkEvent event = eventSerializer.deserialize(payload);
                eventRouter.route(sessionId, event);
            } catch (Exception e) {
                sendTo(sessionId, new ErrorEvent("Could not handle the request"));
            }
        });
    }

    @Override
    public void onDisconnected(ChannelContext context) {
        String sessionId = sessionRegistry.unregister(context);
        if (sessionId == null) {
            return;
        }

        System.out.println("Client disconnected: " + sessionId);
        logicExecutor.submit(() -> {
            eventRouter.route(sessionId, new PlayerDisconnectEvent());
        });
    }

    @Override
    public void sendTo(String sessionId, ServerEvent event) {
        if (sessionId != null) {
            sendTo(List.of(sessionId), event);
        }
    }

    @Override
    public void sendTo(Collection<String> sessionIds, ServerEvent event) {
        if (sessionIds.isEmpty()) {
            return;
        }

        byte[] payload = eventSerializer.serialize(event);
        for (String sessionId : sessionIds) {
            sessionRegistry.find(sessionId).ifPresent(context -> context.send(payload));
        }
    }

    public void shutdown() {
        logicExecutor.shutdown();
    }
}
