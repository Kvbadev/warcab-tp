package pl.warcaby.common.protocol.clientevent;

public record SetPlayerReadyEvent(boolean isReady) implements ClientEvent {}
