package com.warcaby.controller;

import com.warcaby.network.ChannelContext;
import com.warcaby.network.NetworkListener;
import com.warcaby.protocol.ClientMessage;
import com.warcaby.protocol.MessageSerializer;
import com.warcaby.protocol.ServerMessage;
import com.warcaby.protocol.servermessages.ErrorEvent;

import java.util.Collection;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Consumer;

public class Controller implements NetworkListener, MessageSender {
    private final SessionRegistry sessionRegistry;
    private final MessageRouter messageRouter;
    private final MessageSerializer<ClientMessage, ServerMessage> messageSerializer;
    private final ExecutorService logicExecutor =  Executors.newVirtualThreadPerTaskExecutor();
    private final List<Consumer<String>> disconnectListeners = new CopyOnWriteArrayList<>();

    public Controller(SessionRegistry sessionRegistry, MessageRouter messageRouter, MessageSerializer<ClientMessage, ServerMessage> messageSerializer) {
        this.sessionRegistry = sessionRegistry;
        this.messageRouter = messageRouter;
        this.messageSerializer = messageSerializer;
    }

    public void onPlayerConnected(Consumer<String> listener) {
        disconnectListeners.add(listener);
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
                ClientMessage message = messageSerializer.deserialize(payload);
                messageRouter.route(sessionId, message);
            } catch (Exception e) {
                sendTo(sessionId, new ErrorEvent(e.getMessage()));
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
            for (Consumer<String> listener : disconnectListeners) {
                listener.accept(sessionId);
            }
        });
    }

    @Override
    public void sendTo(String sessionId, ServerMessage message) {
        sessionRegistry.find(sessionId).ifPresent(context -> {
            byte[] payload = messageSerializer.serialize(message);
            context.send(payload);
        });
    }

    @Override
    public void sendTo(Collection<String> sessionIds, ServerMessage message) {
        byte[] payload = messageSerializer.serialize(message);
        for (String sessionId : sessionIds) {
            sessionRegistry.find(sessionId).ifPresent(context -> context.send(payload));
        }
    }

    public void shutdown() {
        logicExecutor.shutdown();
    }
}
