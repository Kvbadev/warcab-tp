package pl.warcaby.client.network;

public interface NetworkListener {
    void onConnected(PacketSender connection);
    void onPacketReceived(byte[] payload);
    void onDisconnected();
}
