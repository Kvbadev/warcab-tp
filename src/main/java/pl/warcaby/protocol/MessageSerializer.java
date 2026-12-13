package pl.warcaby.protocol;

public interface MessageSerializer {
    byte[] serialize(NetworkMessage message);
    NetworkMessage deserialize(byte[] payload);
}
