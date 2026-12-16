package pl.warcaby.client.network;

public interface PacketSender {
    void send(byte[] payload);
}
