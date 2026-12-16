package pl.warcaby.client.controller;

import pl.warcaby.client.network.NetworkListener;
import pl.warcaby.client.network.PacketSender;
import pl.warcaby.common.protocol.EventSerializer;
import pl.warcaby.common.protocol.NetworkEvent;
import pl.warcaby.common.protocol.clientevents.ClientEvent;

public class Controller implements NetworkListener, EventSender {
    private final EventRouter eventRouter;
    private final EventSerializer eventSerializer;
    private volatile PacketSender connection;

    public Controller(EventRouter eventRouter, EventSerializer eventSerializer) {
        this.eventRouter = eventRouter;
        this.eventSerializer = eventSerializer;
    }

    @Override
    public void onConnected(PacketSender connection) {
        this.connection = connection;
        System.out.println("Connected to server");
    }

    @Override
    public void onPacketReceived(byte[] payload) {
        try {
            NetworkEvent event = eventSerializer.deserialize(payload);
            eventRouter.route(event);
        } catch (Exception e) {
            System.out.print("Could not deserialize data from server" + e.getMessage());
        }
    }

    @Override
    public void onDisconnected() {
        this.connection = null;
        System.out.println("Disconnected from server");
    }

    @Override
    public void send(ClientEvent event) {
        PacketSender connection = this.connection;
        if (connection == null) {
            throw new IllegalStateException();
        }
        byte[] payload = eventSerializer.serialize(event);
        connection.send(payload);
    }
}
