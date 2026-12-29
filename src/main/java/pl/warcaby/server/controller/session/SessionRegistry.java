package pl.warcaby.server.controller.session;

import pl.warcaby.common.model.PlayerId;
import pl.warcaby.server.network.ChannelContext;

import java.io.IOException;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class SessionRegistry {
    private final Map<ChannelContext, ClientSession> sessionsByContext = new ConcurrentHashMap<>();
    private final Map<PlayerId, ClientSession> sessionsById = new ConcurrentHashMap<>();

    public ClientSession register(ChannelContext context) {
        return sessionsByContext.computeIfAbsent(context, ctx -> {
            String rawId = UUID.randomUUID().toString();
            SessionActor actor = SessionActor.start(rawId);
            ClientSession session = new ClientSession(rawId, ctx, actor);
            sessionsById.put(new PlayerId(rawId), session);
            return session;
        });
    }

    public Optional<ClientSession> findByContext(ChannelContext context) {
        return Optional.ofNullable(sessionsByContext.get(context));
    }

    public Optional<ClientSession> findByPlayerId(PlayerId playerId) {
        return Optional.ofNullable(sessionsById.get(playerId));
    }

    public Optional<ClientSession> unregister(ChannelContext context) {
        ClientSession removed = sessionsByContext.remove(context);
        if (removed != null) {
            sessionsById.remove(new PlayerId(removed.getId()), removed);
        }
        return Optional.ofNullable(removed);
    }

    public void closeAll() {
        var iterator = sessionsByContext.entrySet().iterator();
        while (iterator.hasNext()) {
            var entry = iterator.next();
            iterator.remove();
            ClientSession session = entry.getValue();
            sessionsById.remove(new PlayerId(session.getId()), session);
            session.getActor().forceClose();
            try {
                entry.getKey().getChannel().close();
            } catch (IOException ignored) {}
        }
    }
}
