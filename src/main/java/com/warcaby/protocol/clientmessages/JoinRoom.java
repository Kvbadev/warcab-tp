package com.warcaby.protocol.clientmessages;

import com.warcaby.protocol.ClientMessage;

public record JoinRoom(String roomId) implements ClientMessage {}
