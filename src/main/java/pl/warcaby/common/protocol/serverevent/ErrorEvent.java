package pl.warcaby.common.protocol.serverevent;

public record ErrorEvent(String errorMessage) implements ServerEvent {}
