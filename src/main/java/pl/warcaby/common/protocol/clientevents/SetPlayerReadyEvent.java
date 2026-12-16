package pl.warcaby.common.protocol.clientevents;

public record SetPlayerReadyEvent(boolean isReady) implements ClientEvent {}
