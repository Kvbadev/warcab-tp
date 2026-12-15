package pl.warcaby.server.controller.session;

import java.util.Objects;

import pl.warcaby.server.network.ChannelContext;

public final class ClientSession implements Session {
    private final String sessionId;
    private final ChannelContext context;
    private final SessionActor actor;

    ClientSession(String sessionId, ChannelContext context, SessionActor actor) {
        this.sessionId = sessionId;
        this.context = context;
        this.actor = actor;
    }

    public String getId() {
        return sessionId;
    }

    public void send(byte[] payload) {
        context.send(payload);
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
