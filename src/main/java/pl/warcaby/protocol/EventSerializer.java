package pl.warcaby.protocol;

public interface EventSerializer {
    byte[] serialize(NetworkEvent event);
    NetworkEvent deserialize(byte[] payload);
}
