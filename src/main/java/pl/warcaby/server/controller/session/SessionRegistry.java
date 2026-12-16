package pl.warcaby.server.controller.session;

import pl.warcaby.server.network.ChannelContext;

import java.io.IOException;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class SessionRegistry {
    private final Map<ChannelContext, ClientSession> sessions = new ConcurrentHashMap<>();

    public ClientSession register(ChannelContext context) {
        return sessions.computeIfAbsent(context, ctx -> {
            String sessionId = UUID.randomUUID().toString();
            SessionActor actor = SessionActor.start(sessionId);
            return new ClientSession(sessionId, ctx, actor);
        });
    }

    public Optional<ClientSession> find(ChannelContext context) {
        return Optional.ofNullable(sessions.get(context));
    }

    public Optional<ClientSession> unregister(ChannelContext context) {
        return Optional.ofNullable(sessions.remove(context));
    }

    public void closeAll() {
        var iterator = sessions.entrySet().iterator();
        while (iterator.hasNext()) {
            var entry = iterator.next();
            iterator.remove();

            ClientSession session = entry.getValue();
            session.getActor().forceClose();
            try {
                entry.getKey().getChannel().close();
            } catch (IOException e) {}
        }
    }
}
