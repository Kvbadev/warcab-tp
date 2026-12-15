package pl.warcaby.common.protocol.clientevents;

public record MakeMoveEvent(int fromX, int fromY, int toX, int toY) implements ClientEvent {}
