package pl.warcaby.server.network;

public interface NetworkListener {
    void onConnected(ChannelContext context);
    void onPacketReceived(ChannelContext context, byte[] payload);
    void onDisconnected(ChannelContext context);
}
