package pl.warcaby.protocol.clientmessages;

import pl.warcaby.protocol.ClientMessage;

public record MakeMove(int fromX, int fromY, int toX, int toY) implements ClientMessage {}
