package pl.warcaby.common.protocol.clientevents;

public record PlayerReadyEvent(boolean isReady) implements ClientEvent {}
