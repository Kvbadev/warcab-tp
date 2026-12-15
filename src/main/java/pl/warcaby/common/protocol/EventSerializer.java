package pl.warcaby.common.protocol;

public interface EventSerializer {
    byte[] serialize(NetworkEvent event);
    NetworkEvent deserialize(byte[] payload);
}
