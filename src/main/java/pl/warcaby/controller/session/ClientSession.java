package pl.warcaby.controller.session;

import java.util.Objects;

import pl.warcaby.network.ChannelContext;
import pl.warcaby.protocol.EventSerializer;
import pl.warcaby.protocol.ServerEvent;

public final class ClientSession implements Session {
    private final String sessionId;
    private final ChannelContext context;
    private final SessionActor actor;
    private final EventSerializer serializer;

    ClientSession(String sessionId, ChannelContext context, SessionActor actor, EventSerializer serializer) {
        this.sessionId = sessionId;
        this.context = context;
        this.actor = actor;
        this.serializer = serializer;
    }

    public String getSessionId() {
        return sessionId;
    }

    public void send(ServerEvent event) {
        context.send(serializer.serialize(event));
    }

    public SessionActor getActor() {
        return actor;
    }

    @Override
    public boolean equals(Object o) {
        return (o instanceof ClientSession other) && Objects.equals(sessionId, other.sessionId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(sessionId);
    }
}
