package pl.warcaby.server.controller.session;

import pl.warcaby.server.network.ChannelContext;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class SessionRegistry {
    private final Map<ChannelContext, ClientSession> sessions = new ConcurrentHashMap<>();

    public ClientSession register(ChannelContext context) {
        String sessionId = UUID.randomUUID().toString();
        SessionActor actor = new SessionActor(sessionId);
        ClientSession session = new ClientSession(sessionId, context, actor);

        sessions.put(context, session);
        return session;
    }

    public Optional<ClientSession> find(ChannelContext context) {
        System.out.println("Found session");
        return Optional.ofNullable(sessions.get(context));
    }

    public Optional<ClientSession> unregister(ChannelContext context) {
        return Optional.ofNullable(sessions.remove(context));
    }

    public void closeAll() {
        sessions.values().forEach(session -> session.getActor().forceClose());
        sessions.clear();
    }
}
