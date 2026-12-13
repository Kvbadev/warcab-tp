package pl.warcaby.protocol;

public interface EventSerializer {
    byte[] serialize(NetworkEvent message);
    NetworkEvent deserialize(byte[] payload);
}
