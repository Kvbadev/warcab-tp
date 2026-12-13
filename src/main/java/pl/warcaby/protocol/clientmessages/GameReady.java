package pl.warcaby.protocol.clientmessages;

import pl.warcaby.protocol.ClientMessage;

public record GameReady(boolean isReady) implements ClientMessage {}
