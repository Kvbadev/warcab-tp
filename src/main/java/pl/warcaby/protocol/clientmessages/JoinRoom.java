package pl.warcaby.protocol.clientmessages;

import pl.warcaby.protocol.ClientMessage;

public record JoinRoom(String roomId) implements ClientMessage {}
