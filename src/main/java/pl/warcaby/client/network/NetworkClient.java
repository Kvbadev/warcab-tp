package pl.warcaby.client.network;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.ByteBuffer;
import java.nio.channels.SocketChannel;

import pl.warcaby.common.protocol.PacketCodec;

public class NetworkClient implements PacketSender, AutoCloseable {
    private final String host;
    private final int port;
    private final NetworkListener listener;
    private final Object writeLock = new Object();

    private SocketChannel channel;
    private volatile boolean running;

    public NetworkClient(String host, int port, NetworkListener listener) {
        this.host = host;
        this.port = port;
        this.listener = listener;
    }

    public void connect() throws IOException {
        this.channel = SocketChannel.open(new InetSocketAddress(host, port));
        this.channel.socket().setTcpNoDelay(true);
        this.running = true;

        listener.onConnected(this);

        Thread.ofVirtual().name("network-thread").start(this::readLoop);
    }

    public void send(byte[] payload) {
        if (!running || channel == null || !channel.isOpen()) {
            throw new IllegalStateException("Connection with server is not active");
        }
        ByteBuffer frame = PacketCodec.encode(payload);
        synchronized (writeLock) {
            try {
                while (frame.hasRemaining()) {
                    channel.write(frame);
                }
            } catch (IOException e) {
                throw new IllegalStateException("Error while writing data into socket", e);
            }
        }
    }

    private void readLoop() {
        ByteBuffer readBuffer = ByteBuffer.allocate(PacketCodec.MAX_PACKET_SIZE + PacketCodec.HEADER_SIZE);
        while (running) {
            try {
                if (channel.read(readBuffer) == -1) {
                    return;
                }

                readBuffer.flip();
                byte[] payload;
                while ((payload = PacketCodec.decode(readBuffer)) != null && payload.length > 0) {
                    listener.onPacketReceived(payload);
                }
                readBuffer.compact();
            } catch (IOException e) {}
        }
    }

    @Override
    public void close() throws IOException {
        running = false;
        if (channel != null) {
            channel.close();
        }
    }
}
