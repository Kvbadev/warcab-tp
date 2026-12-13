package pl.warcaby.protocol.clientevents;

import pl.warcaby.protocol.ClientEvent;

public record PlayerReadyEvent(boolean isReady) implements ClientEvent {}
