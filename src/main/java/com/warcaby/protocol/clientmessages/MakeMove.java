package com.warcaby.protocol.clientmessages;

import com.warcaby.protocol.ClientMessage;

public record MakeMove(int fromX, int fromY, int toX, int toY) implements ClientMessage {}
