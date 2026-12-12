package com.warcaby.protocol.clientmessages;

import com.warcaby.protocol.ClientMessage;

public record GameReady(boolean isReady) implements ClientMessage {}
