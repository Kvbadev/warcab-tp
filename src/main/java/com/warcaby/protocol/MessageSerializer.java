package com.warcaby.protocol;

public interface MessageSerializer<IN extends NetworkMessage, OUT extends NetworkMessage> {
    byte[] serialize(OUT message);
    IN deserialize(byte[] payload);
}
