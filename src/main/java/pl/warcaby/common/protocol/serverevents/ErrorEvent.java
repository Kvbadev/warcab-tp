package pl.warcaby.common.protocol.serverevents;

public record ErrorEvent(String errorMessage) implements ServerEvent {}
