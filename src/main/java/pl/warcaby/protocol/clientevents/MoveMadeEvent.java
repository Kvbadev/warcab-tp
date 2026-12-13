package pl.warcaby.protocol.clientevents;

import pl.warcaby.protocol.ClientEvent;

public record MoveMadeEvent(int fromX, int fromY, int toX, int toY) implements ClientEvent {}
