package pl.warcaby.common.protocol.serverevent;

import java.util.List;

public record PlayerJoinedEvent(String roomId, List<String> playerIds) implements ServerEvent {}
