package com.warcaby.protocol.servermessages;

import com.warcaby.protocol.ServerMessage;

public record NextMove(int fromX, int fromY, int toX, int toY) implements ServerMessage {
    
}
